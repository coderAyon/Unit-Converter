package com.example.unitconverter;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class MainActivity extends AppCompatActivity {
    private Spinner spinnerFrom, spinnerTo;
    private EditText inputValue;
    private TextView resultText;
    private Button convertButton, resetButton, undoButton;

    // Variables to store previous state for undo
    private String previousInput = "";
    private String previousResult = "";
    private int previousFromSelection = 0;
    private int previousToSelection = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        spinnerFrom = findViewById(R.id.spinner2);
        spinnerTo = findViewById(R.id.spinner);
        inputValue = findViewById(R.id.textInputEditText);
        resultText = findViewById(R.id.textInputEditText3);
        convertButton = findViewById(R.id.materialButton);
        resetButton = findViewById(R.id.materialButton2);
        undoButton = findViewById(R.id.undoButton);

        // Reset button
        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                previousInput = inputValue.getText().toString();
                previousResult = resultText.getText().toString();
                previousFromSelection = spinnerFrom.getSelectedItemPosition();
                previousToSelection = spinnerTo.getSelectedItemPosition();

                inputValue.setText("");
                resultText.setText("");
                spinnerFrom.setSelection(0);
                spinnerTo.setSelection(0);

                Toast.makeText(MainActivity.this, "Reset! Click Undo to restore.", Toast.LENGTH_SHORT).show();
            }
        });

        // Undo button
        undoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                inputValue.setText(previousInput);
                resultText.setText(previousResult);
                spinnerFrom.setSelection(previousFromSelection);
                spinnerTo.setSelection(previousToSelection);

                Toast.makeText(MainActivity.this, "Restored previous values", Toast.LENGTH_SHORT).show();
            }
        });

        // Create spinner adapter
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.country_list, android.R.layout.simple_spinner_item);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrom.setAdapter(adapter);
        spinnerTo.setAdapter(adapter);

        spinnerFrom.setSelection(0);
        spinnerTo.setSelection(0);

        // Convert button
        convertButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertUnits();
            }
        });
    }

    private void convertUnits() {
        String inputStr = inputValue.getText().toString().trim();

        if (inputStr.isEmpty()) {
            Toast.makeText(this, "Please enter a value to convert", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double input = Double.parseDouble(inputStr);
            String fromUnit = spinnerFrom.getSelectedItem().toString();
            String toUnit = spinnerTo.getSelectedItem().toString();

            if (fromUnit.equals("Select") || toUnit.equals("Select")) {
                Toast.makeText(this, "Please select both units", Toast.LENGTH_SHORT).show();
                return;
            }

            String fromCategory = getUnitCategory(fromUnit);
            String toCategory = getUnitCategory(toUnit);

            if (!fromCategory.equals(toCategory)) {
                Toast.makeText(this, "Cannot convert between different unit types", Toast.LENGTH_SHORT).show();
                return;
            }

            double valueInBase = convertToBaseUnit(input, fromUnit, fromCategory);
            double result = convertFromBaseUnit(valueInBase, toUnit, toCategory);


            resultText.setText(String.format("%.2f %s", result, toUnit));

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
        }
    }

    // Category finder
    private String getUnitCategory(String unit) {
        switch (unit) {
            case "Meter":
            case "Kilometer":
            case "Centimeter":
            case "Millimeter":
            case "Foot":
            case "Inch":
            case "Yard":
            case "Mile":
                return "Length";

            case "Gram":
            case "Kilogram":
                return "Weight";

            case "Liter":
            case "Milliliter":
                return "Volume";

            default:
                return "Unknown";
        }
    }

    private double convertToBaseUnit(double value, String fromUnit, String category) {
        switch (category) {
            case "Length":
                return convertToMeters(value, fromUnit);
            case "Weight":
                return convertToGrams(value, fromUnit);
            case "Volume":
                return convertToLiters(value, fromUnit);
            default:
                return value;
        }
    }

    // Convert from base
    private double convertFromBaseUnit(double baseValue, String toUnit, String category) {
        switch (category) {
            case "Length":
                return convertFromMeters(baseValue, toUnit);
            case "Weight":
                return convertFromGrams(baseValue, toUnit);
            case "Volume":
                return convertFromLiters(baseValue, toUnit);
            default:
                return baseValue;
        }
    }

    // --- LENGTH ---
    private double convertToMeters(double value, String fromUnit) {
        switch (fromUnit) {
            case "Kilometer":
                return value * 1000;
            case "Centimeter":
                return value / 100;
            case "Millimeter":
                return value / 1000;
            case "Foot":
                return value * 0.3048;
            case "Inch":
                return value * 0.0254;
            case "Yard":
                return value * 0.9144;
            case "Mile":
                return value * 1609.34;
            case "Meter":
            default:
                return value;
        }
    }

    private double convertFromMeters(double valueInMeters, String toUnit) {
        switch (toUnit) {
            case "Kilometer":
                return valueInMeters / 1000;
            case "Centimeter":
                return valueInMeters * 100;
            case "Millimeter":
                return valueInMeters * 1000;
            case "Foot":
                return valueInMeters * 3.28084;
            case "Inch":
                return valueInMeters * 39.3701;
            case "Yard":
                return valueInMeters * 1.09361;
            case "Mile":
                return valueInMeters / 1609.34;
            case "Meter":
            default:
                return valueInMeters;
        }
    }

    // --- WEIGHT ---
    private double convertToGrams(double value, String fromUnit) {
        switch (fromUnit) {
            case "Kilogram":
                return value * 1000;
            case "Gram":
            default:
                return value;
        }
    }

    private double convertFromGrams(double valueInGrams, String toUnit) {
        switch (toUnit) {
            case "Kilogram":
                return valueInGrams / 1000;
            case "Gram":
            default:
                return valueInGrams;
        }
    }

    // --- VOLUME ---
    private double convertToLiters(double value, String fromUnit) {
        switch (fromUnit) {
            case "Milliliter":
                return value / 1000;
            case "Liter":
            default:
                return value;
        }
    }

    private double convertFromLiters(double valueInLiters, String toUnit) {
        switch (toUnit) {
            case "Milliliter":
                return valueInLiters * 1000;
            case "Liter":
            default:
                return valueInLiters;
        }
    }
}
