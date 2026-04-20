package com.example.flashlearnapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.flashlearnapp.models.Deck;
import com.example.flashlearnapp.models.Flashcard;
import java.util.ArrayList;

public class QuizActivity extends AppCompatActivity {
    private ArrayList<Flashcard> cards;
    private Deck currentDeck;
    private int index = 0;
    private int score = 0; // Tracks correct answers
    private boolean isWaitingForNext = false;

    private ProgressBar progressBar;
    private TextView tvQ, tvFeedback;
    private EditText etTypeAnswer;
    private Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flashcard_quiz);

        currentDeck = (Deck) getIntent().getSerializableExtra("DECK");
        cards = currentDeck.cards;
        currentDeck.shuffle();

        progressBar = findViewById(R.id.progressBarQuiz);
        progressBar.setMax(cards.size()); // Max is total number of cards

        tvQ = findViewById(R.id.tvQuizQuestion);
        etTypeAnswer = findViewById(R.id.etTypeAnswer);
        tvFeedback = findViewById(R.id.tvFeedback);
        btnSubmit = findViewById(R.id.btnSubmitAnswer);

        updateCard();

        btnSubmit.setOnClickListener(v -> {
            if (isWaitingForNext) {
                index++;
                if (index < cards.size()) {
                    updateCard();
                } else {
                    // OUT OF CARDS: GO TO RESULTS SCREEN
                    Intent i = new Intent(this, QuizResultsActivity.class);
                    i.putExtra("SCORE", score);
                    i.putExtra("TOTAL", cards.size());
                    i.putExtra("DECK", currentDeck);
                    startActivity(i);
                    finish(); // Close the quiz so they can't hit "back" into it
                }
            } else {
                checkAnswer();
            }
        });
    }

    private void updateCard() {
        progressBar.setProgress(index + 1); // Fills the bar as you go
        tvQ.setText(cards.get(index).question);
        etTypeAnswer.setText("");
        etTypeAnswer.setEnabled(true);
        tvFeedback.setVisibility(View.GONE);
        btnSubmit.setText("SUBMIT");
        isWaitingForNext = false;
    }

    private void checkAnswer() {
        String typed = etTypeAnswer.getText().toString().trim();
        String actual = cards.get(index).answer.trim();

        tvFeedback.setVisibility(View.VISIBLE);
        etTypeAnswer.setEnabled(false); // Lock the text box

        if (typed.equalsIgnoreCase(actual)) {
            score++;
            tvFeedback.setText("Correct!");
            tvFeedback.setTextColor(android.graphics.Color.parseColor("#5D1C6A")); // Using your Purple!

            // --- PLAY CORRECT SOUND ---
            android.media.MediaPlayer mp = android.media.MediaPlayer.create(this, R.raw.correct);
            mp.setOnCompletionListener(android.media.MediaPlayer::release); // Safely clears memory after playing
            mp.start();

        } else {
            tvFeedback.setText("Incorrect. Answer is:\n" + actual);
            tvFeedback.setTextColor(android.graphics.Color.parseColor("#E74C3C")); // Red for visibility

            // --- PLAY WRONG SOUND ---
            android.media.MediaPlayer mp = android.media.MediaPlayer.create(this, R.raw.wrong);
            mp.setOnCompletionListener(android.media.MediaPlayer::release);
            mp.start();
        }

        btnSubmit.setText("NEXT CARD");
        isWaitingForNext = true;
    }
}