package com.melikash98.mpa.Class;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;

import com.melikash98.mpa.R;

public class CircleLoadingView extends View {

    public interface OnCompleteListener {
        void onComplete();
    }

    private static final float START_ANGLE = -90f; // top of the circle

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private float strokeWidth;
    private float sweepAngle = 0f;
    private long duration = 2000L;
    private boolean autoStart = false;

    private ValueAnimator animator;
    private OnCompleteListener listener;

    public CircleLoadingView(Context context) {
        this(context, null);
    }

    public CircleLoadingView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CircleLoadingView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        float density = getResources().getDisplayMetrics().density;
        int color = 0xFFD4A24C;       // gold
        int trackColor = 0x33FFFFFF;  // faint white
        strokeWidth = 3f * density;

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.CircleLoadingView);
            try {
                color = a.getColor(R.styleable.CircleLoadingView_clv_color, color);
                trackColor = a.getColor(R.styleable.CircleLoadingView_clv_trackColor, trackColor);
                strokeWidth = a.getDimension(R.styleable.CircleLoadingView_clv_strokeWidth, strokeWidth);
                duration = a.getInt(R.styleable.CircleLoadingView_clv_duration, (int) duration);
                autoStart = a.getBoolean(R.styleable.CircleLoadingView_clv_autoStart, false);
            } finally {
                a.recycle();
            }
        }

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setColor(trackColor);
        trackPaint.setStrokeWidth(strokeWidth);

        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        arcPaint.setColor(color);
        arcPaint.setStrokeWidth(strokeWidth);
    }

    // ---------- Public API ----------

    public void setOnCompleteListener(@Nullable OnCompleteListener l) {
        this.listener = l;
    }

    public void setDuration(long millis) {
        this.duration = millis;
    }

    public void setColor(int color) {
        arcPaint.setColor(color);
        invalidate();
    }

    /** Runs one full lap (0 -> 360 degrees), then calls the complete listener. */
    public void start() {
        cancelAnimator();
        sweepAngle = 0f;

        animator = ValueAnimator.ofFloat(0f, 360f);
        animator.setDuration(duration);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            sweepAngle = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean canceled = false;

            @Override
            public void onAnimationCancel(Animator animation) {
                canceled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (!canceled && listener != null) {
                    listener.onComplete();
                }
            }
        });
        animator.start();
    }

    /**
     * Manual progress from 0f to 1f (for real loading, e.g. download).
     * Calls the complete listener once when it reaches 1f.
     */
    public void setProgress(float progress) {
        cancelAnimator();
        float p = Math.max(0f, Math.min(1f, progress));
        sweepAngle = 360f * p;
        invalidate();
        if (p >= 1f && listener != null) {
            listener.onComplete();
        }
    }

    public void reset() {
        cancelAnimator();
        sweepAngle = 0f;
        invalidate();
    }

    // ---------- Internals ----------

    private void cancelAnimator() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (autoStart) {
            start();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        // Prevents the listener from firing after the Activity is gone
        cancelAnimator();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float half = strokeWidth / 2f;
        oval.set(
                getPaddingLeft() + half,
                getPaddingTop() + half,
                w - getPaddingRight() - half,
                h - getPaddingBottom() - half
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawOval(oval, trackPaint);
        if (sweepAngle > 0f) {
            canvas.drawArc(oval, START_ANGLE, sweepAngle, false, arcPaint);
        }
    }
}