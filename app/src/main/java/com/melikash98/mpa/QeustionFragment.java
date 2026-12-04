package com.melikash98.mpa;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

public class QeustionFragment extends Fragment {

    private String serviceId;
    private String serviceName;
    private ConstraintLayout backBtn;

    public QeustionFragment() {
        // Required empty public constructor
    }

    public static QeustionFragment newInstance(String serviceId, String serviceName) {
        QeustionFragment fragment = new QeustionFragment();

        Bundle args = new Bundle();
        args.putString("serviceId", serviceId);
        args.putString("serviceName", serviceName);

        fragment.setArguments(args);

        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_qeustion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        backBtn=view.findViewById(R.id.back_qeustion_activity);
        if (getArguments() != null) {
            serviceId = getArguments().getString("serviceId");
            serviceName = getArguments().getString("serviceName");
        }
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getParentFragmentManager().popBackStack();
            }
        });
    }
}