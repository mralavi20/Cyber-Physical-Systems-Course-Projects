package com.StarWars.Game;

import android.graphics.Bitmap;
import android.os.Handler;

import com.StarWars.model.*;
import com.StarWars.utils.CollisionDetector;

import java.util.ArrayList;
import java.util.List;

public class GameEngine {
    private static final float ENEMY_SIZE = 300;
    private final Aircraft player;
    private final List<Enemy> enemies = new ArrayList<>();

    private final List<Bullet> bullets = new ArrayList<>();
    private final Building building;
    private final Handler handler = new Handler();
    private Runnable ticker = null;
    private boolean isGameFinished = false;
    private final Bitmap bulletBmp;
    private final Bitmap enemyBmp;
    private final float screenWidth;
    private int timeSeconds = 0;

    public GameEngine(Bitmap acBmp, Bitmap enBmp, Bitmap trapBmp, Bitmap bulletBmp, float w, float h) {
        player = new Aircraft(acBmp, w / 2f, h - acBmp.getHeight() / 2f - 50);
        building = new Building(trapBmp, w / 2f + 200, 1000);
        enemies.add(new Enemy(enBmp, w / 4f, 400));
        enemies.add(new Enemy(enBmp, w / 2f, 600));
        enemies.add(new Enemy(enBmp, 3 * w / 4f, 400));
        this.bulletBmp = bulletBmp;
        this.enemyBmp = enBmp;
        this.screenWidth = w;
        ticker = () -> {
            if (!isGameFinished) {
                timeSeconds++;
                handler.postDelayed(ticker, 1000);
            }
        };
    }

    public void start() {
        handler.postDelayed(ticker, 1000);
    }

    public void reset() {
        isGameFinished = false;
        player.reset();
        timeSeconds = 0;
        bullets.clear();
        enemies.clear();
        initEnemies();
    }

    private void initEnemies() {
        enemies.add(new Enemy(enemyBmp, screenWidth/4f, 400));
        enemies.add(new Enemy(enemyBmp, screenWidth/2f, 600));
        enemies.add(new Enemy(enemyBmp, 3*screenWidth/4f, 400));
    }

    public void update(long delta) {
        player.update(delta);
        building.update(delta);
        for (Enemy e : enemies) e.update(delta);
        checkCollisions();
    }

    private void checkCollisions() {
        checkEnemyCollisions();
        checkBuildingCollision();
        checkBulletAndBuildingCollisions();
    }

    private void checkEnemyCollisions() {
        float playerRadius = player.bitmap.getWidth() / 2f * 0.6f;
        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);
            if (CollisionDetector.circleCollision(player, playerRadius, enemy, ENEMY_SIZE / 2f * 0.6f)) {
                isGameFinished = true;
                return;
            }

            if (checkBulletCollisionWithEnemy(enemy, i)) {
                i--;
            }
        }
    }

    private boolean checkBulletCollisionWithEnemy(Enemy enemy, int enemyIndex) {
        float enemyRadius = ENEMY_SIZE / 2f * 0.6f;
        for (int j = 0; j < bullets.size(); j++) {
            Bullet bullet = bullets.get(j);
            if (CollisionDetector.circleCollision(enemy, enemyRadius, bullet, 10)) {
                bullets.remove(j);
                enemies.remove(enemyIndex);
                return true;
            }
        }
        return false;
    }

    private void checkBulletAndBuildingCollisions() {
        for (int i = 0; i < bullets.size(); i++) {
            Bullet bullet = bullets.get(i);
            if (CollisionDetector.rectangularCollision(bullet, building)) {
                bullets.remove(i);
                i--;
            }
        }
    }


    private void checkBuildingCollision() {
        if (CollisionDetector.rectangularCollision(player, building)) {
            isGameFinished = true;
        }
    }


    public boolean setIsGameFinished() {
        return isGameFinished;
    }

    public int getTime() {
        return timeSeconds;
    }

    public Aircraft getPlayer() {
        return player;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public Building getBuilding() {
        return building;
    }

    public void addBullet(float x, float y, float shotDegree) {
        this.bullets.add(new Bullet(bulletBmp, x, y, shotDegree));
    }

    public List<Bullet> getBullets() {
        return bullets;
    }

    public void setIsGameFinished(boolean newStatus) {
        isGameFinished = newStatus;
    }
}
