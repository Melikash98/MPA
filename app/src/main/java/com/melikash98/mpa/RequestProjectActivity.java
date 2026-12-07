package com.melikash98.mpa;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class RequestProjectActivity extends AppCompatActivity {
    private ConstraintLayout backBtn;
    private AppCompatButton nextBtn;
    private ConstraintLayout typeLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_request_project);
        findID();
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        nextBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

    }

    private void findID() {
        backBtn = findViewById(R.id.back_reuest_project_activity);
        nextBtn=findViewById(R.id.next_btn_request);
        typeLayout=findViewById(R.id.typeLayout);
    }
}