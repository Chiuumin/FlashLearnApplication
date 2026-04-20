package com.example.flashlearnapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import com.example.flashlearnapp.models.Flashcard;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
import java.io.File;

public class AddCard extends AppCompatActivity {
    private EditText etDeckName, etQuestion, etAnswer;
    private ImageButton imgBtnHeader;

    private String savedImagePath = null;
    private Uri highResImageUri = null;
    private String selectedColor = "#3498DB"; // Default color

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_card);
        PDFBoxResourceLoader.init(getApplicationContext());

        etDeckName = findViewById(R.id.etDeckName);
        etQuestion = findViewById(R.id.etQuestion);
        etAnswer = findViewById(R.id.etAnswer);
        imgBtnHeader = findViewById(R.id.imgBtnHeader);

        String prefilledDeck = getIntent().getStringExtra("PREFILL_DECK");
        if (prefilledDeck != null) {
            etDeckName.setText(prefilledDeck);
            etDeckName.setVisibility(View.GONE);
            // Hide colors if adding to an existing deck to avoid overwriting its color accidentally
            findViewById(R.id.btnColorBlue).setVisibility(View.GONE);
            findViewById(R.id.btnColorRed).setVisibility(View.GONE);
            findViewById(R.id.btnColorGreen).setVisibility(View.GONE);
            findViewById(R.id.btnColorYellow).setVisibility(View.GONE);
        }

        // Color Button Listeners
        findViewById(R.id.btnColorBlue).setOnClickListener(v -> selectedColor = "#3498DB");
        findViewById(R.id.btnColorRed).setOnClickListener(v -> selectedColor = "#E74C3C");
        findViewById(R.id.btnColorGreen).setOnClickListener(v -> selectedColor = "#2ECC71");
        findViewById(R.id.btnColorYellow).setOnClickListener(v -> selectedColor = "#F1C40F");

        imgBtnHeader.setOnClickListener(v -> startCamera());
        findViewById(R.id.btnOcrImport).setOnClickListener(v -> startCamera());

        findViewById(R.id.btnPdfImport).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("application/pdf");
            startActivityForResult(intent, 201);
        });

        findViewById(R.id.btnSaveCard).setOnClickListener(v -> saveCardAndFinish());
    }

    private void saveCardAndFinish() {
        String deckName = etDeckName.getText().toString().trim();
        String q = etQuestion.getText().toString().trim();
        String a = etAnswer.getText().toString().trim();

        if (!deckName.isEmpty() && !q.isEmpty() && !a.isEmpty()) {
            Intent res = new Intent();
            res.putExtra("DECK_NAME", deckName);
            res.putExtra("DECK_COLOR", selectedColor); // PASS THE COLOR
            res.putExtra("CARD", new Flashcard(q, a, savedImagePath));
            setResult(RESULT_OK, res);
            finish();
        } else {
            Toast.makeText(this, "Fill in all text fields!", Toast.LENGTH_SHORT).show();
        }
    }

    private void startCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            File photoFile = new File(getFilesDir(), "ocr_photo_" + System.currentTimeMillis() + ".jpg");
            savedImagePath = photoFile.getAbsolutePath();

            highResImageUri = FileProvider.getUriForFile(this, "com.example.flashlearnapp.provider", photoFile);
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, highResImageUri);
            startActivityForResult(takePictureIntent, 100);
        } catch (Exception e) {
            Toast.makeText(this, "Camera Error", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int req, int res, @Nullable Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK) return;

        if (req == 100 && highResImageUri != null) {
            try {
                imgBtnHeader.setImageURI(highResImageUri);
                InputImage image = InputImage.fromFilePath(this, highResImageUri);

                TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                        .process(image)
                        .addOnSuccessListener(t -> {
                            if (t.getText().trim().isEmpty()) {
                                Toast.makeText(this, "No text found! Try getting closer to the page.", Toast.LENGTH_LONG).show();
                            } else {
                                showSplitter(t.getText());
                            }
                        })
                        .addOnFailureListener(e -> Toast.makeText(this, "OCR Failed to read image", Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show();
            }
        }
        else if (req == 201 && data != null) {
            Uri pdfUri = data.getData();
            showPageSelectorDialog(pdfUri);
        }
    }

    private void showPageSelectorDialog(Uri uri) {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText startPageInput = new EditText(this);
        startPageInput.setHint("Start Page (e.g. 1)");
        startPageInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(startPageInput);

        final EditText endPageInput = new EditText(this);
        endPageInput.setHint("End Page (e.g. 3)");
        endPageInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(endPageInput);

        new AlertDialog.Builder(this)
                .setTitle("Select Pages to Extract")
                .setMessage("For speed, keep ranges small (1-3 pages).")
                .setView(layout)
                .setPositiveButton("Extract", (dialog, which) -> {
                    int start = startPageInput.getText().toString().isEmpty() ? 1 : Integer.parseInt(startPageInput.getText().toString());
                    int end = endPageInput.getText().toString().isEmpty() ? 3 : Integer.parseInt(endPageInput.getText().toString());
                    extractTextFromPdf(uri, start, end);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void extractTextFromPdf(Uri uri, int start, int end) {
        Toast.makeText(this, "Extracting pages " + start + " to " + end + "...", Toast.LENGTH_LONG).show();

        new Thread(() -> {
            try {
                PDDocument doc = PDDocument.load(getContentResolver().openInputStream(uri));
                PDFTextStripper stripper = new PDFTextStripper();
                stripper.setStartPage(start);
                stripper.setEndPage(end);
                String text = stripper.getText(doc);
                doc.close();
                runOnUiThread(() -> showSplitter(text));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "PDF Error: Check if pages exist.", Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void showSplitter(String text) {
        View v = getLayoutInflater().inflate(R.layout.dialog_text_splitter, null);
        EditText area = v.findViewById(R.id.textArea);
        area.setText(text);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Assign Text")
                .setMessage("Highlight text to assign, OR just click Set to assign everything.")
                .setView(v)
                .setCancelable(false)
                .create();

        android.widget.Button btnQ = v.findViewById(R.id.btnSetQ);
        android.widget.Button btnA = v.findViewById(R.id.btnSetA);
        android.widget.Button btnDone = v.findViewById(R.id.btnDoneSplitter);

        btnQ.setOnClickListener(view -> {
            int start = area.getSelectionStart();
            int end = area.getSelectionEnd();
            if (start != end && start >= 0 && end >= 0) {
                etQuestion.setText(area.getText().subSequence(start, end));
                Toast.makeText(this, "Question set from highlight!", Toast.LENGTH_SHORT).show();
            } else {
                etQuestion.setText(area.getText().toString().trim());
                Toast.makeText(this, "Entire text set as Question!", Toast.LENGTH_SHORT).show();
            }
        });

        btnA.setOnClickListener(view -> {
            int start = area.getSelectionStart();
            int end = area.getSelectionEnd();
            if (start != end && start >= 0 && end >= 0) {
                etAnswer.setText(area.getText().subSequence(start, end));
                Toast.makeText(this, "Answer set from highlight!", Toast.LENGTH_SHORT).show();
            } else {
                etAnswer.setText(area.getText().toString().trim());
                Toast.makeText(this, "Entire text set as Answer!", Toast.LENGTH_SHORT).show();
            }
        });

        btnDone.setOnClickListener(view -> dialog.dismiss());
        dialog.show();
    }
}