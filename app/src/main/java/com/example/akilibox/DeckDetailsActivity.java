package com.example.akilibox;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class DeckDetailsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private TextView tvDeckTitle, tvDeckDescription, tvCardCount;
    private String deckId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deck_details);

        db = FirebaseFirestore.getInstance();

        // Get deckId from intent
        deckId = getIntent().getStringExtra("deckId");
        if (deckId == null || deckId.isEmpty()) {
            Toast.makeText(this, "Deck ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        tvDeckTitle = findViewById(R.id.tvDeckTitle);
        tvDeckDescription = findViewById(R.id.tvDeckDescription);
        tvCardCount = findViewById(R.id.tvCardCount);
        Button btnStartQuiz = findViewById(R.id.btnStartQuiz);
        Button btnViewFlashcards = findViewById(R.id.btnViewFlashcards);
        Button btnAddCard = findViewById(R.id.btnAddCard);

        // Load deck info
        loadDeckDetails();

        // Button actions
        btnStartQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("deckId", deckId);
            startActivity(intent);
        });

        btnViewFlashcards.setOnClickListener(v -> {
            Intent intent = new Intent(this, FlashcardActivity.class);
            intent.putExtra("deckId", deckId);
            startActivity(intent);
        });

        btnAddCard.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddCardActivity.class);
            intent.putExtra("deckId", deckId);
            startActivity(intent);
        });
    }

    private void loadDeckDetails() {
        db.collection("decks").document(deckId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String title = doc.getString("title");
                        String description = doc.getString("description");

                        tvDeckTitle.setText(title != null ? title : "Untitled Deck");
                        tvDeckDescription.setText(description != null ? description : "No description");

                        // Count cards
                        db.collection("cards")
                                .whereEqualTo("deckId", deckId)
                                .get()
                                .addOnSuccessListener(cards -> {
                                    int count = cards.size();
                                    tvCardCount.setText("Cards: " + count);
                                });
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading deck: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
