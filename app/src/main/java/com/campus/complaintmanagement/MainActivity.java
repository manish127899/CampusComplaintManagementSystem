package com.campus.complaintmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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

    /**
     * Adds status bar top padding to a screen's toolbar so controls never overlap
     * the system status bar on Android 15/16/17 edge-to-edge displays.
     */
    public static void applyToolbarInsets(View toolbar) {
        if (toolbar == null) return;
        final int origLeft = toolbar.getPaddingLeft();
        final int origTop = toolbar.getPaddingTop();
        final int origRight = toolbar.getPaddingRight();
        final int origBottom = toolbar.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.statusBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(origLeft, origTop + bars.top, origRight, origBottom);
            return insets;
        });
    }
}
