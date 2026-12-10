package com.sae302.hookme;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class CourseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_course);


        Button btnNotion1 = findViewById(R.id.btnNotion1);
        Button btnNotion2 = findViewById(R.id.btnNotion2);
        Button btnNotion3 = findViewById(R.id.btnNotion3);
        Button btnNotion4 = findViewById(R.id.btnNotion4);
        Button btnExam = findViewById(R.id.btnExam);
        Button btnRetour = findViewById(R.id.btnRetour);
        ImageButton imagebtnprofil = findViewById(R.id.btnProfil2);

        btnNotion1.setOnClickListener(v -> {
            startActivity(new Intent(CourseActivity.this, Notion1Activity.class));
        });
        btnNotion2.setOnClickListener(v -> {
            startActivity(new Intent(CourseActivity.this, Notion2Activity.class));
        });
        btnNotion3.setOnClickListener(v -> {
            startActivity(new Intent(CourseActivity.this, Notion3Activity.class));
        });
        btnNotion4.setOnClickListener(v -> {
            startActivity(new Intent(CourseActivity.this, Notion4Activity.class));
        });


        btnExam.setOnClickListener(v -> {
            startActivity(new Intent(CourseActivity.this, ExamActivity.class));
        });

        imagebtnprofil.setOnClickListener(v -> {
            startActivity(new Intent(CourseActivity.this, ProfilActivity.class));
        });

        btnRetour.setOnClickListener(v -> {
            finish();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}