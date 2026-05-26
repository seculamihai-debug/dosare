package com.example.spaceinvaders;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

public class Bullet {

    float x, y;
    float width, height;
    float speed;
    boolean active;
    boolean isPlayerBullet;

    private Paint paint;
    private Paint glowPaint;

    Bullet(boolean isPlayerBullet, float bulletWidth, float bulletHeight) {
        this.isPlayerBullet = isPlayerBullet;
        this.width = bulletWidth;
        this.height = bulletHeight;
        this.active = false;

        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        if (isPlayerBullet) {
            paint.setColor(Color.rgb(0, 255, 255));
            glowPaint.setColor(Color.argb(80, 0, 255, 255));
        } else {
            paint.setColor(Color.rgb(255, 50, 50));
            glowPaint.setColor(Color.argb(80, 255, 50, 50));
        }
        paint.setStyle(Paint.Style.FILL);
        glowPaint.setStyle(Paint.Style.FILL);
    }

    void fire(float startX, float startY, float speed) {
        this.x = startX - width / 2f;
        this.y = startY;
        this.speed = speed;
        this.active = true;
    }

    void update() {
        if (!active) return;
        y += speed;
    }

    void draw(Canvas canvas) {
        if (!active) return;

        // Glow effect
        RectF glowRect = new RectF(x - width, y - height * 0.3f, x + width * 2f, y + height + height * 0.3f);
        canvas.drawRoundRect(glowRect, width, width, glowPaint);

        // Core bullet
        RectF bulletRect = new RectF(x, y, x + width, y + height);
        canvas.drawRoundRect(bulletRect, width / 2f, width / 2f, paint);
    }

    boolean isOffScreen(float screenHeight) {
        return y + height < 0 || y > screenHeight;
    }

    boolean collidesWith(float targetX, float targetY, float targetW, float targetH) {
        return active &&
               x < targetX + targetW &&
               x + width > targetX &&
               y < targetY + targetH &&
               y + height > targetY;
    }
}
