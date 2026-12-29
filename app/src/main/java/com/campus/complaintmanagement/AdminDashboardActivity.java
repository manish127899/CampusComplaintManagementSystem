package com.campus.complaintmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/**
 * Admin Dashboard Screen (No Login Required).
 * Shows live summary statistics, search by Complaint ID or Student Name,
 * category dropdown filtering, status chip filtering, and full complaint list.
 */
public class AdminDashboardActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private ComplaintAdapter adapter;

    private TextView tvTotalCount, tvPendingCount, tvInProgressCount, tvResolvedCount, tvRejectedPill;
    private TextView tvResultsHeader, tvClearFilters;
    private TextInputEditText etAdminSearch;
    private AutoCompleteTextView actvFilterCategory;
    private ChipGroup chipGroupStatus;
    private Chip chipAll, chipPending, chipInProgress, chipResolved, chipRejected;
    private RecyclerView recyclerView;
    private LinearLayout layoutEmpty;

    private String selectedCategory = "All Categories";
    private String selectedStatus = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupCategoryDropdown();
        setupListeners();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ComplaintAdapter(this, null, complaint -> {
            // Open Complaint Details in Admin management mode
            Intent intent = new Intent(AdminDashboardActivity.this, ComplaintDetailsActivity.class);
            intent.putExtra(ComplaintDetailsActivity.EXTRA_COMPLAINT_ID, complaint.getComplaintId());
            intent.putExtra(ComplaintDetailsActivity.EXTRA_IS_ADMIN, true);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void initViews() {
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvInProgressCount = findViewById(R.id.tvInProgressCount);
        tvResolvedCount = findViewById(R.id.tvResolvedCount);
        tvRejectedPill = findViewById(R.id.tvRejectedPill);
        tvResultsHeader = findViewById(R.id.tvResultsHeader);
        tvClearFilters = findViewById(R.id.tvClearFilters);

        etAdminSearch = findViewById(R.id.etAdminSearch);
        actvFilterCategory = findViewById(R.id.actvFilterCategory);
        chipGroupStatus = findViewById(R.id.chipGroupStatus);
        chipAll = findViewById(R.id.chipAll);
        chipPending = findViewById(R.id.chipPending);
        chipInProgress = findViewById(R.id.chipInProgress);
        chipResolved = findViewById(R.id.chipResolved);
        chipRejected = findViewById(R.id.chipRejected);
        recyclerView = findViewById(R.id.recyclerAdminComplaints);
        layoutEmpty = findViewById(R.id.layoutAdminEmpty);
    }

    private void setupCategoryDropdown() {
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                getResources().getStringArray(R.array.complaint_categories_filter)
        );
        actvFilterCategory.setAdapter(categoryAdapter);
        actvFilterCategory.setText(selectedCategory, false);
    }

    private void setupListeners() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Stat cards act as quick status filters
        MaterialCardView cardTotal = findViewById(R.id.cardStatTotal);
        MaterialCardView cardPending = findViewById(R.id.cardStatPending);
        MaterialCardView cardInProgress = findViewById(R.id.cardStatInProgress);
        MaterialCardView cardResolved = findViewById(R.id.cardStatResolved);

        cardTotal.setOnClickListener(v -> chipAll.setChecked(true));
        cardPending.setOnClickListener(v -> chipPending.setChecked(true));
        cardInProgress.setOnClickListener(v -> chipInProgress.setChecked(true));
        cardResolved.setOnClickListener(v -> chipResolved.setChecked(true));
        tvRejectedPill.setOnClickListener(v -> chipRejected.setChecked(true));

        etAdminSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        actvFilterCategory.setOnItemClickListener((parent, view, position, id) -> {
            selectedCategory = (String) parent.getItemAtPosition(position);
            applyFilters();
        });

        chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedStatus = "All";
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.chipPending) {
                    selectedStatus = DatabaseHelper.STATUS_PENDING;
                } else if (id == R.id.chipInProgress) {
                    selectedStatus = DatabaseHelper.STATUS_IN_PROGRESS;
                } else if (id == R.id.chipResolved) {
                    selectedStatus = DatabaseHelper.STATUS_RESOLVED;
                } else if (id == R.id.chipRejected) {
                    selectedStatus = DatabaseHelper.STATUS_REJECTED;
                } else {
                    selectedStatus = "All";
                }
            }
            applyFilters();
        });

        tvClearFilters.setOnClickListener(v -> {
            etAdminSearch.setText("");
            selectedCategory = "All Categories";
            actvFilterCategory.setText(selectedCategory, false);
            chipAll.setChecked(true);
            selectedStatus = "All";
            applyFilters();
        });
    }

    private void refreshDashboard() {
        int total = databaseHelper.getTotalCount();
        int pending = databaseHelper.getCountByStatus(DatabaseHelper.STATUS_PENDING);
        int inProgress = databaseHelper.getCountByStatus(DatabaseHelper.STATUS_IN_PROGRESS);
        int resolved = databaseHelper.getCountByStatus(DatabaseHelper.STATUS_RESOLVED);
        int rejected = databaseHelper.getCountByStatus(DatabaseHelper.STATUS_REJECTED);

        tvTotalCount.setText(String.valueOf(total));
        tvPendingCount.setText(String.valueOf(pending));
        tvInProgressCount.setText(String.valueOf(inProgress));
        tvResolvedCount.setText(String.valueOf(resolved));
        tvRejectedPill.setText(getString(R.string.stat_rejected_format, rejected));

        applyFilters();
    }

    private void applyFilters() {
        String searchQuery = etAdminSearch.getText() == null ? "" : etAdminSearch.getText().toString().trim();
        List<Complaint> filtered = databaseHelper.filterComplaints(searchQuery, selectedCategory, selectedStatus);

        adapter.updateList(filtered);

        boolean hasActiveFilters = !searchQuery.isEmpty()
                || !"All Categories".equals(selectedCategory)
                || !"All".equals(selectedStatus);

        tvClearFilters.setVisibility(hasActiveFilters ? View.VISIBLE : View.GONE);
        tvResultsHeader.setText((hasActiveFilters ? "Filtered Complaints" : "All Complaints")
                + " (" + filtered.size() + ")");

        if (filtered.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }
}
