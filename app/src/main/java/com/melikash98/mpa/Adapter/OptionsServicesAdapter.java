package com.melikash98.mpa.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.melikash98.mpa.Models.ServicesOptionModel;
import com.melikash98.mpa.R;

import java.util.List;

public class OptionsServicesAdapter extends RecyclerView.Adapter<OptionsServicesAdapter.ViewHolder> {
    private Context context;
    private List<ServicesOptionModel> optionModels;

    public OptionsServicesAdapter(Context context, List<ServicesOptionModel> optionModels) {
        this.context = context;
        this.optionModels = optionModels;
    }

    @NonNull
    @Override
    public OptionsServicesAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_services_option, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OptionsServicesAdapter.ViewHolder holder, int position) {
        ServicesOptionModel model = optionModels.get(position);
        holder.text.setText(model.getText());


    }

    @Override
    public int getItemCount() {
        return optionModels.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView text;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.text_option_services);
        }
    }
}
