package com.campus.complaintmanagement;

import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Privacy & Data Notice screen clearly explaining how complaint data
 * is stored locally in SQLite and noting current privacy limitations.
 */
public class PrivacyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy);
        MainActivity.applyToolbarInsets(findViewById(R.id.topToolbar));
        new androidx.core.view.WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        // Return to About & Support screen when back arrow is clicked
        ImageButton btnBackPrivacy = findViewById(R.id.btnBackPrivacy);
        btnBackPrivacy.setOnClickListener(v -> finish());
    }
}
