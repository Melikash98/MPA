package com.melikash98.mpa.GitHub;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class ContributionGraphView extends View {
    private final Paint cellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private List<ContributionDay> days = new ArrayList<>();

    private static final long DAY_MS = 86400000L;

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private final SimpleDateFormat monthFormat =
            new SimpleDateFormat("MMM", Locale.US);

    public ContributionGraphView(Context context, AttributeSet attrs) {
        super(context, attrs);

        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        monthFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        textPaint.setColor(Color.LTGRAY);
        textPaint.setTextSize(dp(8));
    }

    public void setDays(List<ContributionDay> contributionDays) {

        days = new ArrayList<>(contributionDays);

        invalidate();
    }

    private float dp(float value) {
        return value * getResources()
                .getDisplayMetrics().density;
    }

    @Override
    protected void onMeasure(
            int widthMeasureSpec,
            int heightMeasureSpec) {

        int width = (int) dp(620);
        int height = (int) dp(112);

        setMeasuredDimension(
                resolveSize(width, widthMeasureSpec),
                resolveSize(height, heightMeasureSpec)
        );
    }

    private Calendar parseDate(String value) {

        try {

            Date date = dateFormat.parse(value);

            if (date == null) return null;

            Calendar calendar = Calendar.getInstance(
                    TimeZone.getTimeZone("UTC"),
                    Locale.US
            );

            calendar.setTime(date);

            return calendar;

        } catch (Exception e) {
            return null;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        float cell = dp(8);
        float gap = dp(3);

        float step = cell + gap;

        float startX = dp(30);
        float startY = dp(25);

        // Weekday labels

        textPaint.setTextSize(dp(8));
        textPaint.setColor(Color.GRAY);

        canvas.drawText("Mon", 0, startY + cell, textPaint);
        canvas.drawText("Wed", 0, startY + 2 * step + cell, textPaint);
        canvas.drawText("Fri", 0, startY + 4 * step + cell, textPaint);

        if (days.isEmpty()) return;

        // Find first available date

        Calendar firstDate = null;

        for (ContributionDay day : days) {

            Calendar parsed = parseDate(day.date);

            if (parsed != null) {
                firstDate = parsed;
                break;
            }
        }

        if (firstDate == null) return;

        // Move to Monday of the first week

        int firstDayOffset =
                (firstDate.get(Calendar.DAY_OF_WEEK) + 5) % 7;

        firstDate.add(
                Calendar.DAY_OF_MONTH,
                -firstDayOffset
        );

        long firstMonday = firstDate.getTimeInMillis();

        // Draw contribution squares

        for (ContributionDay day : days) {

            Calendar date = parseDate(day.date);

            if (date == null) continue;

            long difference =
                    date.getTimeInMillis() - firstMonday;

            int dayOffset = (int) (difference / DAY_MS);

            if (dayOffset < 0) continue;

            int column = dayOffset / 7;
            int row = dayOffset % 7;

            float x = startX + column * step;
            float y = startY + row * step;

            try {
                cellPaint.setColor(Color.parseColor(day.color));
            } catch (Exception e) {
                cellPaint.setColor(Color.rgb(22, 27, 34));
            }

            RectF rect = new RectF(
                    x,
                    y,
                    x + cell,
                    y + cell
            );

            canvas.drawRoundRect(
                    rect,
                    dp(2),
                    dp(2),
                    cellPaint
            );

            // Month labels

            if (date.get(Calendar.DAY_OF_MONTH) == 1) {

                textPaint.setColor(Color.GRAY);
                textPaint.setTextSize(dp(9));

                String month = monthFormat.format(date.getTime());

                canvas.drawText(
                        month,
                        x,
                        dp(13),
                        textPaint
                );
            }
        }
    }
}
