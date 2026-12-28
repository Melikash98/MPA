package com.melikash98.mpa;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.melikash98.morphnavbar.MorphNavBar;
import com.melikash98.morphnavbar.MorphNavTabItem;
import com.melikash98.mpa.Adapter.NavigationCardAdapter;
import com.melikash98.mpa.Adapter.NotificationListAdapter;
import com.melikash98.mpa.GitHub.ContributionGraphView;
import com.melikash98.mpa.Models.NavigationCardModel;
import com.melikash98.mpa.Models.NotificationModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class HomeActivity extends AppCompatActivity {
    private TextView projectMBtn;
    private ConstraintLayout mainLayout, searchLayout, backMain;
    private ImageView searchIcon, notifIcon;
    private AppCompatButton hireBtn, projectBtn;
    private RecyclerView navCard, projectRec;
    private List<NavigationCardModel> models;
    private MorphNavBar navBar;
    private AppCompatEditText searchInput;
    private OnBackPressedCallback searchBackCallback;
    private static final long SEARCH_ANIM_DURATION = 350;
    private FirebaseAuth firebaseAuth;
    private DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_home);
        findID();
        //loadGithubContributions();
        setupNavigationRecycler();
        setUpNavigationBottom();
        setupNotifications();
        setUpDefultOptions();
        setUpClickBtn();
        setUpSearch();
    }

    private void setUpSearch() {
        searchLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.bg_color));
        searchLayout.setClickable(true);

        searchBackCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                closeSearch();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, searchBackCallback);

        searchIcon.setOnClickListener(v -> openSearch());
        backMain.setOnClickListener(v -> closeSearch());
    }

    private void openSearch() {
        searchBackCallback.setEnabled(true);
        int height = ((View) searchLayout.getParent()).getHeight();

        searchLayout.animate().cancel();
        searchLayout.setTranslationY(-height);
        searchLayout.setVisibility(View.VISIBLE);
        searchLayout.bringToFront();

        searchLayout.animate()
                .translationY(0)
                .setDuration(SEARCH_ANIM_DURATION)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> mainLayout.setVisibility(View.GONE))
                .start();
    }

    private void closeSearch() {
        searchBackCallback.setEnabled(false);
        hideKeyboard();
        mainLayout.setVisibility(View.VISIBLE);
        int height = ((View) searchLayout.getParent()).getHeight();
        searchLayout.animate().cancel();
        searchLayout.animate()
                .translationY(-height)
                .setDuration(SEARCH_ANIM_DURATION)
                .setInterpolator(new AccelerateInterpolator())
                .withEndAction(() -> searchLayout.setVisibility(View.GONE))
                .start();
    }

    private void hideKeyboard() {
        WindowCompat.getInsetsController(getWindow(), searchInput)
                .hide(WindowInsetsCompat.Type.ime());
        searchInput.clearFocus();
    }

    private void setUpDefultOptions() {
        mainLayout.setVisibility(View.VISIBLE);
    }

    private void setUpClickBtn() {
        hireBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, HireMeActivity.class));
                finish();
            }
        });
        projectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, ProjectsLibActivity.class));
                finish();
            }
        });
        projectMBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, ProjectsLibActivity.class));
                finish();
            }
        });
        notifIcon.setOnClickListener(v -> {
            showNotifications();
        });
    }

    private void showNotifications() {
        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user != null) {
            openNotificationSheet(user.getUid());
            return;
        }

        firebaseAuth.signInAnonymously()
                .addOnSuccessListener(result -> {
                    FirebaseUser guest = result.getUser();
                    if (guest != null) {
                        openNotificationSheet(guest.getUid());
                    }
                })
                .addOnFailureListener(error ->
                        android.widget.Toast.makeText(
                                this,
                                "Guest login failed.",
                                android.widget.Toast.LENGTH_LONG
                        ).show()
                );
    }
    private void openNotificationSheet(String uid) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);

        View view = LayoutInflater.from(this)
                .inflate(R.layout.botoomdialog, null, false);

        RecyclerView recyclerView = view.findViewById(R.id.recNotifications);
        View readAllButton = view.findViewById(R.id.readBtn);

        dialog.setContentView(view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<NotificationModel> models = new java.util.ArrayList<>();
        NotificationListAdapter adapter = new NotificationListAdapter(
                this,
                id -> {
                },
                models,
                uid
        );


        recyclerView.setAdapter(adapter);

        readAllButton.setOnClickListener(v ->
                markAllNotificationsRead(uid, models, adapter)
        );

        dialog.setOnShowListener(d -> {
            View sheet = dialog.findViewById(
                    com.google.android.material.R.id.design_bottom_sheet
            );

            if (sheet != null) {
                sheet.setBackgroundColor(android.graphics.Color.TRANSPARENT);

                BottomSheetBehavior<View> behavior =
                        BottomSheetBehavior.from(sheet);

                behavior.setFitToContents(true);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });

        dialog.show();

        loadNotifications(uid, models, adapter);
    }

    private void loadNotifications(
            String uid,
            java.util.List<NotificationModel> models,
            NotificationListAdapter adapter
    ) {
        Query notificationsQuery = database
                .child("notifications")
                .orderByChild("createdAt");

        DatabaseReference readsRef = database
                .child("users")
                .child(uid)
                .child("notificationReads");

        notificationsQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot notificationsSnapshot) {
                readsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot readsSnapshot) {
                        Set<String> readIds = new HashSet<>();

                        for (DataSnapshot read : readsSnapshot.getChildren()) {
                            Boolean isRead =
                                    read.child("isRead").getValue(Boolean.class);

                            if (Boolean.TRUE.equals(isRead)) {
                                readIds.add(read.getKey());
                            }
                        }

                        models.clear();

                        for (DataSnapshot item : notificationsSnapshot.getChildren()) {
                            String id = item.getKey();
                            if (id == null) continue;

                            models.add(new NotificationModel(
                                    id,
                                    valueOrEmpty(item.child("name").getValue(String.class)),
                                    valueOrEmpty(item.child("description").getValue(String.class)),
                                    valueOrEmpty(item.child("timeWrite").getValue(String.class)),
                                    findResource(
                                            item.child("bg").getValue(String.class),
                                            "color",
                                            R.color.gold
                                    ),
                                    findResource(
                                            item.child("image").getValue(String.class),
                                            "drawable",
                                            R.drawable.study
                                    ),
                                    valueOrEmpty(item.child("code").getValue(String.class)),
                                    Boolean.TRUE.equals(
                                            item.child("havePopup").getValue(Boolean.class)
                                    ),
                                    readIds.contains(id)
                            ));
                        }

                        Collections.reverse(models);
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        android.widget.Toast.makeText(
                                HomeActivity.this,
                                "Failed to retrieve notification read status.",
                                android.widget.Toast.LENGTH_LONG
                        ).show();
                    }
                });
            }

            @Override
            public void onCancelled(DatabaseError error) {
                android.widget.Toast.makeText(
                        HomeActivity.this,
                        "Notifications were not received.",
                        android.widget.Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void markAllNotificationsRead(
            String uid,
            java.util.List<NotificationModel> models,
            NotificationListAdapter adapter
    ) {
        if (models.isEmpty()) return;

        Map<String, Object> updates = new HashMap<>();

        for (NotificationModel model : models) {
            if (model.getId() == null) continue;

            String path = "users/" + uid
                    + "/notificationReads/" + model.getId();

            updates.put(path + "/isRead", true);
            updates.put(path + "/readAt", ServerValue.TIMESTAMP);
        }

        database.updateChildren(updates)
                .addOnSuccessListener(unused -> {
                    for (NotificationModel model : models) {
                        model.setRead(true);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(error ->
                        android.widget.Toast.makeText(
                                this,
                                "Mark All as Read Could Not Be Saved.",
                                android.widget.Toast.LENGTH_SHORT
                        ).show()
                );
    }

    private int findResource(String name, String type, int fallback) {
        if (name == null || name.trim().isEmpty()) return fallback;

        int id = getResources().getIdentifier(name, type, getPackageName());
        return id == 0 ? fallback : id;
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
    private void setUpNavigationBottom() {

        navBar.setTabs(
                new MorphNavTabItem.Model("Home", R.drawable.home_icon),
                new MorphNavTabItem.Model("Projects", R.drawable.projects),
                new MorphNavTabItem.Model("Videos", R.drawable.study),
                new MorphNavTabItem.Model("ChatGpt", R.drawable.gpt),
                new MorphNavTabItem.Model("About", R.drawable.me)
        );

        navBar.setSelectedIndex(0, false);

        navBar.setOnTabSelectedListener((index, item) -> {

            Intent intent = null;

            switch (index) {

                case 0:
                    // Already on Home page
                    return;

                case 1:
                    intent = new Intent(HomeActivity.this, ProjectsLibActivity.class);
                    break;

                case 2:
                    intent = new Intent(HomeActivity.this, StudyMainActivity.class);
                    break;

                case 3:
                    intent = new Intent(HomeActivity.this, GPTActivity.class);
                    break;

                case 4:
                    intent = new Intent(HomeActivity.this, MeActivity.class);
                    break;
            }

            if (intent != null) {
                startActivity(intent);
            }
        });
    }

    private void setupNavigationRecycler() {
        navCard.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        models = new ArrayList<>();
        models.add(new NavigationCardModel("hire_me", R.string.hire_me, R.drawable.work, R.color.gold, R.color.gold_circle));
        models.add(new NavigationCardModel("project", R.string.project, R.drawable.project_icon, R.color.green_dot, R.color.teal_circle));
        models.add(new NavigationCardModel("service", R.string.service, R.drawable.service_icon, R.color.purple_200, R.color.purple_circle));
        models.add(new NavigationCardModel("courses", R.string.courses, R.drawable.courses_icon, R.color.outline_blue, R.color.blue_circle));
        models.add(new NavigationCardModel("github", R.string.github, R.drawable.github, R.color.red_medium, R.color.reds_circle));
        navCard.setAdapter(new NavigationCardAdapter(this::openNavigationPage, models, this));
    }

    private void openNavigationPage(String id) {

        Intent intent;

        switch (id) {

            case "hire_me":
                intent = new Intent(this, HireMeActivity.class);
                break;

            case "project":
                intent = new Intent(this, ProjectsLibActivity.class);
                break;

            case "service":
                openServiceFragment();
                return;

            case "courses":
                intent = new Intent(this, CourseslIBActivity.class);
                break;
            case "github":
                OpenPopupSheet();
                return;
            default:
                return;
        }

        startActivity(intent);
    }

    private void OpenPopupSheet() {
    }

    private void openServiceFragment() {
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(
                        android.R.id.content,
                        new ServicesFragment(),
                        "SERVICE_FRAGMENT"
                )
                .addToBackStack("service")
                .commit();
    }
    private void setupNotifications() {
        firebaseAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();
    }
    private void findID() {
        hireBtn = findViewById(R.id.hire_btn);
        projectBtn = findViewById(R.id.work_btn);
        navCard = findViewById(R.id.navigation_card_rec);
        navBar = findViewById(R.id.homeNav);
        projectMBtn = findViewById(R.id.go_to_project_btn);
        projectRec = findViewById(R.id.new_project_rec);
        backMain = findViewById(R.id.back_search_activity_btn);
        searchIcon = findViewById(R.id.search_icon);
        mainLayout = findViewById(R.id.main_layout_home);
        searchLayout = findViewById(R.id.main_search);
        searchInput = findViewById(R.id.search_text_home);
        notifIcon = findViewById(R.id.notif_bell);
    }
}