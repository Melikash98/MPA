package com.melikash98.mpa.Adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.melikash98.mpa.Models.TypeProjectModel;
import com.melikash98.mpa.R;

import java.util.List;

public class TypeProjectAdapter extends RecyclerView.Adapter<TypeProjectAdapter.ViewHolder> {

    public interface OnTypeClickListener {
        void onTypeClick(TypeProjectModel model, int position);
    }

    private final List<TypeProjectModel> items;
    private final OnTypeClickListener listener;
    private int selectedPosition = RecyclerView.NO_POSITION;

    public TypeProjectAdapter(List<TypeProjectModel> items, OnTypeClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_type_select_projects, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TypeProjectModel model = items.get(position);
        boolean selected = position == selectedPosition;

        holder.name.setText(model.getType());
        holder.icon.setImageResource(model.getImage());

        int tint = ContextCompat.getColor(holder.itemView.getContext(),
                selected ? R.color.bg_color : R.color.gold);
        ImageViewCompat.setImageTintList(holder.icon, ColorStateList.valueOf(tint));

        holder.itemView.setSelected(selected);
        holder.check.setVisibility(selected ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            int newPosition = holder.getBindingAdapterPosition();
            if (newPosition == RecyclerView.NO_POSITION) return;

            int oldPosition = selectedPosition;
            selectedPosition = newPosition;
            if (oldPosition != RecyclerView.NO_POSITION) notifyItemChanged(oldPosition);
            notifyItemChanged(newPosition);

            if (listener != null) listener.onTypeClick(items.get(newPosition), newPosition);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView icon, check;
        final TextView name;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.icon_type);
            check = itemView.findViewById(R.id.type_selected_icon);
            name = itemView.findViewById(R.id.type_name);
        }
    }
}