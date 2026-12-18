package com.tya.lostandfound;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MyClaimActivity extends AppCompatActivity {

    private final List<Claim> claims = new ArrayList<>();
    private ClaimAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_claim);

        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rvClaims = findViewById(R.id.rvClaims);
        Button btnBack = findViewById(R.id.btnBack);

        rvClaims.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ClaimAdapter(claims);
        rvClaims.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        loadClaims();
    }

    private void loadClaims() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance().collection("claims")
                .whereEqualTo("claimantId", user.getUid())
                .get()
                .addOnSuccessListener(snapshots -> {
                    claims.clear();
                    for (DocumentSnapshot d : snapshots.getDocuments()) {
                        Claim c = d.toObject(Claim.class);
                        if (c != null) {
                            c.id = d.getId();
                            claims.add(c);
                        }
                    }
                    Collections.sort(claims, (a, b) -> Long.compare(b.createdAt, a.createdAt));
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(claims.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }
}