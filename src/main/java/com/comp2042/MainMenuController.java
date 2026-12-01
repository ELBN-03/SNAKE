package com.comp2042;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.layout.StackPane;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.util.List;

public class MainMenuController {
    private Scene gameScene;
    private GameConfig selectedGameConfig = GameConfig.defaultConfig();

    private ViewManager viewManager = Main.getViewManager();

    public void handleStart() {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        launchSnake(gameStage, selectedGameConfig);
        gameStage.setScene(gameScene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    private void launchSnake(Stage gameStage, GameConfig gameConfig) {
        Game game = new Game(
                gameConfig.getGridWidth(),
                gameConfig.getGridHeight(),
                gameConfig.isPowerUpsEnabled(),
                gameConfig.getDifficulty()
        );
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        GameView gameView = new GameView(game);
        GameController controller = new GameController(snek, coin, game, gameView, obstacle, gameStage,
                new DifficultyProgression(gameConfig));

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane, game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());

        gameScene.setOnKeyPressed(controller::handle);

        gameView.makeScene(gameScene, snek, coin);
        gameView.bindSessionActions(controller::resumeGame, controller::restartGame, controller::returnToMainMenu);
        gamePane.getChildren().addAll(gameView.gridCanvas, gameView.gameOverLabel, gameView.gameWonLabel,
                gameView.scoreLabel, gameView.difficultyLabel, gameView.pauseMenu, gameView.gameOverMenu);
        gamePane.setPadding(new Insets(20));
        gamePane.setAlignment(gameView.gameOverLabel, Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.gameWonLabel, Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.scoreLabel, Pos.BOTTOM_CENTER);
        gamePane.setAlignment(gameView.difficultyLabel, Pos.TOP_LEFT);
    }

    public void handleSettings() {
        ChoiceDialog<String> difficultyDialog = new ChoiceDialog<>(difficultyName(selectedGameConfig.getDifficulty()),
                List.of("Easy", "Normal", "Hard"));
        difficultyDialog.setTitle("Game Settings");
        difficultyDialog.setHeaderText("Choose the starting difficulty for the next game.");
        difficultyDialog.setContentText("Difficulty:");
        difficultyDialog.showAndWait().ifPresent(selection -> selectedGameConfig = new GameConfig(
                selectedGameConfig.getGridWidth(), selectedGameConfig.getGridHeight(),
                selectedGameConfig.isPowerUpsEnabled(), difficultyCode(selection),
                selectedGameConfig.getScorePerLevel(), selectedGameConfig.getMaxLevel(),
                selectedGameConfig.getSpeedIncrement(), selectedGameConfig.getObstaclesPerLevel()));
    }

    public void handleExit() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Exit Snake? Your current session will be closed.", ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Exit Game");
        confirmation.setHeaderText("Are you sure you want to exit?");
        confirmation.showAndWait().filter(response -> response == ButtonType.YES).ifPresent(response -> Platform.exit());
    }

    private static String difficultyName(char difficulty) {
        return switch (difficulty) {
            case 'E' -> "Easy";
            case 'H' -> "Hard";
            default -> "Normal";
        };
    }

    private static char difficultyCode(String selection) {
        return switch (selection) {
            case "Easy" -> 'E';
            case "Hard" -> 'H';
            default -> 'N';
        };
    }

    public ViewManager getViewManager() {
        return viewManager;
    }
}
