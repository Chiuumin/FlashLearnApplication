package com.example.flashlearnapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.flashlearnapp.models.Deck;
import com.example.flashlearnapp.models.DeckAdapter;
import com.example.flashlearnapp.models.Flashcard;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private ArrayList<Deck> deckList = new ArrayList<>();
    private DeckAdapter adapter;
    private View tvEmpty;
    private RecyclerView rv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Load existing decks from memory
        loadData();

        tvEmpty = findViewById(R.id.emptyStateContainer);
        rv = findViewById(R.id.recyclerViewMain);

        // 2. Setup the List
        adapter = new DeckAdapter(deckList, deck -> {
            Intent intent = new Intent(MainActivity.this, DeckDetailsActivity.class);
            intent.putExtra("DECK", deck);
            startActivity(intent);
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        // 3. Open AddCard screen
        findViewById(R.id.fabAddCard).setOnClickListener(v -> {
            startActivityForResult(new Intent(this, AddCard.class), 999);
        });

        updateUI();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 999 && resultCode == RESULT_OK && data != null) {
            String deckName = data.getStringExtra("DECK_NAME");
            Flashcard card = (Flashcard) data.getSerializableExtra("CARD");

            // THE FIX: We actually catch the color now!
            String deckColor = data.getStringExtra("DECK_COLOR");

            if (deckName != null && card != null) {
                Deck targetDeck = null;
                for (Deck d : deckList) {
                    if (d.name.equalsIgnoreCase(deckName.trim())) {
                        targetDeck = d;
                        break;
                    }
                }

                // If it's a brand new deck, apply the color
                if (targetDeck == null) {
                    targetDeck = new Deck(deckName.trim());
                    if (deckColor != null) {
                        targetDeck.colorHex = deckColor; // Save the selected color!
                    }
                    deckList.add(targetDeck);
                }

                targetDeck.cards.add(card);
                saveData();
                adapter.notifyDataSetChanged();
                updateUI();
            }
        }
    }

    private void saveData() {
        SharedPreferences sp = getSharedPreferences("flash_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        Gson gson = new Gson();
        editor.putString("deck_list", gson.toJson(deckList));
        editor.apply();
    }

    private void loadData() {
        SharedPreferences sp = getSharedPreferences("flash_prefs", MODE_PRIVATE);
        String json = sp.getString("deck_list", null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<Deck>>() {}.getType();
            deckList = new Gson().fromJson(json, type);
        }
        if (deckList == null) deckList = new ArrayList<>();
    }

    private void updateUI() {
        if (deckList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rv.setVisibility(View.VISIBLE);
        }
    }
}