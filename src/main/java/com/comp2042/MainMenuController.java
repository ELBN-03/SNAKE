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
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.application.Platform;
import javafx.stage.Stage;


public class MainMenuController {
    private Scene gameScene;
    private GameConfig selectedGameConfig = GameConfig.defaultConfig();
    private final PreferencesRecordStore recordStore = new PreferencesRecordStore();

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
        DifficultyProgression progression = new DifficultyProgression(gameConfig);
        GameController controller = new GameController(snek, coin, game, gameView, obstacle, gameStage,
                progression, gameConfig.getControlScheme(), recordStore, recordStore.load());

        StackPane gamePane = new StackPane();
        BorderPane gameRoot = new BorderPane();
        double boardWidth = game.getWidth() * game.getMultiplier();
        double boardHeight = game.getHeight() * game.getMultiplier();
        gameScene = new Scene(gameRoot, boardWidth + 180, boardHeight);

        gameScene.setOnKeyPressed(controller::handle);

        gameView.makeScene(gameScene, snek, coin);
        gameView.updateDifficultyLabel(progression.levelForScore(game.getScore()),
                progression.nextLevelScore(game.getScore()));
        gameView.updateRecords(recordStore.load());
        gameView.bindSessionActions(controller::resumeGame, controller::restartGame, controller::returnToMainMenu);
        VBox statusBar = new VBox(14, gameView.scoreLabel, gameView.difficultyLabel, gameView.nextLevelLabel,
                gameView.bestScoreLabel, gameView.longestSnakeLabel);
        statusBar.setAlignment(Pos.TOP_LEFT);
        statusBar.setPadding(new Insets(24, 16, 24, 16));
        statusBar.setPrefWidth(180);
        statusBar.setStyle("-fx-background-color: #f4f4f4;");

        gamePane.getChildren().addAll(gameView.gridCanvas, gameView.gameWonLabel, gameView.pauseMenu, gameView.gameOverMenu);
        gamePane.setAlignment(gameView.gameWonLabel, Pos.TOP_CENTER);
        gameRoot.setCenter(gamePane);
        gameRoot.setRight(statusBar);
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

        ComboBox<ControlScheme> controls = new ComboBox<>();
        controls.getItems().addAll(ControlScheme.values());
        controls.setValue(selectedGameConfig.getControlScheme());

        GridPane fields = new GridPane();
        fields.setHgap(12);
        fields.setVgap(12);
        fields.addRow(0, new Label("Difficulty:"), difficulty);
        fields.addRow(1, new Label("Map size:"), mapSize);
        fields.addRow(2, new Label("Borders:"), borders);
        fields.addRow(3, new Label("Controls:"), controls);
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
            controls.setValue(ControlScheme.ARROW_KEYS);
            event.consume();
        });

        settings.showAndWait().filter(response -> response == apply).ifPresent(response -> selectedGameConfig = new GameConfig(
                mapSize.getValue().gridSize, mapSize.getValue().gridSize, selectedGameConfig.isPowerUpsEnabled(),
                difficultyCode(difficulty.getValue()), selectedGameConfig.getScorePerLevel(),
                selectedGameConfig.getMaxLevel(), selectedGameConfig.getSpeedIncrement(),
                selectedGameConfig.getObstaclesPerLevel(), "Walls enabled".equals(borders.getValue()), controls.getValue()));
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
