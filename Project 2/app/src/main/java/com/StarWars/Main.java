package com.StarWars;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.StarWars.Game.GameView;

public class Main extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new GameView(this));
    }
}
