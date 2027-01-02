package com.melikash98.mpa;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.applandeo.materialcalendarview.CalendarDay;
import com.applandeo.materialcalendarview.CalendarView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.Transaction;
import com.melikash98.mpa.Class.PendingBookingStore;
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public class SetMeetBookFragment extends Fragment {
    private static final String TAG = "SetMeetBook";

    private static final String PENDING = "portfolioApp/pendingCallBookings";
    private static final String BOOKINGS = "portfolioApp/callBookings";
    private static final String AVAILABILITY = "portfolioApp/availability";
    private static final String USERS = "usersMAP";
    private static final String TIMEZONE = "Asia/Qatar";
    private static final float ANIMATION_SPEED = 1.6f;

    private final int[] minutes = {15, 30, 60};

    private ConstraintLayout back, calenderPage, finallyPage;
    private ConstraintLayout sectionCard, bannerIcon, titleSection, dateCard, videoCard, personCard;
    private AppCompatButton[] btn;
    private AppCompatButton setBtn, addToButton, addNewButton;
    private TextView dateCalender, dateCall, timeCall, cancelButton;
    private CalendarView calendar;
    private TimeSlotsView timeSlots;
    private View loading;

    private PendingBookingStore store;
    private int selectedIndex = 0;
    private String date, time;
    private boolean busy;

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
        busy = false;
        time = null;
        store = new PendingBookingStore(requireContext());

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        Log.d(TAG, "SCREEN opened, uid=" + (user == null ? "null" : user.getUid()));

        if (user != null && store.getUid() != null && !store.getUid().equals(user.getUid())) {
            Log.w(TAG, "LOCAL data belongs to another uid, clearing");
            store.clearAll();
        }

        back.setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());
        setBtn.setOnClickListener(v -> savePendingBooking());
        addToButton.setOnClickListener(v -> editBooking());
        addNewButton.setOnClickListener(v -> confirmBooking());
        cancelButton.setOnClickListener(v -> cancelBooking());
        timeSlots.setOnTimeSelectedListener(selected -> {
            time = selected;
            Log.d(TAG, "SELECT time=" + selected);
            updateSetButton();
        });

        setupCalendar();
        setupDurationButtons();
        updateSetButton();
        restorePendingBooking();
    }

    private void savePendingBooking() {
        if (busy || TextUtils.isEmpty(date) || TextUtils.isEmpty(time)) {
            Log.w(TAG, "STEP1 ignored: busy=" + busy + " date=" + date + " time=" + time);
            return;
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Log.e(TAG, "STEP1 no signed-in user");
            toast("Please sign in first");
            return;
        }
        int duration = minutes[selectedIndex];
        if (hasStarted(date, time)) {
            Log.w(TAG, "STEP1 time already passed: " + date + " " + time);
            toast("This time has passed");
            timeSlots.show(date, duration);
            return;
        }

        boolean isNew = TextUtils.isEmpty(store.getId());
        String id = isNew ? root().child(PENDING).push().getKey() : store.getId();
        if (TextUtils.isEmpty(id)) {
            Log.e(TAG, "STEP1 could not create booking id");
            toast("Could not create booking ID");
            return;
        }

        store.save(id, user.getUid(), date, time, duration);
        Log.d(TAG, "STEP1 saved on phone: id=" + id + " " + date + " " + time + " " + duration + "min");

        Map<String, Object> map = bookingMap(user, id, date, time, duration, "pending");
        map.put("updatedAt", ServerValue.TIMESTAMP);
        if (isNew) map.put("createdAt", ServerValue.TIMESTAMP);

        setBusy(true);
        updateSetButton();
        Log.d(TAG, "STEP1 " + (isNew ? "creating " : "updating ") + PENDING + "/" + id);
        root().child(PENDING).child(id).updateChildren(map).addOnCompleteListener(task -> {
            setBusy(false);
            if (!task.isSuccessful()) {
                Log.e(TAG, "STEP1 FAILED", task.getException());
                if (isNew) store.clearAll();
                else store.clearData();
                if (!isAlive()) return;
                updateSetButton();
                toast("Could not save temporary booking");
                return;
            }
            Log.d(TAG, "STEP1 OK");
            if (!isAlive()) return;
            updateSetButton();
            showConfirmationPage();
        });
    }

    private void editBooking() {
        if (busy) return;
        releaseSavedSlots();
        store.clearData();
        Log.d(TAG, "EDIT local details cleared, id kept=" + store.getId());
        showCalendarPage();
    }

    private void confirmBooking() {
        if (busy) return;
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || !store.hasData()) {
            Log.e(TAG, "STEP2 nothing to confirm, user=" + (user != null));
            toast("Please choose the time again");
            showCalendarPage();
            return;
        }

        String uid = user.getUid();
        String id = store.getId();
        String bookingDate = store.getDate();
        String start = store.getStart();
        int duration = store.getDuration();

        if (hasStarted(bookingDate, start)) {
            Log.w(TAG, "STEP2 time already passed: " + bookingDate + " " + start);
            toast("This time has passed, choose another");
            store.clearData();
            showCalendarPage();
            timeSlots.show(date, minutes[selectedIndex]);
            return;
        }

        List<String> blocks = getTimeBlocks(start, duration);
        setBusy(true);
        setConfirmationButtonsEnabled(false);
        Log.d(TAG, "STEP2 locking " + blocks + " on " + bookingDate);

        root().child(AVAILABILITY).child(bookingDate).runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData data) {
                for (String block : blocks) {
                    Object owner = data.child(block).getValue();

                    if (owner != null && !id.equals(owner)) return Transaction.abort();
                }
                for (String block : blocks) data.child(block).setValue(id);
                return Transaction.success(data);
            }

            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed,
                                   @Nullable DataSnapshot snapshot) {
                Log.d(TAG, "STEP2 lock committed=" + committed + " error=" + error);
                if (error == null && committed) {
                    writeFinalBooking(user, id, bookingDate, start, duration, blocks);
                    return;
                }
                setBusy(false);
                if (!isAlive()) return;
                setConfirmationButtonsEnabled(true);
                if (error != null) {
                    toast("Could not confirm: " + error.getMessage());
                    return;
                }
                toast("Time already taken, choose another");
                store.clearData();
                showCalendarPage();
                timeSlots.show(date, minutes[selectedIndex]);
            }
        });
    }

    private void writeFinalBooking(FirebaseUser user, String id, String bookingDate,
                                   String start, int duration, List<String> blocks) {
        String uid = user.getUid();
        Map<String, Object> booking = bookingMap(user, id, bookingDate, start, duration, "booked");
        booking.put("createdAt", ServerValue.TIMESTAMP);

        Map<String, Object> updates = new HashMap<>();
        updates.put(BOOKINGS + "/" + id, booking);
        updates.put(USERS + "/" + uid + "/callBookings/" + id, booking);
        updates.put(PENDING + "/" + id, null);

        Log.d(TAG, "STEP3 writing " + BOOKINGS + "/" + id);
        Log.d(TAG, "STEP3 writing " + USERS + "/" + uid + "/callBookings/" + id);
        Log.d(TAG, "STEP3 deleting " + PENDING + "/" + id);

        root().updateChildren(updates).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Log.e(TAG, "STEP3 FAILED", task.getException());
                releaseSlots(bookingDate, id, blocks);
                setBusy(false);
                if (!isAlive()) return;
                setConfirmationButtonsEnabled(true);
                toast("Booking was not saved, try again");
                return;
            }
            Log.d(TAG, "STEP3 OK, booking confirmed: " + id);
            store.clearAll();
            Log.d(TAG, "STEP3 local data cleared");
            if (!isAlive()) return;
            toast("Booking confirmed");
            openHireMe();
        });
    }

    private void releaseSlots(String bookingDate, String id, List<String> blocks) {
        root().child(AVAILABILITY).child(bookingDate).runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData data) {
                for (String block : blocks) {
                    if (id.equals(data.child(block).getValue())) data.child(block).setValue(null);
                }
                return Transaction.success(data);
            }

            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed,
                                   @Nullable DataSnapshot snapshot) {
                Log.d(TAG, "RELEASE " + bookingDate + " " + blocks + " error=" + error);
            }
        });
    }

    private void releaseSavedSlots() {
        if (!store.hasData()) return;
        releaseSlots(store.getDate(), store.getId(),
                getTimeBlocks(store.getStart(), store.getDuration()));
    }

    private void cancelBooking() {
        if (busy) return;
        String id = store.getId();
        if (TextUtils.isEmpty(id)) {
            Log.d(TAG, "CANCEL nothing saved");
            store.clearAll();
            openHireMe();
            return;
        }
        setBusy(true);
        setConfirmationButtonsEnabled(false);
        Log.d(TAG, "CANCEL deleting " + PENDING + "/" + id);
        root().child(PENDING).child(id).removeValue().addOnCompleteListener(task -> {
            setBusy(false);
            if (!task.isSuccessful()) {
                Log.e(TAG, "CANCEL FAILED", task.getException());
                if (!isAlive()) return;
                setConfirmationButtonsEnabled(true);
                toast("Could not cancel booking");
                return;
            }
            releaseSavedSlots();
            store.clearAll();
            Log.d(TAG, "CANCEL OK, database and phone cleared");
            if (!isAlive()) return;
            toast("Temporary booking cancelled");
            openHireMe();
        });
    }

    private void restorePendingBooking() {
        if (!store.hasData()) return;

        String savedDate = store.getDate();
        if (hasStarted(savedDate, store.getStart())) {
            Log.w(TAG, "RESTORE saved time has passed, deleting");
            root().child(PENDING).child(store.getId()).removeValue();
            store.clearAll();
            return;
        }

        Log.d(TAG, "RESTORE " + savedDate + " " + store.getStart());
        date = savedDate;
        dateCalender.setText(displayDate(savedDate));
        Date parsed = parseDate(savedDate);
        if (parsed != null) {
            try {
                calendar.setDate(parsed);
            } catch (Exception e) {
                Log.w(TAG, "RESTORE calendar date", e);
            }
        }
        int index = 0;
        for (int i = 0; i < minutes.length; i++) {
            if (minutes[i] == store.getDuration()) index = i;
        }
        selectDuration(index);
        showConfirmationPage();

        setBusy(true);
        setConfirmationButtonsEnabled(false);
        root().child(BOOKINGS).child(store.getId()).get().addOnCompleteListener(task -> {
            setBusy(false);
            boolean booked = task.isSuccessful() && task.getResult().exists();
            if (booked) {
                Log.d(TAG, "RESTORE already booked, clearing phone");
                store.clearAll();
            }
            if (!isAlive()) return;
            if (booked) {
                showCalendarPage();
                showTimes();
            } else {
                setConfirmationButtonsEnabled(true);
            }
        });
    }

    private void showConfirmationPage() {
        String start = store.getStart();
        int end = toMinutes(start) + store.getDuration();
        dateCall.setText(displayDate(store.getDate()));
        timeCall.setText(start + " - " + formatTime(end));
        Log.d(TAG, "PAGE confirmation: " + dateCall.getText() + ", " + timeCall.getText());

        setConfirmationButtonsEnabled(true);
        calenderPage.setVisibility(View.GONE);
        finallyPage.setVisibility(View.VISIBLE);
        resetConfirmationAnimation();

        finallyPage.post(() -> {
            bannerIcon.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(slow(400))
                    .setInterpolator(new OvershootInterpolator(1.2f))
                    .start();

            View icon = bannerIcon.findViewById(R.id.icon_meet_banner);
            if (icon != null) {
                icon.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setStartDelay(slow(100))
                        .setDuration(slow(350))
                        .setInterpolator(new OvershootInterpolator())
                        .start();
            }
            animateItem(titleSection, 150, 300);
            animateItem(sectionCard, 250, 400);
            animateItem(dateCard, 450, 300);
            animateItem(videoCard, 570, 300);
            animateItem(personCard, 690, 300);
            animateItem(addToButton, 820, 300);
            animateItem(addNewButton, 910, 300);
            animateItem(cancelButton, 1000, 300);
        });
    }

    private void showCalendarPage() {
        Log.d(TAG, "PAGE calendar");
        finallyPage.setVisibility(View.GONE);
        calenderPage.setVisibility(View.VISIBLE);
        updateSetButton();
    }

    private void animateItem(View view, long delay, long duration) {
        if (view == null) return;
        view.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setStartDelay(slow(delay))
                .setDuration(slow(duration))
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private static long slow(long millis) {
        return (long) (millis * ANIMATION_SPEED);
    }

    private void resetConfirmationAnimation() {
        prepareView(bannerIcon, 0.4f, 0);
        prepareView(bannerIcon.findViewById(R.id.icon_meet_banner), 0.5f, 0);
        prepareView(titleSection, 0.95f, -15);
        prepareView(sectionCard, 0.90f, 0);
        prepareView(dateCard, 0.95f, -25);
        prepareView(videoCard, 0.95f, -25);
        prepareView(personCard, 0.95f, -25);
        prepareView(addToButton, 0.95f, 18);
        prepareView(addNewButton, 0.95f, 18);
        prepareView(cancelButton, 0.95f, 18);
    }

    private void prepareView(View view, float scale, float translationY) {
        if (view == null) return;
        view.animate().cancel();
        view.setScaleX(scale);
        view.setScaleY(scale);
        view.setAlpha(0f);
        view.setTranslationY(translationY);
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

        date = dayFormat().format(today.getTime());
        dateCalender.setText(displayDate(date));

        calendar.setOnCalendarDayClickListener(calendarDay -> {
            Calendar clicked = calendarDay.getCalendar();
            if (clicked.before(today)) return;
            if (clicked.get(Calendar.MONTH) != calendar.getCurrentPageDate().get(Calendar.MONTH)) {
                calendar.setDate(clicked.getTime());
            }
            date = dayFormat().format(clicked.getTime());
            dateCalender.setText(displayDate(date));
            Log.d(TAG, "SELECT date=" + date);
            time = null;
            updateSetButton();
            showTimes();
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
        Log.d(TAG, "SELECT duration=" + minutes[index]);
        time = null;
        updateSetButton();
        showTimes();
    }

    private void showTimes() {
        timeSlots.show(date, minutes[selectedIndex]);
    }

    private void updateSetButton() {
        boolean ready = !TextUtils.isEmpty(date) && !TextUtils.isEmpty(time);
        setBtn.setBackgroundResource(ready ? R.drawable.bg_gold_btn : R.drawable.bg_status);
        setBtn.setEnabled(ready && !busy);
    }

    private void setBusy(boolean value) {
        busy = value;
        loading.setVisibility(value ? View.VISIBLE : View.GONE);
    }

    private void setConfirmationButtonsEnabled(boolean enabled) {
        addToButton.setEnabled(enabled);
        addNewButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);
    }

    private Map<String, Object> bookingMap(FirebaseUser user, String id, String bookingDate,
                                           String start, int duration, String status) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("uid", user.getUid());
        map.put("email", user.getEmail() == null ? "" : user.getEmail());
        map.put("date", bookingDate);
        map.put("start", start);
        map.put("duration", duration);
        map.put("timezone", TIMEZONE);
        map.put("status", status);
        return map;
    }

    private static DatabaseReference root() {
        return FirebaseDatabase.getInstance().getReference();
    }

    private boolean isAlive() {
        return isAdded() && getView() != null;
    }

    private void toast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
    }

    private void openHireMe() {
        Log.d(TAG, "NAVIGATE to HireMeActivity");
        Intent intent = new Intent(requireContext(), HireMeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        requireActivity().finish();
    }

    private static boolean hasStarted(String bookingDate, String start) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone(TIMEZONE));
        return (bookingDate + " " + start).compareTo(format.format(new Date())) <= 0;
    }

    private static SimpleDateFormat dayFormat() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    }

    @Nullable
    private static Date parseDate(String value) {
        try {
            return dayFormat().parse(value);
        } catch (ParseException e) {
            return null;
        }
    }

    private static String displayDate(String value) {
        Date parsed = parseDate(value);
        return parsed == null ? value
                : new SimpleDateFormat("EEEE, MMM d", Locale.US).format(parsed);
    }

    private static int toMinutes(String value) {
        String[] parts = value.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    private static String formatTime(int total) {
        return String.format(Locale.US, "%02d:%02d", (total / 60) % 24, total % 60);
    }

    private static List<String> getTimeBlocks(String start, int duration) {
        List<String> blocks = new ArrayList<>();
        int from = toMinutes(start);
        for (int m = from; m < from + duration; m += 15) {
            blocks.add(formatTime(m));
        }
        return blocks;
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
        titleSection = view.findViewById(R.id.section_text_titte_banner);
        sectionCard = view.findViewById(R.id.section_card);
        dateCard = view.findViewById(R.id.dateCard);
        videoCard = view.findViewById(R.id.vedioCard);
        personCard = view.findViewById(R.id.personCard);
        addToButton = view.findViewById(R.id.add_toBtn);
        addNewButton = view.findViewById(R.id.add_newBtn);
        cancelButton = view.findViewById(R.id.cancel_btn);
        loading = view.findViewById(R.id.loading_view);
    }
}