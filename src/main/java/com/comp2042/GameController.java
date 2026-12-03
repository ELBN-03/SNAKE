package com.comp2042;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.Random;

public class GameController {
    enum CoinKind {
        STANDARD, GOLD, RAINBOW, BLUE, SILVER
    }

    private Snake snek;
    private Coin coin;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private String coinSoundPath = "resources/views/res/coinSound.wav";
    private Obstacle obstacle;
    private final DifficultyProgression difficultyProgression;
    private final ControlScheme controlScheme;
    private final PreferencesRecordStore recordStore;
    private GameRecords records;

    private KeyCode currentDirection = KeyCode.LEFT;
    private KeyCode previousDirection = KeyCode.LEFT;
    private boolean keyPressed = false;
    private double coinSpeedBonus = 0;

    private int legacyScoreMultiplier = 2;

    private void calculateBonusScore() {
        int bonus = game.getScorePoints() * legacyScoreMultiplier;
        System.out.println("Bonus score: " + bonus);
    }

    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage,
                          DifficultyProgression difficultyProgression, ControlScheme controlScheme,
                          PreferencesRecordStore recordStore, GameRecords records) {
        this.snek = snek;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.obstacle = obstacle;
        this.difficultyProgression = difficultyProgression;
        this.controlScheme = controlScheme;
        this.recordStore = recordStore;
        this.records = records;
        animation.setCycleCount(Animation.INDEFINITE);
        updateAnimationRate();
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
        if (snek.getDead()) {
            return;
        } else {

            if (currentDirection.equals(KeyCode.LEFT)) {
                snek.move('L');
            } else if (currentDirection.equals(KeyCode.RIGHT)) {
                snek.move('R');
            } else if (currentDirection.equals(KeyCode.UP)) {
                snek.move('U');
            } else if (currentDirection.equals(KeyCode.DOWN)) {
                snek.move('D');
            }

            if (!snek.getDead() && snek.ateCoin(coin)) {
                game.incScore();
                powerCoin();
                applyAdaptiveDifficulty();
                updateRecords();
                if (game.gameWon()) {
                    gameView.drawGrid(coin, snek, obstacle, gameView.gc, false, 0);
                    return;
                }
                newCoin();
            }

            keyPressed = false;

            if (!snek.getDead() || snek.hitSelf()) {
                gameView.drawGrid(coin, snek, obstacle, gameView.gc, false, 0);
            }

            gameView.gameWon();
            gameView.gameOver(snek);
            gameView.updateScoreLabel();
            if (snek.getDead()) {
                stopForGameOver();
            }
        }
    }));

    public void handle(KeyEvent event) {
        KeyCode requestedDirection = controlScheme.directionFor(event.getCode());
        if (requestedDirection != null && isAcceptedDirectionInput(currentDirection, requestedDirection, keyPressed)) {
            previousDirection = currentDirection;
            currentDirection = requestedDirection;
            keyPressed = true;
            animation.play();
            gameView.turnDir(snek, previousDirection, currentDirection);
        }

        if (event.getCode().equals(KeyCode.P)) {
            togglePause();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            restartGame();
            gameView.scoreLabel.setText("Score: " + game.getScorePoints());
        }

        if (event.getCode().equals(KeyCode.PLUS)) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 50;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 50;");
            gameView.scoreLabel.setStyle("-fx-font-size: 35;");
        }

        if (event.getCode().equals(KeyCode.MINUS)) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 15;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 15;");
            gameView.scoreLabel.setStyle("-fx-font-size: 15;");
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            pauseGame();
        }
    }

    static boolean isValidDirectionChange(KeyCode currentDirection, KeyCode candidateDirection) {
        if (!candidateDirection.isArrowKey()) {
            return false;
        }

        return switch (candidateDirection) {
            case LEFT -> currentDirection != KeyCode.RIGHT;
            case RIGHT -> currentDirection != KeyCode.LEFT;
            case UP -> currentDirection != KeyCode.DOWN;
            case DOWN -> currentDirection != KeyCode.UP;
            default -> false;
        };
    }

    static boolean isAcceptedDirectionInput(KeyCode currentDirection, KeyCode candidateDirection, boolean keyPressed) {
        return !keyPressed && isValidDirectionChange(currentDirection, candidateDirection);
    }

    public void restartGame() {

        animation.jumpTo(Duration.ZERO);
        animation.stop();

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        int unusedObstacleCount = new Random().nextInt(game.getWidth() * game.getHeight() / 20) + 3;

        coinSpeedBonus = 0;
        updateAnimationRate();
        currentDirection = KeyCode.LEFT;
        previousDirection = KeyCode.LEFT;
        keyPressed = false;
        game.resetScore();
        obstacle.reset();

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.hidePauseMenu();
        gameView.updateScoreLabel();
        gameView.updateDifficultyLabel(difficultyProgression.levelForScore(game.getScore()),
                difficultyProgression.nextLevelScore(game.getScore()));

        gameView.drawGrid(coin, snek, obstacle, gameView.gc, false, 0);
    }

    public void pauseGame() {
        if (!snek.getDead()) {
            animation.pause();
            gameView.showPauseMenu();
        }
    }

    public void resumeGame() {
        if (!snek.getDead()) {
            gameView.hidePauseMenu();
            animation.play();
        }
    }

    public void returnToMainMenu() {
        animation.stop();
        ViewManager viewManager = Main.getViewManager();
        viewManager.getGameStage().close();
        viewManager.getPrimaryStage().show();
    }

    private void togglePause() {
        if (gameView.pauseMenu.isVisible()) {
            resumeGame();
        } else {
            pauseGame();
        }
    }

    private void stopForGameOver() {
        animation.stop();
    }

    private void powerCoin() {
        coinSpeedBonus = 0;
        snek.ignoreBorders(false);
        if (coin.getClass().equals(RainbowCoin.class)) {
            RainbowCoin tempCoin = (RainbowCoin) coin;
            coinSpeedBonus = tempCoin.getSpeedBonus();
        } else if (coin.getClass().equals(SilverCoin.class)){
            Random rnd = new Random();
            int added = obstacle.addObstacles(snek, coin, rnd.nextInt(game.getWidth() * game.getHeight()/ 20) + 3, rnd);
            game.decMaxScore(added);
        } else if (coin.getClass().equals(BlueCoin.class)) {
            snek.ignoreBorders(true);
        }
        game.addPoints(coin.getPoints());
    }

    private void applyAdaptiveDifficulty() {
        int score = game.getScore();
        int targetObstacles = difficultyProgression.targetObstacleCount(score);
        int missingObstacles = targetObstacles - obstacle.getObstacles().size();
        if (missingObstacles > 0) {
            int added = obstacle.addObstacles(snek, coin, missingObstacles, new Random());
            game.decMaxScore(added);
        }
        updateAnimationRate();
        gameView.updateDifficultyLabel(difficultyProgression.levelForScore(score),
                difficultyProgression.nextLevelScore(score));
    }

    private void updateAnimationRate() {
        animation.setRate(difficultyProgression.speedForScore(game.getSpeed(), game.getScore()) + coinSpeedBonus);
    }

    private void updateRecords() {
        GameRecords updatedRecords = records.include(game.getScorePoints(), snek.getBody().size() + 1);
        if (!updatedRecords.equals(records)) {
            records = updatedRecords;
            recordStore.save(records);
        }
        gameView.updateRecords(records);
    }

    private void newCoin() {
        if (game.isPowerUp()) {
            Random rnd = new Random();
            CoinKind coinKind = coinKindForRoll(rnd.nextInt(12), obstacle.getObstacles().isEmpty());
            coin = createCoin(coinKind);
        } else {
            coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
        }
    }

    static CoinKind coinKindForRoll(int roll, boolean hasNoObstacles) {
        return switch (roll) {
            case 1 -> CoinKind.GOLD;
            case 2 -> CoinKind.RAINBOW;
            case 3 -> CoinKind.BLUE;
            case 4 -> hasNoObstacles ? CoinKind.SILVER : CoinKind.STANDARD;
            default -> CoinKind.STANDARD;
        };
    }

    private Coin createCoin(CoinKind coinKind) {
        return switch (coinKind) {
            case GOLD -> new GoldCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            case RAINBOW -> new RainbowCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            case BLUE -> new BlueCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            case SILVER -> new SilverCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            case STANDARD -> new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
        };
    }
}
