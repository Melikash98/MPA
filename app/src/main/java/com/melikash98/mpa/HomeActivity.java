package com.melikash98.mpa;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.melikash98.mpa.Models.NavigationCardModel;

import java.util.List;

public class HomeActivity extends AppCompatActivity {
    private TextView  projectMBtn;
    private AppCompatButton hireBtn, projectBtn;
    private RecyclerView navCard,projectRec;
    private List<NavigationCardModel> models;
    //private ContributionGraphView githubGraph;
    private TextView githubTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_home);

    }
}