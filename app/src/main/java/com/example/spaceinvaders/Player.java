package com.example.spaceinvaders;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;

public class Player {

    float x, y;
    float width, height;
    int lives;
    boolean alive;

    private Paint bodyPaint;
    private Paint cannonPaint;
    private Paint wingPaint;

    Player(float screenWidth, float screenHeight) {
        width = screenWidth * 0.12f;
        height = width * 0.7f;
        x = screenWidth / 2f - width / 2f;
        y = screenHeight - height - screenHeight * 0.12f;
        lives = 3;
        alive = true;

        bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bodyPaint.setColor(Color.rgb(0, 255, 100));
        bodyPaint.setStyle(Paint.Style.FILL);

        cannonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cannonPaint.setColor(Color.rgb(0, 200, 80));
        cannonPaint.setStyle(Paint.Style.FILL);

        wingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        wingPaint.setColor(Color.rgb(0, 180, 60));
        wingPaint.setStyle(Paint.Style.FILL);
    }

    void moveLeft(float amount) {
        x -= amount;
        if (x < 0) x = 0;
    }

    void moveRight(float amount, float screenWidth) {
        x += amount;
        if (x + width > screenWidth) x = screenWidth - width;
    }

    void draw(Canvas canvas) {
        if (!alive) return;

        float cx = x + width / 2f;

        // Wings
        Path leftWing = new Path();
        leftWing.moveTo(x, y + height);
        leftWing.lineTo(x + width * 0.3f, y + height * 0.4f);
        leftWing.lineTo(x + width * 0.4f, y + height);
        leftWing.close();
        canvas.drawPath(leftWing, wingPaint);

        Path rightWing = new Path();
        rightWing.moveTo(x + width, y + height);
        rightWing.lineTo(x + width * 0.7f, y + height * 0.4f);
        rightWing.lineTo(x + width * 0.6f, y + height);
        rightWing.close();
        canvas.drawPath(rightWing, wingPaint);

        // Body
        Path body = new Path();
        body.moveTo(x + width * 0.2f, y + height);
        body.lineTo(x + width * 0.15f, y + height * 0.5f);
        body.lineTo(cx, y + height * 0.15f);
        body.lineTo(x + width * 0.85f, y + height * 0.5f);
        body.lineTo(x + width * 0.8f, y + height);
        body.close();
        canvas.drawPath(body, bodyPaint);

        // Cannon
        float cannonW = width * 0.08f;
        canvas.drawRect(cx - cannonW / 2f, y, cx + cannonW / 2f, y + height * 0.2f, cannonPaint);
    }

    float getCenterX() {
        return x + width / 2f;
    }

    float getTop() {
        return y;
    }
}
