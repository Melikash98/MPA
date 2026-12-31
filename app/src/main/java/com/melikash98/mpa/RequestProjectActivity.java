package com.melikash98.mpa;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.melikash98.mpa.Adapter.TypeProjectAdapter;
import com.melikash98.mpa.Models.TypeProjectModel;

import java.util.ArrayList;
import java.util.List;

public class RequestProjectActivity extends AppCompatActivity {
    private ConstraintLayout backBtn;
    private AppCompatButton nextBtn;
    private ConstraintLayout[] pages;
    private RecyclerView typeRec;
    private TypeProjectModel selectedType;
    private View[] activeSteps;
    private View[] futureSteps;
    private View[] completedSteps;

    private TextView[] activeLabels;
    private TextView[] futureLabels;
    private TextView[] completedLabels;

    private View[] progressLines;

    private int currentStep = 0;

    private int whiteColor;
    private int grayColor;

    private static final long PAGE_FADE_DURATION = 180;
    private static final long LINE_ANIMATION_DURATION = 350;
    private static final String TAG = "RequestProjectActivity-SelectedTypeModel";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_request_project);
        findID();
        initializePages();
        setUpTypeCardNav();

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        nextBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!validateCurrentStep()) {
                    return;
                }

                if (currentStep >= pages.length - 1) {
                    return;
                }

                int previousStep = currentStep;
                int nextStep = currentStep + 1;

                currentStep = nextStep;
                changePage(previousStep, nextStep);
                updateProgress(nextStep, previousStep, true);
            }
        });

    }

    private void setUpTypeCardNav() {
        List<TypeProjectModel> types = new ArrayList<>();
        types.add(new TypeProjectModel("android", "Android app", R.drawable.ic_mobile));
        types.add(new TypeProjectModel("web", "Web application", R.drawable.ic_web));
        types.add(new TypeProjectModel("backend", "Backend / API", R.drawable.ic_server));
        types.add(new TypeProjectModel("ui_ux", "UI / UX design", R.drawable.ic_palette));
        types.add(new TypeProjectModel("library", "Library / SDK", R.drawable.ic_code_library));
        types.add(new TypeProjectModel("other", "Something else", R.drawable.ic_wand_sparkles));

        typeRec.setLayoutManager(new GridLayoutManager(this, 2));
        typeRec.setAdapter(new TypeProjectAdapter(types, (model, position) -> {
            selectedType = model;
            Log.d(TAG, "id: " + model.getId() + "\ntype: " + model.getType());
        }));
    }

    private boolean validateCurrentStep() {

        switch (currentStep) {

            case 0:
                return validateTypeLayout();

            case 1:
                return validateDetailsLayout();

            case 2:
                return validateBudgetLayout();

            case 3:
                return validateReviewLayout();

            default:
                return false;
        }
    }

    private boolean validateTypeLayout() {
        if (selectedType == null) {
            Toast.makeText(this, "Please select a type", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private boolean validateDetailsLayout() {
        return true;
    }

    private boolean validateBudgetLayout() {
        return true;
    }

    private boolean validateReviewLayout() {
        return true;
    }

    private void findID() {

        backBtn = findViewById(R.id.back_reuest_project_activity);
        nextBtn = findViewById(R.id.next_btn_request);

        whiteColor = getColor(R.color.white);
        grayColor = getColor(R.color.gold);

        pages = new ConstraintLayout[]{
                findViewById(R.id.typeLayout),
                findViewById(R.id.detailsLayout),
                findViewById(R.id.budgetLayout),
                findViewById(R.id.reviewLayout)
        };

        activeSteps = new View[]{
                findViewById(R.id.selected_rings1),
                findViewById(R.id.selected_rings2),
                findViewById(R.id.selected_rings3),
                findViewById(R.id.selected_rings4)
        };

        futureSteps = new View[]{
                null,
                findViewById(R.id.unSelected_rings2),
                findViewById(R.id.unSelected_rings3),
                findViewById(R.id.unSelected_rings4)
        };

        completedSteps = new View[]{
                findViewById(R.id.Selected_rings1_finish),
                findViewById(R.id.Selected_rings2_finish),
                findViewById(R.id.Selected_rings3_finish),
                findViewById(R.id.Selected_rings4_finish)
        };

        activeLabels = new TextView[]{
                findViewById(R.id.label1),
                findViewById(R.id.label2),
                findViewById(R.id.label3),
                findViewById(R.id.label4)
        };

        futureLabels = new TextView[]{
                null,
                findViewById(R.id.label2_un),
                findViewById(R.id.label3_un),
                findViewById(R.id.label4_un)
        };

        completedLabels = new TextView[]{
                findViewById(R.id.label1_finish),
                findViewById(R.id.label2_finish),
                findViewById(R.id.label3_finish),
                findViewById(R.id.label4_finish)
        };

        progressLines = new View[]{
                findViewById(R.id.vo_fill),
                findViewById(R.id.vt_fill),
                findViewById(R.id.vth_fill)
        };
        typeRec = findViewById(R.id.card_type_request);
    }

    private void initializePages() {

        for (ConstraintLayout page : pages) {
            page.setVisibility(View.GONE);
            page.setAlpha(1f);
        }

        pages[0].setVisibility(View.VISIBLE);

        updateProgress(0, 0, false);
    }

    private void changePage(int oldIndex, int newIndex) {

        ConstraintLayout oldPage = pages[oldIndex];
        ConstraintLayout newPage = pages[newIndex];

        nextBtn.setEnabled(false);

        oldPage.animate().cancel();
        newPage.animate().cancel();

        oldPage.animate()
                .alpha(0f)
                .setDuration(PAGE_FADE_DURATION)
                .withEndAction(() -> {

                    oldPage.setVisibility(View.GONE);
                    oldPage.setAlpha(1f);

                    newPage.setAlpha(0f);
                    newPage.setVisibility(View.VISIBLE);

                    newPage.animate()
                            .alpha(1f)
                            .setDuration(PAGE_FADE_DURATION + 40)
                            .withEndAction(() -> nextBtn.setEnabled(true))
                            .start();
                })
                .start();
    }

    private void updateProgress(int activeIndex, int previousIndex, boolean animate) {

        for (int i = 0; i < activeSteps.length; i++) {

            boolean isActive = i == activeIndex;
            boolean isCompleted = i < activeIndex;
            boolean isFuture = i > activeIndex;

            activeSteps[i].setVisibility(
                    isActive ? View.VISIBLE : View.GONE
            );

            completedSteps[i].setVisibility(
                    isCompleted ? View.VISIBLE : View.GONE
            );

            if (futureSteps[i] != null) {
                futureSteps[i].setVisibility(
                        isFuture ? View.VISIBLE : View.GONE
                );
            }

            activeLabels[i].setTextColor(whiteColor);
            activeLabels[i].setAlpha(1f);

            completedLabels[i].setTextColor(grayColor);
            completedLabels[i].setAlpha(0.3f);

            if (futureLabels[i] != null) {
                futureLabels[i].setTextColor(grayColor);
                futureLabels[i].setAlpha(0.5f);
            }
        }

        for (int i = 0; i < progressLines.length; i++) {

            View line = progressLines[i];

            line.animate().cancel();

            boolean isFilled = activeIndex > i;

            if (isFilled) {

                line.setVisibility(View.VISIBLE);

                if (animate && i == previousIndex) {

                    line.post(() -> {

                        if (ViewCompat.getLayoutDirection(line)
                                == ViewCompat.LAYOUT_DIRECTION_RTL) {
                            line.setPivotX(line.getWidth());
                        } else {
                            line.setPivotX(0f);
                        }

                        line.setScaleX(0f);

                        line.animate()
                                .scaleX(1f)
                                .setDuration(LINE_ANIMATION_DURATION)
                                .start();
                    });

                } else {
                    line.setScaleX(1f);
                }

            } else {

                line.setScaleX(0f);
                line.setVisibility(View.GONE);
            }
        }
    }
}