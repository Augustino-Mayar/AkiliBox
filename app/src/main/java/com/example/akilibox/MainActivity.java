package com.example.akilibox;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Link buttons from the layout
        Button btnMyDecks = findViewById(R.id.btnMyDecks);
        Button btnAddDeck = findViewById(R.id.btnAddDeck);
        Button btnStartQuiz = findViewById(R.id.btnStartQuiz);
        Button btnFlashcards = findViewById(R.id.btnFlashcards);

        // ✅ Go to Deck List (shows all decks)
        btnMyDecks.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, DeckListActivity.class));
        });

        // ✅ Go to Add Deck screen
        btnAddDeck.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddDeckActivity.class));
        });

        // ✅ Let users pick a deck before starting a quiz
        btnStartQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DeckListActivity.class);
            intent.putExtra("action", "startQuiz"); // optional helper flag
            startActivity(intent);
        });

        // ✅ Let users pick a deck before viewing flashcards
        btnFlashcards.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DeckListActivity.class);
            intent.putExtra("action", "viewFlashcards"); // optional helper flag
            startActivity(intent);
        });
    }
}
