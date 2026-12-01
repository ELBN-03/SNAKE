package com.comp2042;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.HashSet;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ObstacleTest {

    @Test
    void addsOnlyDistinctCellsThatAreNotOccupiedByTheSnakeOrCoin() {
        Obstacle obstacle = new Obstacle(10, 10);
        Snake snake = new Snake(10, 10, false, obstacle);
        Coin coin = new Coin(10, 10, snake, obstacle);

        int added = obstacle.addObstacles(snake, coin, 20, new Random(42));

        assertEquals(20, added);
        assertEquals(20, new HashSet<>(obstacle.getObstacles()).size());
        assertFalse(obstacle.getObstacles().contains(snake.getHead()));
        assertFalse(obstacle.getObstacles().contains(coin.getPos()));
        for (Point bodySegment : snake.getBody()) {
            assertFalse(obstacle.getObstacles().contains(bodySegment));
        }
    }

    @Test
    void stopsWhenNoFurtherSafeCellsAreAvailable() {
        Obstacle obstacle = new Obstacle(2, 2);
        Snake snake = new Snake(2, 2, false, obstacle);
        Coin coin = new Coin(2, 2, snake, obstacle);

        int added = obstacle.addObstacles(snake, coin, 100, new Random(7));

        assertEquals(2, added);
        assertEquals(0, obstacle.addObstacles(snake, coin, 1, new Random(8)));
    }
}
