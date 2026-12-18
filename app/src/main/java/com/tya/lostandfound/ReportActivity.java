package com.tya.lostandfound;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ReportActivity extends AppCompatActivity {

    private static final String[] CATEGORIES = {
            "Electronics & Gadgets", "ID & Cards", "Personal Belogings", "Books & Stationery", "Bag",
            "Clothing", "Food & Drink Containers", "Others"
    };

    private TextInputEditText etItemName, etDate, etDescription;
    private Spinner spCategory;
    private RadioButton rbLost, rbFound;
    private CheckBox cbHidePhone;
    private Button btnSubmit;

    private long selectedDateMillis = 0;
    private String selectedDateText = "";

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        etItemName = findViewById(R.id.etItemName);
        etDate = findViewById(R.id.etDate);
        etDescription = findViewById(R.id.etDescription);
        spCategory = findViewById(R.id.spCategory);
        rbLost = findViewById(R.id.rbLost);
        rbFound = findViewById(R.id.rbFound);
        cbHidePhone = findViewById(R.id.cbHidePhone);
        btnSubmit = findViewById(R.id.btnSubmit);
        Button btnCancel = findViewById(R.id.btnCancel);

        String type = getIntent().getStringExtra("type");
        if ("Found".equals(type)) {
            rbFound.setChecked(true);
        } else {
            rbLost.setChecked(true);
        }

        // Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        etDate.setOnClickListener(v -> showDatePicker());
        btnCancel.setOnClickListener(v -> finish());
        btnSubmit.setOnClickListener(v -> submitReport());
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, day, 0, 0, 0);
            selectedDateMillis = picked.getTimeInMillis();
            selectedDateText = String.format(Locale.getDefault(),
                    "%02d-%02d-%04d", day, month + 1, year);
            etDate.setText(selectedDateText);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));

        dialog.getDatePicker().setMaxDate(System.currentTimeMillis()); // gaboleh masukin tanggal ke depan
        dialog.show();
    }

    private void submitReport() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        String itemName = etItemName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (itemName.isEmpty() || selectedDateText.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Item Name, Date, and Description have to be filled",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmit.setEnabled(false);

        db.collection("users").document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("type", rbLost.isChecked() ? "Lost" : "Found");
                    data.put("itemName", itemName);
                    data.put("category", spCategory.getSelectedItem().toString());
                    data.put("description", description);
                    data.put("date", selectedDateText);
                    data.put("dateMillis", selectedDateMillis);
                    data.put("hidePhone", cbHidePhone.isChecked());
                    data.put("phone", doc.getString("phone"));
                    data.put("userId", user.getUid());
                    data.put("userName", doc.getString("name"));
                    data.put("createdAt", System.currentTimeMillis());

                    db.collection("reports").add(data)
                            .addOnSuccessListener(ref -> {
                                Toast.makeText(this, "Report Submitted", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Fail: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                                btnSubmit.setEnabled(true);
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Fail: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnSubmit.setEnabled(true);
                });
    }
}