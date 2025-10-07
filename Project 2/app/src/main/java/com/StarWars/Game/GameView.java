package com.StarWars.Game;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.*;
import android.os.Trace;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;

import com.StarWars.Sensors.FusedSensor;
import com.StarWars.model.Aircraft;
import com.StarWars.model.Bullet;
import com.StarWars.utils.Position;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class GameView extends View  {

    private FusedSensor fusedSensor;
    private final GameEngine engine;
    private final int sensitivity = 2;

    private final Bitmap fireBmp;
    private RectF restartRect;
    private RectF resetButtonRect;
    private final Paint textPaint = new Paint();
    private final Paint btnPaint = new Paint();
    private final Paint overlayPaint = new Paint();
    private final Position initialPlayerPos = new Position(0, 0);
    private final Position fireButtonPos = new Position(0, 0);
    private final Integer fireButtonRadius = 120;
    private final float[] accelerations = new float[2];
    private long lastTimeStamp;
    float[] gyro = new float[3];

    public void setAircraftParams(Map<String, Float> values){
        engine.getPlayer().orientation = values.get("z_rotation");
        accelerations[0] = values.get("x_angle");
        accelerations[1] = values.get("y_angle");
        long currentTime = System.nanoTime();
        float deltaTime = (currentTime - lastTimeStamp) / 1_000_000_000f; // convert ns to seconds
        if (lastTimeStamp!=0){
            if (accelerations[1] > 0.5 || accelerations[1] < -0.5) {
                engine.getPlayer().speedX += accelerations[1] * deltaTime * sensitivity;
            }
            if (accelerations[0] > 0.5 || accelerations[0] < -0.5) {
                engine.getPlayer().speedY += accelerations[0] * deltaTime * sensitivity;
            }
        }
        lastTimeStamp = currentTime;
    }

    public GameView (Context ctx) {
        super(ctx);

        DisplayMetrics m = getResources().getDisplayMetrics();
        float width = m.widthPixels, height = m.heightPixels;
        setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        Bitmap fighterImg = load(ctx, "fighterjet.png", 200, 200);
        Bitmap enemyImg = load(ctx, "enemyright.png", 100, 100);
        Bitmap buildingImg = load(ctx, "Buildings.png", 400, 400);
        Bitmap bulletImg = load(ctx, "bullet.png", 50, 50);
        fireBmp = load(ctx, "fire.png", 150, 150);

        engine = new GameEngine(fighterImg, enemyImg, buildingImg, bulletImg, width, height);
        this.initialPlayerPos.set(engine.getPlayer().position);

        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(60);
        textPaint.setAntiAlias(true);

        btnPaint.setAntiAlias(true);
        overlayPaint.setColor(Color.argb(220, 255, 255, 255));
        overlayPaint.setStyle(Paint.Style.FILL);
        fusedSensor = new FusedSensor(this.getContext());

        fusedSensor.setOnSensorValuesChangedListener(values -> {
           setAircraftParams(values);
        });
        fusedSensor.startListening();
        engine.start();
    }

        public boolean isOutOfScreen(Position pos, int width, int height) {
            return pos.x - width / 2 < 0 || pos.x + width / 2 > getWidth()
                    || pos.y - height / 2 < 0 || pos.y + height / 2 > getHeight();
        }
        public boolean isOutOfScreen(Position pos) {
            return pos.x < 0 || pos.x > getWidth() || pos.y < 0 || pos.y > getHeight();
        }

    private Bitmap load(Context c, String f, int w, int h) {
        try (InputStream s = c.getAssets().open(f)) {
            return Bitmap.createScaledBitmap(BitmapFactory.decodeStream(s), w, h, true);
        } catch (Exception e) {
            return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        }
    }

    @SuppressLint({"DefaultLocale", "DrawAllocation"})
    @Override
    protected void onDraw(@NonNull Canvas c) {
         // End the trace


        engine.getPlayer().position.x += engine.getPlayer().speedX;
        engine.getPlayer().position.y += engine.getPlayer().speedY;
        c.drawColor(Color.rgb(204, 247, 255));
        engine.update(16);
        drawGameModels(c);

        if (engine.getEnemies().isEmpty()) {
            if (!engine.setIsGameFinished()) engine.setIsGameFinished(true);
            showGameFinalTable(c, "You Won!", Color.GREEN);
        } else if (engine.setIsGameFinished()) {


            float x = engine.getPlayer().position.x, y = engine.getPlayer().position.y;
            c.drawBitmap(fireBmp, x - 100, y - 100, null);
            showGameFinalTable(c, "Game Over!", Color.RED);
        } else {
            c.drawText(
                    String.format("Time: %d:%02d", engine.getTime() / 60, engine.getTime() % 60),
                    50, 100, textPaint
            );
            btnPaint.setColor(Color.RED);
            this.fireButtonPos.set(getWidth() - 150, getHeight() - 150);
            c.drawCircle(fireButtonPos.x, fireButtonPos.y, fireButtonRadius, btnPaint);
            c.drawText("FIRE", fireButtonPos.x - 50, fireButtonPos.y, textPaint);
        }
        String orientationText = String.format("accx: %.2f, accsy: %.2f", accelerations[0], accelerations[1]);
        c.drawText(orientationText, 50, getHeight() - 50, textPaint);
        String orientationText2 = String.format("speedX: %.3f, speedY: %.3f", engine.getPlayer().speedX, engine.getPlayer().speedY);
        c.drawText(orientationText2, 50, getHeight() - 100, textPaint);

        if (fusedSensor != null && fusedSensor.CalibrateMode) {
            Paint calibrateOverlay = new Paint();
            calibrateOverlay.setColor(Color.argb(180, 0, 0, 0));
            c.drawRect(0, 0, getWidth(), getHeight(), calibrateOverlay);

            Paint calibrateText = new Paint();
            calibrateText.setColor(Color.WHITE);
            calibrateText.setTextSize(100);
            calibrateText.setTextAlign(Paint.Align.CENTER);
            calibrateText.setAntiAlias(true);
            c.drawText("Calibrating...", getWidth() / 2f, getHeight() / 2f, calibrateText);
        }
        btnPaint.setColor(Color.YELLOW);
        float btnWidth = 250, btnHeight = 100;
        resetButtonRect = new RectF(getWidth() - btnWidth - 50, 50, getWidth() - 50, 50 + btnHeight);
        c.drawRoundRect(resetButtonRect, 30, 30, btnPaint);
        c.drawText("RESET", resetButtonRect.left + 50, resetButtonRect.top + 65, textPaint);
        invalidate();
    }

    private void keepPlayerInBoard(){
        Aircraft player = engine.getPlayer();

        float halfW = player.getWidth() / 2f;
        float halfH = player.getHeight() / 2f;

        if (player.position.x - halfW < 0) {
            player.position.x = halfW;
            player.speedX = 0;
            accelerations[1] = 0;
        } else if (player.position.x + halfW > getWidth()) {
            player.position.x = getWidth() - halfW;
            player.speedX = 0;
            accelerations[1] = 0;
        }

        if (player.position.y - halfH < 0) {
            player.position.y = halfH;
            player.speedY = 0;
            accelerations[0] = 0;
        } else if (player.position.y + halfH > getHeight()) {
            player.position.y = getHeight() - halfH;
            player.speedY = 0;
            accelerations[0] = 0;
        }
    }
    private void drawGameModels(@NonNull Canvas c) {
        Trace.beginSection("traceDrawGameModels");
        if(isOutOfScreen(engine.getPlayer().position,engine.getPlayer().getWidth(),engine.getPlayer().getHeight())){
            keepPlayerInBoard();
        }
        engine.getPlayer().draw(c);
        for (var e : engine.getEnemies()) e.draw(c);
        Iterator<Bullet> it = engine.getBullets().iterator();
        while (it.hasNext()) {
            Bullet b = it.next();
            if (isOutOfScreen(b.position)) {
                it.remove();
            } else {
                b.draw(c);
                b.move(10);
            }
        }
        engine.getBuilding().draw(c);
        Trace.endSection();
    }

    @SuppressLint("DefaultLocale")
    private void showGameFinalTable(@NonNull Canvas c, String message, int color) {

        float bw = 700, bh = 500,
                lx = (getWidth() - bw) / 2f,
                ty = (getHeight() - bh) / 2f;
        c.drawRoundRect(new RectF(lx, ty, lx + bw, ty + bh), 40, 40, overlayPaint);

        c.drawText(message, lx + 150, ty + 120, textPaint);
        int time = engine.getTime();
        c.drawText(
                String.format("Time: %d:%02d", time / 60, time % 60),
                lx + 150, ty + 200, textPaint
        );

        restartRect = new RectF(lx + 150, ty + 300, lx + 550, ty + 400);
        btnPaint.setColor(color);
        c.drawRoundRect(restartRect, 30, 30, btnPaint);
        c.drawText("RESTART", lx + 230, ty + 370, textPaint);
    }

    @Override
    @SuppressLint("ClickableViewAccessibility")
    public boolean onTouchEvent(MotionEvent ev) {
        float x = ev.getX(), y = ev.getY();
        int action = ev.getActionMasked();

        if (engine.setIsGameFinished() && action == MotionEvent.ACTION_UP
                && (
                        (restartRect != null && restartRect.contains(x, y)))
                    || (resetButtonRect != null && resetButtonRect.contains(x, y))
                    ) {
            engine.reset();
            engine.getPlayer().setPosition(initialPlayerPos.x, initialPlayerPos.y);
            engine.start();
            fusedSensor.resetSensors();

            invalidate();
            return true;
        }

        if (!engine.setIsGameFinished() && action == MotionEvent.ACTION_UP) {
            if (Math.pow(x - fireButtonPos.x, 2) + Math.pow(y - fireButtonPos.y, 2) <= Math.pow(fireButtonRadius, 2)) {
                engine.addBullet(engine.getPlayer().position.x, engine.getPlayer().position.y, engine.getPlayer().orientation + 90);
                return true;
            }
        }
        return true;
    }

}
