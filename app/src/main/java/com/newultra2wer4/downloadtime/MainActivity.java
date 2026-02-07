package com.newultra2wer4.downloadtime;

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

    private EditText editTextFileSize, editTextSpeed;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textDownloadTimeResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextFileSize = findViewById(R.id.editTextFileSize);
        editTextSpeed = findViewById(R.id.editTextSpeed);
        btnCalculate = findViewById(R.id.btnCalculateDownloadTime);
        btnCopy = findViewById(R.id.btnCopyDownloadTime);
        btnShare = findViewById(R.id.btnShareDownloadTime);
        btnReset = findViewById(R.id.btnResetDownloadTime);
        resultCard = findViewById(R.id.resultCardDownloadTime);
        textDownloadTimeResult = findViewById(R.id.textDownloadTimeResult);

        resultCard.setVisibility(View.VISIBLE);
        textDownloadTimeResult.setText("Download time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDownloadTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateDownloadTime() {
        String fileSizeStr = editTextFileSize.getText().toString().trim();
        String speedStr = editTextSpeed.getText().toString().trim();

        if (fileSizeStr.isEmpty() || speedStr.isEmpty()) {
            Toast.makeText(this, "Enter file size and download speed.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double fileSize = Double.parseDouble(fileSizeStr); // MB
            double speed = Double.parseDouble(speedStr); // MB/s

            if (fileSize <= 0 || speed <= 0) {
                resultText = "File size and speed must be greater than zero.";
            } else {
                double seconds = fileSize / speed;
                int min = (int) (seconds / 60);
                int sec = (int) (seconds % 60);
                resultText = "Download Time: " + min + " min " + sec + " sec (" + String.format("%.2f", seconds) + " sec)";
            }
            textDownloadTimeResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textDownloadTimeResult.setText("Download time will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DownloadTime Result", resultText);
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
        editTextFileSize.setText("");
        editTextSpeed.setText("");
        resultText = "";
        textDownloadTimeResult.setText("Download time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}