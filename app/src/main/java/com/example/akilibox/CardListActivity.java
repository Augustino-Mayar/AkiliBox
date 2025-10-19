package com.example.akilibox;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.content.Intent;

import com.example.akilibox.models.Card;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CardListActivity extends AppCompatActivity {

    private ListView listViewCards;
    private FirebaseFirestore db;
    private List<Card> cardList;
    private ArrayAdapter<String> adapter;
    private String deckId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_card_list);

        listViewCards = findViewById(R.id.listViewCards);
        Button btnAddCard = findViewById(R.id.btnAddCard);
        db = FirebaseFirestore.getInstance();
        cardList = new ArrayList<>();

        deckId = getIntent().getStringExtra("deckId");

        btnAddCard.setOnClickListener(v -> {
            Intent intent = new Intent(CardListActivity.this, AddCardActivity.class);
            intent.putExtra("deckId", deckId);
            startActivity(intent);
        });

        Button btnStartQuiz = findViewById(R.id.btnStartQuiz);

        btnStartQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(CardListActivity.this, QuizActivity.class);
            intent.putExtra("deckId", deckId);
            startActivity(intent);
        });


        loadCards();
    }

    private void loadCards() {
        db.collection("cards")
                .whereEqualTo("deckId", deckId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    cardList.clear();
                    List<String> cardQuestions = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Card card = doc.toObject(Card.class);
                        card.setId(doc.getId());
                        cardList.add(card);
                        cardQuestions.add(card.getQuestion());
                    }

                    adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, cardQuestions);
                    listViewCards.setAdapter(adapter);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load cards: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCards();
    }
}
