package com.StarWars.utils;

import android.graphics.RectF;

import com.StarWars.model.GameObject;

public class CollisionDetector {
    public static boolean circleCollision(GameObject a, float aRadius, GameObject b, float bRadius) {
        float dx = a.getBounds().centerX() - b.getBounds().centerX();
        float dy = a.getBounds().centerY() - b.getBounds().centerY();
        return dx*dx + dy*dy <= (aRadius + bRadius)*(aRadius + bRadius);
    }
    public static boolean rectangularCollision(GameObject a, GameObject b) {
        return RectF.intersects(a.getBounds(), b.getBounds());
    }
}
