package com.example.wattbill;

import android.os.Bundle;
import android.text.util.Linkify;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ActivityAbout extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setTitle("About WattBill");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvGithubLink = findViewById(R.id.tvGithubLink);
        Linkify.addLinks(tvGithubLink, Linkify.WEB_URLS);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}