package com.melikash98.mpa;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.applandeo.materialcalendarview.CalendarDay;
import com.applandeo.materialcalendarview.CalendarView;
import com.melikash98.mpa.Class.TimeSlotsView;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class SetMeetBookFragment extends Fragment {
    private ConstraintLayout back;
    private AppCompatButton[] btn;
    private final int[] minutes = {15, 30, 60};
    private int selectedIndex = -1;
    private String min, date, time;
    private static final String TAG = "SetMeetBook";
    private CalendarView calendar;
    private TextView dateCalender;
    private TimeSlotsView timeSlots;
    public SetMeetBookFragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_set_meet_book, container, false);
    }

    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        findID(view);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requireActivity().getOnBackPressedDispatcher().onBackPressed();
            }
        });
        setupTimeButtons();
        setupCalendar();
        timeSlots.setOnTimeSelectedListener(selected -> time = selected);
        setupDurationButtons();
    }
    private void setupDurationButtons() {
        for (int i = 0; i < btn.length; i++) {
            final int index = i;
            btn[i].setOnClickListener(v -> selectDuration(index));
        }
        selectDuration(selectedIndex);
    }

    private void selectDuration(int index) {
        selectedIndex = index;
        for (int i = 0; i < btn.length; i++) {
            boolean chosen = i == index;
            btn[i].setSelected(chosen);
            btn[i].setTextColor(ContextCompat.getColor(requireContext(),
                    chosen ? R.color.bg_color : R.color.white));
        }
        min = btn[index].getText().toString();
        Log.d(TAG, "Selected time: " + min);
        showTimes();
    }

    private void showTimes() {
        timeSlots.show(date, minutes[selectedIndex]);
    }
    private void setupTimeButtons() {
        for (int i = 0; i < btn.length; i++) {
            final int index = i;
            btn[i].setOnClickListener(v -> selectTime(index));
        }
        selectTime(selectedIndex);
    }

    private void selectTime(int index) {
        selectedIndex = index;
        for (int i = 0; i < btn.length; i++) {
            btn[i].setSelected(i == index);
        }
        if (index == -1) return;

        min = btn[index].getText().toString();
        Log.d(TAG, "Selected time: " + min);
    }

    private void setupCalendar() {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        calendar.setMinimumDate(today);

        List<CalendarDay> availableDays = new ArrayList<>();
        for (int i = 0; i < 365; i++) {
            Calendar day = (Calendar) today.clone();
            day.add(Calendar.DAY_OF_MONTH, i);

            CalendarDay item = new CalendarDay(day);
            item.setSelectedBackgroundResource(R.drawable.bg_gold_btn);
            item.setSelectedLabelColor(R.color.bg_color);
            availableDays.add(item);
        }
        calendar.setCalendarDays(availableDays);

        SimpleDateFormat saveFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat showFormat = new SimpleDateFormat("EEEE, MMM d", Locale.US);

        date = saveFormat.format(today.getTime());
        dateCalender.setText(showFormat.format(today.getTime()));

        calendar.setOnCalendarDayClickListener(calendarDay -> {
            Calendar clicked = calendarDay.getCalendar();
            if (clicked.before(today)) return;
            if (clicked.get(Calendar.MONTH) != calendar.getCurrentPageDate().get(Calendar.MONTH)) {
                calendar.setDate(clicked.getTime());
            }
            date = saveFormat.format(clicked.getTime());
            dateCalender.setText(showFormat.format(clicked.getTime()));
            Log.d(TAG, "Selected date: " + date);
            showTimes();
        });
    }

    private void findID(View view) {
        back = view.findViewById(R.id.back_book_activity);
        btn = new AppCompatButton[]{
                view.findViewById(R.id.btn_time_one),
                view.findViewById(R.id.btn_time_two),
                view.findViewById(R.id.btn_time_three)

        };
        calendar = view.findViewById(R.id.calendarBook);
        dateCalender = view.findViewById(R.id.date_calender);
        timeSlots = view.findViewById(R.id.section_clock);
    }
}