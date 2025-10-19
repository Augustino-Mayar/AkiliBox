package com.example.akilibox;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import com.example.akilibox.models.Deck;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class DeckListActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private DeckListAdapter adapter;
    private final List<Deck> deckList = new ArrayList<>();

    private ActivityResultLauncher<Intent> addDeckLauncher;
    private String action; // store which action we came for

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deck_list);

        RecyclerView recyclerView = findViewById(R.id.deckRecyclerView);
        Button addDeckBtn = findViewById(R.id.addDeckBtn);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // 👇 Capture the action passed from MainActivity
        action = getIntent().getStringExtra("action");

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // ✅ Pass the action to adapter so it knows what to do
        adapter = new DeckListAdapter(this, deckList, action);
        recyclerView.setAdapter(adapter);

        // Launcher for adding decks
        addDeckLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadDecks();
                        Toast.makeText(this, "Deck added successfully!", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // "Add Deck" button (visible only if no specific action)
        addDeckBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DeckListActivity.this, AddDeckActivity.class);
            addDeckLauncher.launch(intent);
        });

        loadDecks();
    }

    private void loadDecks() {
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "guest";

        db.collection("decks")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    deckList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Deck deck = doc.toObject(Deck.class);
                        deck.setId(doc.getId());
                        deckList.add(deck);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading decks: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
