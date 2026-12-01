package com.comp2042;

import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Obstacle {
    private Color color = Color.BLACK;
    private ArrayList<Point> obstacles = new ArrayList<>();
    private int x;
    private int y;

    public Obstacle(int x, int y) {
       this.x = x;
       this.y = y;
    }

    public int newObstacles(Snake snek, Coin coin, int amount) {
        return addObstacles(snek, coin, amount, new Random());
    }

    /**
     * Adds as many safe, distinct obstacle cells as the board has available.
     *
     * @return the number of obstacles actually added
     */
    public int addObstacles(Snake snek, Coin coin, int amount, Random random) {
        if (amount <= 0) {
            return 0;
        }

        List<Point> available = new ArrayList<>();
        Point coinPosition = coin.getPos();
        List<Point> snakeBody = snek.getBody();
        Point snakeHead = snek.getHead();
        for (int gridX = 0; gridX < x; gridX++) {
            for (int gridY = 0; gridY < y; gridY++) {
                Point candidate = new Point(gridX, gridY);
                if (!candidate.equals(coinPosition) && !candidate.equals(snakeHead)
                        && !snakeBody.contains(candidate) && !obstacles.contains(candidate)) {
                    available.add(candidate);
                }
            }
        }

        Collections.shuffle(available, random);
        int added = Math.min(amount, available.size());
        obstacles.addAll(available.subList(0, added));
        return added;
    }

    public Color getColor() {
        return color;
    }

    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    public void reset() {
        obstacles.clear();
    }
}
