package com.melikash98.mpa;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class SetMeetBookFragment extends Fragment {
    private static final String TAG = "SetMeetBook";
    private static final String TIMEZONE = "Asia/Qatar";

    private final int[] minutes = {15, 30, 60};
    private final SimpleDateFormat saveFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private final SimpleDateFormat showFormat = new SimpleDateFormat("EEEE, MMM d", Locale.US);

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
    }

    private void findID(View view) {
    }


}