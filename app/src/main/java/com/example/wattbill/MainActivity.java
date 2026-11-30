package com.example.wattbill;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private final List<String> months = Arrays.asList(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    );

    private List<RadioButton> monthRadioButtons;
    private String selectedMonth = "Jan";

    private ImageView ivAppLogo;
    private TextView tvAppName;
    private EditText etUnits;
    private TextView tvAutoRebate, tvTotalCharges, tvFinalCost;
    private Button btnCalculateSave, btnViewHistory, btnAbout;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Papar ikon dan nama app pada ActionBar (bar atas)
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setLogo(R.mipmap.ic_launcher);
            actionBar.setDisplayUseLogoEnabled(true);
            actionBar.setTitle("  WattBill - Bill Estimator");
        } else {
            setTitle("WattBill - Bill Estimator");
        }

        dbHelper = new DatabaseHelper(this);

        // 2. Sambungkan & set ikon dan nama app dari activity_main.xml
        ivAppLogo = findViewById(R.id.ivAppLogo);
        tvAppName = findViewById(R.id.tvAppName);

        if (ivAppLogo != null) {
            ivAppLogo.setImageResource(R.mipmap.ic_launcher);
        }
        if (tvAppName != null) {
            tvAppName.setText(getString(R.string.app_name));
        }

        etUnits = findViewById(R.id.etUnits);
        tvAutoRebate = findViewById(R.id.tvAutoRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculateSave = findViewById(R.id.btnCalculateSave);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnAbout = findViewById(R.id.btnAbout);

        setupSequentialMonths();

        // Auto-update rebate percentage as user types kWh units
        etUnits.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateAutoRebatePreview(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnCalculateSave.setOnClickListener(v -> calculateAndSave());

        btnViewHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ActivityHistory.class)));

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ActivityAbout.class)));
    }

    private void setupSequentialMonths() {
        monthRadioButtons = Arrays.asList(
                findViewById(R.id.rbJan), findViewById(R.id.rbFeb),
                findViewById(R.id.rbMar), findViewById(R.id.rbApr),
                findViewById(R.id.rbMay), findViewById(R.id.rbJun),
                findViewById(R.id.rbJul), findViewById(R.id.rbAug),
                findViewById(R.id.rbSep), findViewById(R.id.rbOct),
                findViewById(R.id.rbNov), findViewById(R.id.rbDec)
        );

        for (int i = 0; i < monthRadioButtons.size(); i++) {
            final int index = i;
            monthRadioButtons.get(i).setOnClickListener(v -> selectMonthAt(index));
        }
        selectMonthAt(0);
    }

    private void selectMonthAt(int index) {
        selectedMonth = months.get(index);
        for (int i = 0; i < monthRadioButtons.size(); i++) {
            RadioButton rb = monthRadioButtons.get(i);
            boolean isSelected = (i == index);
            rb.setChecked(isSelected);
            rb.setBackgroundColor(getColor(isSelected ? R.color.primary_teal : R.color.surface_white));
            rb.setTextColor(getColor(isSelected ? R.color.surface_white : R.color.text_dark));
        }
    }

    /**
     * Automatically determines rebate percentage (0% - 5%) based on tariff block:
     * - 1 to 200 kWh    -> 5.0%
     * - 201 to 300 kWh  -> 3.0%
     * - 301 to 600 kWh  -> 1.5%
     * - 601 to 1000 kWh -> 0.0%
     */
    private double getAutoRebatePercentage(int units) {
        if (units >= 1 && units <= 200) {
            return 5.0;
        } else if (units >= 201 && units <= 300) {
            return 3.0;
        } else if (units >= 301 && units <= 600) {
            return 1.5;
        } else {
            return 0.0;
        }
    }

    private void updateAutoRebatePreview(String unitStr) {
        if (TextUtils.isEmpty(unitStr)) {
            tvAutoRebate.setText("Auto Rebate Percentage: 0.0%");
            return;
        }
        try {
            int units = Integer.parseInt(unitStr);
            if (units >= 1 && units <= 1000) {
                double autoRebate = getAutoRebatePercentage(units);
                tvAutoRebate.setText(String.format(Locale.getDefault(),
                        "Auto Rebate Percentage: %.1f%%", autoRebate));
            } else {
                tvAutoRebate.setText("Auto Rebate Percentage: 0.0%");
            }
        } catch (NumberFormatException e) {
            tvAutoRebate.setText("Auto Rebate Percentage: 0.0%");
        }
    }

    private void calculateAndSave() {
        String unitStr = etUnits.getText().toString().trim();

        if (TextUtils.isEmpty(unitStr)) {
            etUnits.setError("Please enter electricity units (1 - 1000 kWh)");
            etUnits.requestFocus();
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number format");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            Toast.makeText(this, "Error: Unit must be 1 - 1000 kWh", Toast.LENGTH_SHORT).show();
            return;
        }

        double rebate = getAutoRebatePercentage(units);
        tvAutoRebate.setText(String.format(Locale.getDefault(),
                "Auto Rebate Percentage: %.1f%%", rebate));

        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate);

        tvTotalCharges.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.getDefault(), "Final Cost After Rebate: RM %.2f", finalCost));

        BillRecord record = new BillRecord(0, selectedMonth, units, rebate, totalCharges, finalCost);
        long insertedId = dbHelper.insertBill(record);

        if (insertedId != -1) {
            Toast.makeText(this, "Saved " + selectedMonth + " bill to WattBill database", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save record", Toast.LENGTH_SHORT).show();
        }
    }
}