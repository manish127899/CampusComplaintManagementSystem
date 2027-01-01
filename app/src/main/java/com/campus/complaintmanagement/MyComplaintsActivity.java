package com.campus.complaintmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/**
 * Displays submitted complaints for students along with their latest status.
 * Refreshes automatically on resume so Admin status updates appear immediately.
 */
public class MyComplaintsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private ComplaintAdapter adapter;

    private TextInputEditText etSearch;
    private TextView tvComplaintCount;
    private RecyclerView recyclerView;
    private LinearLayout layoutEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_complaints);
        MainActivity.applyToolbarInsets(findViewById(R.id.topToolbar));

        databaseHelper = new DatabaseHelper(this);

        ImageButton btnBack = findViewById(R.id.btnBack);
        etSearch = findViewById(R.id.etSearchMyComplaints);
        tvComplaintCount = findViewById(R.id.tvComplaintCount);
        recyclerView = findViewById(R.id.recyclerMyComplaints);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        MaterialButton btnNewComplaintEmpty = findViewById(R.id.btnNewComplaintEmpty);

        btnBack.setOnClickListener(v -> finish());
        btnNewComplaintEmpty.setOnClickListener(v -> finish());

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ComplaintAdapter(this, null, complaint -> {
            // Open Complaint Details in Student (read-only) mode
            Intent intent = new Intent(MyComplaintsActivity.this, ComplaintDetailsActivity.class);
            intent.putExtra(ComplaintDetailsActivity.EXTRA_COMPLAINT_ID, complaint.getComplaintId());
            intent.putExtra(ComplaintDetailsActivity.EXTRA_IS_ADMIN, false);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadComplaints();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadComplaints();
    }

    private void loadComplaints() {
        String query = etSearch.getText() == null ? "" : etSearch.getText().toString().trim();
        List<Complaint> complaints = databaseHelper.searchStudentComplaints(query);

        adapter.updateList(complaints);
        tvComplaintCount.setText("Showing " + complaints.size()
                + (complaints.size() == 1 ? " complaint" : " complaints"));

        if (complaints.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }
}
