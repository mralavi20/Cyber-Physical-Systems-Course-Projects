package com.StarWars.model;

import android.graphics.Bitmap;

public class Enemy extends GameObject {
    public Enemy(Bitmap bmp, float x, float y) { super(bmp, x, y); }
    @Override public void update(long deltaMillis) {
    }
}
