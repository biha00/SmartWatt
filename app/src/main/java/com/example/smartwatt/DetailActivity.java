package com.example.smartwatt;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekRebate;
    TextView tvRebate, tvTotal, tvFinal;
    Button btnUpdate, btnDelete, btnBack;

    DataHelper dataHelper;
    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dataHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebate.setText("Rebate: " + progress + "%");
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        // id sent from HistoryActivity through the Intent
        billId = getIntent().getIntExtra("id", -1);
        if (billId == -1 || !loadBill()) {
            Toast.makeText(this, "Bill not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnUpdate.setOnClickListener(v -> updateBill());
        btnDelete.setOnClickListener(v -> confirmDelete());
        btnBack.setOnClickListener(v -> finish());
    }

    private boolean loadBill() {
        Cursor cursor = dataHelper.getBillById(billId);

        if (!cursor.moveToFirst()) {
            cursor.close();
            return false;
        }

        String month = cursor.getString(cursor.getColumnIndexOrThrow("month"));
        int units = cursor.getInt(cursor.getColumnIndexOrThrow("units"));
        double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
        int rebate = cursor.getInt(cursor.getColumnIndexOrThrow("rebate"));
        double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow("finalcost"));
        cursor.close();

        // select the saved month in the spinner
        ArrayAdapter<?> adapter = (ArrayAdapter<?>) spinnerMonth.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equals(month)) {
                spinnerMonth.setSelection(i);
                break;
            }
        }

        etUnits.setText(String.valueOf(units));
        seekRebate.setProgress(rebate);
        tvRebate.setText("Rebate: " + rebate + "%");
        tvTotal.setText(String.format(Locale.US, "RM %.2f", total));
        tvFinal.setText(String.format(Locale.US, "RM %.2f", finalCost));
        return true;
    }

    private void updateBill() {
        String input = etUnits.getText().toString().trim();

        if (input.isEmpty()) {
            etUnits.setError("Please enter the units used");
            return;
        }

        int units;
        try {
            units = Integer.parseInt(input);
        }
        catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int rebate = seekRebate.getProgress();
        double total = calculateTotal(units);
        double finalCost = total - (total * rebate / 100.0);

        boolean ok = dataHelper.updateBill(billId, month, units, total, rebate, finalCost);

        if (ok) {
            Toast.makeText(this, "Bill updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        }
        else {
            Toast.makeText(this, "Failed to update bill.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dataHelper.deleteBill(billId)) {
                        Toast.makeText(this, "Bill deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                    else {
                        Toast.makeText(this, "Failed to delete bill.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private double calculateTotal(int units) {
        double total = 0;
        int remaining = units;

        int block1 = Math.min(remaining, 200);
        total += block1 * 0.218;
        remaining -= block1;

        int block2 = Math.min(remaining, 100);
        total += block2 * 0.334;
        remaining -= block2;

        int block3 = Math.min(remaining, 300);
        total += block3 * 0.516;
        remaining -= block3;

        total += remaining * 0.546;
        return total;
    }
}