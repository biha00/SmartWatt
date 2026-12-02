package com.example.smartwatt;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekRebate;
    private TextView tvRebate, tvTotal, tvFinal;
    private Button btnCalculate, btnSave, btnReset;
    private BottomNavigationView bottomNavigation;
    private DataHelper dataHelper;

    private String lastMonth = "";
    private int lastUnits = 0;
    private int lastRebate = 0;
    private double lastTotal = 0;
    private double lastFinal = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dataHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnReset = findViewById(R.id.btnReset);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // month spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                clearResult();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // rebate seekbar
        seekRebate.setMax(5);
        seekRebate.setProgress(0);
        updateRebateLabel(0);

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress,
                                          boolean fromUser) {
                updateRebateLabel(progress);

                if (fromUser) {
                    clearResult();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        // clear old result when units change
        etUnits.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                etUnits.setError(null);
                clearResult();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculate();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveBill();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetForm();
            }
        });

        bottomNavigation.setOnItemSelectedListener(
                new NavigationBarView.OnItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        int itemId = item.getItemId();

                        if (itemId == R.id.nav_calculator) {
                            return true;
                        }
                        else if (itemId == R.id.nav_history) {
                            openPage(HistoryActivity.class);
                            return true;
                        }
                        else if (itemId == R.id.nav_about) {
                            openPage(AboutActivity.class);
                            return true;
                        }
                        return false;
                    }
                });

        clearResult();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNavigation.setSelectedItemId(R.id.nav_calculator);
    }

    private void openPage(Class<?> page) {
        Intent intent = new Intent(MainActivity.this, page);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    private void updateRebateLabel(int rebate) {
        tvRebate.setText("Rebate: " + rebate + "%");
    }

    private void calculate() {
        String input = etUnits.getText().toString().trim();

        if (input.isEmpty()) {
            etUnits.setError("Please enter electricity usage.");
            etUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(input);
        }
        catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number.");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Usage must be between 1 and 1000 kWh.");
            etUnits.requestFocus();
            return;
        }

        lastMonth = spinnerMonth.getSelectedItem().toString();
        lastUnits = units;
        lastRebate = seekRebate.getProgress();
        lastTotal = calculateTotal(units);
        lastFinal = lastTotal - (lastTotal * lastRebate / 100.0);

        tvTotal.setText(String.format(Locale.US, "RM %.2f", lastTotal));
        tvFinal.setText(String.format(Locale.US, "RM %.2f", lastFinal));
        btnSave.setEnabled(true);

        Toast.makeText(this, "Bill calculated successfully.",
                Toast.LENGTH_SHORT).show();
    }


    private double calculateTotal(int units) {  // tariff rates
        if (units <= 200) {
            return units * 0.218;
        }
        else if (units <= 300) {
            return (200 * 0.218) + ((units - 200) * 0.334);
        }
        else if (units <= 600) {
            return (200 * 0.218) + (100 * 0.334)
                    + ((units - 300) * 0.516);
        }
        else {
            return (200 * 0.218) + (100 * 0.334) + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }
    }

    private void saveBill() {
        if (lastMonth.isEmpty() || lastUnits < 1) {
            Toast.makeText(this, "Please calculate your bill first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean inserted = dataHelper.insertBill(
                lastMonth, lastUnits, lastTotal, lastRebate, lastFinal);

        if (inserted) {
            Toast.makeText(this, "Bill saved successfully!",
                    Toast.LENGTH_SHORT).show();
            btnSave.setEnabled(false);
        }
        else {
            Toast.makeText(this, "Unable to save bill. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void clearResult() {
        lastMonth = "";
        lastUnits = 0;
        lastRebate = 0;
        lastTotal = 0;
        lastFinal = 0;

        tvTotal.setText("RM 0.00");
        tvFinal.setText("RM 0.00");
        btnSave.setEnabled(false);
    }

    private void resetForm() {
        etUnits.setText("");
        etUnits.setError(null);
        spinnerMonth.setSelection(0);
        seekRebate.setProgress(0);
        clearResult();

        Toast.makeText(this, "Form has been reset.",
                Toast.LENGTH_SHORT).show();
    }
}