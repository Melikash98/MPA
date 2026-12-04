package com.melikash98.mpa.Class;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.melikash98.mpa.Adapter.OptionsServicesAdapter;
import com.melikash98.mpa.Models.ServicesModel;
import com.melikash98.mpa.Models.ServicesOptionModel;
import com.melikash98.mpa.R;

import java.util.ArrayList;
import java.util.List;

public class ServiceDetailsBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_ID = "id";
    private static final String ARG_TITLE = "title";
    private static final String ARG_DESCRIPTION = "description";
    private static final String ARG_OVERVIEW = "overview";
    private static final String ARG_OPTIONS = "options";

    public static ServiceDetailsBottomSheet newInstance(ServicesModel service) {
        ServiceDetailsBottomSheet sheet = new ServiceDetailsBottomSheet();

        ArrayList<String> optionTexts = new ArrayList<>();
        if (service.getServicesOptions() != null) {
            for (ServicesOptionModel option : service.getServicesOptions()) {
                optionTexts.add(option.getText());
            }
        }

        Bundle args = new Bundle();
        args.putString(ARG_ID, service.getId());
        args.putString(ARG_TITLE, service.getTittle());
        args.putString(ARG_DESCRIPTION, service.getDescription());
        args.putString(ARG_OVERVIEW, service.getOwerView());
        args.putStringArrayList(ARG_OPTIONS, optionTexts);
        sheet.setArguments(args);
        return sheet;
    }

    @Override
    public int getTheme() {
        return R.style.BottomSheetDialogTheme;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.services_details_list_layout, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = requireArguments();
        String serviceId = args.getString(ARG_ID);
        String serviceTitle = args.getString(ARG_TITLE);
        String serviceDescription = args.getString(ARG_DESCRIPTION);
        String serviceOverview = args.getString(ARG_OVERVIEW);
        ArrayList<String> optionTexts = args.getStringArrayList(ARG_OPTIONS);

        TextView title = view.findViewById(R.id.title_details_services_list_card);
        TextView description = view.findViewById(R.id.description_details_services_list_card);
        TextView overview = view.findViewById(R.id.owerView_services_details_card);
        ImageView icon = view.findViewById(R.id.img_details_service_list_card);
        ConstraintLayout iconBack = view.findViewById(R.id.bg_details_img_back);
        ConstraintLayout closeBtn = view.findViewById(R.id.closed_sheet_services_list);
        RecyclerView optionsRec = view.findViewById(R.id.options_serviceRec);

        title.setText(serviceTitle);
        description.setText(serviceDescription);
        overview.setText(serviceOverview);

        int color = ServiceStyleHelper.getColor(serviceId);
        icon.setImageResource(ServiceStyleHelper.getIcon(serviceId));
        icon.setImageTintList(ColorStateList.valueOf(color));
        iconBack.setBackgroundTintList(
                ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 50)));

        List<ServicesOptionModel> options = new ArrayList<>();
        if (optionTexts != null) {
            for (String text : optionTexts) {
                options.add(new ServicesOptionModel(null, text));
            }
        }

        optionsRec.setLayoutManager(new LinearLayoutManager(requireContext()));
        optionsRec.setAdapter(new OptionsServicesAdapter(requireContext(), options));

        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog instanceof BottomSheetDialog) {
            View sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (sheet != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(sheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        }
    }
}