package com.melikash98.mpa;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.melikash98.morphnavbar.MorphNavBar;
import com.melikash98.morphnavbar.MorphNavTabItem;
import com.melikash98.mpa.Adapter.NavigationCardAdapter;
import com.melikash98.mpa.Adapter.ProfileCardAdapter;
import com.melikash98.mpa.Class.CircleLoadingView;
import com.melikash98.mpa.Models.NavigationCardModel;

import java.util.ArrayList;
import java.util.List;

public class MeActivity extends AppCompatActivity {
    private ConstraintLayout settingBtn, linkedin, github, telegram, email;
    private MorphNavBar navBar;
    private RecyclerView rec;
    private List<NavigationCardModel> models;
    private ShimmerFrameLayout shimmer;
    private static final String LINKEDIN_URL =
            "https://www.linkedin.com/in/melika-shooryabi";

    private static final String GITHUB_URL =
            "https://github.com/Melikash98";

    private static final String TELEGRAM_URL =
            "https://t.me/melika_sh_de";
    private CircleLoadingView telRing,linkRing,gitRing;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_me);
        findID();
        showProfileShimmer();
        setupCardsRecycler();
        setUpNavigationBottom();
        setUpLinkeGroup();
        settingBtn.setOnClickListener(v -> {
            startActivity(new Intent(MeActivity.this, SettingsActivity.class));
        });

    }

    private void setUpLinkeGroup() {
        email.setOnClickListener(v -> {

            startActivity(new Intent(MeActivity.this, EmailActivity.class));
        });
        linkedin.setOnClickListener(v -> {
            linkRing.reset();
            linkRing.setOnCompleteListener(() ->
                    openExternalProfile(TELEGRAM_URL, "com.linkedin.android"));
            linkRing.start();
        });
        github.setOnClickListener(v -> {
            gitRing.reset();
            gitRing.setOnCompleteListener(() ->
                    openExternalProfile(TELEGRAM_URL, "com.github.android"));
            gitRing.start();
        });
        telegram.setOnClickListener(v -> {
            telRing.reset();
            telRing.setOnCompleteListener(() ->
                    openExternalProfile(TELEGRAM_URL, "org.telegram.messenger"));
            telRing.start();
        });
    }

    private void openExternalProfile(String url, String packageName) {

        Uri uri = Uri.parse(url);

        Intent appIntent = new Intent(Intent.ACTION_VIEW, uri);
        appIntent.setPackage(packageName);

        try {

            startActivity(appIntent);

        } catch (ActivityNotFoundException e) {

            try {

                Intent browserIntent = new Intent(
                        Intent.ACTION_VIEW,
                        uri
                );

                startActivity(browserIntent);

            } catch (ActivityNotFoundException ex) {

                Toast.makeText(
                        this,
                        "Unable to open this link",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }

    private void showProfileShimmer() {

        rec.setVisibility(View.GONE);

        shimmer.setVisibility(View.VISIBLE);
        shimmer.setAlpha(1f);
        shimmer.startShimmer();
    }

    private void showProfileCards() {

        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            if (isFinishing() || isDestroyed()) {
                return;
            }

            shimmer.stopShimmer();

            shimmer.animate()
                    .alpha(0f)
                    .setDuration(250)
                    .withEndAction(() -> {

                        shimmer.setVisibility(View.GONE);
                        shimmer.setAlpha(1f);

                        rec.setVisibility(View.VISIBLE);
                        rec.setAlpha(0f);

                        rec.animate()
                                .alpha(1f)
                                .setDuration(400)
                                .start();
                    })
                    .start();

        }, 2500);
    }

    private void setupCardsRecycler() {
        rec.setLayoutManager(new GridLayoutManager(this, 3));
        rec.setNestedScrollingEnabled(false);
        models = new ArrayList<>();
        models.add(new NavigationCardModel(
                "about",
                R.string.about,
                R.drawable.me,
                R.color.gold,
                R.color.gold_circle
        ));

        models.add(new NavigationCardModel(
                "ss",
                R.string.ss,
                R.drawable.service_icon,
                R.color.green_dot,
                R.color.teal_circle
        ));

        models.add(new NavigationCardModel(
                "reviews",
                R.string.reviews,
                R.drawable.ranking_stars,
                R.color.outline_blue,
                R.color.blue_circle,
                R.string.exText2
        ));

        models.add(new NavigationCardModel(
                "order",
                R.string.orderT,
                R.drawable.ic_pack,
                R.color.purple_200,
                R.color.purple_circle,
                R.string.exText1
        ));

        models.add(new NavigationCardModel(
                "support",
                R.string.support,
                R.drawable.heart,
                R.color.reds,
                R.color.reds_circle
        ));

        rec.setAdapter(
                new ProfileCardAdapter(
                        this::openNavigationPage,
                        models,
                        this
                )
        );

        rec.post(this::showProfileCards);
    }

    private void openNavigationPage(String id) {
        if ("setting".equals(id)) {
            startActivity(new Intent(this, SettingsActivity.class));
            return;
        }

        Intent intent = new Intent(this, DPActivity.class);
        intent.putExtra("page_id", id);

        startActivity(intent);
    }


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
                    intent = new Intent(MeActivity.this, HomeActivity.class);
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
        navBar = findViewById(R.id.meNav);
        settingBtn = findViewById(R.id.settingBtn);
        rec = findViewById(R.id.cardOptionRec);
        shimmer = findViewById(R.id.shimmer_profile);
        linkedin = findViewById(R.id.linkedinBtn);
        github = findViewById(R.id.githubBtn);
        telegram = findViewById(R.id.telegramBtn);
        email = findViewById(R.id.emailBtn);
        telRing = findViewById(R.id.telegramRing);
        gitRing = findViewById(R.id.githubRing);
        linkRing = findViewById(R.id.linkedinRing);
    }
}