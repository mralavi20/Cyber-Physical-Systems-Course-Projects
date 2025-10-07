package com.StarWars.model;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;

public class Aircraft extends GameObject {
    public float orientation;
    public float speedX;
    public float speedY;
    public Aircraft(Bitmap bmp, float startX, float startY) {
        super(bmp, startX, startY);

        speedX = 0;
        speedY = 0;
        setOrientation(0);

    }
    @Override public void update(long deltaMillis) {
    }

    public void reset(){
        speedX = 0;
        speedY = 0;
        setOrientation(0);
    }
    public void setPosition(float x, float y) { this.position.set(x , y);}
    public void setOrientation(float orientation){
        this.orientation = orientation;
    }

    public int getWidth(){
        return bitmap.getWidth();
    }

    public int getHeight(){
        return bitmap.getHeight();
    }
    public void draw(Canvas canvas) {
        Matrix matrix = new Matrix();
        matrix.setRotate(orientation, bitmap.getWidth() / 2f, bitmap.getHeight() / 2f); // Rotate around the center
        matrix.postTranslate(position.x - bitmap.getWidth() / 2f, position.y - bitmap.getHeight() / 2f); // Position the aircraft

        canvas.drawBitmap(bitmap, matrix, null);
    }
}
