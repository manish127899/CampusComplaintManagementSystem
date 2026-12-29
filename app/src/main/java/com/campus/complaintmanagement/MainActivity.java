package com.campus.complaintmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

/**
 * Main Home Screen of the Campus Complaint Management System.
 * Directly provides Student Complaint and Admin Panel options without any login screen.
 */
public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private TextView tvHomeTotalCount;
    private TextView tvHomePendingCount;
    private TextView tvHomeResolvedCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        MaterialCardView cardStudentComplaint = findViewById(R.id.cardStudentComplaint);
        MaterialCardView cardAdminPanel = findViewById(R.id.cardAdminPanel);
        MaterialCardView cardAboutSupport = findViewById(R.id.cardAboutSupport);
        tvHomeTotalCount = findViewById(R.id.tvHomeTotalCount);
        tvHomePendingCount = findViewById(R.id.tvHomePendingCount);
        tvHomeResolvedCount = findViewById(R.id.tvHomeResolvedCount);

        // Option 1: Open Student Complaint section directly
        cardStudentComplaint.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StudentComplaintActivity.class);
            startActivity(intent);
        });

        // Option 2: Open Admin Dashboard directly (no login required)
        cardAdminPanel.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AdminDashboardActivity.class);
            startActivity(intent);
        });

        // Option 3: Open About & Support screen
        cardAboutSupport.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshQuickStats();
    }

    /**
     * Updates the live summary strip on the home screen from SQLite.
     */
    private void refreshQuickStats() {
        tvHomeTotalCount.setText(String.valueOf(databaseHelper.getTotalCount()));
        tvHomePendingCount.setText(String.valueOf(databaseHelper.getCountByStatus(DatabaseHelper.STATUS_PENDING)));
        tvHomeResolvedCount.setText(String.valueOf(databaseHelper.getCountByStatus(DatabaseHelper.STATUS_RESOLVED)));
    }
}
