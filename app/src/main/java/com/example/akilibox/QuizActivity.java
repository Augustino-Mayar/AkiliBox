package com.example.akilibox;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.akilibox.models.Card;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private TextView textQuestion, textAnswer, textProgress, textScore;
    private Button btnShowAnswer, btnCorrect, btnWrong;

    private FirebaseFirestore db;
    private String deckId;

    private final List<Card> cards = new ArrayList<>();
    private int currentIndex = 0;
    private int score = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        textQuestion = findViewById(R.id.textQuestion);
        textAnswer = findViewById(R.id.textAnswer);
        textProgress = findViewById(R.id.textProgress);
        textScore = findViewById(R.id.textScore);

        btnShowAnswer = findViewById(R.id.btnShowAnswer);
        btnCorrect = findViewById(R.id.btnCorrect);
        btnWrong = findViewById(R.id.btnWrong);

        db = FirebaseFirestore.getInstance();
        deckId = getIntent().getStringExtra("deckId");

        btnShowAnswer.setOnClickListener(v -> showAnswer());
        btnCorrect.setOnClickListener(v -> markCorrect());
        btnWrong.setOnClickListener(v -> nextQuestion());

        loadCards();
    }

    private void loadCards() {
        db.collection("cards")
                .whereEqualTo("deckId", deckId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    cards.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Card card = doc.toObject(Card.class);
                        card.setId(doc.getId()); // Ensure each card has its Firestore ID
                        cards.add(card);
                    }

                    if (cards.isEmpty()) {
                        Toast.makeText(this, getString(R.string.no_cards_found), Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Collections.shuffle(cards);
                        currentIndex = 0;
                        score = 0;
                        showQuestion();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, getString(R.string.error_loading_cards, e.getMessage()), Toast.LENGTH_SHORT).show());
    }

    private void showQuestion() {
        if (currentIndex >= cards.size()) {
            showResult();
            return;
        }

        Card card = cards.get(currentIndex);
        textQuestion.setText(card.getQuestion());
        textAnswer.setText(getString(R.string.tap_show_answer_to_reveal));
        textProgress.setText(getString(R.string.question_progress, currentIndex + 1, cards.size()));
        textScore.setText(getString(R.string.score_text, score));

        // Make sure buttons are visible
        btnShowAnswer.setVisibility(View.VISIBLE);
        btnCorrect.setVisibility(View.VISIBLE);
        btnWrong.setVisibility(View.VISIBLE);
    }

    private void showAnswer() {
        if (cards.isEmpty() || currentIndex >= cards.size()) return;
        Card card = cards.get(currentIndex);
        textAnswer.setText(card.getAnswer());
    }

    private void markCorrect() {
        score++;
        nextQuestion();
    }

    private void nextQuestion() {
        currentIndex++;
        if (currentIndex < cards.size()) {
            showQuestion();
        } else {
            showResult();
        }
    }

    private void showResult() {
        textQuestion.setText(getString(R.string.quiz_completed));
        textAnswer.setText(getString(R.string.quiz_result, score, cards.size()));
        textProgress.setText("");
        textScore.setText("");

        btnShowAnswer.setVisibility(View.GONE);
        btnCorrect.setVisibility(View.GONE);
        btnWrong.setVisibility(View.GONE);
    }
}
