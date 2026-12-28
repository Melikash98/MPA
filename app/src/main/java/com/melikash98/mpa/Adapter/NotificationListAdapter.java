package com.melikash98.mpa.Adapter;

import static androidx.core.content.ContextCompat.getSystemService;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.melikash98.mpa.Models.NotificationModel;
import com.melikash98.mpa.R;

import java.util.List;

public class NotificationListAdapter extends RecyclerView.Adapter<NotificationListAdapter.ViewHolder> {
    private Context context;
    private final OnNavigationClickListener listener;
    private List<NotificationModel> modelList;

    public NotificationListAdapter(OnNavigationClickListener listener, Context context, List<NotificationModel> modelList) {
        this.listener = listener;
        this.context = context;
        this.modelList = modelList;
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
        NotificationModel model = modelList.get(position);
        holder.tittle.setText(model.getName());
        holder.description.setText(model.getDescription());
        int color = ContextCompat.getColor(context, model.getBg());
        holder.bg.setBackgroundTintList(ColorStateList.valueOf(color));
        holder.icon.setImageResource(model.getImage());
        boolean popup;
        popup = model.isHavePopup();
        holder.card.setOnClickListener(v -> {
            if (popup == true) {
                String code;
                code = model.getCode();
                showCodeDialog(code);
                holder.red.setVisibility(View.GONE);
            }else {

            }
        });


    }

    private void showCodeDialog(String code) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_code);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        View root = dialog.findViewById(R.id.dialog_root);
        View card = dialog.findViewById(R.id.dialog_card);
        TextView codeText = dialog.findViewById(R.id.txt_code);
        Button copyButton = dialog.findViewById(R.id.btn_copy_code);

        codeText.setText(code);

        card.setOnClickListener(v -> {
        });

        boolean[] isClosing = {false};

        Runnable closeDialog = () -> {
            if (isClosing[0]) return;
            isClosing[0] = true;

            card.animate()
                    .scaleX(0.75f)
                    .scaleY(0.75f)
                    .alpha(0f)
                    .setDuration(150)
                    .withEndAction(dialog::dismiss)
                    .start();
        };

        root.setOnClickListener(v -> closeDialog.run());

        copyButton.setOnClickListener(v -> {
            ClipboardManager clipboard =
                    (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

            clipboard.setPrimaryClip(
                    ClipData.newPlainText("code", codeText.getText())
            );

            Toast.makeText(context, "The code has been copied.", Toast.LENGTH_SHORT).show();
        });

        dialog.setOnKeyListener((d, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK
                    && event.getAction() == KeyEvent.ACTION_UP) {
                closeDialog.run();
                return true;
            }
            return false;
        });

        dialog.setOnShowListener(d -> {
            card.setScaleX(0.75f);
            card.setScaleY(0.75f);
            card.setAlpha(0f);

            card.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(250)
                    .setInterpolator(new OvershootInterpolator())
                    .start();
        });

        dialog.show();

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT
            );

            WindowManager.LayoutParams params = window.getAttributes();
            params.dimAmount = 0.65f;
            window.setAttributes(params);
        }
    }

    private Object getSystemService(String clipboardService) {
        return clipboardService;
    }

    @Override
    public int getItemCount() {
        return modelList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private ConstraintLayout card;
        private ImageView bg, icon,red;
        private TextView tittle, description;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.notif_list_card);
            bg = itemView.findViewById(R.id.bg_circle_icon_notif);
            icon = itemView.findViewById(R.id.icon_list_notif);
            tittle = itemView.findViewById(R.id.name_list_notif);
            description = itemView.findViewById(R.id.description_list_notif);
            red=itemView.findViewById(R.id.dot_red);
        }
    }
}
