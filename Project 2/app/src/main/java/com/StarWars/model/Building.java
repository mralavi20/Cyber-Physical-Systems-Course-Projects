package com.StarWars.model;

import android.graphics.Bitmap;

public class Building extends GameObject {
    public Building(Bitmap bmp, float x, float y) { super(bmp, x, y); }
    @Override public void update(long deltaMillis) {}
}
