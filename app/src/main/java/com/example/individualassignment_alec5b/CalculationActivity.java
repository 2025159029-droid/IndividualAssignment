package com.example.individualassignment_alec5b;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class CalculationActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText edtUnit;
    SeekBar seekRebate;
    TextView txtRebate, txtTotal, txtFinal, txtDiscount, txtError;
    Button btnCalculate, btnSave;
    ImageButton btnBack;

    DatabaseHelper db;

    double totalCharges = 0;
    double finalCost = 0;
    double discountAmount = 0;
    int rebate = 0;
    boolean calculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("BillWise");
        setContentView(R.layout.activity_calculation);

        db = new DatabaseHelper(this);

        btnBack = findViewById(R.id.btnBack);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        edtUnit = findViewById(R.id.edtUnit);
        seekRebate = findViewById(R.id.seekRebate);
        txtRebate = findViewById(R.id.txtRebate);
        txtTotal = findViewById(R.id.txtTotal);
        txtFinal = findViewById(R.id.txtFinal);
        txtDiscount = findViewById(R.id.txtDiscount);
        txtError = findViewById(R.id.txtError);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);

        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};

        spinnerMonth.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                months
        ));

        seekRebate.setMax(5);
        seekRebate.setProgress(0);
        txtRebate.setText("0%");

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebate = progress;
                txtRebate.setText(rebate + "%");
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        btnBack.setOnClickListener(v -> finish());
        btnCalculate.setOnClickListener(v -> calculateBill());
        btnSave.setOnClickListener(v -> saveBill());
    }

    private void calculateBill() {
        txtError.setText("");

        String unitText = edtUnit.getText().toString().trim();

        if (unitText.isEmpty()) {
            edtUnit.setError("Please enter unit");
            txtError.setText("Error: Unit cannot be empty.");
            return;
        }

        int unit = Integer.parseInt(unitText);

        if (unit < 1 || unit > 1000) {
            edtUnit.setError("Unit must be 1 to 1000");
            txtError.setText("Error: Unit must be between 1 and 1000 kWh.");
            return;
        }

        totalCharges = calculateTotal(unit);
        discountAmount = totalCharges * rebate / 100;
        finalCost = totalCharges - discountAmount;
        calculated = true;

        txtTotal.setText(String.format("RM %.2f", totalCharges));
        txtDiscount.setText(String.format("- RM %.2f", discountAmount));
        txtFinal.setText(String.format("RM %.2f", finalCost));
    }

    private void saveBill() {
        if (!calculated) {
            txtError.setText("Error: Please calculate first before saving.");
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int unit = Integer.parseInt(edtUnit.getText().toString());

        boolean saved = db.insertBill(month, unit, totalCharges, rebate, finalCost);

        if (saved) {
            Toast.makeText(this, "Record saved", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            txtError.setText("Error: Failed to save record.");
        }
    }

    private double calculateTotal(int unit) {
        if (unit <= 200) {
            return unit * 0.218;
        } else if (unit <= 300) {
            return (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            return (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            return (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }
    }
}