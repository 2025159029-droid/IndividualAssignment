package com.example.individualassignment_alec5b;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    ImageButton btnBackAbout;
    Button btnGithub;
    TextView txtGithubLink;

    String githubUrl = "https://github.com/2025159029-droid/IndividualAssignment_Alec_5B";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("About App");
        setContentView(R.layout.activity_about);

        btnBackAbout = findViewById(R.id.btnBackAbout);
        btnGithub = findViewById(R.id.btnGithub);
        txtGithubLink = findViewById(R.id.txtGithubLink);

        txtGithubLink.setText(githubUrl);

        btnBackAbout.setOnClickListener(v -> finish());

        btnGithub.setOnClickListener(v -> openGithub());

        txtGithubLink.setOnClickListener(v -> openGithub());
    }

    private void openGithub() {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(githubUrl));
        startActivity(intent);
    }
}