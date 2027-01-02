package com.melikash98.mpa;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.applandeo.materialcalendarview.CalendarDay;
import com.applandeo.materialcalendarview.CalendarView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.melikash98.mpa.Class.TimeSlotsView;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SetMeetBookFragment extends Fragment {
    private static final String TAG = "SetMeetBook";

    private ConstraintLayout back,calenderPage,finallyPage;
    private AppCompatButton[] btn;
    private final int[] minutes = {15, 30, 60};
    private int selectedIndex = 0;
    private String min, date, time;
    private boolean saving;
    private CalendarView calendar;
    private TextView dateCalender,dateCall,timeCall;
    private TimeSlotsView timeSlots;
    private AppCompatButton setBtn;

    public SetMeetBookFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_set_meet_book, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        findID(view);
        saving = false;
        time = null;

        back.setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());
        setBtn.setOnClickListener(v -> saveMeeting());

        timeSlots.setOnTimeSelectedListener(selected -> {
            time = selected;
            updateSetButton();
        });

        setupCalendar();
        setupDurationButtons();
        updateSetButton();
    }

    private void updateSetButton() {
        boolean ready = !TextUtils.isEmpty(min)
                && !TextUtils.isEmpty(date)
                && !TextUtils.isEmpty(time);

        setBtn.setBackgroundResource(ready ? R.drawable.bg_gold_btn : R.drawable.bg_status);
        setBtn.setEnabled(ready && !saving);
    }

    private void saveMeeting() {
        if (TextUtils.isEmpty(date) || TextUtils.isEmpty(time)) return;

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(requireContext(), "Please sign in first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Local copies: the fields change as soon as the slot turns gray
        String uid = user.getUid();
        String day = date;
        String start = time;
        int duration = minutes[selectedIndex];

        DatabaseReference root = FirebaseDatabase.getInstance().getReference();
        String id = root.child("portfolioApp/callBookings").push().getKey();

        Map<String, Object> booking = new HashMap<>();
        booking.put("id", id);
        booking.put("uid", uid);
        booking.put("email", user.getEmail());
        booking.put("date", day);
        booking.put("start", start);
        booking.put("duration", duration);
        booking.put("timezone", "Asia/Qatar");
        booking.put("status", "booked");
        booking.put("createdAt", ServerValue.TIMESTAMP);

        Map<String, Object> updates = new HashMap<>();
        updates.put("portfolioApp/callBookings/" + id, booking);
        updates.put("usersMAP/" + uid + "/callBookings/" + id, booking);

        // Lock every 15-minute block that this meeting covers
        String[] parts = start.split(":");
        int from = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
        for (int m = from; m < from + duration; m += 15) {
            String block = String.format(Locale.US, "%02d:%02d", m / 60, m % 60);
            updates.put("portfolioApp/availability/" + day + "/" + block, uid);
        }

        saving = true;
        timeSlots.startSaving();
        updateSetButton();

        // All paths are written together, or none of them
        root.updateChildren(updates).addOnCompleteListener(task -> {
            saving = false;
            if (!isAdded() || getView() == null) return;
            timeSlots.finishSaving(task.isSuccessful());
            updateSetButton();

            if (task.isSuccessful()) {
                Toast.makeText(requireContext(), "Booked: " + day + " " + start,
                        Toast.LENGTH_LONG).show();
            } else {
                Log.e(TAG, "Booking failed", task.getException());
                Toast.makeText(requireContext(), "Not saved, please try again",
                        Toast.LENGTH_LONG).show();
            }
        });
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
        showTimes();
    }

    private void showTimes() {
        timeSlots.show(date, minutes[selectedIndex]);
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
        setBtn = view.findViewById(R.id.setBooking);
        calenderPage= view.findViewById(R.id.calender_page);
        finallyPage=view.findViewById(R.id.finally_page);
        timeCall=view.findViewById(R.id.time_text);
        dateCall =view.findViewById(R.id.date_text);
    }
}