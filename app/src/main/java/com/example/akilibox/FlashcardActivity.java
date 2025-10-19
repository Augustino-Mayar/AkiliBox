package com.example.akilibox;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.akilibox.models.Card;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class FlashcardActivity extends AppCompatActivity {

    private TextView textCard;
    private FirebaseFirestore db;
    private String deckId;
    private final List<Card> cards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean showingQuestion = true;

    private AnimatorSet flipOut, flipIn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flashcard);

        textCard = findViewById(R.id.textCard);
        Button btnNext = findViewById(R.id.btnNext);
        Button btnPrev = findViewById(R.id.btnPrev);
        Button btnAddCard = findViewById(R.id.btnAddCard);
        Button btnEditCard = findViewById(R.id.btnEditCard);
        Button btnDeleteCard = findViewById(R.id.btnDeleteCard);

        db = FirebaseFirestore.getInstance();
        deckId = getIntent().getStringExtra("deckId");

        if (deckId == null || deckId.isEmpty()) {
            Toast.makeText(this, "Error: Deck ID missing!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        flipOut = (AnimatorSet) AnimatorInflater.loadAnimator(this, R.animator.card_flip_out);
        flipIn = (AnimatorSet) AnimatorInflater.loadAnimator(this, R.animator.card_flip_in);

        textCard.setOnClickListener(v -> flipCard());
        btnNext.setOnClickListener(v -> showNext());
        btnPrev.setOnClickListener(v -> showPrevious());

        // Add new card
        btnAddCard.setOnClickListener(v -> {
            Intent intent = new Intent(FlashcardActivity.this, AddCardActivity.class);
            intent.putExtra("deckId", deckId);
            startActivity(intent);
        });

        // Edit current card
        btnEditCard.setOnClickListener(v -> {
            if (cards.isEmpty()) {
                Toast.makeText(this, "No cards to edit", Toast.LENGTH_SHORT).show();
                return;
            }
            Card currentCard = cards.get(currentIndex);
            Intent intent = new Intent(FlashcardActivity.this, EditCardActivity.class);
            intent.putExtra("cardId", currentCard.getId());
            startActivity(intent);
        });

        // Delete current card
        btnDeleteCard.setOnClickListener(v -> {
            if (cards.isEmpty()) {
                Toast.makeText(this, "No cards to delete", Toast.LENGTH_SHORT).show();
                return;
            }
            Card currentCard = cards.get(currentIndex);
            new AlertDialog.Builder(this)
                    .setTitle("Delete Card")
                    .setMessage("Are you sure you want to delete this flashcard?")
                    .setPositiveButton("Yes", (dialog, which) -> deleteCard(currentCard))
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCards(); // Refresh cards when returning from EditCardActivity or AddCardActivity
    }

    private void loadCards() {
        db.collection("cards")
                .whereEqualTo("deckId", deckId)
                .get()
                .addOnSuccessListener(query -> {
                    cards.clear();
                    for (QueryDocumentSnapshot doc : query) {
                        Card card = doc.toObject(Card.class);
                        card.setId(doc.getId());
                        cards.add(card);
                    }

                    if (cards.isEmpty()) {
                        textCard.setText("No cards found.\nTap 'Add Card' to create one.");
                    } else {
                        if (currentIndex >= cards.size()) currentIndex = 0;
                        showingQuestion = true;
                        showCard();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading cards: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void deleteCard(Card card) {
        db.collection("cards").document(card.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    cards.remove(currentIndex);
                    if (cards.isEmpty()) {
                        textCard.setText("All cards deleted.\nTap 'Add Card' to create one.");
                    } else {
                        if (currentIndex >= cards.size()) currentIndex = 0;
                        showCard();
                    }
                    Toast.makeText(this, "Card deleted", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void showCard() {
        if (cards.isEmpty()) return;
        Card card = cards.get(currentIndex);
        textCard.setText(showingQuestion ? card.getQuestion() : card.getAnswer());
    }

    private void flipCard() {
        if (cards.isEmpty()) return;
        flipOut.setTarget(textCard);
        flipIn.setTarget(textCard);
        flipOut.start();
        flipOut.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                showingQuestion = !showingQuestion;
                showCard();
                flipIn.start();
            }
        });
    }

    private void showNext() {
        if (cards.isEmpty()) return;
        currentIndex = (currentIndex + 1) % cards.size();
        showingQuestion = true;
        showCard();
    }

    private void showPrevious() {
        if (cards.isEmpty()) return;
        currentIndex = (currentIndex - 1 + cards.size()) % cards.size();
        showingQuestion = true;
        showCard();
    }
}
