package com.example.akilibox;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class EditCardActivity extends AppCompatActivity {

    private EditText etQuestion, etAnswer;
    private String cardId;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_card);

        etQuestion = findViewById(R.id.etQuestion);
        etAnswer = findViewById(R.id.etAnswer);
        Button btnSave = findViewById(R.id.btnSaveCard);

        db = FirebaseFirestore.getInstance();
        cardId = getIntent().getStringExtra("cardId");

        if (cardId == null || cardId.isEmpty()) {
            Toast.makeText(this, "Card ID missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load existing card data
        db.collection("cards").document(cardId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        etQuestion.setText(doc.getString("question"));
                        etAnswer.setText(doc.getString("answer"));
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load card: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );

        btnSave.setOnClickListener(v -> saveCard());
    }

    private void saveCard() {
        String question = etQuestion.getText().toString().trim();
        String answer = etAnswer.getText().toString().trim();

        if (question.isEmpty() || answer.isEmpty()) {
            Toast.makeText(this, "Both question and answer are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        DocumentReference cardRef = db.collection("cards").document(cardId);
        cardRef.update("question", question, "answer", answer)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Card updated successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // back to FlashcardActivity
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to update card: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
