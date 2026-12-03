package com.comp2042;

import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.*;

public class GameView {
    private static final String STATUS_LABEL_STYLE = "-fx-font-family: 'SF Pixelate'; -fx-font-size: 16; -fx-font-weight: bold;";

    public Canvas gridCanvas;
    public GraphicsContext gc;

    public Label gameOverLabel;
    public Label gameWonLabel;
    public Label scoreLabel;
    public Label difficultyLabel;
    public Label nextLevelLabel;
    public Label bestScoreLabel;
    public Label longestSnakeLabel;
    public VBox pauseMenu;
    public VBox gameOverMenu;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;
    private Label gameOverRecordsLabel;

    private Game game;
    private double initX;
    private double initY;
    private double fullScale = 1;
    private boolean fullsize = false;
    private final int[][] turnArray;
    private final ImageView snakeHeadImage = new ImageView(new Image("resources/views/res/snakehead.png"));
    private final ImageView snakeBodyImage = new ImageView(new Image("resources/views/res/snakebody.png"));
    private final ImageView snakeTurnImage = new ImageView(new Image("resources/views/res/snaketurnleft.png"));
    private final ImageView snakeTailImage = new ImageView(new Image("resources/views/res/snaketail.png"));
    private final Image regularCoinImage = new Image("resources/views/res/redcoin.png");
    private final Image blueCoinImage = new Image("resources/views/res/bluecoin.png");
    private final Image goldCoinImage = new Image("resources/views/res/goldcoin.png");
    private final Image rainbowCoinImage = new Image("resources/views/res/rainbowcoin.png");
    private final Image silverCoinImage = new Image("resources/views/res/silvercoin.png");

    public GameView(Game game) {
        this.game = game;
        this.turnArray = new int[game.getWidth()][game.getHeight()];
    }

    public void makeScene(Scene scene, Snake snek, Coin coin) {
        Scene gameScene = scene;
        gridCanvas = new Canvas(game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());
        initX = gridCanvas.getWidth();
        initY = gridCanvas.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snek, gc);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "resources/views/styling.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label("Score: " + game.getScorePoints());
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font("Arial", 20));
        scoreLabel.setStyle(STATUS_LABEL_STYLE);
        scoreLabel.setVisible(true);

        difficultyLabel = new Label("Level: 1");
        difficultyLabel.setId("difficultyLabel");
        difficultyLabel.getStylesheets().add(css);
        difficultyLabel.setFont(new Font("Arial", 16));
        difficultyLabel.setStyle(STATUS_LABEL_STYLE);
        difficultyLabel.setVisible(true);

        nextLevelLabel = createStatusLabel(css);
        bestScoreLabel = createStatusLabel(css);
        longestSnakeLabel = createStatusLabel(css);

        pauseMenu = createSessionMenu("PAUSED", "Resume", "Restart", "Main Menu");
        gameOverMenu = createSessionMenu("GAME OVER", "Restart", "Main Menu");
        gameOverRecordsLabel = new Label();
        gameOverRecordsLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14;");
        gameOverMenu.getChildren().add(1, gameOverRecordsLabel);
    }

    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snek, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double xScaling = Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double yScaling = Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize) {
            if (xScaling < yScaling) {
                fullScale = xScaling;
            } else {
                fullScale = yScaling;
            }
            gridCanvas.setWidth(gridCanvas.getWidth() * fullScale);
            gridCanvas.setHeight(gridCanvas.getHeight() * fullScale);
            fullsize = true;
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
        }

        gameOverLabel.setFont(new Font("Arial", 25 * fullScale));
        gameWonLabel.setFont(new Font("Arial", 25 * fullScale));
        drawGrid(coin, snek, obstacle, gc, false, 0);
    }

    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle, GraphicsContext gc, boolean a, int b) {
        gc.setFill(game.getColor());
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        gc.drawImage(getCoinImage(coin), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);

        int bodyIndex = 0;
        for (Point point : snek.getBody()) {
            drawBody(snek, point, bodyIndex);
            bodyIndex++;
        }

        drawHead(snek);

        gc.setFill(obstacle.getColor());
        for (Point point : obstacle.getObstacles()) {
            gc.fillRect(point.x * game.getMultiplier() * fullScale, point.y * game.getMultiplier() * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
        }
    }

    private void drawGrid(Coin coin, Snake snek, GraphicsContext gc) {
        gc.setFill(game.getColor());
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        gc.drawImage(getCoinImage(coin), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);

        int bodyIndex = 0;
        for (Point point : snek.getBody()) {
            drawBody(snek, point, bodyIndex);
            bodyIndex++;
        }

        drawHead(snek);
    }

    private void drawHead(Snake snek) {
        snakeHeadImage.setRotate(snek.getSnakeDir());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = snakeHeadImage.snapshot(params, null);
        gc.drawImage(rotatedImage, (snek.getHead().x * game.getMultiplier()) * fullScale, (snek.getHead().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale * fullScale, game.getMultiplier() * fullScale * fullScale);
    }

    private Image getCoinImage(Coin coin) {
        if (coin instanceof BlueCoin) {
            return blueCoinImage;
        }
        if (coin instanceof GoldCoin) {
            return goldCoinImage;
        }
        if (coin instanceof RainbowCoin) {
            return rainbowCoinImage;
        }
        if (coin instanceof SilverCoin) {
            return silverCoinImage;
        }
        return regularCoinImage;
    }

    private void drawBody(Snake snek, Point point, int index) {
        Image rotatedImage;
        if (snek.getBody().size() <= 1) {
            snakeTailImage.setRotate(snek.getSnakeDir());
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snakeTailImage.snapshot(params, null);
        } else if (index == 0) {
            int rotateTail;
            if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() - 1) {
                rotateTail = 0;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() + 1) {
                rotateTail = 180;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() - 1 && snek.getBody().get(1).getY() == snek.getBody().get(0).getY()) {
                rotateTail = 270;
            } else {
                rotateTail = 90;
            }
            snakeTailImage.setRotate(rotateTail);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snakeTailImage.snapshot(params, null);
        } else if (index > 0 && (turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()] != 0)) {
            snakeTurnImage.setRotate(90 * turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()]);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snakeTurnImage.snapshot(params, null);
        } else {
            snakeBodyImage.setRotate(snek.getBodyDir(index));
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snakeBodyImage.snapshot(params, null);
        }

        if (turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] != 0) {
            turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] = 0;
        }

        gc.drawImage(rotatedImage, (point.x * game.getMultiplier()) * fullScale, (point.y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale * fullScale, game.getMultiplier() * fullScale * fullScale);
    }

    public void turnDir(Snake snek, KeyCode previousDirection, KeyCode currentDirection) {
        if ((previousDirection == KeyCode.LEFT && currentDirection == KeyCode.UP) || (previousDirection == KeyCode.DOWN && currentDirection == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 2;
        } else if ((previousDirection == KeyCode.LEFT && currentDirection == KeyCode.DOWN) || (previousDirection == KeyCode.UP && currentDirection == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 3;
        } else if ((previousDirection == KeyCode.RIGHT && currentDirection == KeyCode.UP) || (previousDirection == KeyCode.DOWN && currentDirection == KeyCode.LEFT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 1;
        } else if ((previousDirection == KeyCode.UP && currentDirection == KeyCode.LEFT) || (previousDirection == KeyCode.RIGHT && currentDirection == KeyCode.DOWN)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 4;
        } else turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 0;
    }

    public void gameOver(Snake snek) {
        if (snek.getDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
            gameOverMenu.setVisible(true);
        } else if (!snek.getDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverMenu.setVisible(false);
            gameOverVis = false;
        }
    }

    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

    public void updateScoreLabel() {
        scoreLabel.setText("Score: " + game.getScorePoints());
    }

    public void updateDifficultyLabel(int level, int nextLevelScore) {
        difficultyLabel.setText("Level: " + level);
        nextLevelLabel.setText("Next: " + (nextLevelScore < 0 ? "MAX" : nextLevelScore));
    }

    public void updateRecords(GameRecords records) {
        bestScoreLabel.setText("Best: " + records.highScore());
        longestSnakeLabel.setText("Longest: " + records.longestSnakeLength());
        gameOverRecordsLabel.setText("Best: " + records.highScore() + "\nLongest: " + records.longestSnakeLength());
    }

    public void bindSessionActions(Runnable resume, Runnable restart, Runnable returnToMenu) {
        ((Button) pauseMenu.getChildren().get(1)).setOnAction(event -> resume.run());
        ((Button) pauseMenu.getChildren().get(2)).setOnAction(event -> restart.run());
        ((Button) pauseMenu.getChildren().get(3)).setOnAction(event -> returnToMenu.run());
        ((Button) gameOverMenu.getChildren().get(2)).setOnAction(event -> restart.run());
        ((Button) gameOverMenu.getChildren().get(3)).setOnAction(event -> returnToMenu.run());
    }

    public void showPauseMenu() {
        pauseMenu.setVisible(true);
    }

    public void hidePauseMenu() {
        pauseMenu.setVisible(false);
    }

    private VBox createSessionMenu(String title, String... actions) {
        VBox menu = new VBox(10);
        menu.setAlignment(Pos.CENTER);
        menu.setMaxWidth(220);
        menu.setStyle("-fx-background-color: rgba(0, 0, 0, 0.78); -fx-padding: 24;");
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24; -fx-font-weight: bold;");
        menu.getChildren().add(titleLabel);
        for (String action : actions) {
            Button button = new Button(action);
            button.setMinWidth(170);
            menu.getChildren().add(button);
        }
        menu.setVisible(false);
        return menu;
    }

    private Label createStatusLabel(String css) {
        Label label = new Label();
        label.getStylesheets().add(css);
        label.setFont(new Font("Arial", 14));
        label.setStyle(STATUS_LABEL_STYLE);
        label.setVisible(true);
        return label;
    }

}
