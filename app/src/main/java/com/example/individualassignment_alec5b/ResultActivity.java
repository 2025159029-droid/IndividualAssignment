package com.example.individualassignment_alec5b;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ResultActivity extends AppCompatActivity {

    ListView listViewBills;
    LinearLayout detailSection;

    TextView txtFinalCost, txtRebateBadge;
    TextView txtMonth, txtUnit, txtTotal, txtRebate, txtDiscount;

    Button btnEdit, btnDelete;
    ImageButton btnBackResult, btnAdd, btnCloseDetail;

    DatabaseHelper db;
    ArrayList<Bill> billList;
    ArrayList<String> displayList;

    Bill selectedBill = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Record Details");
        setContentView(R.layout.activity_result);

        db = new DatabaseHelper(this);

        listViewBills = findViewById(R.id.listViewBills);
        detailSection = findViewById(R.id.detailSection);

        txtFinalCost = findViewById(R.id.txtFinalCost);
        txtRebateBadge = findViewById(R.id.txtRebateBadge);
        txtMonth = findViewById(R.id.txtMonth);
        txtUnit = findViewById(R.id.txtUnit);
        txtTotal = findViewById(R.id.txtTotal);
        txtRebate = findViewById(R.id.txtRebate);
        txtDiscount = findViewById(R.id.txtDiscount);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBackResult = findViewById(R.id.btnBackResult);
        btnAdd = findViewById(R.id.btnAdd);
        btnCloseDetail = findViewById(R.id.btnCloseDetail);

        detailSection.setVisibility(View.GONE);

        btnBackResult.setOnClickListener(v -> finish());

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(ResultActivity.this, CalculationActivity.class)));

        btnCloseDetail.setOnClickListener(v -> {
            detailSection.setVisibility(View.GONE);
            selectedBill = null;
        });

        loadBills();

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            if (billList == null || billList.size() == 0) {
                return;
            }

            selectedBill = billList.get(position);
            showDetails(selectedBill);
        });

        btnEdit.setOnClickListener(v -> {
            if (selectedBill == null) {
                Toast.makeText(this, "Please select a record first", Toast.LENGTH_SHORT).show();
                return;
            }

            showEditDialog();
        });

        btnDelete.setOnClickListener(v -> {
            if (selectedBill == null) {
                Toast.makeText(this, "Please select a record first", Toast.LENGTH_SHORT).show();
                return;
            }

            confirmDelete();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        billList = db.getAllBills();
        displayList = new ArrayList<>();

        if (billList.size() == 0) {
            displayList.add("No saved record. Press + to add bill.");
        } else {
            for (Bill bill : billList) {
                displayList.add(bill.month + " - RM " + String.format("%.2f", bill.finalCost));
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );

        listViewBills.setAdapter(adapter);
    }

    private void showDetails(Bill bill) {
        detailSection.setVisibility(View.VISIBLE);

        double discount = bill.totalCharges - bill.finalCost;

        txtFinalCost.setText("RM " + String.format("%.2f", bill.finalCost));
        txtRebateBadge.setText("AFTER " + String.format("%.0f", bill.rebate) + "% REBATE");

        txtMonth.setText(bill.month);
        txtUnit.setText(bill.unit + " kWh");
        txtTotal.setText("RM " + String.format("%.2f", bill.totalCharges));
        txtRebate.setText(String.format("%.0f", bill.rebate) + "%");
        txtDiscount.setText("-RM " + String.format("%.2f", discount));
    }

    private void showEditDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        EditText edtMonth = new EditText(this);
        edtMonth.setHint("Billing Month");
        edtMonth.setText(selectedBill.month);

        EditText edtUnit = new EditText(this);
        edtUnit.setHint("Electricity Units");
        edtUnit.setInputType(InputType.TYPE_CLASS_NUMBER);
        edtUnit.setText(String.valueOf(selectedBill.unit));

        EditText edtRebate = new EditText(this);
        edtRebate.setHint("Rebate 0 - 5");
        edtRebate.setInputType(InputType.TYPE_CLASS_NUMBER);
        edtRebate.setText(String.valueOf((int) selectedBill.rebate));

        layout.addView(edtMonth);
        layout.addView(edtUnit);
        layout.addView(edtRebate);

        new AlertDialog.Builder(this)
                .setTitle("Edit Record")
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> updateRecord(
                        edtMonth.getText().toString().trim(),
                        edtUnit.getText().toString().trim(),
                        edtRebate.getText().toString().trim()
                ))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateRecord(String month, String unitText, String rebateText) {
        if (month.isEmpty() || unitText.isEmpty() || rebateText.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int unit = Integer.parseInt(unitText);
        double rebate = Double.parseDouble(rebateText);

        if (unit < 1 || unit > 1000) {
            Toast.makeText(this, "Unit must be between 1 and 1000", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rebate < 0 || rebate > 5) {
            Toast.makeText(this, "Rebate must be between 0 and 5", Toast.LENGTH_SHORT).show();
            return;
        }

        double total = calculateTotal(unit);
        double finalCost = total - (total * rebate / 100);

        boolean updated = db.updateBill(selectedBill.id, month, unit, total, rebate, finalCost);

        if (updated) {
            Toast.makeText(this, "Record updated", Toast.LENGTH_SHORT).show();
            selectedBill = null;
            clearDetails();
            loadBills();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    boolean deleted = db.deleteBill(selectedBill.id);

                    if (deleted) {
                        Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                        selectedBill = null;
                        clearDetails();
                        loadBills();
                    } else {
                        Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void clearDetails() {
        txtFinalCost.setText("RM 0.00");
        txtRebateBadge.setText("SELECT A RECORD");
        txtMonth.setText("-");
        txtUnit.setText("-");
        txtTotal.setText("-");
        txtRebate.setText("-");
        txtDiscount.setText("-");

        detailSection.setVisibility(View.GONE);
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