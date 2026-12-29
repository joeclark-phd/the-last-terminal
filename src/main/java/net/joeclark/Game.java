package net.joeclark;

import dev.tamboui.style.Color;

public class Game {
    
    private Color atColor;
    public int x;
    public int y;

    public Game() {
        atColor = Color.CYAN;
        x = 10;
        y = 10;
    }

    public void animatePlayer() {
        atColor = (atColor==Color.CYAN) ? Color.BLACK : Color.CYAN;
    }

    public Color getAtColor() {
        return atColor;
    }

}
