package com.melikash98.mpa.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.melikash98.mpa.R;

public class NotificationListAdapter extends RecyclerView.Adapter<NotificationListAdapter.ViewHolder> {
    private Context context;
    private final OnNavigationClickListener listener;

    public NotificationListAdapter(OnNavigationClickListener listener) {
        this.listener = listener;
    }

    public interface OnNavigationClickListener {
        void onNavigationClick(String id);
    }

    @NonNull
    @Override
    public NotificationListAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_notification_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationListAdapter.ViewHolder holder, int position) {


    }

    @Override
    public int getItemCount() {
        return 0;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private ConstraintLayout card;
        private ImageView bg, icon;
        private TextView tittle, description;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.notif_list_card);
            bg = itemView.findViewById(R.id.bg_circle_icon_notif);
            icon = itemView.findViewById(R.id.icon_list_notif);
            tittle = itemView.findViewById(R.id.name_list_notif);
            description = itemView.findViewById(R.id.description_list_notif);
        }
    }
}
