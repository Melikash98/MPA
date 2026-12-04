package com.melikash98.mpa.Adapter;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.ColorUtils;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.melikash98.mpa.Class.ServiceDetailsBottomSheet;
import com.melikash98.mpa.Models.ServicesModel;
import com.melikash98.mpa.Models.ServicesOptionModel;
import com.melikash98.mpa.R;
import com.melikash98.mpa.ServicesFragment;

import java.util.List;

public class ServicesAdapter extends RecyclerView.Adapter<ServicesAdapter.ViewHolder> {
    public interface OnServiceClickListener {
        void onServiceClick(ServicesModel service);
    }

    private List<ServicesModel> servicesModels;
    private Context context;
    private List<ServicesOptionModel> servicesOptionModels;

    public ServicesAdapter(List<ServicesModel> servicesModels, Context context, List<ServicesOptionModel> servicesOptionModels) {
        this.servicesModels = servicesModels;
        this.context = context;
        this.servicesOptionModels = servicesOptionModels;
    }

    @NonNull
    @Override
    public ServicesAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_services_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServicesAdapter.ViewHolder holder, int position) {
        ServicesModel model = servicesModels.get(position);
        String id = model.getId();
        String name = model.getTittle();
        holder.title.setText(model.getTittle());
        holder.description.setText(model.getDescription());
        holder.endTxt.setText(model.getPrice());
        int icon = R.drawable.work;
        int color = Color.parseColor("#F5B730");

        switch (model.getId()) {
            case "service-mobile-development":
                icon = R.drawable.ic_mobile;
                color = Color.parseColor("#F59E5B");
                break;
            case "service-backend-development":
                icon = R.drawable.ic_server;
                color = Color.parseColor("#7CB4F5");
                break;
            case "service-ui-ux-design":
                icon = R.drawable.ic_palette;
                color = Color.parseColor("#B48CF2");
                break;
            case "service-code-review-consulting":
                icon = R.drawable.search;
                color = Color.parseColor("#4CD1A0");
                break;
            case "service-mentoring":
                icon = R.drawable.ic_graduation;
                color = Color.parseColor("#F5B730");
                break;
        }
        holder.img.setImageResource(icon);
        holder.img.setImageTintList(ColorStateList.valueOf(color));

        int boxColor = ColorUtils.setAlphaComponent(color, 50);
        holder.bg.setBackgroundTintList(ColorStateList.valueOf(boxColor));
        holder.card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ServiceDetailsBottomSheet sheet = ServiceDetailsBottomSheet.newInstance(id, name);
                sheet.show(((FragmentActivity) context).getSupportFragmentManager(), "service_details");
            }
        });

    }

    @Override
    public int getItemCount() {
        return servicesModels.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView title, description, endTxt;
        private ConstraintLayout bg, card;
        private ImageView img, showBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title_services_list_card);
            description = itemView.findViewById(R.id.description_services_list_card);
            endTxt = itemView.findViewById(R.id.end_services_list_card);
            img = itemView.findViewById(R.id.img_service_list_card);
            bg = itemView.findViewById(R.id.bg_img_back);
            card = itemView.findViewById(R.id.list_service_card);
            showBtn = itemView.findViewById(R.id.show_list_details_services_card);

        }
    }
}
