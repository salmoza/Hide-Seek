package com.example.hideseek.ui;

import com.example.hideseek.controller.GameController;
import com.example.hideseek.ui.config.PlayerRole;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ResultView extends HBox {
    private Label playerRoundsWon;
    private Label playerTotalScore;
    private Label RoundsWonComputer;
    private Label TotalScoreComputer;

    public ResultView(PlayerRole role, GameController controller) {
        this.setAlignment(Pos.CENTER);
        this.setSpacing(10);
        this.getStyleClass().add("result-view");

        VBox playerCard = new VBox(12);
        playerCard.getStyleClass().add("result-card");
        Label playerLabel = new Label(role.name());
        playerLabel.getStyleClass().add("result-role-label");
        playerRoundsWon = new Label("Rounds Won : 0");
        playerRoundsWon.getStyleClass().add("result-stat-label");
        playerTotalScore = new Label("Total Score : 0");
        playerTotalScore.getStyleClass().add("result-stat-label");
        playerCard.getChildren().addAll(playerLabel, playerRoundsWon, playerTotalScore);

        VBox computerCard = new VBox(12);
        computerCard.getStyleClass().add("result-card");
        Label computerLabel = new Label(role == PlayerRole.HIDER ? PlayerRole.SEEKER.name() : PlayerRole.HIDER.name());
        computerLabel.getStyleClass().add("result-role-label");
        RoundsWonComputer = new Label("Rounds Won : 0");
        RoundsWonComputer.getStyleClass().add("result-stat-label");
        TotalScoreComputer = new Label("Total Score : 0");
        TotalScoreComputer.getStyleClass().add("result-stat-label");
        computerCard.getChildren().addAll(computerLabel, RoundsWonComputer, TotalScoreComputer);

        // Reset button — clears scores but keeps same world
        Button resetButton = new Button("Reset");
        resetButton.getStyleClass().add("result-reset-btn");
        resetButton.setOnAction(e -> controller.resetScores());

        // New Game button — goes back to setup screen
        Button newGameButton = new Button("New Game");
        newGameButton.getStyleClass().add("result-reset-btn");
        newGameButton.setOnAction(e -> controller.startNewGame());

        this.getChildren().addAll(playerCard, computerCard, resetButton, newGameButton);
    }

    public void update(int playerRoundsWon, int playerTotalScore,
                       int computerRoundsWon, int computerTotalScore) {
        this.playerRoundsWon.setText("Rounds Won : " + playerRoundsWon);
        this.playerTotalScore.setText("Total Score : " + playerTotalScore);
        this.RoundsWonComputer.setText("Rounds Won : " + computerRoundsWon);
        this.TotalScoreComputer.setText("Total Score : " + computerTotalScore);
    }
}
