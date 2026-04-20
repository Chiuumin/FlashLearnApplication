package com.example.flashlearnapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.flashlearnapp.models.Deck;

public class QuizResultsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_results);

        // Retrieve data sent from QuizActivity
        int score = getIntent().getIntExtra("SCORE", 0);
        int total = getIntent().getIntExtra("TOTAL", 0);
        Deck deck = (Deck) getIntent().getSerializableExtra("DECK");

        TextView tvScore = findViewById(R.id.tvScore);
        tvScore.setText(score + " / " + total);

        android.media.MediaPlayer mp = android.media.MediaPlayer.create(this, R.raw.done);
        mp.setOnCompletionListener(android.media.MediaPlayer::release);
        mp.start();

// Try Again: Re-launches the Quiz with the same deck
        findViewById(R.id.btnTryAgain).setOnClickListener(v -> {
            Intent i = new Intent(this, QuizActivity.class);
            i.putExtra("DECK", deck);
            startActivity(i);
            finish();
        }); // <--- THIS CLOSES THE BUTTON LOGIC

        // --- PASTE GLIDE CODE OUTSIDE THE BUTTON! ---
        ImageView ivResultGraphic = findViewById(R.id.ivResultGraphic);

        Glide.with(this)
                .asGif()
                .load(R.drawable.malikot_na_car) // Your custom GIF!
                .into(ivResultGraphic);

        // Return to Home: Goes back to MainActivity
        findViewById(R.id.btnReturnHome).setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // Clears activity history
            startActivity(i);
            finish();
        });
    }
}