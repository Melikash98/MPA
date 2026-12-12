package com.melikash98.mpa;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.melikash98.morphnavbar.MorphNavBar;
import com.melikash98.morphnavbar.MorphNavTabItem;
import com.melikash98.mpa.Adapter.NavigationCardAdapter;
import com.melikash98.mpa.Models.NavigationCardModel;

import java.util.ArrayList;

public class MeActivity extends AppCompatActivity {
    private ConstraintLayout settingBtn;
    private MorphNavBar navBar;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_me);
        findID();
        setUpNavigationBottom();
        settingBtn.setOnClickListener(v->{
            openSettingMenu();
        });

    }
    //Drawable Menu
    private void openSettingMenu(){}
    private void setUpNavigationBottom() {

        navBar.setTabs(
                new MorphNavTabItem.Model("Home", R.drawable.home_icon),
                new MorphNavTabItem.Model("Projects", R.drawable.projects),
                new MorphNavTabItem.Model("Videos", R.drawable.study),
                new MorphNavTabItem.Model("ChatGpt", R.drawable.gpt),
                new MorphNavTabItem.Model("About", R.drawable.me)
        );

        navBar.setSelectedIndex(4, false);

        navBar.setOnTabSelectedListener((index, item) -> {

            Intent intent = null;

            switch (index) {

                case 0:
                    // Already on Home page
                    return;

                case 1:
                    intent = new Intent(MeActivity.this, ProjectsLibActivity.class);
                    break;

                case 2:
                    intent = new Intent(MeActivity.this, StudyMainActivity.class);
                    break;

                case 3:
                    intent = new Intent(MeActivity.this, GPTActivity.class);
                    break;

                case 4:
                    intent = new Intent(MeActivity.this, MeActivity.class);
                    break;
            }

            if (intent != null) {
                startActivity(intent);
            }
        });
    }
    private void findID() {
        navBar= findViewById(R.id.meNav);
        settingBtn=findViewById(R.id.settingBtn);
    }
}