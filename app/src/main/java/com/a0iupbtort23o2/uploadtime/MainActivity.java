package com.a0iupbtort23o2.uploadtime;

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

    private EditText editTextFileSize, editTextFileUnit, editTextSpeed;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextFileSize = findViewById(R.id.editTextFileSize);
        editTextFileUnit = findViewById(R.id.editTextFileUnit);
        editTextSpeed = findViewById(R.id.editTextSpeed);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Upload time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateUploadTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateUploadTime() {
        String sizeStr = editTextFileSize.getText().toString().trim();
        String unitStr = editTextFileUnit.getText().toString().trim().toUpperCase();
        String speedStr = editTextSpeed.getText().toString().trim();

        if (sizeStr.isEmpty() || unitStr.isEmpty() || speedStr.isEmpty()) {
            Toast.makeText(this, "Enter file size, unit, and speed.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double size = Double.parseDouble(sizeStr);
            double speed = Double.parseDouble(speedStr);

            if (size <= 0 || speed <= 0 || (!unitStr.equals("MB") && !unitStr.equals("GB"))) {
                resultText = "Values must be positive! Unit must be MB or GB.";
            } else {
                double sizeMB = unitStr.equals("GB") ? size * 1024.0 : size;
                double speedMBps = speed / 8.0; // Mbps -> MB/s
                double seconds = sizeMB / speedMBps;
                int min = (int) (seconds / 60);
                int sec = (int) (seconds % 60);
                resultText = String.format("Estimated upload time: %d min %d sec", min, sec);
            }

            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("UploadTime Result", resultText);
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
        editTextFileUnit.setText("");
        editTextSpeed.setText("");
        resultText = "";
        textResult.setText("Upload time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}