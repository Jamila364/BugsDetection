
package com.example.bugsdetection;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    Spinner languageSpinner;
    EditText codeInput;
    Button detectButton;
    TextView resultText;

    BugDetector bugDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        languageSpinner = findViewById(R.id.languageSpinner);
        codeInput = findViewById(R.id.codeInput);
        detectButton = findViewById(R.id.detectButton);
        resultText = findViewById(R.id.resultText);

        String[] languages = {"Java", "Python", "C++"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                languages
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        languageSpinner.setAdapter(adapter);

        // Load AI Model
        try {
            bugDetector = new BugDetector(getApplicationContext());

            Toast.makeText(
                    this,
                    "AI Model Loaded Successfully!",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Model Loading Failed: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();

            resultText.setText(
                    "AI Model could not be loaded.\n" + e.getMessage()
            );

            detectButton.setEnabled(false);
            return;
        }

        // Detect Bugs Button
        detectButton.setOnClickListener(v -> {

            String code = codeInput.getText().toString().trim();

            String language =
                    languageSpinner.getSelectedItem().toString();

            if (code.isEmpty()) {
                Toast.makeText(
                        MainActivity.this,
                        "Please paste your code first!",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            try {

                BugDetector.Result prediction =
                        bugDetector.predict(code);

                String result =
                        "Language: " + language +
                                "\n\nPredicted Bug Type: " +
                                prediction.bugType +
                                "\n\nConfidence: " +
                                String.format("%.2f", prediction.confidence) +
                                "%" +
                                "\n\nAI Bug Detection Completed!";

                resultText.setText(result);

            } catch (Exception e) {

                resultText.setText(
                        "Prediction Error:\n" + e.getMessage()
                );
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (bugDetector != null) {
            bugDetector.close();
        }

        super.onDestroy();
    }
}
