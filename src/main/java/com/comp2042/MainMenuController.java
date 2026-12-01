package com.comp2042;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.application.Platform;
import javafx.stage.Stage;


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
        Game game = new Game(gameConfig);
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
        Dialog<ButtonType> settings = new Dialog<>();
        settings.setTitle("Game Settings");
        settings.setHeaderText("Choose settings for the next game.");

        ComboBox<String> difficulty = new ComboBox<>();
        difficulty.getItems().addAll("Easy", "Normal", "Hard");
        difficulty.setValue(difficultyName(selectedGameConfig.getDifficulty()));

        ComboBox<MapSize> mapSize = new ComboBox<>();
        mapSize.getItems().addAll(MapSize.values());
        mapSize.setValue(MapSize.fromDimensions(selectedGameConfig.getGridWidth(), selectedGameConfig.getGridHeight()));

        ComboBox<String> borders = new ComboBox<>();
        borders.getItems().addAll("Walls enabled", "Wrap around borders");
        borders.setValue(selectedGameConfig.isBordersEnabled() ? "Walls enabled" : "Wrap around borders");

        GridPane fields = new GridPane();
        fields.setHgap(12);
        fields.setVgap(12);
        fields.addRow(0, new Label("Difficulty:"), difficulty);
        fields.addRow(1, new Label("Map size:"), mapSize);
        fields.addRow(2, new Label("Borders:"), borders);
        settings.getDialogPane().setContent(fields);

        ButtonType restoreDefaults = new ButtonType("Restore Defaults", ButtonBar.ButtonData.OTHER);
        ButtonType apply = new ButtonType("Apply", ButtonBar.ButtonData.OK_DONE);
        settings.getDialogPane().getButtonTypes().addAll(restoreDefaults, ButtonType.CANCEL, apply);
        Button restoreButton = (Button) settings.getDialogPane().lookupButton(restoreDefaults);
        restoreButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            GameConfig defaults = GameConfig.defaultConfig();
            difficulty.setValue(difficultyName(defaults.getDifficulty()));
            mapSize.setValue(MapSize.STANDARD);
            borders.setValue("Walls enabled");
            event.consume();
        });

        settings.showAndWait().filter(response -> response == apply).ifPresent(response -> selectedGameConfig = new GameConfig(
                mapSize.getValue().gridSize, mapSize.getValue().gridSize, selectedGameConfig.isPowerUpsEnabled(),
                difficultyCode(difficulty.getValue()), selectedGameConfig.getScorePerLevel(),
                selectedGameConfig.getMaxLevel(), selectedGameConfig.getSpeedIncrement(),
                selectedGameConfig.getObstaclesPerLevel(), "Walls enabled".equals(borders.getValue())));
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

    private enum MapSize {
        SMALL("Small (10 x 10)", 10),
        STANDARD("Standard (20 x 20)", 20),
        LARGE("Large (40 x 40)", 40),
        EXTRA_LARGE("Extra Large (80 x 80)", 80);

        private final String label;
        private final int gridSize;

        MapSize(String label, int gridSize) {
            this.label = label;
            this.gridSize = gridSize;
        }

        static MapSize fromDimensions(int width, int height) {
            for (MapSize size : values()) {
                if (size.gridSize == width && size.gridSize == height) {
                    return size;
                }
            }
            return STANDARD;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public ViewManager getViewManager() {
        return viewManager;
    }
}
