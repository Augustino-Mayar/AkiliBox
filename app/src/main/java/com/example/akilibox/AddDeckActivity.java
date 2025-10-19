package com.example.akilibox;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.akilibox.models.Deck;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddDeckActivity extends AppCompatActivity {

    private EditText editDeckTitle, editDeckDescription;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_deck);

        editDeckTitle = findViewById(R.id.deckTitle);
        editDeckDescription = findViewById(R.id.deckDescription);
        Button saveDeckBtn = findViewById(R.id.saveDeckBtn);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        saveDeckBtn.setOnClickListener(v -> saveDeck());
    }

    private void saveDeck() {
        String title = editDeckTitle.getText().toString().trim();
        String description = editDeckDescription.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a deck title", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "guest";

        Deck deck = new Deck();
        deck.setTitle(title);
        deck.setDescription(description);
        deck.setUserId(userId);

        db.collection("decks")
                .add(deck)
                .addOnSuccessListener(documentReference -> {
                    String deckId = documentReference.getId();

                    // ✅ Update Firestore doc with its own ID
                    documentReference.update("id", deckId);

                    // ✅ Return result to DeckListActivity
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("newDeckId", deckId);
                    setResult(RESULT_OK, resultIntent);

                    Toast.makeText(this, "Deck added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error adding deck: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
