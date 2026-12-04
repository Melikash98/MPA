package com.melikash98.mpa;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.melikash98.morphnavbar.MorphNavBar;
import com.melikash98.morphnavbar.MorphNavTabItem;

public class HireMeActivity extends AppCompatActivity {
    private ConstraintLayout bacBtn;
    private RelativeLayout customBtn,servicesBtn,meetBtn;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_hire_me);
        findID();

        bacBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               finish();
            }
        });
        customBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HireMeActivity.this,RequestProjectActivity.class));
                finish();
            }
        });
        servicesBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openFragment(new ServicesFragment(), "SERVICE_FRAGMENT"));
            }
        });
        meetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openFragment(new SetMeetBookFragment(), "MEET_BOOK_FRAGMENT"));
            }
        });

    }
    private void openFragment(Fragment fragment, String tag) {
        if (getSupportFragmentManager().findFragmentByTag(tag) != null) return;

        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(android.R.id.content, fragment, tag)
                .addToBackStack(tag)
                .commit();
    }
    private void findID(){
        bacBtn=findViewById(R.id.back_hire_activity);
        customBtn=findViewById(R.id.customBtn);
        servicesBtn = findViewById(R.id.servicesHBtn);
        meetBtn=findViewById(R.id.callBookBtn);
    }

}