package com.campus.complaintmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Student Complaint Submission Screen.
 * Validates all required fields, generates a unique Complaint ID, stores data in SQLite,
 * shows a success confirmation dialog, and provides access to My Complaints.
 */
public class StudentComplaintActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private TextInputLayout tilStudentName, tilEnrollmentNumber, tilDepartment, tilSemester;
    private TextInputLayout tilCategory, tilSubject, tilDescription;

    private TextInputEditText etStudentName, etEnrollmentNumber, etSubject, etDescription, etComplaintDate;
    private AutoCompleteTextView actvDepartment, actvSemester, actvCategory;
    private TextView tvSubmittedCountHint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_complaint);
        MainActivity.applyToolbarInsets(findViewById(R.id.topToolbar));

        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupDropdowns();
        setCurrentDate();

        ImageButton btnBack = findViewById(R.id.btnBack);
        MaterialButton btnHeaderMyComplaints = findViewById(R.id.btnHeaderMyComplaints);
        MaterialCardView cardMyComplaints = findViewById(R.id.cardMyComplaints);
        MaterialButton btnSubmit = findViewById(R.id.btnSubmitComplaint);
        MaterialButton btnClear = findViewById(R.id.btnClearForm);

        btnBack.setOnClickListener(v -> finish());
        btnHeaderMyComplaints.setOnClickListener(v -> openMyComplaints());
        cardMyComplaints.setOnClickListener(v -> openMyComplaints());
        btnSubmit.setOnClickListener(v -> submitComplaint());
        btnClear.setOnClickListener(v -> clearForm());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateSubmittedHint();
        setCurrentDate();
    }

    private void initViews() {
        tilStudentName = findViewById(R.id.tilStudentName);
        tilEnrollmentNumber = findViewById(R.id.tilEnrollmentNumber);
        tilDepartment = findViewById(R.id.tilDepartment);
        tilSemester = findViewById(R.id.tilSemester);
        tilCategory = findViewById(R.id.tilCategory);
        tilSubject = findViewById(R.id.tilSubject);
        tilDescription = findViewById(R.id.tilDescription);

        etStudentName = findViewById(R.id.etStudentName);
        etEnrollmentNumber = findViewById(R.id.etEnrollmentNumber);
        actvDepartment = findViewById(R.id.actvDepartment);
        actvSemester = findViewById(R.id.actvSemester);
        actvCategory = findViewById(R.id.actvCategory);
        etSubject = findViewById(R.id.etSubject);
        etDescription = findViewById(R.id.etDescription);
        etComplaintDate = findViewById(R.id.etComplaintDate);
        tvSubmittedCountHint = findViewById(R.id.tvSubmittedCountHint);
    }

    private void setupDropdowns() {
        ArrayAdapter<String> departmentAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                getResources().getStringArray(R.array.departments)
        );
        actvDepartment.setAdapter(departmentAdapter);

        ArrayAdapter<String> semesterAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                getResources().getStringArray(R.array.semesters)
        );
        actvSemester.setAdapter(semesterAdapter);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                getResources().getStringArray(R.array.complaint_categories)
        );
        actvCategory.setAdapter(categoryAdapter);
    }

    private void setCurrentDate() {
        String dateStr = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());
        etComplaintDate.setText(dateStr);
    }

    private void updateSubmittedHint() {
        int count = databaseHelper.getTotalCount();
        tvSubmittedCountHint.setText(count + (count == 1 ? " complaint" : " complaints") + " recorded • Tap to track status");
    }

    private void openMyComplaints() {
        Intent intent = new Intent(StudentComplaintActivity.this, MyComplaintsActivity.class);
        startActivity(intent);
    }

    /**
     * Validates all fields, creates a unique complaint ID, and saves to SQLite.
     */
    private void submitComplaint() {
        clearErrors();

        String studentName = getText(etStudentName);
        String enrollmentNumber = getText(etEnrollmentNumber);
        String department = actvDepartment.getText().toString().trim();
        String semester = actvSemester.getText().toString().trim();
        String category = actvCategory.getText().toString().trim();
        String subject = getText(etSubject);
        String description = getText(etDescription);

        boolean isValid = true;
        android.view.View firstErrorView = null;

        if (TextUtils.isEmpty(studentName)) {
            tilStudentName.setError(getString(R.string.error_required));
            firstErrorView = etStudentName;
            isValid = false;
        }
        if (TextUtils.isEmpty(enrollmentNumber)) {
            tilEnrollmentNumber.setError(getString(R.string.error_required));
            if (firstErrorView == null) firstErrorView = etEnrollmentNumber;
            isValid = false;
        }
        if (TextUtils.isEmpty(department)) {
            tilDepartment.setError(getString(R.string.error_required));
            if (firstErrorView == null) firstErrorView = actvDepartment;
            isValid = false;
        }
        if (TextUtils.isEmpty(semester)) {
            tilSemester.setError(getString(R.string.error_required));
            if (firstErrorView == null) firstErrorView = actvSemester;
            isValid = false;
        }
        if (TextUtils.isEmpty(category)) {
            tilCategory.setError(getString(R.string.error_required));
            if (firstErrorView == null) firstErrorView = actvCategory;
            isValid = false;
        }
        if (TextUtils.isEmpty(subject)) {
            tilSubject.setError(getString(R.string.error_required));
            if (firstErrorView == null) firstErrorView = etSubject;
            isValid = false;
        } else if (subject.length() < 4) {
            tilSubject.setError(getString(R.string.error_subject_short));
            if (firstErrorView == null) firstErrorView = etSubject;
            isValid = false;
        }
        if (TextUtils.isEmpty(description)) {
            tilDescription.setError(getString(R.string.error_required));
            if (firstErrorView == null) firstErrorView = etDescription;
            isValid = false;
        } else if (description.length() < 10) {
            tilDescription.setError(getString(R.string.error_description_short));
            if (firstErrorView == null) firstErrorView = etDescription;
            isValid = false;
        }

        if (!isValid) {
            if (firstErrorView != null) {
                firstErrorView.requestFocus();
            }
            Toast.makeText(this, "Please fill all required fields correctly.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Refresh timestamp and generate unique Complaint ID
        String complaintDate = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());
        etComplaintDate.setText(complaintDate);
        String complaintId = databaseHelper.generateUniqueComplaintId();

        Complaint complaint = new Complaint(
                complaintId,
                studentName,
                enrollmentNumber,
                department,
                semester,
                category,
                subject,
                description,
                complaintDate,
                DatabaseHelper.STATUS_PENDING
        );

        boolean inserted = databaseHelper.insertComplaint(complaint);
        if (inserted) {
            updateSubmittedHint();
            showSuccessDialog(complaintId, complaintDate);
        } else {
            Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_LONG).show();
        }
    }

    private void showSuccessDialog(String complaintId, String complaintDate) {
        new MaterialAlertDialogBuilder(this)
                .setIcon(R.drawable.ic_check_circle)
                .setTitle(R.string.msg_complaint_submitted)
                .setMessage("Your complaint has been registered and is now visible in the Admin Dashboard.\n\n"
                        + "Complaint ID: " + complaintId + "\n"
                        + "Date: " + complaintDate + "\n"
                        + "Current Status: Pending")
                .setCancelable(false)
                .setPositiveButton("View My Complaints", (dialog, which) -> {
                    clearForm();
                    openMyComplaints();
                })
                .setNegativeButton("Submit Another", (dialog, which) -> clearForm())
                .show();
    }

    private void clearForm() {
        clearErrors();
        etStudentName.setText("");
        etEnrollmentNumber.setText("");
        actvDepartment.setText("", false);
        actvSemester.setText("", false);
        actvCategory.setText("", false);
        etSubject.setText("");
        etDescription.setText("");
        setCurrentDate();
        etStudentName.requestFocus();
    }

    private void clearErrors() {
        tilStudentName.setError(null);
        tilEnrollmentNumber.setError(null);
        tilDepartment.setError(null);
        tilSemester.setError(null);
        tilCategory.setError(null);
        tilSubject.setError(null);
        tilDescription.setError(null);
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
