package com.melikash98.mpa;

import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.melikash98.editify.CustomInputEdit;
import com.melikash98.morphnavbar.MorphNavBar;
import com.melikash98.morphnavbar.MorphNavTabItem;

public class GPTActivity extends AppCompatActivity {
    private MorphNavBar navBar;
    private AppCompatEditText message;
    private AppCompatButton sendBtn;
    private ConstraintLayout[] box;
    private TextView[] titles;
    private ConstraintLayout main,backBtn;
    private boolean keyboardVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_gptactivity);
        findID();
        setUpNavigationBottom();
        setupBoxes();
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               finish();
            }
        });
    }

    private void findID() {
        navBar = findViewById(R.id.gptNav);
        message = findViewById(R.id.textMessage);
        sendBtn = findViewById(R.id.sendMessageBtn);
        main = findViewById(R.id.main);
        backBtn = findViewById(R.id.back_qeustion_activity);
        box = new ConstraintLayout[]{
                findViewById(R.id.box_one),
                findViewById(R.id.box_two),
                findViewById(R.id.box_three),
                findViewById(R.id.box_f)
        };

        titles = new TextView[]{
                findViewById(R.id.title_services_list_card),
                findViewById(R.id.title_services_list_card_two),
                findViewById(R.id.title_services_list_card_three),
                findViewById(R.id.title_services_list_card_f)
        };

        message.setText(titles[0].getText());
    }
    private void setupBoxes() {

        for (int i = 0; i < box.length; i++) {

            final int position = i;

            box[i].setOnClickListener(v -> {

                message.setText(titles[position].getText());

                message.setSelection(message.length());

                message.requestFocus();

                InputMethodManager imm =
                        (InputMethodManager) getSystemService(
                                Context.INPUT_METHOD_SERVICE
                        );

                imm.showSoftInput(message,
                        InputMethodManager.SHOW_IMPLICIT);
            });
        }
    }

    private void setUpNavigationBottom() {

        navBar.setTabs(
                new MorphNavTabItem.Model("Home", R.drawable.home_icon),
                new MorphNavTabItem.Model("Projects", R.drawable.projects),
                new MorphNavTabItem.Model("Videos", R.drawable.study),
                new MorphNavTabItem.Model("ChatGpt", R.drawable.gpt),
                new MorphNavTabItem.Model("About", R.drawable.me)
        );

        navBar.setSelectedIndex(3, false);

        navBar.setOnTabSelectedListener((index, item) -> {

            Intent intent = null;

            switch (index) {

                case 0:
                    intent = new Intent(GPTActivity.this, HomeActivity.class);
                    break;

                case 1:
                    intent = new Intent(GPTActivity.this, ProjectsLibActivity.class);
                    break;

                case 2:
                    intent = new Intent(GPTActivity.this, StudyMainActivity.class);
                    break;

                case 3:
                    break;

                case 4:
                    intent = new Intent(GPTActivity.this, MeActivity.class);
                    break;
            }

            if (intent != null) {
                startActivity(intent);
            }
        });
    }
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {

        if (event.getAction() == MotionEvent.ACTION_DOWN
                && keyboardVisible
                && message != null) {

            Rect rect = new Rect();

            message.getGlobalVisibleRect(rect);

            if (!rect.contains(
                    (int) event.getRawX(),
                    (int) event.getRawY()
            )) {

                InputMethodManager imm =
                        (InputMethodManager) getSystemService(
                                Context.INPUT_METHOD_SERVICE
                        );

                if (imm != null) {
                    imm.hideSoftInputFromWindow(
                            message.getWindowToken(), 0
                    );
                }

                message.clearFocus();
                main.requestFocus();
            }
        }

        return super.dispatchTouchEvent(event);
    }
}