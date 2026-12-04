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
    private static final String TAG_SERVICES = "SERVICES_FRAGMENT";
    private static final String TAG_MEET_BOOK = "SET_MEET_BOOK_FRAGMENT";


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
        servicesBtn.setOnClickListener(v ->
                openFragment(new ServicesFragment(), TAG_SERVICES));

        meetBtn.setOnClickListener(v ->
                openFragment(new SetMeetBookFragment(), TAG_MEET_BOOK));
    }
    private void openFragment(Fragment fragment, String tag) {
        if (getSupportFragmentManager().findFragmentByTag(tag) != null) return;

        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragment_container, fragment, tag)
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