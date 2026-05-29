package com.example.spaceinvaders;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameView extends SurfaceView implements SurfaceHolder.Callback, Runnable {

    private static final int TARGET_FPS = 60;
    private static final long FRAME_TIME_MS = 1000 / TARGET_FPS;

    private static final int COLS = 9;
    private static final int ROWS = 5;

    private Thread gameThread;
    private SurfaceHolder holder;
    private volatile boolean running;

    private float screenW, screenH;

    // Game state
    private enum State { MENU, PLAYING, GAME_OVER, LEVEL_CLEAR, PAUSED }
    private State state;

    // Entities
    private Player player;
    private List<Invader> invaders;
    private Bullet playerBullet;
    private List<Bullet> enemyBullets;
    private List<Explosion> explosions;

    // Invader movement
    private float invaderDirX;
    private float invaderSpeed;
    private float invaderDropAmount;
    private long lastInvaderMove;
    private long invaderMoveInterval; // ms between moves
    private int animFrame;
    private long lastAnimToggle;
    private static final long ANIM_INTERVAL = 500;

    // Enemy shooting
    private long lastEnemyShot;
    private long enemyShotInterval;

    // Game data
    private int score;
    private int highScore;
    private int level;

    // Touch controls
    private boolean touchLeft, touchRight, touchFire;
    private float leftBtnX, leftBtnY, leftBtnR;
    private float rightBtnX, rightBtnY, rightBtnR;
    private float fireBtnX, fireBtnY, fireBtnR;
    private int leftPointerId = -1, rightPointerId = -1, firePointerId = -1;

    // Paints
    private Paint bgPaint;
    private Paint starPaint;
    private Paint hudPaint;
    private Paint hudSmallPaint;
    private Paint btnPaint;
    private Paint btnTextPaint;
    private Paint livesIconPaint;
    private Paint overlayPaint;
    private Paint titlePaint;
    private Paint menuTextPaint;
    private Paint menuSubPaint;

    // Stars
    private float[] starX, starY, starSize;
    private int starCount = 80;

    private Random random = new Random();
    private SharedPreferences prefs;
    private boolean initialized = false;

    public GameView(Context context) {
        super(context);
        holder = getHolder();
        holder.addCallback(this);
        prefs = context.getSharedPreferences("space_invaders", Context.MODE_PRIVATE);
        initPaints();
        state = State.MENU;
    }

    private void initPaints() {
        bgPaint = new Paint();
        bgPaint.setColor(Color.BLACK);

        starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        starPaint.setStyle(Paint.Style.FILL);

        hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hudPaint.setColor(Color.WHITE);
        hudPaint.setTypeface(Typeface.MONOSPACE);
        hudPaint.setTextAlign(Paint.Align.LEFT);

        hudSmallPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hudSmallPaint.setColor(Color.rgb(180, 180, 180));
        hudSmallPaint.setTypeface(Typeface.MONOSPACE);
        hudSmallPaint.setTextAlign(Paint.Align.RIGHT);

        btnPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        btnPaint.setStyle(Paint.Style.FILL);

        btnTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        btnTextPaint.setColor(Color.WHITE);
        btnTextPaint.setTextAlign(Paint.Align.CENTER);
        btnTextPaint.setTypeface(Typeface.DEFAULT_BOLD);

        livesIconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        livesIconPaint.setColor(Color.rgb(0, 255, 100));
        livesIconPaint.setStyle(Paint.Style.FILL);

        overlayPaint = new Paint();
        overlayPaint.setColor(Color.argb(160, 0, 0, 0));
        overlayPaint.setStyle(Paint.Style.FILL);

        titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.rgb(0, 255, 200));
        titlePaint.setTextAlign(Paint.Align.CENTER);
        titlePaint.setTypeface(Typeface.MONOSPACE);
        titlePaint.setFakeBoldText(true);

        menuTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        menuTextPaint.setColor(Color.WHITE);
        menuTextPaint.setTextAlign(Paint.Align.CENTER);
        menuTextPaint.setTypeface(Typeface.MONOSPACE);
        menuTextPaint.setFakeBoldText(true);

        menuSubPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        menuSubPaint.setColor(Color.rgb(180, 180, 180));
        menuSubPaint.setTextAlign(Paint.Align.CENTER);
        menuSubPaint.setTypeface(Typeface.MONOSPACE);
    }

    private void initGame(int level) {
        this.level = level;
        score = (level == 1) ? 0 : score;

        invaderSpeed = screenW * 0.012f;
        invaderMoveInterval = Math.max(100, 500 - (level - 1) * 50);
        invaderDirX = 1;
        invaderDropAmount = screenH * 0.025f;
        lastInvaderMove = 0;
        lastAnimToggle = 0;
        animFrame = 0;

        enemyShotInterval = Math.max(600, 2000 - (level - 1) * 150);
        lastEnemyShot = 0;

        // Player
        player = new Player(screenW, screenH);

        // Invaders grid
        invaders = new ArrayList<>();
        float cellW = screenW / (COLS + 1f);
        float cellH = cellW * 0.85f;
        float startX = cellW * 0.5f;
        float startY = screenH * 0.12f;

        for (int row = 0; row < ROWS; row++) {
            int type;
            if (row == 0) type = 2;
            else if (row <= 2) type = 1;
            else type = 0;

            for (int col = 0; col < COLS; col++) {
                float ix = startX + col * cellW;
                float iy = startY + row * cellH;
                float iw = cellW * 0.75f;
                float ih = cellH * 0.75f;
                invaders.add(new Invader(ix, iy, iw, ih, type));
            }
        }

        // Bullets
        playerBullet = new Bullet(true, screenW * 0.012f, screenH * 0.04f);
        enemyBullets = new ArrayList<>();
        for (int i = 0; i < 4 + level; i++) {
            enemyBullets.add(new Bullet(false, screenW * 0.012f, screenH * 0.035f));
        }

        // Explosions pool
        explosions = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            explosions.add(new Explosion());
        }
    }

    private void initStars() {
        starX = new float[starCount];
        starY = new float[starCount];
        starSize = new float[starCount];
        for (int i = 0; i < starCount; i++) {
            starX[i] = random.nextFloat() * screenW;
            starY[i] = random.nextFloat() * screenH;
            starSize[i] = random.nextFloat() * 2.5f + 0.5f;
        }
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        // Thread-ul va porni in surfaceChanged, dupa ce avem dimensiunile corecte
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        screenW = width;
        screenH = height;

        if (!initialized) {
            initialized = true;

            // Scale paints cu dimensiunile corecte
            hudPaint.setTextSize(screenH * 0.028f);
            hudSmallPaint.setTextSize(screenH * 0.022f);
            btnTextPaint.setTextSize(screenH * 0.04f);
            titlePaint.setTextSize(screenH * 0.07f);
            menuTextPaint.setTextSize(screenH * 0.045f);
            menuSubPaint.setTextSize(screenH * 0.028f);

            // Butoane
            float btnR = screenW * 0.1f;
            leftBtnR = btnR; leftBtnX = screenW * 0.15f; leftBtnY = screenH * 0.87f;
            rightBtnR = btnR; rightBtnX = screenW * 0.38f; rightBtnY = screenH * 0.87f;
            fireBtnR = btnR * 1.1f; fireBtnX = screenW * 0.82f; fireBtnY = screenH * 0.87f;

            highScore = prefs.getInt("high_score", 0);
            initStars();
        }

        // Porneste / reporneste thread-ul
        if (!running) {
            running = true;
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        pause();
        initialized = false;
    }

    public void pause() {
        running = false;
        if (gameThread != null) {
            try { gameThread.join(500); } catch (InterruptedException ignored) {}
            gameThread = null;
        }
        if (state == State.PLAYING) state = State.PAUSED;
    }

    public void resume() {
        // Thread-ul este gestionat in surfaceChanged — nu facem nimic aici
    }

    @Override
    public void run() {
        while (running) {
            long start = System.currentTimeMillis();

            update();
            render();

            long elapsed = System.currentTimeMillis() - start;
            long sleep = FRAME_TIME_MS - elapsed;
            if (sleep > 0) {
                try { Thread.sleep(sleep); } catch (InterruptedException ignored) {}
            }
        }
    }

    private void update() {
        if (state != State.PLAYING) return;

        long now = System.currentTimeMillis();

        // Player movement
        float moveAmount = screenW * 0.012f;
        if (touchLeft) player.moveLeft(moveAmount);
        if (touchRight) player.moveRight(moveAmount, screenW);

        // Player fire
        if (touchFire && !playerBullet.active) {
            float bulletSpeed = -screenH * 0.018f;
            playerBullet.fire(player.getCenterX(), player.getTop(), bulletSpeed);
        }

        // Update player bullet
        playerBullet.update();
        if (playerBullet.isOffScreen(screenH)) playerBullet.active = false;

        // Check player bullet vs invaders
        if (playerBullet.active) {
            for (Invader inv : invaders) {
                if (!inv.alive) continue;
                if (playerBullet.collidesWith(inv.x, inv.y, inv.width, inv.height)) {
                    inv.alive = false;
                    playerBullet.active = false;
                    score += inv.points * level;
                    if (score > highScore) {
                        highScore = score;
                        prefs.edit().putInt("high_score", highScore).apply();
                    }
                    spawnExplosion(inv.getCenterX(), inv.getCenterY(), inv.width, invaderColor(inv.type));
                    break;
                }
            }
        }

        // Move invaders
        if (now - lastInvaderMove > invaderMoveInterval) {
            lastInvaderMove = now;
            boolean hitWall = false;
            for (Invader inv : invaders) {
                if (!inv.alive) continue;
                float newX = inv.x + invaderDirX * invaderSpeed * (invaderMoveInterval / 16f);
                if (newX < 0 || newX + inv.width > screenW) {
                    hitWall = true;
                    break;
                }
            }
            if (hitWall) {
                invaderDirX *= -1;
                for (Invader inv : invaders) {
                    if (inv.alive) inv.y += invaderDropAmount;
                }
            } else {
                for (Invader inv : invaders) {
                    if (inv.alive) inv.x += invaderDirX * invaderSpeed * (invaderMoveInterval / 16f);
                }
            }

            // Speed up as invaders die
            int alive = countAlive();
            int total = COLS * ROWS;
            invaderMoveInterval = Math.max(60, (long)((500 - (level - 1) * 50) * alive / (float) total));
        }

        // Invader animation toggle
        if (now - lastAnimToggle > ANIM_INTERVAL) {
            lastAnimToggle = now;
            animFrame = 1 - animFrame;
            for (Invader inv : invaders) inv.setAnimFrame(animFrame);
        }

        // Check invaders reach bottom / player
        for (Invader inv : invaders) {
            if (!inv.alive) continue;
            if (inv.getBottom() >= player.y) {
                triggerGameOver();
                return;
            }
        }

        // Enemy shooting
        if (now - lastEnemyShot > enemyShotInterval) {
            lastEnemyShot = now;
            Bullet b = getInactiveBullet();
            if (b != null) {
                Invader shooter = getRandomFrontInvader();
                if (shooter != null) {
                    b.fire(shooter.getCenterX(), shooter.getBottom(), screenH * 0.014f);
                }
            }
        }

        // Update enemy bullets
        for (Bullet b : enemyBullets) {
            if (!b.active) continue;
            b.update();
            if (b.isOffScreen(screenH)) {
                b.active = false;
                continue;
            }
            // Hit player
            if (player.alive && b.collidesWith(player.x, player.y, player.width, player.height)) {
                b.active = false;
                player.lives--;
                spawnExplosion(player.getCenterX(), player.y + player.height / 2f,
                               player.width * 0.8f, Color.rgb(0, 255, 100));
                if (player.lives <= 0) {
                    player.alive = false;
                    triggerGameOver();
                    return;
                }
            }
        }

        // Update explosions
        for (Explosion ex : explosions) ex.update();

        // Check level clear
        if (countAlive() == 0) {
            state = State.LEVEL_CLEAR;
        }
    }

    private void triggerGameOver() {
        spawnExplosion(player.getCenterX(), player.y + player.height / 2f,
                       player.width * 1.5f, Color.rgb(0, 255, 100));
        player.alive = false;
        state = State.GAME_OVER;
    }

    private int countAlive() {
        int count = 0;
        for (Invader inv : invaders) if (inv.alive) count++;
        return count;
    }

    private Bullet getInactiveBullet() {
        for (Bullet b : enemyBullets) if (!b.active) return b;
        return null;
    }

    private Invader getRandomFrontInvader() {
        // Find bottom-most alive invader per column
        List<Invader> candidates = new ArrayList<>();
        for (int col = 0; col < COLS; col++) {
            Invader lowest = null;
            for (Invader inv : invaders) {
                if (!inv.alive) continue;
                int invCol = invaders.indexOf(inv) % COLS;
                if (invCol == col) {
                    if (lowest == null || inv.y > lowest.y) lowest = inv;
                }
            }
            if (lowest != null) candidates.add(lowest);
        }
        if (candidates.isEmpty()) return null;
        return candidates.get(random.nextInt(candidates.size()));
    }

    private void spawnExplosion(float cx, float cy, float size, int color) {
        for (Explosion ex : explosions) {
            if (!ex.active) {
                ex.start(cx, cy, size, color);
                return;
            }
        }
    }

    private int invaderColor(int type) {
        switch (type) {
            case 0: return Color.rgb(255, 80, 80);
            case 1: return Color.rgb(255, 165, 0);
            default: return Color.rgb(200, 100, 255);
        }
    }

    private void render() {
        Canvas canvas = holder.lockCanvas();
        if (canvas == null) return;
        try {
            drawBackground(canvas);
            switch (state) {
                case MENU:        drawMenu(canvas); break;
                case PLAYING:     drawGame(canvas); break;
                case PAUSED:      drawGame(canvas); drawPauseOverlay(canvas); break;
                case GAME_OVER:   drawGame(canvas); drawGameOver(canvas); break;
                case LEVEL_CLEAR: drawGame(canvas); drawLevelClear(canvas); break;
            }
        } finally {
            holder.unlockCanvasAndPost(canvas);
        }
    }

    private void drawBackground(Canvas canvas) {
        canvas.drawRect(0, 0, screenW, screenH, bgPaint);
        if (starX == null) return;
        for (int i = 0; i < starCount; i++) {
            int brightness = 150 + (int)(Math.sin(System.currentTimeMillis() * 0.001 + i) * 50);
            starPaint.setColor(Color.rgb(brightness, brightness, brightness));
            canvas.drawCircle(starX[i], starY[i], starSize[i], starPaint);
        }
    }

    private void drawGame(Canvas canvas) {
        // Invaders
        for (Invader inv : invaders) inv.draw(canvas);

        // Player bullet
        playerBullet.draw(canvas);

        // Enemy bullets
        for (Bullet b : enemyBullets) b.draw(canvas);

        // Player
        player.draw(canvas);

        // Explosions
        for (Explosion ex : explosions) ex.draw(canvas);

        // HUD
        drawHUD(canvas);

        // Buttons
        drawButtons(canvas);
    }

    private void drawHUD(Canvas canvas) {
        float margin = screenW * 0.03f;
        float topY = screenH * 0.045f;

        // Score
        hudPaint.setColor(Color.WHITE);
        canvas.drawText("SCORE: " + score, margin, topY, hudPaint);

        // High score centered
        hudPaint.setTextAlign(Paint.Align.CENTER);
        hudPaint.setColor(Color.rgb(200, 200, 100));
        canvas.drawText("BEST: " + highScore, screenW / 2f, topY, hudPaint);
        hudPaint.setTextAlign(Paint.Align.LEFT);
        hudPaint.setColor(Color.WHITE);

        // Level right
        hudSmallPaint.setTextAlign(Paint.Align.RIGHT);
        hudSmallPaint.setColor(Color.rgb(100, 200, 255));
        canvas.drawText("LVL " + level, screenW - margin, topY, hudSmallPaint);

        // Lives (small ships)
        float liveX = margin;
        float liveY = screenH * 0.075f;
        float liveW = screenW * 0.04f;
        float liveH = liveW * 0.6f;
        for (int i = 0; i < player.lives; i++) {
            drawMiniShip(canvas, liveX + i * (liveW + margin * 0.5f), liveY, liveW, liveH);
        }

        // Separator line
        Paint linePaint = new Paint();
        linePaint.setColor(Color.argb(80, 255, 255, 255));
        linePaint.setStrokeWidth(1f);
        canvas.drawLine(0, screenH * 0.095f, screenW, screenH * 0.095f, linePaint);
    }

    private void drawMiniShip(Canvas canvas, float x, float y, float w, float h) {
        livesIconPaint.setColor(Color.rgb(0, 255, 100));
        android.graphics.Path p = new android.graphics.Path();
        p.moveTo(x + w * 0.3f, y + h);
        p.lineTo(x + w / 2f, y);
        p.lineTo(x + w * 0.7f, y + h);
        p.close();
        canvas.drawPath(p, livesIconPaint);
    }

    private void drawButtons(Canvas canvas) {
        drawCircleBtn(canvas, leftBtnX, leftBtnY, leftBtnR, "<", touchLeft);
        drawCircleBtn(canvas, rightBtnX, rightBtnY, rightBtnR, ">", touchRight);
        drawFireBtn(canvas, fireBtnX, fireBtnY, fireBtnR, touchFire);
    }

    private void drawCircleBtn(Canvas canvas, float cx, float cy, float r, String label, boolean pressed) {
        btnPaint.setColor(pressed ? Color.argb(180, 0, 150, 255) : Color.argb(100, 50, 50, 80));
        canvas.drawCircle(cx, cy, r, btnPaint);

        btnPaint.setColor(pressed ? Color.argb(200, 0, 200, 255) : Color.argb(120, 100, 100, 150));
        btnPaint.setStyle(Paint.Style.STROKE);
        btnPaint.setStrokeWidth(3f);
        canvas.drawCircle(cx, cy, r, btnPaint);
        btnPaint.setStyle(Paint.Style.FILL);

        btnTextPaint.setColor(Color.WHITE);
        btnTextPaint.setTextSize(r * 0.8f);
        canvas.drawText(label, cx, cy + r * 0.3f, btnTextPaint);
    }

    private void drawFireBtn(Canvas canvas, float cx, float cy, float r, boolean pressed) {
        btnPaint.setColor(pressed ? Color.argb(220, 255, 80, 0) : Color.argb(120, 150, 30, 0));
        canvas.drawCircle(cx, cy, r, btnPaint);

        btnPaint.setColor(pressed ? Color.argb(255, 255, 150, 0) : Color.argb(150, 200, 80, 0));
        btnPaint.setStyle(Paint.Style.STROKE);
        btnPaint.setStrokeWidth(3f);
        canvas.drawCircle(cx, cy, r, btnPaint);
        btnPaint.setStyle(Paint.Style.FILL);

        btnTextPaint.setColor(Color.WHITE);
        btnTextPaint.setTextSize(r * 0.55f);
        canvas.drawText("FIRE", cx, cy + r * 0.2f, btnTextPaint);
    }

    private void drawMenu(Canvas canvas) {
        float cx = screenW / 2f;

        // Draw a few invaders as decoration
        Paint deco = new Paint(Paint.ANTI_ALIAS_FLAG);
        deco.setColor(Color.argb(120, 255, 80, 80));
        deco.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx - screenW * 0.25f, screenH * 0.25f, screenW * 0.05f, deco);
        deco.setColor(Color.argb(120, 255, 165, 0));
        canvas.drawCircle(cx, screenH * 0.22f, screenW * 0.05f, deco);
        deco.setColor(Color.argb(120, 200, 100, 255));
        canvas.drawCircle(cx + screenW * 0.25f, screenH * 0.25f, screenW * 0.05f, deco);

        // Title
        titlePaint.setTextSize(screenH * 0.07f);
        canvas.drawText("SPACE", cx, screenH * 0.35f, titlePaint);
        canvas.drawText("INVADERS", cx, screenH * 0.43f, titlePaint);

        // Animated glow effect on title
        long t = System.currentTimeMillis();
        int pulse = (int)(200 + 55 * Math.sin(t * 0.003));
        titlePaint.setColor(Color.argb(pulse, 0, 255, 200));
        titlePaint.setTextSize(screenH * 0.071f);
        canvas.drawText("SPACE", cx, screenH * 0.35f, titlePaint);
        canvas.drawText("INVADERS", cx, screenH * 0.43f, titlePaint);
        titlePaint.setColor(Color.rgb(0, 255, 200));

        // High score
        menuSubPaint.setColor(Color.rgb(200, 200, 100));
        canvas.drawText("BEST: " + highScore, cx, screenH * 0.53f, menuSubPaint);

        // Score legend
        float legendY = screenH * 0.6f;
        float legendSpacing = screenH * 0.055f;
        menuSubPaint.setColor(Color.rgb(255, 80, 80));
        canvas.drawText("[ ] = 10 pts", cx, legendY, menuSubPaint);
        menuSubPaint.setColor(Color.rgb(255, 165, 0));
        canvas.drawText("[ ] = 20 pts", cx, legendY + legendSpacing, menuSubPaint);
        menuSubPaint.setColor(Color.rgb(200, 100, 255));
        canvas.drawText("[ ] = 30 pts", cx, legendY + legendSpacing * 2, menuSubPaint);

        // Start prompt (blinking)
        long blink = (System.currentTimeMillis() / 600) % 2;
        if (blink == 0) {
            menuTextPaint.setColor(Color.rgb(0, 255, 200));
            menuTextPaint.setTextSize(screenH * 0.04f);
            canvas.drawText("TAP TO START", cx, screenH * 0.82f, menuTextPaint);
        }
    }

    private void drawOverlay(Canvas canvas, String title, String subtitle, String action) {
        canvas.drawRect(0, 0, screenW, screenH, overlayPaint);
        float cx = screenW / 2f;
        float cy = screenH / 2f;

        titlePaint.setColor(Color.rgb(0, 255, 200));
        titlePaint.setTextSize(screenH * 0.065f);
        canvas.drawText(title, cx, cy - screenH * 0.1f, titlePaint);

        if (subtitle != null) {
            menuSubPaint.setColor(Color.WHITE);
            menuSubPaint.setTextSize(screenH * 0.032f);
            canvas.drawText(subtitle, cx, cy + screenH * 0.0f, menuSubPaint);
        }

        // Blinking action text
        long blink = (System.currentTimeMillis() / 600) % 2;
        if (blink == 0) {
            menuTextPaint.setColor(Color.rgb(0, 200, 255));
            menuTextPaint.setTextSize(screenH * 0.035f);
            canvas.drawText(action, cx, cy + screenH * 0.12f, menuTextPaint);
        }
    }

    private void drawGameOver(Canvas canvas) {
        drawOverlay(canvas, "GAME OVER",
                    "SCORE: " + score + "  |  BEST: " + highScore,
                    "TAP TO RESTART");
    }

    private void drawLevelClear(Canvas canvas) {
        drawOverlay(canvas, "LEVEL " + level + " CLEAR!",
                    "SCORE: " + score,
                    "TAP FOR NEXT LEVEL");
    }

    private void drawPauseOverlay(Canvas canvas) {
        drawOverlay(canvas, "PAUSED", null, "TAP TO RESUME");
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        int pointerIndex = event.getActionIndex();
        int pointerId = event.getPointerId(pointerIndex);

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                handleTouchDown(pointerId, event.getX(pointerIndex), event.getY(pointerIndex));
                break;

            case MotionEvent.ACTION_MOVE:
                for (int i = 0; i < event.getPointerCount(); i++) {
                    // Movement is already handled by held state, no extra work needed
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                handleTouchUp(pointerId);
                break;

            case MotionEvent.ACTION_CANCEL:
                touchLeft = touchRight = touchFire = false;
                leftPointerId = rightPointerId = firePointerId = -1;
                break;
        }
        return true;
    }

    private void handleTouchDown(int pointerId, float tx, float ty) {
        if (state == State.MENU) {
            initGame(1);
            state = State.PLAYING;
            return;
        }
        if (state == State.GAME_OVER) {
            initGame(1);
            state = State.PLAYING;
            return;
        }
        if (state == State.LEVEL_CLEAR) {
            initGame(level + 1);
            state = State.PLAYING;
            return;
        }
        if (state == State.PAUSED) {
            state = State.PLAYING;
            return;
        }
        if (state != State.PLAYING) return;

        if (dist(tx, ty, leftBtnX, leftBtnY) <= leftBtnR) {
            touchLeft = true;
            leftPointerId = pointerId;
        } else if (dist(tx, ty, rightBtnX, rightBtnY) <= rightBtnR) {
            touchRight = true;
            rightPointerId = pointerId;
        } else if (dist(tx, ty, fireBtnX, fireBtnY) <= fireBtnR) {
            touchFire = true;
            firePointerId = pointerId;
        }
    }

    private void handleTouchUp(int pointerId) {
        if (pointerId == leftPointerId) { touchLeft = false; leftPointerId = -1; }
        if (pointerId == rightPointerId) { touchRight = false; rightPointerId = -1; }
        if (pointerId == firePointerId) { touchFire = false; firePointerId = -1; }
    }

    private float dist(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2, dy = y1 - y2;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}
