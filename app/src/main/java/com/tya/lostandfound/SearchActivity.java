package com.tya.lostandfound;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SearchActivity extends AppCompatActivity {

    private TextInputEditText etSearch;
    private CheckBox cbLost, cbFound, cbReturned;
    private SeekBar sbDays;
    private TextView tvDaysLabel, tvEmpty;

    private final List<Report> allReports = new ArrayList<>();
    private final List<Report> shownReports = new ArrayList<>();
    private ReportAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        etSearch = findViewById(R.id.etSearch);
        cbLost = findViewById(R.id.cbLost);
        cbFound = findViewById(R.id.cbFound);
        cbReturned = findViewById(R.id.cbReturned);
        sbDays = findViewById(R.id.sbDays);
        tvDaysLabel = findViewById(R.id.tvDaysLabel);
        tvEmpty = findViewById(R.id.tvEmpty);
        Button btnSearch = findViewById(R.id.btnSearch);
        RecyclerView rvResults = findViewById(R.id.rvResults);

        rvResults.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReportAdapter(shownReports, r -> startActivity(DetailActivity.newIntent(this, r)));        rvResults.setAdapter(adapter);

        updateDaysLabel();

        // SeekBar: tiap digeser, label dan hasil ikut berubah
        sbDays.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateDaysLabel();
                applyFilters();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Checkbox status filter
        cbLost.setOnCheckedChangeListener((button, checked) -> applyFilters());
        cbFound.setOnCheckedChangeListener((button, checked) -> applyFilters());
        cbReturned.setOnCheckedChangeListener((button, checked) -> applyFilters());

        btnSearch.setOnClickListener(v -> applyFilters());

        loadReports();
    }

    private void updateDaysLabel() {
        int days = sbDays.getProgress() + 1; // progress 0..29 -> 1..30 hari
        tvDaysLabel.setText(days == 1 ? "Today" : "Last " + days + " days");
    }

    private void loadReports() {
        FirebaseFirestore.getInstance().collection("reports")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshots -> {
                    allReports.clear();
                    for (DocumentSnapshot d : snapshots.getDocuments()) {
                        Report r = d.toObject(Report.class);
                        if (r != null) {
                            r.id = d.getId();
                            allReports.add(r);
                        }
                    }
                    applyFilters();
                });
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().trim().toLowerCase(Locale.getDefault());
        int days = sbDays.getProgress() + 1;
        long cutoff = System.currentTimeMillis() - days * 24L * 60 * 60 * 1000;

        shownReports.clear();
        for (Report r : allReports) {
            boolean typeOk;
            if (r.resolved) {
                typeOk = cbReturned.isChecked();
            } else {
                typeOk = ("Lost".equals(r.type) && cbLost.isChecked())
                        || ("Found".equals(r.type) && cbFound.isChecked());
            }
            boolean nameOk = query.isEmpty() || (r.itemName != null
                    && r.itemName.toLowerCase(Locale.getDefault()).contains(query));
            boolean dateOk = r.dateMillis >= cutoff;

            if (typeOk && nameOk && dateOk) {
                shownReports.add(r);
            }
        }

        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(shownReports.isEmpty() ? View.VISIBLE : View.GONE);
    }
}