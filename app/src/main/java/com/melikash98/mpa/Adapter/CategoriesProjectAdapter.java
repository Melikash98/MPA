package com.melikash98.mpa.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.melikash98.mpa.Models.CategoriesModel;
import com.melikash98.mpa.Models.NavigationCardModel;
import com.melikash98.mpa.R;

import java.util.List;

public class CategoriesProjectAdapter extends RecyclerView.Adapter<CategoriesProjectAdapter.ViewHolder> {
    private Context context;
    private List<CategoriesModel> model;
    private int selectedPosition = 0;

    public CategoriesProjectAdapter(Context context, List<CategoriesModel> model) {
        this.context = context;
        this.model = model;
    }

    @NonNull
    @Override
    public CategoriesProjectAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_categories_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoriesProjectAdapter.ViewHolder holder, int position) {
        CategoriesModel categoriesModel = model.get(position);
        holder.name.setText(categoriesModel.getTittle());
        boolean isSelected = position == selectedPosition;

        holder.layout.setSelected(isSelected);

        holder.layout.setOnClickListener(v -> {

            int newPosition = holder.getBindingAdapterPosition();

            if (newPosition == RecyclerView.NO_POSITION) {
                return;
            }

            if (newPosition == selectedPosition) {
                return;
            }

            int oldPosition = selectedPosition;

            selectedPosition = newPosition;

            notifyItemChanged(oldPosition);
            notifyItemChanged(selectedPosition);
        });

    }

    @Override
    public int getItemCount() {
        return model.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private ConstraintLayout layout;
        private TextView name;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            layout = itemView.findViewById(R.id.catCard);
            name = itemView.findViewById(R.id.catName);
        }
    }
}
