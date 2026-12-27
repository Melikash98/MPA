package com.melikash98.mpa.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.melikash98.mpa.R;

public class ResultSearchAdapter extends RecyclerView.Adapter<ResultSearchAdapter.ViewHolder> {
    @NonNull
    @Override
    public ResultSearchAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_resent_search_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultSearchAdapter.ViewHolder holder, int position) {
        setUpLanguege();
        holder.card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
    }

    private void setUpLanguege() {
    }

    @Override
    public int getItemCount() {
        return 0;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private RecyclerView rec;
        private TextView price, point, name, des;
        private ConstraintLayout card;
        private ImageView img;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            point = itemView.findViewById(R.id.point_project_item_search);
            price = itemView.findViewById(R.id.price_project_item_search);
            des = itemView.findViewById(R.id.des_project_item_search);
            name = itemView.findViewById(R.id.name_project_item_search);
            card = itemView.findViewById(R.id.recent_search_card);
            img = itemView.findViewById(R.id.result_image_search);
            rec = itemView.findViewById(R.id.rec_types_lan);
        }
    }
}
