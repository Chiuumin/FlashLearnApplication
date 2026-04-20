package com.example.flashlearnapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.flashlearnapp.models.Deck;
import com.example.flashlearnapp.models.Flashcard;
import com.example.flashlearnapp.models.FlashcardAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;

public class DeckDetailsActivity extends AppCompatActivity {
    private Deck currentDeck;
    private FlashcardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deck_details);

        currentDeck = (Deck) getIntent().getSerializableExtra("DECK");
        ((TextView)findViewById(R.id.textViewDeckTitle)).setText(currentDeck.name);

        RecyclerView rv = findViewById(R.id.recyclerViewCards);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // Setup Adapter with EDIT and DELETE actions
        adapter = new FlashcardAdapter(currentDeck.cards, new FlashcardAdapter.OnCardInteractionListener() {
            @Override
            public void onDeleteClick(int position) {
                currentDeck.cards.remove(position);
                adapter.notifyItemRemoved(position);
                forceSaveToMemory();
                Toast.makeText(DeckDetailsActivity.this, "Card Deleted", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onEditClick(int position, Flashcard card) {
                showEditCardDialog(position, card);
            }
        });
        rv.setAdapter(adapter);

        findViewById(R.id.buttonReview).setOnClickListener(v -> {
            if (!currentDeck.cards.isEmpty()) {
                Intent i = new Intent(this, QuizActivity.class);
                i.putExtra("DECK", currentDeck);
                startActivity(i);
            } else { Toast.makeText(this, "Add cards first!", Toast.LENGTH_SHORT).show(); }
        });

        findViewById(R.id.buttonAddCard).setOnClickListener(v -> {
            Intent i = new Intent(this, AddCard.class);
            i.putExtra("PREFILL_DECK", currentDeck.name);
            startActivityForResult(i, 99);
        });

        // SAFE DELETE DECK CONFIRMATION
        findViewById(R.id.btnDeleteDeck).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Deck?")
                    .setMessage("Are you sure you want to delete '" + currentDeck.name + "'? This action cannot be undone.")
                    .setPositiveButton("DELETE", (dialog, which) -> deleteDeck())
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    // --- NEW: EDIT CARD POPUP ---
    private void showEditCardDialog(int position, Flashcard card) {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText etQuestion = new EditText(this);
        etQuestion.setHint("Question");
        etQuestion.setText(card.question);
        layout.addView(etQuestion);

        final EditText etAnswer = new EditText(this);
        etAnswer.setHint("Answer");
        etAnswer.setText(card.answer);
        layout.addView(etAnswer);

        new AlertDialog.Builder(this)
                .setTitle("Edit Flashcard")
                .setView(layout)
                .setPositiveButton("Save Update", (dialog, which) -> {
                    String newQ = etQuestion.getText().toString().trim();
                    String newA = etAnswer.getText().toString().trim();

                    if (!newQ.isEmpty() && !newA.isEmpty()) {
                        card.question = newQ;
                        card.answer = newA;
                        adapter.notifyItemChanged(position); // Update screen
                        forceSaveToMemory(); // Save to phone
                        Toast.makeText(this, "Card Updated!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Fields cannot be empty!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onActivityResult(int req, int res, @Nullable Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 99 && res == RESULT_OK && data != null) {
            Flashcard card = (Flashcard) data.getSerializableExtra("CARD");
            currentDeck.cards.add(card);


            // ADD THESE TWO LINES TO SAVE THE COLOR
            String newColor = data.getStringExtra("DECK_COLOR");
            if (newColor != null) currentDeck.colorHex = newColor;

            adapter.notifyDataSetChanged();
            forceSaveToMemory();
        }
    }

    private void forceSaveToMemory() {
        SharedPreferences sp = getSharedPreferences("flash_prefs", MODE_PRIVATE);
        ArrayList<Deck> allDecks = new Gson().fromJson(sp.getString("deck_list", "[]"), new TypeToken<ArrayList<Deck>>() {}.getType());
        for (int i = 0; i < allDecks.size(); i++) {
            if (allDecks.get(i).name.equals(currentDeck.name)) {
                allDecks.set(i, currentDeck);
                break;
            }
        }
        sp.edit().putString("deck_list", new Gson().toJson(allDecks)).apply();
    }

    private void deleteDeck() {
        SharedPreferences sp = getSharedPreferences("flash_prefs", MODE_PRIVATE);
        ArrayList<Deck> allDecks = new Gson().fromJson(sp.getString("deck_list", "[]"), new TypeToken<ArrayList<Deck>>() {}.getType());
        allDecks.removeIf(d -> d.name.equals(currentDeck.name));
        sp.edit().putString("deck_list", new Gson().toJson(allDecks)).apply();

        Intent i = new Intent(this, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
        finish();
    }
}