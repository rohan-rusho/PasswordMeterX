package com.sippkl.web;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextPassword, editTextRules;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPassword = findViewById(R.id.editTextPassword);
        editTextRules = findViewById(R.id.editTextRules);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Strength score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateStrengthScore();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateStrengthScore() {
        String password = editTextPassword.getText().toString();
        String rules = editTextRules.getText().toString().toLowerCase();

        if (password.isEmpty() || rules.isEmpty()) {
            Toast.makeText(this, "Enter both password and rules.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Basic rule scoring setup
        int score = 0, maxScore = 5;
        if (rules.contains("min")) {
            // Example: "min 8"
            int minLen = 8;
            String[] tokens = rules.split("[ ,]+");
            for (int i = 0; i < tokens.length; i++) {
                if (tokens[i].equals("min") && i + 1 < tokens.length) {
                    try {
                        minLen = Integer.parseInt(tokens[i+1]);
                    } catch (NumberFormatException ignored) {}
                }
            }
            if (password.length() >= minLen) score++;
        } else if (password.length() >= 8) {
            score++;
        }

        if (rules.contains("upper")) {
            if (password.matches(".*[A-Z].*")) score++;
        }
        if (rules.contains("lower")) {
            if (password.matches(".*[a-z].*")) score++;
        }
        if (rules.contains("digit") || rules.contains("number")) {
            if (password.matches(".*[0-9].*")) score++;
        }
        if (rules.contains("symbol") || rules.contains("special")) {
            if (password.matches(".*[^A-Za-z0-9].*")) score++;
        }
        // If rule set is custom, adjust the max score for percentage
        int possible = 1; // length
        if (rules.contains("upper")) possible++;
        if (rules.contains("lower")) possible++;
        if (rules.contains("digit") || rules.contains("number")) possible++;
        if (rules.contains("symbol") || rules.contains("special")) possible++;
        if (possible < maxScore) maxScore = possible;

        // Final user-facing score (1-5 or %)
        int scaledScore = (int) Math.round((score * 100.0) / maxScore);

        if (scaledScore >= 80) {
            resultText = "Strength score: " + scaledScore + " (Strong)";
        } else if (scaledScore >= 50) {
            resultText = "Strength score: " + scaledScore + " (Moderate)";
        } else {
            resultText = "Strength score: " + scaledScore + " (Weak)";
        }
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PasswordMeterX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextPassword.setText("");
        editTextRules.setText("");
        resultText = "";
        textResult.setText("Strength score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}