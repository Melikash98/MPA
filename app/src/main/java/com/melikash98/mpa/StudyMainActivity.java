package com.melikash98.mpa;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.melikash98.morphnavbar.MorphNavBar;
import com.melikash98.morphnavbar.MorphNavTabItem;

public class StudyMainActivity extends AppCompatActivity {
    private MorphNavBar navBar;
    private TextView free,premium,news,history;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_study_main);
        findID();
        clickBtns();
        setUpNavigationBottom();
    }
    private void clickBtns() {
        news.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(StudyMainActivity.this,MLVActivity.class));
                finish();
            }
        });
        free.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(StudyMainActivity.this,MLVActivity.class));
                finish();
            }
        });
        premium.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(StudyMainActivity.this,MLVActivity.class));
                finish();
            }
        });
        history.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(StudyMainActivity.this,MLVActivity.class));
                finish();
            }
        });
    }
    private void setUpNavigationBottom() {

        navBar.setTabs(
                new MorphNavTabItem.Model("Home", R.drawable.home_icon),
                new MorphNavTabItem.Model("Projects", R.drawable.projects),
                new MorphNavTabItem.Model("Videos", R.drawable.study),
                new MorphNavTabItem.Model("ChatGpt", R.drawable.gpt),
                new MorphNavTabItem.Model("About", R.drawable.me)
        );

        navBar.setSelectedIndex(2, false);

        navBar.setOnTabSelectedListener((index, item) -> {

            Intent intent = null;

            switch (index) {

                case 0:
                    intent = new Intent(StudyMainActivity.this, HomeActivity.class);
                    break;

                case 1:
                    // Already on Projects page
                    return;

                case 2:
                    intent = new Intent(StudyMainActivity.this, StudyMainActivity.class);
                    break;

                case 3:
                    intent = new Intent(StudyMainActivity.this, GPTActivity.class);
                    break;

                case 4:
                    intent = new Intent(StudyMainActivity.this, MeActivity.class);
                    break;
            }

            if (intent != null) {
                startActivity(intent);
            }
        });
    }

    private void findID() {
        navBar = findViewById(R.id.videosNav);
        news = findViewById(R.id.newVideosBtn);
        free = findViewById(R.id.freeBtn);
        history = findViewById(R.id.historyBtn);
        premium = findViewById(R.id.premiumBtn);
    }
}