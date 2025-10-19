package com.example.akilibox;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddCardActivity extends AppCompatActivity {

    private EditText editQuestion, editAnswer;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String deckId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_card);

        // Initialize UI elements
        editQuestion = findViewById(R.id.editQuestion);
        editAnswer = findViewById(R.id.editAnswer);
        Button btnSaveCard = findViewById(R.id.btnSaveCard);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Get deckId passed from DeckListAdapter or FlashcardActivity
        deckId = getIntent().getStringExtra("deckId");

        // Handle save button click
        btnSaveCard.setOnClickListener(v -> saveCard());
    }

    private void saveCard() {
        String question = editQuestion.getText().toString().trim();
        String answer = editAnswer.getText().toString().trim();

        // Validation
        if (question.isEmpty() || answer.isEmpty()) {
            Toast.makeText(this, "Please fill in both question and answer", Toast.LENGTH_SHORT).show();
            return;
        }

        if (deckId == null || deckId.isEmpty()) {
            Toast.makeText(this, "Invalid deck. Please try again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "guest";

        // Prepare card data
        Map<String, Object> cardData = new HashMap<>();
        cardData.put("deckId", deckId);
        cardData.put("userId", userId);
        cardData.put("question", question);
        cardData.put("answer", answer);

        // Save to Firestore
        db.collection("cards")
                .add(cardData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Card added successfully!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK, new Intent());
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to add card: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
