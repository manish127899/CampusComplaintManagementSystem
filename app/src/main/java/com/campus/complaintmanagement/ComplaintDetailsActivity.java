package com.campus.complaintmanagement;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Displays complete details of a single complaint.
 * - Student mode (isAdmin = false): Read-only view with visual status tracker.
 * - Admin mode (isAdmin = true): Allows changing status, editing complaint details, and deleting.
 */
public class ComplaintDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_COMPLAINT_ID = "extra_complaint_id";
    public static final String EXTRA_IS_ADMIN = "extra_is_admin";

    private DatabaseHelper databaseHelper;
    private String complaintId;
    private boolean isAdmin;
    private Complaint currentComplaint;

    private TextView tvHeaderComplaintId, tvDetailModeBadge, tvDetailStatusBadge;
    private TextView tvStepFinalLabel, tvStatusMessage;
    private TextView tvDetailSubject, tvDetailCategory, tvDetailDate, tvDetailDescription;
    private TextView tvDetailStudentName, tvDetailEnrollment, tvDetailDepartment, tvDetailSemester;
    private LinearProgressIndicator detailStatusProgress;
    private MaterialCardView cardAdminActions;
    private AutoCompleteTextView actvUpdateStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_details);
        MainActivity.applyToolbarInsets(findViewById(R.id.topToolbar));

        databaseHelper = new DatabaseHelper(this);
        complaintId = getIntent().getStringExtra(EXTRA_COMPLAINT_ID);
        isAdmin = getIntent().getBooleanExtra(EXTRA_IS_ADMIN, false);

        initViews();
        loadComplaint();

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        if (isAdmin) {
            tvDetailModeBadge.setText("Admin Mode");
            cardAdminActions.setVisibility(View.VISIBLE);
            setupAdminControls();
        } else {
            tvDetailModeBadge.setText("Student View");
            cardAdminActions.setVisibility(View.GONE);
        }
    }

    private void initViews() {
        tvHeaderComplaintId = findViewById(R.id.tvHeaderComplaintId);
        tvDetailModeBadge = findViewById(R.id.tvDetailModeBadge);
        tvDetailStatusBadge = findViewById(R.id.tvDetailStatusBadge);
        tvStepFinalLabel = findViewById(R.id.tvStepFinalLabel);
        tvStatusMessage = findViewById(R.id.tvStatusMessage);
        detailStatusProgress = findViewById(R.id.detailStatusProgress);

        tvDetailSubject = findViewById(R.id.tvDetailSubject);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailDate = findViewById(R.id.tvDetailDate);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);

        tvDetailStudentName = findViewById(R.id.tvDetailStudentName);
        tvDetailEnrollment = findViewById(R.id.tvDetailEnrollment);
        tvDetailDepartment = findViewById(R.id.tvDetailDepartment);
        tvDetailSemester = findViewById(R.id.tvDetailSemester);

        cardAdminActions = findViewById(R.id.cardAdminActions);
        actvUpdateStatus = findViewById(R.id.actvUpdateStatus);
    }

    private void loadComplaint() {
        currentComplaint = databaseHelper.getComplaintById(complaintId);
        if (currentComplaint == null) {
            Toast.makeText(this, "Complaint not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        bindComplaintData(currentComplaint);
    }

    private void bindComplaintData(Complaint complaint) {
        tvHeaderComplaintId.setText(complaint.getComplaintId());
        tvDetailSubject.setText(complaint.getSubject());
        tvDetailCategory.setText(complaint.getCategory());
        tvDetailDate.setText(complaint.getComplaintDate());
        tvDetailDescription.setText(complaint.getDescription());

        tvDetailStudentName.setText(complaint.getStudentName());
        tvDetailEnrollment.setText(complaint.getEnrollmentNumber());
        tvDetailDepartment.setText(complaint.getDepartment());
        tvDetailSemester.setText(complaint.getSemester());

        String status = complaint.getStatus();
        int statusColor = ComplaintAdapter.getStatusColor(this, status);
        int statusBg = ComplaintAdapter.getStatusBgColor(this, status);
        int progress = ComplaintAdapter.getStatusProgress(status);

        tvDetailStatusBadge.setText(status);
        tvDetailStatusBadge.setTextColor(statusColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(20 * getResources().getDisplayMetrics().density);
        bg.setColor(statusBg);
        tvDetailStatusBadge.setBackground(bg);

        detailStatusProgress.setProgressCompat(progress, true);
        detailStatusProgress.setIndicatorColor(statusColor);

        if (DatabaseHelper.STATUS_REJECTED.equals(status)) {
            tvStepFinalLabel.setText("Rejected");
            tvStepFinalLabel.setTextColor(statusColor);
            tvStatusMessage.setText("This complaint was reviewed and marked as Rejected by the administration.");
        } else if (DatabaseHelper.STATUS_RESOLVED.equals(status)) {
            tvStepFinalLabel.setText("Resolved");
            tvStepFinalLabel.setTextColor(statusColor);
            tvStatusMessage.setText("This complaint has been successfully resolved. Thank you for reporting it.");
        } else if (DatabaseHelper.STATUS_IN_PROGRESS.equals(status)) {
            tvStepFinalLabel.setText("Resolved");
            tvStepFinalLabel.setTextColor(getColor(R.color.text_secondary));
            tvStatusMessage.setText("The campus administration is currently working on resolving this complaint.");
        } else {
            tvStepFinalLabel.setText("Resolved");
            tvStepFinalLabel.setTextColor(getColor(R.color.text_secondary));
            tvStatusMessage.setText("This complaint has been received and is awaiting review by the admin.");
        }

        if (isAdmin && actvUpdateStatus != null) {
            actvUpdateStatus.setText(status, false);
        }
    }

    private void setupAdminControls() {
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                getResources().getStringArray(R.array.complaint_statuses)
        );
        actvUpdateStatus.setAdapter(statusAdapter);
        if (currentComplaint != null) {
            actvUpdateStatus.setText(currentComplaint.getStatus(), false);
        }

        MaterialButton btnUpdateStatus = findViewById(R.id.btnUpdateStatus);
        MaterialButton btnEditComplaint = findViewById(R.id.btnEditComplaint);
        MaterialButton btnDeleteComplaint = findViewById(R.id.btnDeleteComplaint);

        btnUpdateStatus.setOnClickListener(v -> {
            String newStatus = actvUpdateStatus.getText().toString().trim();
            if (TextUtils.isEmpty(newStatus)) {
                Toast.makeText(this, "Please select a valid status.", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean updated = databaseHelper.updateComplaintStatus(complaintId, newStatus);
            if (updated) {
                currentComplaint.setStatus(newStatus);
                bindComplaintData(currentComplaint);
                Toast.makeText(this, R.string.msg_status_updated, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_SHORT).show();
            }
        });

        btnEditComplaint.setOnClickListener(v -> showEditComplaintDialog());
        btnDeleteComplaint.setOnClickListener(v -> confirmDeleteComplaint());
    }

    private void showEditComplaintDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_complaint, null);

        TextInputEditText etName = dialogView.findViewById(R.id.etEditStudentName);
        TextInputEditText etEnrollment = dialogView.findViewById(R.id.etEditEnrollment);
        AutoCompleteTextView actvDept = dialogView.findViewById(R.id.actvEditDepartment);
        AutoCompleteTextView actvSem = dialogView.findViewById(R.id.actvEditSemester);
        AutoCompleteTextView actvCat = dialogView.findViewById(R.id.actvEditCategory);
        TextInputEditText etSubject = dialogView.findViewById(R.id.etEditSubject);
        TextInputEditText etDesc = dialogView.findViewById(R.id.etEditDescription);

        // Attach dropdown adapters
        actvDept.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, getResources().getStringArray(R.array.departments)));
        actvSem.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, getResources().getStringArray(R.array.semesters)));
        actvCat.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, getResources().getStringArray(R.array.complaint_categories)));

        // Pre-fill existing values
        etName.setText(currentComplaint.getStudentName());
        etEnrollment.setText(currentComplaint.getEnrollmentNumber());
        actvDept.setText(currentComplaint.getDepartment(), false);
        actvSem.setText(currentComplaint.getSemester(), false);
        actvCat.setText(currentComplaint.getCategory(), false);
        etSubject.setText(currentComplaint.getSubject());
        etDesc.setText(currentComplaint.getDescription());

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Edit Complaint (" + currentComplaint.getComplaintId() + ")")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save Changes", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText() == null ? "" : etName.getText().toString().trim();
            String enrollment = etEnrollment.getText() == null ? "" : etEnrollment.getText().toString().trim();
            String dept = actvDept.getText().toString().trim();
            String sem = actvSem.getText().toString().trim();
            String cat = actvCat.getText().toString().trim();
            String subject = etSubject.getText() == null ? "" : etSubject.getText().toString().trim();
            String desc = etDesc.getText() == null ? "" : etDesc.getText().toString().trim();

            if (name.isEmpty() || enrollment.isEmpty() || dept.isEmpty() || sem.isEmpty()
                    || cat.isEmpty() || subject.length() < 4 || desc.length() < 10) {
                Toast.makeText(this, "Please fill all fields properly (subject >= 4 chars, description >= 10 chars).",
                        Toast.LENGTH_LONG).show();
                return;
            }

            currentComplaint.setStudentName(name);
            currentComplaint.setEnrollmentNumber(enrollment);
            currentComplaint.setDepartment(dept);
            currentComplaint.setSemester(sem);
            currentComplaint.setCategory(cat);
            currentComplaint.setSubject(subject);
            currentComplaint.setDescription(desc);

            if (databaseHelper.updateComplaint(currentComplaint)) {
                bindComplaintData(currentComplaint);
                Toast.makeText(this, R.string.msg_complaint_updated, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_SHORT).show();
            }
        }));

        dialog.show();
    }

    private void confirmDeleteComplaint() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Complaint")
                .setMessage("Are you sure you want to permanently delete complaint "
                        + currentComplaint.getComplaintId() + "? This action cannot be undone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = databaseHelper.deleteComplaint(complaintId);
                    if (deleted) {
                        Toast.makeText(this, R.string.msg_complaint_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to delete complaint.", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}
