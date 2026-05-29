package com.example.spaceinvaders;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Explosion {

    float x, y;
    float radius;
    float maxRadius;
    int alpha;
    boolean active;
    int color;

    private Paint paint;

    Explosion() {
        active = false;
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.FILL);
    }

    void start(float cx, float cy, float size, int color) {
        this.x = cx;
        this.y = cy;
        this.maxRadius = size;
        this.radius = 0;
        this.alpha = 255;
        this.color = color;
        this.active = true;
    }

    void update() {
        if (!active) return;
        radius += maxRadius * 0.08f;
        alpha -= 20;
        if (alpha <= 0) {
            active = false;
        }
    }

    void draw(Canvas canvas) {
        if (!active) return;
        int a = Math.max(0, alpha);
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        paint.setColor(Color.argb(a, r, g, b));
        canvas.drawCircle(x, y, radius, paint);

        paint.setColor(Color.argb(a / 2, 255, 255, 255));
        canvas.drawCircle(x, y, radius * 0.5f, paint);
    }
}
