package com.melikash98.mpa.Class;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.util.Log;
import android.widget.GridLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.melikash98.mpa.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TimeSlotsView extends GridLayout {

    public interface OnTimeSelectedListener {
        void onTimeSelected(@Nullable String time);
    }

    private static final String TAG = "TimeSlots";

    private static final int OPEN = 10 * 60;
    private static final int CLOSE = 19 * 60;

    private final List<int[]> bookings = new ArrayList<>();

    private DatabaseReference reference;
    private ValueEventListener valueListener;

    private OnTimeSelectedListener listener;

    private String date;

    private int duration;
    private int selectedStart = -1;

    private boolean loaded;

    public TimeSlotsView(
            Context context,
            @Nullable AttributeSet attrs
    ) {
        super(context, attrs);

        setOrientation(GridLayout.HORIZONTAL);
        setRowCount(2);
        setColumnCount(1);
    }

    public void setOnTimeSelectedListener(
            OnTimeSelectedListener listener
    ) {
        this.listener = listener;
    }

    public void show(
            @NonNull String newDate,
            int newDuration
    ) {

        stopListening();

        date = newDate;
        duration = newDuration;

        loaded = false;

        bookings.clear();

        select(-1);

        render();

        startListening();
    }

    private void startListening() {

        reference = FirebaseDatabase.getInstance()
                .getReference("bookings")
                .child(date);

        valueListener = new ValueEventListener() {

            @Override
            public void onDataChange(
                    @NonNull DataSnapshot snapshot
            ) {

                bookings.clear();

                for (DataSnapshot child : snapshot.getChildren()) {

                    String start = child.child("start")
                            .getValue(String.class);

                    Long length = child.child("duration")
                            .getValue(Long.class);

                    if (start == null || length == null) {
                        continue;
                    }

                    int from = toMinutes(start);

                    if (from >= 0) {
                        bookings.add(
                                new int[]{
                                        from,
                                        from + length.intValue()
                                }
                        );
                    }
                }

                loaded = true;

                if (selectedStart != -1 && isTaken(selectedStart)) {
                    select(-1);
                }

                render();
            }

            @Override
            public void onCancelled(
                    @NonNull DatabaseError error
            ) {

                Log.e(TAG, error.getMessage());

                Toast.makeText(
                        getContext(),
                        "Could not load times",
                        Toast.LENGTH_SHORT
                ).show();
            }
        };

        reference.addValueEventListener(valueListener);
    }

    private void stopListening() {

        if (reference != null && valueListener != null) {

            reference.removeEventListener(valueListener);

            valueListener = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {

        stopListening();

        super.onDetachedFromWindow();
    }

    // Two-row horizontal rendering
    private void render() {

        removeAllViews();

        if (duration <= 0) {
            return;
        }

        int totalSlots = (CLOSE - OPEN) / duration;

        int totalColumns = (totalSlots + 1) / 2;

        setRowCount(2);
        setColumnCount(Math.max(1, totalColumns));

        for (int i = 0; i < totalSlots; i++) {

            int start = OPEN + (i * duration);

            // Fill rows vertically, then continue horizontally.
            int row = i % 2;
            int column = i / 2;

            AppCompatButton button = createSlot(start);

            addView(
                    button,
                    slotParams(row, column)
            );
        }
    }

    private AppCompatButton createSlot(int start) {

        AppCompatButton button = new AppCompatButton(getContext());

        button.setText(format(start));

        button.setTextSize(15);

        button.setStateListAnimator(null);

        button.setPadding(0, 0, 0, 0);

        if (loaded && !isTaken(start)) {

            boolean chosen = start == selectedStart;

            button.setBackgroundResource(
                    R.drawable.bg_category_selector
            );

            button.setSelected(chosen);

            button.setTextColor(
                    ContextCompat.getColor(
                            getContext(),
                            chosen
                                    ? R.color.bg_color
                                    : R.color.white
                    )
            );

            button.setOnClickListener(v -> {

                select(start);

                render();
            });

        } else {

            GradientDrawable gray = new GradientDrawable();

            gray.setColor(
                    ContextCompat.getColor(
                            getContext(),
                            R.color.gray_main
                    )
            );

            gray.setCornerRadius(dp(20));

            button.setBackground(gray);

            button.setTextColor(Color.WHITE);

            button.setAlpha(0.4f);

            button.setEnabled(false);
        }

        return button;
    }

    private boolean isTaken(int start) {

        Calendar now = Calendar.getInstance();

        String today = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        ).format(now.getTime());

        int nowMinutes =
                now.get(Calendar.HOUR_OF_DAY) * 60
                        + now.get(Calendar.MINUTE);

        if (date.equals(today) && start <= nowMinutes) {
            return true;
        }

        for (int[] booking : bookings) {

            if (start < booking[1]
                    && booking[0] < start + duration) {

                return true;
            }
        }

        return false;
    }

    private void select(int start) {

        selectedStart = start;

        if (listener != null) {

            listener.onTimeSelected(
                    start == -1 ? null : format(start)
            );
        }
    }

    private static String format(int minutes) {

        return String.format(
                Locale.US,
                "%02d:%02d",
                minutes / 60,
                minutes % 60
        );
    }

    private static int toMinutes(String text) {

        try {

            String[] parts = text.split(":");

            return Integer.parseInt(parts[0].trim()) * 60
                    + Integer.parseInt(parts[1].trim());

        } catch (RuntimeException e) {

            return -1;
        }
    }

    // Fixed button width for horizontal scrolling
    private LayoutParams slotParams(int row, int column) {

        LayoutParams params = new LayoutParams(
                spec(row),
                spec(column)
        );

        params.width = dp(100);
        params.height = dp(42);

        params.setMargins(
                dp(4),
                dp(4),
                dp(4),
                dp(4)
        );

        return params;
    }

    private int dp(int value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }
}
