package com.example.spaceinvaders;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;

public class Invader {

    float x, y;
    float width, height;
    boolean alive;
    int type; // 0=bottom(easy), 1=middle(medium), 2=top(hard)
    int points;

    private Paint paint;
    private Paint eyePaint;
    private Paint legPaint;
    private int animFrame;

    private static final int[][] COLORS = {
        {255, 80, 80},   // red - bottom row
        {255, 165, 0},   // orange - middle rows
        {200, 100, 255}  // purple - top rows
    };

    Invader(float x, float y, float width, float height, int type) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.type = type;
        this.alive = true;
        this.animFrame = 0;

        int[] c = COLORS[type];
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.rgb(c[0], c[1], c[2]));
        paint.setStyle(Paint.Style.FILL);

        eyePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        eyePaint.setColor(Color.WHITE);
        eyePaint.setStyle(Paint.Style.FILL);

        legPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        legPaint.setColor(Color.rgb(c[0], c[1], c[2]));
        legPaint.setStyle(Paint.Style.STROKE);
        legPaint.setStrokeWidth(width * 0.06f);

        switch (type) {
            case 0: points = 10; break;
            case 1: points = 20; break;
            case 2: points = 30; break;
        }
    }

    void setAnimFrame(int frame) {
        this.animFrame = frame;
    }

    void draw(Canvas canvas) {
        if (!alive) return;

        float cx = x + width / 2f;
        float cy = y + height / 2f;

        if (type == 2) {
            // Top type: octopus-like
            // Antennae
            canvas.drawLine(x + width * 0.25f, y + height * 0.15f,
                            x + width * 0.1f, y - height * 0.15f, legPaint);
            canvas.drawLine(x + width * 0.75f, y + height * 0.15f,
                            x + width * 0.9f, y - height * 0.15f, legPaint);

            // Body (rounded rectangle)
            canvas.drawRoundRect(x + width * 0.1f, y + height * 0.15f,
                                 x + width * 0.9f, y + height * 0.75f,
                                 width * 0.15f, width * 0.15f, paint);

            // Eyes
            canvas.drawCircle(cx - width * 0.2f, cy - height * 0.05f, width * 0.1f, eyePaint);
            canvas.drawCircle(cx + width * 0.2f, cy - height * 0.05f, width * 0.1f, eyePaint);

            // Legs animation
            float legOffset = animFrame == 0 ? 0f : height * 0.1f;
            canvas.drawLine(x + width * 0.2f, y + height * 0.75f,
                            x + width * 0.1f + legOffset, y + height, legPaint);
            canvas.drawLine(x + width * 0.5f, y + height * 0.75f,
                            x + width * 0.5f, y + height, legPaint);
            canvas.drawLine(x + width * 0.8f, y + height * 0.75f,
                            x + width * 0.9f - legOffset, y + height, legPaint);

        } else if (type == 1) {
            // Middle type: crab-like
            // Claws
            float clawOffset = animFrame == 0 ? 0f : -height * 0.08f;
            Path leftClaw = new Path();
            leftClaw.moveTo(x + width * 0.1f, y + height * 0.3f);
            leftClaw.lineTo(x - width * 0.05f, y + height * 0.1f + clawOffset);
            leftClaw.lineTo(x - width * 0.05f, y + height * 0.35f + clawOffset);
            canvas.drawPath(leftClaw, paint);

            Path rightClaw = new Path();
            rightClaw.moveTo(x + width * 0.9f, y + height * 0.3f);
            rightClaw.lineTo(x + width * 1.05f, y + height * 0.1f + clawOffset);
            rightClaw.lineTo(x + width * 1.05f, y + height * 0.35f + clawOffset);
            canvas.drawPath(rightClaw, paint);

            // Body
            Path body = new Path();
            body.moveTo(x + width * 0.05f, y + height * 0.3f);
            body.lineTo(x + width * 0.15f, y + height * 0.05f);
            body.lineTo(x + width * 0.85f, y + height * 0.05f);
            body.lineTo(x + width * 0.95f, y + height * 0.3f);
            body.lineTo(x + width * 0.85f, y + height * 0.8f);
            body.lineTo(x + width * 0.15f, y + height * 0.8f);
            body.close();
            canvas.drawPath(body, paint);

            // Eyes
            canvas.drawCircle(cx - width * 0.22f, y + height * 0.28f, width * 0.09f, eyePaint);
            canvas.drawCircle(cx + width * 0.22f, y + height * 0.28f, width * 0.09f, eyePaint);

            // Legs
            float legY = y + height * 0.8f;
            float legEndY = y + height + (animFrame == 0 ? 0 : height * 0.05f);
            canvas.drawLine(x + width * 0.2f, legY, x + width * 0.05f, legEndY, legPaint);
            canvas.drawLine(x + width * 0.5f, legY, x + width * 0.5f, legEndY, legPaint);
            canvas.drawLine(x + width * 0.8f, legY, x + width * 0.95f, legEndY, legPaint);

        } else {
            // Bottom type: squid-like
            // Body oval
            canvas.drawOval(x + width * 0.1f, y + height * 0.05f,
                            x + width * 0.9f, y + height * 0.7f, paint);

            // Top bumps
            canvas.drawCircle(cx - width * 0.25f, y + height * 0.05f, width * 0.12f, paint);
            canvas.drawCircle(cx, y, width * 0.12f, paint);
            canvas.drawCircle(cx + width * 0.25f, y + height * 0.05f, width * 0.12f, paint);

            // Eyes
            canvas.drawCircle(cx - width * 0.18f, y + height * 0.3f, width * 0.09f, eyePaint);
            canvas.drawCircle(cx + width * 0.18f, y + height * 0.3f, width * 0.09f, eyePaint);

            // Tentacles animation
            float tentacleOffset = animFrame == 0 ? 0f : height * 0.08f;
            canvas.drawLine(x + width * 0.2f, y + height * 0.7f,
                            x + width * 0.1f + tentacleOffset, y + height, legPaint);
            canvas.drawLine(x + width * 0.4f, y + height * 0.7f,
                            x + width * 0.35f - tentacleOffset, y + height, legPaint);
            canvas.drawLine(x + width * 0.6f, y + height * 0.7f,
                            x + width * 0.65f + tentacleOffset, y + height, legPaint);
            canvas.drawLine(x + width * 0.8f, y + height * 0.7f,
                            x + width * 0.9f - tentacleOffset, y + height, legPaint);
        }
    }

    float getCenterX() { return x + width / 2f; }
    float getCenterY() { return y + height / 2f; }
    float getBottom() { return y + height; }
}
