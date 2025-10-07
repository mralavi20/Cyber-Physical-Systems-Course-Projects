package com.StarWars.model;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RectF;
import com.StarWars.utils.Position;

public abstract class GameObject {

    public Position position;
    public Bitmap bitmap;

    public GameObject(Bitmap bmp, float x, float y) {
        position = new Position(x , y);
        this.bitmap = bmp;
    }

    public abstract void update(long deltaMillis);

    public void draw(Canvas c) {
        c.drawBitmap(bitmap, position.x - bitmap.getWidth() / 2f, position.y - bitmap.getHeight() / 2f, null);
    }

    public RectF getBounds() {
        return new RectF(position.x - bitmap.getWidth() / 2f, position.y - bitmap.getHeight() / 2f,
                position.x + bitmap.getWidth() / 2f, position.y + bitmap.getHeight() / 2f);
    }
}
