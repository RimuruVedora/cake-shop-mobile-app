package com.example.jomer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class SellerPieChartView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();

    private float[] values = new float[0];
    private int[] colors = new int[0];

    public SellerPieChartView(Context context) {
        super(context);
        init();
    }

    public SellerPieChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SellerPieChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setStyle(Paint.Style.FILL);
    }

    public void setData(float[] values, int[] colors) {
        this.values = values == null ? new float[0] : values;
        this.colors = colors == null ? new int[0] : colors;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        float total = 0f;
        for (float v : values) {
            if (v > 0) {
                total += v;
            }
        }
        if (total <= 0f) {
            paint.setColor(getContext().getColor(R.color.cake_primary_muted));
            float r = Math.min(w, h) * 0.28f;
            canvas.drawCircle(w / 2f, h / 2f, r, paint);
            return;
        }

        float pad = Math.min(w, h) * 0.08f;
        bounds.set(pad, pad, w - pad, h - pad);

        float start = -90f;
        for (int i = 0; i < values.length; i++) {
            float v = values[i];
            if (v <= 0) {
                continue;
            }
            float sweep = (v / total) * 360f;
            int c = colors.length > 0 ? colors[i % colors.length] : getContext().getColor(R.color.cake_primary);
            paint.setColor(c);
            canvas.drawArc(bounds, start, sweep, true, paint);
            start += sweep;
        }

        paint.setColor(getContext().getColor(android.R.color.white));
        float holeR = Math.min(bounds.width(), bounds.height()) * 0.22f;
        canvas.drawCircle(w / 2f, h / 2f, holeR, paint);
    }
}

