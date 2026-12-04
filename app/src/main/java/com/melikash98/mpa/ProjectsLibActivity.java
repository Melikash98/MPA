package com.melikash98.mpa;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.melikash98.morphnavbar.MorphNavBar;
import com.melikash98.morphnavbar.MorphNavTabItem;
import com.melikash98.mpa.Adapter.CategoriesProjectAdapter;
import com.melikash98.mpa.Models.CategoriesModel;

import java.util.Arrays;
import java.util.List;

public class ProjectsLibActivity extends AppCompatActivity {
    private MorphNavBar navBar;
    private RecyclerView type,categories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_projects_lib);
        findID();
        setUpNavigationBottom();
        setUpTypeCategories();

    }

    private void setUpTypeCategories() {
        List<CategoriesModel> statusCategories = Arrays.asList(
                new CategoriesModel("showcase", "Showcase"),
                new CategoriesModel("for_sale", "For sale"),
                new CategoriesModel("open_source", "Open source"),
                new CategoriesModel("personal", "Personal"),
                new CategoriesModel("client_work", "Client Work")
        );

        List<CategoriesModel> typeCategories = Arrays.asList(
                new CategoriesModel("all", "All"),
                new CategoriesModel("mobile", "Mobile"),
                new CategoriesModel("web", "Web"),
                new CategoriesModel("backend", "Backend"),
                new CategoriesModel("library", "Library"),
                new CategoriesModel("desktop", "Desktop"),
                new CategoriesModel("api", "API")
        );

        type.setLayoutManager(
                new LinearLayoutManager(
                        this,
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );

        categories.setLayoutManager(
                new LinearLayoutManager(
                        this,
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );

        type.setAdapter(
                new CategoriesProjectAdapter(statusCategories)
        );

        categories.setAdapter(
                new CategoriesProjectAdapter(typeCategories)
        );
    }

    private void setUpNavigationBottom() {

        navBar.setTabs(
                new MorphNavTabItem.Model("Home", R.drawable.home_icon),
                new MorphNavTabItem.Model("Projects", R.drawable.projects),
                new MorphNavTabItem.Model("Videos", R.drawable.study),
                new MorphNavTabItem.Model("ChatGpt", R.drawable.gpt),
                new MorphNavTabItem.Model("About", R.drawable.me)
        );

        navBar.setSelectedIndex(1, false);

        navBar.setOnTabSelectedListener((index, item) -> {

            Intent intent = null;

            switch (index) {

                case 0:
                    intent = new Intent(ProjectsLibActivity.this, HomeActivity.class);
                    break;

                case 1:
                    // Already on Projects page
                    return;

                case 2:
                    intent = new Intent(ProjectsLibActivity.this, StudyMainActivity.class);
                    break;

                case 3:
                    intent = new Intent(ProjectsLibActivity.this, GPTActivity.class);
                    break;

                case 4:
                    intent = new Intent(ProjectsLibActivity.this, MeActivity.class);
                    break;
            }

            if (intent != null) {
                startActivity(intent);
            }
        });
    }

    private void findID() {
        navBar = findViewById(R.id.projectNav);
        type = findViewById(R.id.typeRec);
        categories=findViewById(R.id.categoriesRec);
    }
}