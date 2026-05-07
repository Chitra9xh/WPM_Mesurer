package com.babyops.wpm;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GraphView extends View {
    private List<Integer> data = new ArrayList<>();
    private Paint linePaint, pointPaint;
    private Path path = new Path();

    public GraphView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(Color.parseColor("#8b949e"));
        linePaint.setStrokeWidth(4f);
        linePaint.setStyle(Paint.Style.STROKE);

        pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pointPaint.setColor(Color.parseColor("#c9d1d9"));
        pointPaint.setStyle(Paint.Style.FILL);
    }

    public void setData(List<Integer> data) {
        this.data = new ArrayList<>(data);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (data == null || data.size() < 2) return;

        float width = getWidth();
        float height = getHeight();
        
        // Scale
        float maxWpm = 100f;
        for (int d : data) if (d > maxWpm) maxWpm = d;
        maxWpm += 20; // Padding at top of graph

        float stepX = width / (data.size() - 1);
        path.reset();
        
        for (int i = 0; i < data.size(); i++) {
            float x = i * stepX;
            float y = height - ((float)data.get(i) / maxWpm * height);
            
            // Boundary checks
            if (y < 0) y = 0;
            if (y > height) y = height;

            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
            
            canvas.drawCircle(x, y, 6f, pointPaint);
        }
        canvas.drawPath(path, linePaint);
    }
}
