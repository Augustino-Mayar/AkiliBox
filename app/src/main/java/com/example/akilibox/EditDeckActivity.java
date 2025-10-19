package com.example.akilibox;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class EditDeckActivity extends AppCompatActivity {

    private EditText etTitle, etDescription;
    private FirebaseFirestore db;
    private String deckId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_deck);

        db = FirebaseFirestore.getInstance();

        etTitle = findViewById(R.id.etDeckTitle);
        etDescription = findViewById(R.id.etDeckDescription);
        Button btnSave = findViewById(R.id.btnSaveDeck);
        Button btnCancel = findViewById(R.id.btnCancel);

        deckId = getIntent().getStringExtra("deckId");

        if (deckId == null || deckId.isEmpty()) {
            Toast.makeText(this, "Deck ID is missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadDeckDetails();

        btnSave.setOnClickListener(v -> updateDeck());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadDeckDetails() {
        db.collection("decks").document(deckId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String title = documentSnapshot.getString("title");
                        String description = documentSnapshot.getString("description");

                        etTitle.setText(title);
                        etDescription.setText(description);
                    } else {
                        Toast.makeText(this, "Deck not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading deck: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void updateDeck() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        DocumentReference deckRef = db.collection("decks").document(deckId);
        deckRef.update("title", title, "description", description)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Deck updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to update deck: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
