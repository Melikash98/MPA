package com.melikash98.mpa.Class;

import android.graphics.Color;

import com.melikash98.mpa.R;

public class ServiceStyleHelper {

    public static int getIcon(String id) {
        if (id == null) return R.drawable.work;

        switch (id) {
            case "service-mobile-development":
                return R.drawable.ic_mobile;
            case "service-backend-development":
                return R.drawable.ic_server;
            case "service-ui-ux-design":
                return R.drawable.ic_palette;
            case "service-code-review-consulting":
                return R.drawable.search;
            case "service-mentoring":
                return R.drawable.ic_graduation;
            default:
                return R.drawable.work;
        }
    }

    public static int getColor(String id) {
        if (id == null) return Color.parseColor("#F5B730");

        switch (id) {
            case "service-mobile-development":
                return Color.parseColor("#F59E5B");
            case "service-backend-development":
                return Color.parseColor("#7CB4F5");
            case "service-ui-ux-design":
                return Color.parseColor("#B48CF2");
            case "service-code-review-consulting":
                return Color.parseColor("#4CD1A0");
            case "service-mentoring":
                return Color.parseColor("#F5B730");
            default:
                return Color.parseColor("#F5B730");
        }
    }
}
