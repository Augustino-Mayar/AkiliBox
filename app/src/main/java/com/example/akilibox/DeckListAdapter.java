package com.example.akilibox;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.akilibox.models.Deck;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class DeckListAdapter extends RecyclerView.Adapter<DeckListAdapter.DeckViewHolder> {

    private final List<Deck> deckList;
    private final Context context;
    private final String action; // "startQuiz", "viewFlashcards", or null

    public DeckListAdapter(Context context, List<Deck> deckList, String action) {
        this.context = context;
        this.deckList = deckList;
        this.action = action;
    }

    @NonNull
    @Override
    public DeckViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_deck, parent, false);
        return new DeckViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeckViewHolder holder, int position) {
        Deck deck = deckList.get(position);
        holder.tvTitle.setText(deck.getTitle());
        holder.tvDescription.setText(deck.getDescription());

        // Hide all buttons initially
        holder.btnStartQuiz.setVisibility(View.GONE);
        holder.btnAddCard.setVisibility(View.GONE);
        holder.btnMenu.setVisibility(View.GONE);

        // Handle clicks based on the current action
        holder.itemView.setOnClickListener(v -> {
            Intent intent;
            switch (action != null ? action : "") {
                case "startQuiz":
                    intent = new Intent(context, QuizActivity.class);
                    break;
                case "viewFlashcards":
                    intent = new Intent(context, FlashcardActivity.class);
                    break;
                default:
                    intent = new Intent(context, DeckDetailsActivity.class);
                    break;
            }
            intent.putExtra("deckId", deck.getId());
            context.startActivity(intent);
        });

        // Show relevant buttons only for "My Decks" view
        if (action == null) {
            holder.btnStartQuiz.setVisibility(View.VISIBLE);
            holder.btnAddCard.setVisibility(View.VISIBLE);
            holder.btnMenu.setVisibility(View.VISIBLE);

            holder.btnStartQuiz.setOnClickListener(v -> {
                Intent intent = new Intent(context, QuizActivity.class);
                intent.putExtra("deckId", deck.getId());
                context.startActivity(intent);
            });

            holder.btnAddCard.setOnClickListener(v -> {
                Intent intent = new Intent(context, AddCardActivity.class);
                intent.putExtra("deckId", deck.getId());
                context.startActivity(intent);
            });

            // Popup menu for Edit/Delete deck
            holder.btnMenu.setOnClickListener(v -> {
                PopupMenu popup = new PopupMenu(context, holder.btnMenu);
                MenuInflater inflater = popup.getMenuInflater();
                inflater.inflate(R.menu.menu_deck_options, popup.getMenu());

                popup.setOnMenuItemClickListener(item -> handleMenuClick(item, deck, position));
                popup.show();
            });
        }
    }

    private boolean handleMenuClick(MenuItem item, Deck deck, int position) {
        int id = item.getItemId();

        if (id == R.id.action_edit_deck) {
            Intent intent = new Intent(context, EditDeckActivity.class);
            intent.putExtra("deckId", deck.getId());
            context.startActivity(intent);
            return true;
        } else if (id == R.id.action_delete_deck) {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Deck")
                    .setMessage("Are you sure you want to delete this deck?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        FirebaseFirestore.getInstance()
                                .collection("decks")
                                .document(deck.getId())
                                .delete()
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(context, "Deck deleted", Toast.LENGTH_SHORT).show();
                                    deckList.remove(position);
                                    notifyItemRemoved(position);
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        }
        return false;
    }

    @Override
    public int getItemCount() {
        return deckList.size();
    }

    static class DeckViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription;
        Button btnStartQuiz, btnAddCard;
        ImageButton btnMenu;

        public DeckViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvDeckTitle);
            tvDescription = itemView.findViewById(R.id.tvDeckDescription);
            btnStartQuiz = itemView.findViewById(R.id.btnStartQuiz);
            btnAddCard = itemView.findViewById(R.id.btnAddCard);
            btnMenu = itemView.findViewById(R.id.btnDeckMenu);
        }
    }
}
