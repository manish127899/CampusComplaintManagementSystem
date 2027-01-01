package com.campus.complaintmanagement;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

/**
 * About & Support screen displaying the project banner, development team,
 * project guide, GitHub/LinkedIn links, and Privacy & Data Notice navigation.
 */
public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        MainActivity.applyToolbarInsets(findViewById(R.id.topToolbar));
        new androidx.core.view.WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        // Back arrow navigation
        ImageButton btnBackAbout = findViewById(R.id.btnBackAbout);
        btnBackAbout.setOnClickListener(v -> finish());

        // Developer 1: Manish Kumar social buttons
        MaterialButton btnManishGithub = findViewById(R.id.btnManishGithub);
        MaterialButton btnManishLinkedin = findViewById(R.id.btnManishLinkedin);

        btnManishGithub.setOnClickListener(v ->
                openExternalUrl(getString(R.string.dev_manish_github)));
        btnManishLinkedin.setOnClickListener(v ->
                openExternalUrl(getString(R.string.dev_manish_linkedin)));

        // Developer 2: Milan Kumar social buttons
        MaterialButton btnMilanGithub = findViewById(R.id.btnMilanGithub);
        MaterialButton btnMilanLinkedin = findViewById(R.id.btnMilanLinkedin);

        btnMilanGithub.setOnClickListener(v ->
                openExternalUrl(getString(R.string.dev_milan_github)));
        btnMilanLinkedin.setOnClickListener(v ->
                openExternalUrl(getString(R.string.dev_milan_linkedin)));

        // Open Privacy & Data Notice screen
        MaterialCardView cardPrivacyNotice = findViewById(R.id.cardPrivacyNotice);
        cardPrivacyNotice.setOnClickListener(v -> {
            Intent intent = new Intent(AboutActivity.this, PrivacyActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Opens a developer profile link in an external browser or supported app.
     */
    private void openExternalUrl(String url) {
        try {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(browserIntent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.msg_no_browser, Toast.LENGTH_SHORT).show();
        }
    }
}
