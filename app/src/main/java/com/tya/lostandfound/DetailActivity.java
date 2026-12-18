package com.tya.lostandfound;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DetailActivity extends AppCompatActivity {

    private final List<Claim> incoming = new ArrayList<>();
    private ClaimAdapter incomingAdapter;
    private TextView tvIncomingEmpty;
    private String reportId;
    private boolean resolved;

    // Dipanggil dari Home dan Search: bungkus data laporan jadi Intent
    public static Intent newIntent(Context ctx, Report r) {
        Intent intent = new Intent(ctx, DetailActivity.class);
        intent.putExtra("id", r.id);
        intent.putExtra("type", r.type);
        intent.putExtra("itemName", r.itemName);
        intent.putExtra("category", r.category);
        intent.putExtra("description", r.description);
        intent.putExtra("date", r.date);
        intent.putExtra("hidePhone", r.hidePhone);
        intent.putExtra("phone", r.phone);
        intent.putExtra("userId", r.userId);
        intent.putExtra("userName", r.userName);
        intent.putExtra("resolved", r.resolved);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Intent in = getIntent();
        String type = in.getStringExtra("type");
        String phone = in.getStringExtra("phone");
        boolean hidePhone = in.getBooleanExtra("hidePhone", false);
        String ownerId = in.getStringExtra("userId");
        reportId = in.getStringExtra("id");
        resolved = in.getBooleanExtra("resolved", false);

        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        TextView tvDate = findViewById(R.id.tvDetailDate);
        TextView tvDesc = findViewById(R.id.tvDetailDesc);
        TextView tvUser = findViewById(R.id.tvDetailUser);
        TextView tvPhone = findViewById(R.id.tvDetailPhone);
        Button btnBack = findViewById(R.id.btnBack);

        tvStatus.setText(resolved ? "Returned" : type);
        tvName.setText(in.getStringExtra("itemName"));
        tvCategory.setText(in.getStringExtra("category"));
        tvDate.setText(in.getStringExtra("date"));
        tvDesc.setText(in.getStringExtra("description"));

        boolean isLost = "Lost".equals(type);
        int badgeColor = resolved ? R.color.lf_gray : (isLost ? R.color.lf_red : R.color.lf_navy);
        tvStatus.getBackground().mutate().setTint(ContextCompat.getColor(this, badgeColor));

        FirebaseUser me = FirebaseAuth.getInstance().getCurrentUser();
        boolean isOwner = me != null && me.getUid().equals(ownerId);

        String userName = in.getStringExtra("userName");
        tvUser.setText(isOwner ? userName + " (you)" : userName);

        // Checkbox privacy: orang lain nggak bisa lihat nomor kalau dicentang
        String phoneText;
        if (phone == null || phone.isEmpty()) {
            phoneText = "-";
        } else if (hidePhone && !isOwner) {
            phoneText = "Hidden by the reporter";
        } else {
            phoneText = phone;
        }
        tvPhone.setText(phoneText);

        // Tombol claim: hanya laporan Found milik orang lain yang belum Returned
        Button btnClaim = findViewById(R.id.btnClaim);
        if ("Found".equals(type) && !isOwner && !resolved) {
            btnClaim.setVisibility(View.VISIBLE);
            btnClaim.setOnClickListener(v -> {
                Intent claim = new Intent(this, ClaimActivity.class);
                claim.putExtra("reportId", reportId);
                claim.putExtra("itemName", in.getStringExtra("itemName"));
                startActivity(claim);
            });
        }

        // Tombol Mark as returned: pemilik laporan (Lost atau Found) yang belum Returned
        Button btnResolve = findViewById(R.id.btnResolve);
        if (isOwner && !resolved) {
            btnResolve.setVisibility(View.VISIBLE);
            btnResolve.setOnClickListener(v -> markReturned("Marked as returned"));
        }

        // Daftar claim masuk: hanya untuk pemilik laporan Found
        TextView tvIncomingTitle = findViewById(R.id.tvIncomingTitle);
        tvIncomingEmpty = findViewById(R.id.tvIncomingEmpty);
        RecyclerView rvIncoming = findViewById(R.id.rvIncoming);
        if ("Found".equals(type) && isOwner) {
            tvIncomingTitle.setVisibility(View.VISIBLE);
            rvIncoming.setVisibility(View.VISIBLE);
            rvIncoming.setLayoutManager(new LinearLayoutManager(this));
            incomingAdapter = new ClaimAdapter(incoming, this::updateClaimStatus);
            rvIncoming.setAdapter(incomingAdapter);
            loadIncomingClaims();
        }

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadIncomingClaims() {
        FirebaseFirestore.getInstance().collection("claims")
                .whereEqualTo("reportId", reportId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    incoming.clear();
                    for (DocumentSnapshot d : snapshots.getDocuments()) {
                        Claim c = d.toObject(Claim.class);
                        if (c != null) {
                            c.id = d.getId();
                            incoming.add(c);
                        }
                    }
                    Collections.sort(incoming, (a, b) -> Long.compare(b.createdAt, a.createdAt));
                    incomingAdapter.notifyDataSetChanged();
                    tvIncomingEmpty.setVisibility(incoming.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    private void updateClaimStatus(Claim claim, String newStatus) {
        if (resolved) {
            Toast.makeText(this, "This item is already returned", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore.getInstance().collection("claims").document(claim.id)
                .update("status", newStatus)
                .addOnSuccessListener(unused -> {
                    if ("Approved".equals(newStatus)) {
                        // Claim disetujui -> laporan otomatis jadi Returned
                        markReturned("Claim approved. Item marked as returned.");
                    } else {
                        Toast.makeText(this, "Claim rejected", Toast.LENGTH_SHORT).show();
                        loadIncomingClaims();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void markReturned(String message) {
        FirebaseFirestore.getInstance().collection("reports").document(reportId)
                .update("resolved", true)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    finish(); // balik ke layar sebelumnya
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }
}