package com.example.wattbill;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class ActivityDetail extends AppCompatActivity {

    private RadioGroup rgDetailMonths;
    private EditText etUnits;
    private TextView tvAutoRebate, tvTotalCharges, tvFinalCost;
    private Button btnUpdate, btnDelete;
    private DatabaseHelper dbHelper;
    private int billId;
    private BillRecord currentRecord;

    private final Map<Integer, String> monthIdToName = new LinkedHashMap<>();
    private final Map<String, Integer> monthNameToId = new LinkedHashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setTitle("WattBill - Bill Details");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        rgDetailMonths = findViewById(R.id.rgDetailMonths);
        etUnits = findViewById(R.id.etDetailUnits);
        tvAutoRebate = findViewById(R.id.tvDetailAutoRebate);
        tvTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvFinalCost = findViewById(R.id.tvDetailFinalCost);
        btnUpdate = findViewById(R.id.btnUpdateBill);
        btnDelete = findViewById(R.id.btnDeleteBill);

        setupMonthMappings();

        billId = getIntent().getIntExtra("BILL_ID", -1);
        currentRecord = dbHelper.getBillById(billId);

        if (currentRecord == null) {
            Toast.makeText(this, "Record not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        populateFields();
        setupListeners();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void setupMonthMappings() {
        addMonthMapping(R.id.rbDetailJan, "Jan");
        addMonthMapping(R.id.rbDetailFeb, "Feb");
        addMonthMapping(R.id.rbDetailMar, "Mar");
        addMonthMapping(R.id.rbDetailApr, "Apr");
        addMonthMapping(R.id.rbDetailMay, "May");
        addMonthMapping(R.id.rbDetailJun, "Jun");
        addMonthMapping(R.id.rbDetailJul, "Jul");
        addMonthMapping(R.id.rbDetailAug, "Aug");
        addMonthMapping(R.id.rbDetailSep, "Sep");
        addMonthMapping(R.id.rbDetailOct, "Oct");
        addMonthMapping(R.id.rbDetailNov, "Nov");
        addMonthMapping(R.id.rbDetailDec, "Dec");
    }

    private void addMonthMapping(int radioButtonId, String monthShort) {
        monthIdToName.put(radioButtonId, monthShort);
        monthNameToId.put(monthShort, radioButtonId);
    }

    private void populateFields() {
        Integer targetId = monthNameToId.get(currentRecord.getMonth());
        int checkedId = (targetId != null) ? targetId : R.id.rbDetailJan;
        updateSelectedMonth(checkedId);

        etUnits.setText(String.valueOf(currentRecord.getUnits()));
        updatePreviewFromInput();
    }

    private void setupListeners() {
        for (int id : monthIdToName.keySet()) {
            RadioButton rb = findViewById(id);
            if (rb != null) {
                rb.setOnClickListener(v -> updateSelectedMonth(id));
            }
        }

        etUnits.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePreviewFromInput();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void updateSelectedMonth(int selectedId) {
        rgDetailMonths.check(selectedId);
        for (int id : monthIdToName.keySet()) {
            RadioButton rb = findViewById(id);
            if (rb != null) {
                rb.setChecked(id == selectedId);
            }
        }
        updateMonthButtonStyles(selectedId);
    }

    private void updateMonthButtonStyles(int selectedId) {
        int activeBg = ContextCompat.getColor(this, R.color.primary_teal);
        int inactiveBg = ContextCompat.getColor(this, R.color.surface_white);
        int activeText = ContextCompat.getColor(this, R.color.surface_white);
        int inactiveText = ContextCompat.getColor(this, R.color.text_dark);

        for (int id : monthIdToName.keySet()) {
            RadioButton rb = findViewById(id);
            if (rb != null) {
                boolean isSelected = (id == selectedId);
                rb.setBackgroundColor(isSelected ? activeBg : inactiveBg);
                rb.setTextColor(isSelected ? activeText : inactiveText);
            }
        }
    }

    private String getSelectedMonth() {
        for (Map.Entry<Integer, String> entry : monthIdToName.entrySet()) {
            RadioButton rb = findViewById(entry.getKey());
            if (rb != null && rb.isChecked()) {
                return entry.getValue();
            }
        }
        int checkedId = rgDetailMonths.getCheckedRadioButtonId();
        String month = monthIdToName.get(checkedId);
        return (month != null) ? month : "Jan";
    }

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

    private void updatePreviewFromInput() {
        String unitStr = etUnits.getText().toString().trim();
        if (TextUtils.isEmpty(unitStr)) {
            tvAutoRebate.setText("Auto Rebate Percentage: 0.0%");
            tvTotalCharges.setText("Total Charges: RM 0.00");
            tvFinalCost.setText("Final Cost: RM 0.00");
            return;
        }

        try {
            int units = Integer.parseInt(unitStr);
            if (units < 1 || units > 1000) {
                tvAutoRebate.setText("Auto Rebate Percentage: 0.0%");
                tvTotalCharges.setText("Total Charges: RM 0.00");
                tvFinalCost.setText("Final Cost: RM 0.00");
                return;
            }

            double rebate = getAutoRebatePercentage(units);
            double totalCharges = BillCalculator.calculateTotalCharges(units);
            double finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate);

            tvAutoRebate.setText(String.format(Locale.getDefault(), "Auto Rebate Percentage: %.1f%%", rebate));
            tvTotalCharges.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", totalCharges));
            tvFinalCost.setText(String.format(Locale.getDefault(), "Final Cost: RM %.2f", finalCost));
        } catch (NumberFormatException e) {
            tvAutoRebate.setText("Auto Rebate Percentage: 0.0%");
            tvTotalCharges.setText("Total Charges: RM 0.00");
            tvFinalCost.setText("Final Cost: RM 0.00");
        }
    }

    private void updateRecord() {
        String unitStr = etUnits.getText().toString().trim();

        if (TextUtils.isEmpty(unitStr)) {
            etUnits.setError("Enter units (1 - 1000 kWh)");
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be 1 - 1000 kWh");
            return;
        }

        String month = getSelectedMonth();
        double rebate = getAutoRebatePercentage(units);
        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate);

        currentRecord.setMonth(month);
        currentRecord.setUnits(units);
        currentRecord.setRebate(rebate);
        currentRecord.setTotalCharges(totalCharges);
        currentRecord.setFinalCost(finalCost);

        int rows = dbHelper.updateBill(currentRecord);
        if (rows > 0) {
            tvAutoRebate.setText(String.format(Locale.getDefault(), "Auto Rebate Percentage: %.1f%%", rebate));
            tvTotalCharges.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", totalCharges));
            tvFinalCost.setText(String.format(Locale.getDefault(), "Final Cost: RM %.2f", finalCost));
            Toast.makeText(this, "Bill updated successfully", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBill(billId);
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}