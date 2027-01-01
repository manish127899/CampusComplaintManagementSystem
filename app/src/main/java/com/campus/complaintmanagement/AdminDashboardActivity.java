package com.campus.complaintmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Admin Dashboard Screen (No Login Required).
 * Features:
 * - Live summary statistics across all 600+ complaints (60 per department)
 * - Horizontal "Manage by Category" cards with Pending counts & Resolved progress
 * - Department filter dropdown + Category filter dropdown + Status chips
 * - One-tap Bulk Status Update for the active Category / Department selection
 * - Fast 50-item pagination ("Load More") so large lists stay smooth
 */
public class AdminDashboardActivity extends AppCompatActivity {

    private static final int PAGE_SIZE = 50;

    private DatabaseHelper databaseHelper;
    private ComplaintAdapter adapter;

    private TextView tvTotalCount, tvPendingCount, tvInProgressCount, tvResolvedCount, tvRejectedPill;
    private TextView tvResultsHeader, tvClearFilters, tvManageBarTitle, tvManageBarSubtitle;
    private TextInputEditText etAdminSearch;
    private AutoCompleteTextView actvFilterDepartment, actvFilterCategory;
    private LinearLayout layoutCategoryCards, layoutEmpty;
    private MaterialCardView cardCategoryManageBar;
    private ChipGroup chipGroupStatus;
    private Chip chipAll, chipPending, chipInProgress, chipResolved, chipRejected;
    private RecyclerView recyclerView;
    private MaterialButton btnLoadMore, btnBulkUpdateStatus;

    private String selectedDepartment = "All Departments";
    private String selectedCategory = "All Categories";
    private String selectedStatus = "All";

    private List<Complaint> currentFilteredList = new ArrayList<>();
    private int visibleLimit = PAGE_SIZE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        MainActivity.applyToolbarInsets(findViewById(R.id.topToolbar));

        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupDropdowns();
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
        tvManageBarTitle = findViewById(R.id.tvManageBarTitle);
        tvManageBarSubtitle = findViewById(R.id.tvManageBarSubtitle);

        etAdminSearch = findViewById(R.id.etAdminSearch);
        actvFilterDepartment = findViewById(R.id.actvFilterDepartment);
        actvFilterCategory = findViewById(R.id.actvFilterCategory);
        layoutCategoryCards = findViewById(R.id.layoutCategoryCards);
        cardCategoryManageBar = findViewById(R.id.cardCategoryManageBar);
        btnBulkUpdateStatus = findViewById(R.id.btnBulkUpdateStatus);
        btnLoadMore = findViewById(R.id.btnLoadMore);

        chipGroupStatus = findViewById(R.id.chipGroupStatus);
        chipAll = findViewById(R.id.chipAll);
        chipPending = findViewById(R.id.chipPending);
        chipInProgress = findViewById(R.id.chipInProgress);
        chipResolved = findViewById(R.id.chipResolved);
        chipRejected = findViewById(R.id.chipRejected);
        recyclerView = findViewById(R.id.recyclerAdminComplaints);
        layoutEmpty = findViewById(R.id.layoutAdminEmpty);
    }

    private void setupDropdowns() {
        ArrayAdapter<String> departmentAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                getResources().getStringArray(R.array.departments_filter)
        );
        actvFilterDepartment.setAdapter(departmentAdapter);
        actvFilterDepartment.setText(selectedDepartment, false);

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
        findViewById(R.id.cardStatTotal).setOnClickListener(v -> chipAll.setChecked(true));
        findViewById(R.id.cardStatPending).setOnClickListener(v -> chipPending.setChecked(true));
        findViewById(R.id.cardStatInProgress).setOnClickListener(v -> chipInProgress.setChecked(true));
        findViewById(R.id.cardStatResolved).setOnClickListener(v -> chipResolved.setChecked(true));
        tvRejectedPill.setOnClickListener(v -> chipRejected.setChecked(true));

        etAdminSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                visibleLimit = PAGE_SIZE;
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        actvFilterDepartment.setOnItemClickListener((parent, view, position, id) -> {
            selectedDepartment = (String) parent.getItemAtPosition(position);
            visibleLimit = PAGE_SIZE;
            buildCategoryCards();
            applyFilters();
        });

        actvFilterCategory.setOnItemClickListener((parent, view, position, id) -> {
            selectedCategory = (String) parent.getItemAtPosition(position);
            visibleLimit = PAGE_SIZE;
            buildCategoryCards();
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
            visibleLimit = PAGE_SIZE;
            applyFilters();
        });

        tvClearFilters.setOnClickListener(v -> {
            etAdminSearch.setText("");
            selectedDepartment = "All Departments";
            selectedCategory = "All Categories";
            actvFilterDepartment.setText(selectedDepartment, false);
            actvFilterCategory.setText(selectedCategory, false);
            chipAll.setChecked(true);
            selectedStatus = "All";
            visibleLimit = PAGE_SIZE;
            buildCategoryCards();
            applyFilters();
        });

        btnBulkUpdateStatus.setOnClickListener(v -> showBulkUpdateDialog());

        btnLoadMore.setOnClickListener(v -> {
            visibleLimit += PAGE_SIZE;
            renderCurrentPage();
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

        buildCategoryCards();
        applyFilters();
    }

    /**
     * Populates the horizontal "Manage by Category" cards scoped to the currently selected Department.
     */
    private void buildCategoryCards() {
        layoutCategoryCards.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        // First card: All Categories summary
        int allTotal = "All Departments".equals(selectedDepartment)
                ? databaseHelper.getTotalCount()
                : databaseHelper.getCountByDepartment(selectedDepartment);
        int allPending = 0;
        int allResolved = 0;
        for (String cat : DatabaseHelper.CATEGORIES) {
            allPending += databaseHelper.getCountByCategoryAndStatus(cat, DatabaseHelper.STATUS_PENDING, selectedDepartment);
            allResolved += databaseHelper.getCountByCategoryAndStatus(cat, DatabaseHelper.STATUS_RESOLVED, selectedDepartment);
        }
        addCategoryCard(inflater, "All Categories", "All", allTotal, allPending, allResolved);

        // One card for each of the 8 complaint categories
        for (String category : DatabaseHelper.CATEGORIES) {
            int total = databaseHelper.getCountByCategory(category, selectedDepartment);
            int pending = databaseHelper.getCountByCategoryAndStatus(category, DatabaseHelper.STATUS_PENDING, selectedDepartment);
            int resolved = databaseHelper.getCountByCategoryAndStatus(category, DatabaseHelper.STATUS_RESOLVED, selectedDepartment);
            addCategoryCard(inflater, category, category, total, pending, resolved);
        }
    }

    private void addCategoryCard(LayoutInflater inflater,
                                 String filterValue,
                                 String displayName,
                                 int total,
                                 int pending,
                                 int resolved) {
        View cardView = inflater.inflate(R.layout.item_category_card, layoutCategoryCards, false);
        MaterialCardView card = cardView.findViewById(R.id.cardCategoryItem);
        TextView tvName = cardView.findViewById(R.id.tvCategoryCardName);
        TextView tvTotal = cardView.findViewById(R.id.tvCategoryCardTotal);
        TextView tvPending = cardView.findViewById(R.id.tvCategoryCardPending);
        TextView tvResolved = cardView.findViewById(R.id.tvCategoryCardResolved);
        LinearProgressIndicator progress = cardView.findViewById(R.id.categoryProgress);

        int resolvedPercent = total > 0 ? Math.round((resolved * 100f) / total) : 0;

        tvName.setText(displayName);
        tvTotal.setText(String.valueOf(total));
        tvPending.setText(pending + " pend.");
        progress.setProgressCompat(resolvedPercent, false);
        tvResolved.setText(resolvedPercent + "% resolved");

        boolean isSelected = filterValue.equals(selectedCategory);
        if (isSelected) {
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.blue_tint_bg));
            card.setStrokeColor(ContextCompat.getColor(this, R.color.blue_primary));
            card.setStrokeWidth((int) (2 * getResources().getDisplayMetrics().density));
            tvName.setTextColor(ContextCompat.getColor(this, R.color.blue_primary_dark));
        } else {
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white));
            card.setStrokeColor(ContextCompat.getColor(this, R.color.divider_color));
            card.setStrokeWidth((int) (1 * getResources().getDisplayMetrics().density));
            tvName.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        }

        card.setOnClickListener(v -> {
            selectedCategory = filterValue;
            actvFilterCategory.setText(selectedCategory, false);
            visibleLimit = PAGE_SIZE;
            buildCategoryCards();
            applyFilters();
        });

        layoutCategoryCards.addView(cardView);
    }

    private void applyFilters() {
        String searchQuery = etAdminSearch.getText() == null ? "" : etAdminSearch.getText().toString().trim();
        currentFilteredList = databaseHelper.filterComplaints(
                searchQuery, selectedDepartment, selectedCategory, selectedStatus);

        boolean hasActiveFilters = !searchQuery.isEmpty()
                || !"All Departments".equals(selectedDepartment)
                || !"All Categories".equals(selectedCategory)
                || !"All".equals(selectedStatus);

        tvClearFilters.setVisibility(hasActiveFilters ? View.VISIBLE : View.GONE);

        // Show Quick Category Management Bar when a specific category or department is chosen
        // (without an active text search, so the count matches Bulk Update exactly)
        boolean showManageBar = searchQuery.isEmpty()
                && (!"All Categories".equals(selectedCategory)
                || !"All Departments".equals(selectedDepartment))
                && !currentFilteredList.isEmpty();

        if (showManageBar) {
            cardCategoryManageBar.setVisibility(View.VISIBLE);
            String scopeLabel = "All Categories".equals(selectedCategory)
                    ? selectedDepartment
                    : ("All Departments".equals(selectedDepartment)
                        ? selectedCategory
                        : selectedCategory + " • " + shortDepartmentName(selectedDepartment));
            tvManageBarTitle.setText("Managing: " + scopeLabel);
            tvManageBarSubtitle.setText(currentFilteredList.size() + " matching complaint"
                    + (currentFilteredList.size() == 1 ? "" : "s")
                    + ("All".equals(selectedStatus) ? "" : " (" + selectedStatus + ")"));
        } else {
            cardCategoryManageBar.setVisibility(View.GONE);
        }

        renderCurrentPage();
    }

    private void renderCurrentPage() {
        int totalMatching = currentFilteredList.size();
        int showCount = Math.min(visibleLimit, totalMatching);

        List<Complaint> page = currentFilteredList.subList(0, showCount);
        adapter.updateList(page);

        boolean hasActiveFilters = !"All Departments".equals(selectedDepartment)
                || !"All Categories".equals(selectedCategory)
                || !"All".equals(selectedStatus)
                || (etAdminSearch.getText() != null && !etAdminSearch.getText().toString().trim().isEmpty());

        String label = hasActiveFilters ? "Filtered Complaints" : "All Complaints";
        if (totalMatching > showCount) {
            tvResultsHeader.setText(label + " (Showing " + showCount + " of " + totalMatching + ")");
            btnLoadMore.setVisibility(View.VISIBLE);
            int remaining = totalMatching - showCount;
            btnLoadMore.setText("Load More (" + remaining + " remaining)");
        } else {
            tvResultsHeader.setText(label + " (" + totalMatching + ")");
            btnLoadMore.setVisibility(View.GONE);
        }

        if (totalMatching == 0) {
            recyclerView.setVisibility(View.GONE);
            btnLoadMore.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }

    /**
     * Allows the Admin to update status for all complaints matching the active
     * category/department/status selection in one tap.
     */
    private void showBulkUpdateDialog() {
        final String[] statuses = getResources().getStringArray(R.array.complaint_statuses);
        final int[] selectedIndex = {1}; // Default: In Progress

        new MaterialAlertDialogBuilder(this)
                .setTitle("Bulk Update Status (" + currentFilteredList.size() + " complaints)")
                .setSingleChoiceItems(statuses, selectedIndex[0], (dialog, which) -> selectedIndex[0] = which)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Apply to All", (dialog, which) -> {
                    String newStatus = statuses[selectedIndex[0]];
                    int updated = databaseHelper.bulkUpdateStatus(
                            selectedDepartment, selectedCategory, selectedStatus, newStatus);
                    Toast.makeText(this,
                            updated + " complaints updated to " + newStatus,
                            Toast.LENGTH_SHORT).show();
                    refreshDashboard();
                })
                .show();
    }

    private String shortDepartmentName(String dept) {
        int open = dept.indexOf('(');
        int close = dept.indexOf(')');
        if (open != -1 && close > open) {
            return dept.substring(open + 1, close);
        }
        return dept;
    }
}
