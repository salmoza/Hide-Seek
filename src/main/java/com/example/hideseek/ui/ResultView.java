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
    private Label roundsWonComputer;
    private Label totalScoreComputer;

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
        playerTotalScore = new Label("Total Score : 0.00");
        playerTotalScore.getStyleClass().add("result-stat-label");
        playerCard.getChildren().addAll(playerLabel, playerRoundsWon, playerTotalScore);

        VBox computerCard = new VBox(12);
        computerCard.getStyleClass().add("result-card");
        Label computerLabel = new Label(role == PlayerRole.HIDER ? PlayerRole.SEEKER.name() : PlayerRole.HIDER.name());
        computerLabel.getStyleClass().add("result-role-label");
        roundsWonComputer = new Label("Rounds Won : 0");
        roundsWonComputer.getStyleClass().add("result-stat-label");
        totalScoreComputer = new Label("Total Score : 0.00");
        totalScoreComputer.getStyleClass().add("result-stat-label");
        computerCard.getChildren().addAll(computerLabel, roundsWonComputer, totalScoreComputer);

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

    public void update(int playerRoundsWon, double playerTotalScore,
                       int computerRoundsWon, double computerTotalScore) {
        this.playerRoundsWon.setText("Rounds Won : " + playerRoundsWon);
        this.playerTotalScore.setText("Total Score : %.2f".formatted(playerTotalScore));
        this.roundsWonComputer.setText("Rounds Won : " + computerRoundsWon);
        this.totalScoreComputer.setText("Total Score : %.2f".formatted(computerTotalScore));
    }
}
