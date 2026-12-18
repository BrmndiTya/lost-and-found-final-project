package com.tya.lostandfound;

import android.content.Intent;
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
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvGreeting, tvEmpty;
    private final List<Report> reports = new ArrayList<>();
    private ReportAdapter adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        tvGreeting = findViewById(R.id.tvGreeting);
        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rvReports = findViewById(R.id.rvReports);
        Button btnReportLost = findViewById(R.id.btnReportLost);
        Button btnReportFound = findViewById(R.id.btnReportFound);
        Button btnSearch = findViewById(R.id.btnSearch);
        Button btnMyClaims = findViewById(R.id.btnMyClaims);
        btnMyClaims.setOnClickListener(v ->
                startActivity(new Intent(this, MyClaimActivity.class)));
        Button btnLogout = findViewById(R.id.btnLogout);

        rvReports.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReportAdapter(reports, r -> startActivity(DetailActivity.newIntent(this, r)));        rvReports.setAdapter(adapter);

        btnReportLost.setOnClickListener(v -> openReport("Lost"));
        btnReportFound.setOnClickListener(v -> openReport("Found"));
        btnSearch.setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        loadUserName();
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadReports(); // refresh tiap balik ke Home
    }

    private void openReport(String type) {
        Intent intent = new Intent(this, ReportActivity.class);
        intent.putExtra("type", type);
        startActivity(intent);
    }

    private void loadUserName() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        db.collection("users").document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    String name = doc.getString("name");
                    if (name != null && !name.isEmpty()) {
                        tvGreeting.setText("Hey, " + name.split(" ")[0] + "!");
                    }
                });
    }

    private void loadReports() {
        db.collection("reports")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .get()
                .addOnSuccessListener(snapshots -> {
                    reports.clear();
                    for (DocumentSnapshot d : snapshots.getDocuments()) {
                        Report r = d.toObject(Report.class);
                        if (r != null && !r.resolved && reports.size() < 10) {                            r.id = d.getId();
                            reports.add(r);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(reports.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }
}