package com.tya.lostandfound;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ClaimActivity extends AppCompatActivity {

    private TextInputEditText etProof;
    private Button btnSubmit;
    private String reportId, itemName, claimDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_claim);

        reportId = getIntent().getStringExtra("reportId");
        itemName = getIntent().getStringExtra("itemName");
        claimDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

        TextView tvItem = findViewById(R.id.tvClaimItem);
        TextView tvDate = findViewById(R.id.tvClaimDate);
        TextView tvStatus = findViewById(R.id.tvClaimStatus);
        etProof = findViewById(R.id.etProof);
        btnSubmit = findViewById(R.id.btnSubmitClaim);
        Button btnCancel = findViewById(R.id.btnCancel);

        tvItem.setText(itemName);
        tvDate.setText(claimDate);
        tvStatus.setText("PENDING");
        tvStatus.getBackground().mutate().setTint(ContextCompat.getColor(this, R.color.lf_red));

        btnCancel.setOnClickListener(v -> finish());
        btnSubmit.setOnClickListener(v -> submitClaim());
    }

    private void submitClaim() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String proof = etProof.getText().toString().trim();
        if (proof.isEmpty()) {
            Toast.makeText(this, "Please describe your proof", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmit.setEnabled(false);
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("users").document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("reportId", reportId);
                    data.put("itemName", itemName);
                    data.put("claimantId", user.getUid());
                    data.put("claimantName", doc.getString("name"));
                    data.put("claimantPhone", doc.getString("phone"));
                    data.put("proof", proof);
                    data.put("claimDate", claimDate);
                    data.put("status", "Pending");
                    data.put("createdAt", System.currentTimeMillis());

                    db.collection("claims").add(data)
                            .addOnSuccessListener(ref -> {
                                Toast.makeText(this, "Claim submitted", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                                btnSubmit.setEnabled(true);
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnSubmit.setEnabled(true);
                });
    }
}