package com.StarWars.utils;

public class Position {
    public float x;
    public float y;

    public Position(float x, float y) {
        set(x, y);
    }

    public void set(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void set(Position p) {
        this.x = p.x;
        this.y = p.y;
    }
}
