package com.melikash98.mpa;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.applandeo.materialcalendarview.CalendarDay;
import com.applandeo.materialcalendarview.CalendarView;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.Transaction;
import com.melikash98.mpa.Class.TimeSlotsView;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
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

    private ConstraintLayout back, calenderPage, finallyPage;
    private AppCompatButton[] btn;
    private final int[] minutes = {15, 30, 60};
    private int selectedIndex = 0;
    private String min, date, time;
    private boolean saving;
    private CalendarView calendar;
    private TextView dateCalender, dateCall, timeCall;
    private TimeSlotsView timeSlots;
    private AppCompatButton setBtn;
    private ConstraintLayout sectionCard;
    private ConstraintLayout bannerIcon;
    private ConstraintLayout titleSection;
    private ConstraintLayout dateCard;
    private ConstraintLayout videoCard;
    private ConstraintLayout personCard;
    private AppCompatButton addToButton;
    private AppCompatButton addNewButton;
    private TextView cancelButton;
    private String pendingBookingId;
    private DatabaseReference pendingBookingRef;
    private FirebaseUser user;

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
        user = FirebaseAuth.getInstance().getCurrentUser();
        back.setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());
        setBtn.setOnClickListener(v -> {
            savePendingBooking(user);
        });
        addToButton.setOnClickListener(v -> {
            confirmBooking();
        });
        addNewButton.setOnClickListener(v -> {
            showCalendarPage();
        });
        cancelButton.setOnClickListener(v -> {
            cancelPendingBooking();
        });
        timeSlots.setOnTimeSelectedListener(selected -> {
            time = selected;
            updateSetButton();
        });

        setupCalendar();
        setupDurationButtons();
        updateSetButton();
    }

    private void savePendingBooking(FirebaseUser user) {
        if (saving || TextUtils.isEmpty(date) || TextUtils.isEmpty(time) || TextUtils.isEmpty(min)) {
            return;
        }
        if (user == null) {
            Toast.makeText(requireContext(), "Please sign in first", Toast.LENGTH_SHORT).show();
            return;
        }
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference();
        boolean isNew = TextUtils.isEmpty(pendingBookingId);
        if (isNew) {
            pendingBookingId = reference.child("portfolioApp/pendingCallBookings").child(user.getUid()).push().getKey();
        }
        if (TextUtils.isEmpty(pendingBookingId)) {
            Toast.makeText(requireContext(), "Could not create booking ID", Toast.LENGTH_SHORT).show();
            return;
        }

        pendingBookingRef = reference.child("portfolioApp/pendingCallBookings").child(user.getUid()).child(pendingBookingId);
        Map<String, Object> map = new HashMap<>();
        map.put("id", pendingBookingId);
        map.put("uid", user.getUid());
        map.put("email", user.getEmail());
        map.put("date", date);
        map.put("start", time);
        map.put("duration", minutes[selectedIndex]);
        map.put("timezone", "Asia/Qatar");
        map.put("status", "pending");
        map.put("updatedAt", ServerValue.TIMESTAMP);
        if (isNew) {
            map.put("createdAt", ServerValue.TIMESTAMP);
        }
        saving = true;
        updateSetButton();
        pendingBookingRef.updateChildren(map).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                saving = false;
                updateSetButton();
                if (task.isSuccessful()) {
                    confirmBooking();
                    updateConfirmationUI();
                    showConfirmationPage();

                } else {
                    Log.e(TAG, "Pending booking failed", task.getException());

                    Toast.makeText(requireContext(), "Could not save temporary booking", Toast.LENGTH_LONG).show();
                }
            }
        });

    }

    private void showConfirmationPage() {
        addToButton.setEnabled(true);
        addNewButton.setEnabled(true);
        cancelButton.setEnabled(true);
        calenderPage.setVisibility(View.GONE);
        finallyPage.setVisibility(View.VISIBLE);

        resetConfirmationAnimation();

        finallyPage.post(() -> {
            addToButton.setEnabled(true);
            addNewButton.setEnabled(true);
            cancelButton.setEnabled(true);
            bannerIcon.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(400)
                    .setInterpolator(new OvershootInterpolator(1.2f))
                    .start();

            View icon = bannerIcon.findViewById(
                    R.id.icon_meet_banner
            );

            if (icon != null) {
                icon.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setStartDelay(100)
                        .setDuration(350)
                        .setInterpolator(new OvershootInterpolator())
                        .start();
            }
            animateItem(titleSection, 150, 300, -15);
            animateItem(sectionCard, 250, 400, 0);
            animateItem(dateCard, 450, 300, -25);
            animateItem(videoCard, 570, 300, -25);
            animateItem(personCard, 690, 300, -25);
            animateItem(addToButton, 820, 300, 18);
            animateItem(addNewButton, 910, 300, 18);
            animateItem(cancelButton, 1000, 300, 18);
        });
    }

    private void animateItem(View view, long delay, long duration, float translationY) {
        if (view == null) return;
        view.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(duration)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void resetConfirmationAnimation() {
        prepareView(bannerIcon, 0.4f, 0f, 0);
        View icon = bannerIcon.findViewById(
                R.id.icon_meet_banner
        );
        if (icon != null) {
            prepareView(icon, 0.5f, 0f, 0);
        }
        prepareView(titleSection, 0.95f, 0f, -15);
        prepareView(sectionCard, 0.90f, 0f, 0);
        prepareView(dateCard, 0.95f, 0f, -25);
        prepareView(videoCard, 0.95f, 0f, -25);
        prepareView(personCard, 0.95f, 0f, -25);
        prepareView(addToButton, 0.95f, 0f, 18);
        prepareView(addNewButton, 0.95f, 0f, 18);
        prepareView(cancelButton, 0.95f, 0f, 18);
    }

    private void prepareView(View bannerIcon, float scale, float alpha, float translationY) {
        if (bannerIcon == null) return;
        bannerIcon.animate().cancel();
        bannerIcon.setScaleX(scale);
        bannerIcon.setScaleY(scale);
        bannerIcon.setAlpha(alpha);
        bannerIcon.setTranslationY(translationY);
    }

    private void showCalendarPage() {

        finallyPage.setVisibility(View.GONE);

        calenderPage.setVisibility(View.VISIBLE);

        updateSetButton();
    }

    private void updateConfirmationUI() {
        dateCall.setText(dateCalender.getText());
        String[] parts = time.split(":");
        int startMinutes = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
        int endMinutes = startMinutes + minutes[selectedIndex];
        String endTime = String.format(Locale.US, "%02d:%02d", (endMinutes / 60) % 24, endMinutes % 60);
        timeCall.setText(time + " - " + endTime);
    }

    private void updateSetButton() {
        boolean ready = !TextUtils.isEmpty(min)
                && !TextUtils.isEmpty(date)
                && !TextUtils.isEmpty(time);

        setBtn.setBackgroundResource(ready ? R.drawable.bg_gold_btn : R.drawable.bg_status);
        setBtn.setEnabled(ready && !saving);
    }


    private void setupDurationButtons() {
        for (int i = 0; i < btn.length; i++) {
            final int index = i;
            btn[i].setOnClickListener(v -> selectDuration(index));
        }
        selectDuration(selectedIndex);
    }

    private List<String> getTimeBlocks(String start, int duration) {
        List<String> blocks = new ArrayList<>();
        String[] parts = start.split(":");
        int from = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
        for (int m = from; m < from + duration; m += 15) {
            blocks.add(String.format(Locale.US, "%02d:%02d", (m / 60) % 24, m % 60));
        }
        return blocks;
    }

    private void confirmBooking() {
        Log.e(TAG, "1) CONFIRM saving=" + saving + " id=" + pendingBookingId);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (saving || pendingBookingId == null || pendingBookingRef == null || user == null) {
            Toast.makeText(requireContext(), "Stopped: saving=" + saving
                    + " id=" + pendingBookingId, Toast.LENGTH_LONG).show();
            return;
        }
        String uid = user.getUid();
        String id = pendingBookingId;
        String bookingDate = date;
        String start = time;
        int duration = minutes[selectedIndex];
        List<String> blocks = getTimeBlocks(start, duration);
        DatabaseReference root = FirebaseDatabase.getInstance().getReference();
        DatabaseReference availabilityRef = root.child("portfolioApp/availability").child(bookingDate);
        saving = true;
        addToButton.setEnabled(false);
        addNewButton.setEnabled(false);
        cancelButton.setEnabled(false);
        timeSlots.startSaving();
        Toast.makeText(requireContext(), "Saving...", Toast.LENGTH_SHORT).show();

        availabilityRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                for (String block : blocks) {
                    if (currentData.child(block).getValue() != null) return Transaction.abort();
                }
                for (String block : blocks) currentData.child(block).setValue(id);
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed, @NonNull DataSnapshot snapshot) {
                Log.e(TAG, "2) committed=" + committed + " error=" + error);
                if (error != null || !committed) {
                    saving = false;
                    if (!isAdded() || getView() == null) return;
                    timeSlots.finishSaving(false);
                    addToButton.setEnabled(true);
                    addNewButton.setEnabled(true);
                    cancelButton.setEnabled(true);
                    String reason = error != null ? error.getMessage() : "Time already taken";
                    Toast.makeText(requireContext(), reason, Toast.LENGTH_LONG).show();
                    timeSlots.show(date, duration);
                    return;
                }
                writeFinalBooking(root, availabilityRef, uid, id, bookingDate, start, duration, blocks);
            }
        });
    }


    private void writeFinalBooking(DatabaseReference root, DatabaseReference availabilityRef, String uid, String id, String bookingDate, String start, int duration, List<String> blocks) {
        Map<String, Object> booking = new HashMap<>();
        booking.put("id", id);
        booking.put("date", bookingDate);
        booking.put("start", start);
        booking.put("duration", duration);
        booking.put("timezone", "Asia/Qatar");
        booking.put("status", "booked");
        booking.put("createdAt", ServerValue.TIMESTAMP);
        Map<String, Object> updates = new HashMap<>();
        String globalPath = "portfolioApp/callBookings/" + id;
        String userPath = "usersMAP/" + uid + "/callBookings/" + id;
        String pendingPath = "portfolioApp/pendingCallBookings/" + uid + "/" + id;
        updates.put(globalPath, booking);
        updates.put(userPath, booking);
        updates.put(pendingPath, null);
        Log.d(TAG, "Final booking started");
        Log.d(TAG, "Booking ID: " + id);
        Log.d(TAG, "User path: " + userPath);
        Log.d(TAG, "Global path: " + globalPath);
        root.updateChildren(updates)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Exception exception = task.getException();
                        Log.e(TAG, "Final booking update failed", exception);
                        if (exception != null) {
                            Log.e(TAG, "Firebase error: " + exception.getMessage());
                        }
                        releaseAvailability(availabilityRef, id, blocks);
                        return;
                    }
                    pendingBookingId = null;
                    pendingBookingRef = null;
                    if (!isAdded() || getView() == null) {
                        return;
                    }
                    saving = false;
                    updateConfirmationUI();
                    showConfirmationPage();
                    timeSlots.finishSaving(true);
                    Toast.makeText(requireContext(), "Booking confirmed", Toast.LENGTH_LONG).show();
                    Log.d(TAG, "Booking successfully saved: " + id);
                });
    }

    private void releaseAvailability(DatabaseReference ref, String bookingId, List<String> blocks) {
        ref.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                for (String block : blocks) {
                    String currentBookingId = currentData.child(block).getValue(String.class);
                    if (bookingId.equals(currentBookingId)) {
                        currentData.child(block).setValue(null);
                    }
                }
                return Transaction.success(currentData);
            }
            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed, @NonNull DataSnapshot snapshot) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                saving = false;
                timeSlots.finishSaving(false);
                addToButton.setEnabled(true);
                addNewButton.setEnabled(true);
                cancelButton.setEnabled(true);
                Toast.makeText(requireContext(), "Booking was not saved", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void cancelPendingBooking() {
        if (saving) return;
        if (pendingBookingRef == null) {
            resetSelection();
            showCalendarPage();
            return;
        }
        saving = true;
        cancelButton.setEnabled(false);
        addNewButton.setEnabled(false);
        addToButton.setEnabled(false);
        pendingBookingRef.removeValue()
                .addOnCompleteListener(task -> {
                    if (!isAdded() || getView() == null) return;
                    saving = false;
                    if (task.isSuccessful()) {
                        pendingBookingId = null;
                        pendingBookingRef = null;
                        resetSelection();
                        showCalendarPage();
                        Toast.makeText(requireContext(), "Temporary booking cancelled", Toast.LENGTH_SHORT).show();
                    } else {
                        cancelButton.setEnabled(true);
                        addNewButton.setEnabled(true);
                        addToButton.setEnabled(true);
                        Toast.makeText(requireContext(), "Could not cancel booking", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void resetSelection() {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        SimpleDateFormat saveFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat displayFormat = new SimpleDateFormat("EEEE, MMM d", Locale.US);
        date = saveFormat.format(today.getTime());
        dateCalender.setText(displayFormat.format(today.getTime()));
        calendar.setDate(today.getTime());
        time = null;
        selectDuration(0);
        updateSetButton();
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
        time = null;
        updateSetButton();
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
            time = null;
            updateSetButton();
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
        calenderPage = view.findViewById(R.id.calender_page);
        finallyPage = view.findViewById(R.id.finally_page);
        timeCall = view.findViewById(R.id.time_text);
        dateCall = view.findViewById(R.id.date_text);
        bannerIcon = view.findViewById(R.id.bg_icon_banner);

        titleSection = view.findViewById(
                R.id.section_text_titte_banner
        );

        sectionCard = view.findViewById(R.id.section_card);
        dateCard = view.findViewById(R.id.dateCard);
        videoCard = view.findViewById(R.id.vedioCard);
        personCard = view.findViewById(R.id.personCard);
        addToButton = view.findViewById(R.id.add_toBtn);
        addNewButton = view.findViewById(R.id.add_newBtn);
        cancelButton = view.findViewById(R.id.cancel_btn);
    }
}