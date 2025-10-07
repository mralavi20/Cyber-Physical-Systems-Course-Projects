package com.StarWars.model;

import android.graphics.Bitmap;

public class Bullet extends GameObject {

    public final float shotDegreeSin;
    public final float shotDegreeCos;

    public Bullet(Bitmap bmp, float startX, float startY, float shotDegree) {
        super(bmp, startX, startY);
        double radian = Math.toRadians(shotDegree % 360);
        this.shotDegreeSin = (float) Math.sin(radian);
        this.shotDegreeCos = (float) Math.cos(radian);
    }

    @Override
    public void update(long deltaMillis) {
    }

    public void setPosition(float x, float y) {
        this.position.set(x, y);
    }

    public void move(int length) {
        setPosition(this.position.x - (length * this.shotDegreeCos) ,
                this.position.y -(length * this.shotDegreeSin));
    }


}
