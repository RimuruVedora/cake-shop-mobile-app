package com.example.jomer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class SellerBarChartView extends View {
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float[] values = new float[0];
    private int[] colors = new int[0];

    public SellerBarChartView(Context context) {
        super(context);
        init();
    }

    public SellerBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SellerBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        barPaint.setStyle(Paint.Style.FILL);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(dp(1));
        gridPaint.setColor(getContext().getColor(R.color.cake_primary_muted));
        gridPaint.setAlpha(70);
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

        float max = 0f;
        for (float v : values) {
            if (v > max) {
                max = v;
            }
        }
        if (max <= 0f) {
            return;
        }

        float padX = dp(10);
        float padY = dp(10);
        float chartLeft = padX;
        float chartRight = w - padX;
        float chartTop = padY;
        float chartBottom = h - padY;

        int gridLines = 3;
        for (int i = 0; i <= gridLines; i++) {
            float y = chartTop + ((chartBottom - chartTop) * i / (float) gridLines);
            canvas.drawLine(chartLeft, y, chartRight, y, gridPaint);
        }

        int n = values.length;
        if (n == 0) {
            return;
        }
        float gap = dp(8);
        float barW = (chartRight - chartLeft - gap * (n - 1)) / (float) n;
        if (barW < dp(8)) {
            barW = dp(8);
        }

        float x = chartLeft;
        for (int i = 0; i < n; i++) {
            float v = Math.max(0f, values[i]);
            float ratio = v / max;
            float barH = (chartBottom - chartTop) * ratio;
            float top = chartBottom - barH;

            int c = colors.length > 0 ? colors[i % colors.length] : getContext().getColor(R.color.cake_primary);
            barPaint.setColor(c);
            canvas.drawRoundRect(x, top, x + barW, chartBottom, dp(8), dp(8), barPaint);
            x += barW + gap;
        }
    }

    private float dp(int value) {
        return value * getResources().getDisplayMetrics().density;
    }
}

