package com.melikash98.mpa.Class;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.melikash98.mpa.Adapter.OptionsServicesAdapter;
import com.melikash98.mpa.Models.ServicesModel;
import com.melikash98.mpa.Models.ServicesOptionModel;
import com.melikash98.mpa.QeustionFragment;
import com.melikash98.mpa.R;

import java.util.ArrayList;
import java.util.List;

public class ServiceDetailsBottomSheet extends BottomSheetDialogFragment {
    private static final String TAG = "ServiceDetailsSheet";

    private TextView title, description, overview, price;
    private ImageView icon, dollarIcon;
    private ConstraintLayout iconBack, closeBtn;
    private RecyclerView optionsRec;
    private AppCompatButton requestBtn;

    private String serviceId, serviceName;
    private final List<ServicesOptionModel> optionList = new ArrayList<>();
    private OptionsServicesAdapter optionAdapter;

    private Query query;
    private ValueEventListener listener;
    private AppCompatButton request, question;

    public static ServiceDetailsBottomSheet newInstance(String serviceId, String serviceName) {
        ServiceDetailsBottomSheet sheet = new ServiceDetailsBottomSheet();
        Bundle args = new Bundle();
        args.putString("serviceId", serviceId);
        args.putString("serviceName", serviceName);
        sheet.setArguments(args);
        return sheet;
    }

    @Override
    public int getTheme() {
        return R.style.BottomSheetDialogTheme;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.services_details_list_layout, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        findId(view);

        if (getArguments() != null) {
            serviceId = getArguments().getString("serviceId");
            serviceName = getArguments().getString("serviceName");
        }

        title.setText(serviceName);
        optionsRec.setLayoutManager(new LinearLayoutManager(requireContext()));
        optionAdapter = new OptionsServicesAdapter(requireContext(), optionList);
        optionsRec.setAdapter(optionAdapter);

        loadingService(serviceId);

        closeBtn.setOnClickListener(v -> dismiss());
        request.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
        question.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                QeustionFragment fragment = QeustionFragment.newInstance(
                        serviceId,
                        serviceName
                );

                dismiss();

                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack("question")
                        .commit();
            }
        });
    }

    private void loadingService(String serviceId) {
        if (serviceId == null) return;

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("portfolioApp").child("services");
        query = ref.orderByChild("id").equalTo(serviceId);

        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                if (!snapshot.exists()) {
                    Log.e(TAG, "Service not found: " + serviceId);
                    return;
                }
                for (DataSnapshot item : snapshot.getChildren()) {
                    ServicesModel model = item.getValue(ServicesModel.class);
                    if (model == null) continue;

                    title.setText(model.getTittle());
                    description.setText(model.getDescription());
                    overview.setText(model.getOwerView());

                    if (model.getPrice() != null) {
                        price.setText(model.getPrice());
                        dollarIcon.setVisibility(View.GONE);
                    }
                    if (model.getTextButten() != null) {
                        requestBtn.setText(model.getTextButten());
                    }

                    int color = ServiceStyleHelper.getColor(serviceId);
                    icon.setImageResource(ServiceStyleHelper.getIcon(serviceId));
                    icon.setImageTintList(ColorStateList.valueOf(color));
                    iconBack.setBackgroundTintList(
                            ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 50)));

                    optionList.clear();
                    if (model.getServicesOptions() != null) {
                        for (ServicesOptionModel o : model.getServicesOptions()) {
                            if (o != null) optionList.add(o);
                        }
                    }
                    optionAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error loading service:", error.toException());
            }
        };
        query.addValueEventListener(listener);
    }

    private void findId(View view) {
        title = view.findViewById(R.id.title_details_services_list_card);
        description = view.findViewById(R.id.description_details_services_list_card);
        overview = view.findViewById(R.id.owerView_services_details_card);
        price = view.findViewById(R.id.price_service_details);
        dollarIcon = view.findViewById(R.id.icon_mony_s_d);
        icon = view.findViewById(R.id.img_details_service_list_card);
        iconBack = view.findViewById(R.id.bg_details_img_back);
        closeBtn = view.findViewById(R.id.closed_sheet_services_list);
        optionsRec = view.findViewById(R.id.options_serviceRec);
        requestBtn = view.findViewById(R.id.requestBtn);
        request = view.findViewById(R.id.requestBtn);
        question = view.findViewById(R.id.questiontBtn);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (query != null && listener != null) {
            query.removeEventListener(listener);
        }
    }
}