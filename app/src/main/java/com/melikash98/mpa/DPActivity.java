package com.melikash98.mpa;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class DPActivity extends AppCompatActivity {
    private ConstraintLayout back,about,ss,reviews,order,support;
    private TextView namePage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_dpactivity);
        findId();
        back.setOnClickListener(v->{
            finish();
        });
        String id = getIntent().getStringExtra("page_id");
        showSelectedPage(id);
    }

    private void showSelectedPage(String id) {
        hideAllLayouts();

        ConstraintLayout selectedLayout;
        int title;

        switch (id == null ? "" : id) {

            case "about":
                selectedLayout = about;
                title = R.string.about;
                break;

            case "ss":
                selectedLayout = ss;
                title = R.string.ss;
                break;

            case "reviews":
                selectedLayout = reviews;
                title = R.string.reviews;
                break;

            case "order":
                selectedLayout = order;
                title = R.string.orderT;
                break;

            case "support":
                selectedLayout = support;
                title = R.string.support;
                break;

            default:
                finish();
                return;
        }

        selectedLayout.setVisibility(View.VISIBLE);
        namePage.setText(title);
    }
    private void hideAllLayouts() {

        about.setVisibility(View.GONE);
        ss.setVisibility(View.GONE);
        reviews.setVisibility(View.GONE);
        order.setVisibility(View.GONE);
        support.setVisibility(View.GONE);
    }
    private void findId() {
        back = findViewById(R.id.back_dp_activity);
        namePage = findViewById(R.id.name_card_page);

        about = findViewById(R.id.aboutLayout);
        ss = findViewById(R.id.ssLayout);
        reviews= findViewById(R.id.reviewsLayout);
        order = findViewById(R.id.ordersLayout);
        support = findViewById(R.id.supportLayout);
    }
}