package com.example.hideseek.ui;

import com.example.hideseek.ui.config.PlayerRole;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

/**
 * A small overlay popup shown after each interactive round.
 * It describes what happened and has a "Next Round" button.
 *
 * The popup is placed as an overlay inside GameView; GameView
 * shows it after every player click and removes it when the
 * player presses "Next Round".
 */
public class RoundResultPopup extends VBox {

    private final Runnable onNextRound;

    public RoundResultPopup(int playerLocation,
                            int computerLocation,
                            PlayerRole playerRole,
                            boolean caught,
                            double payoff,
                            Runnable onNextRound) {
        this.onNextRound = onNextRound;

        getStyleClass().add("round-popup");
        setAlignment(Pos.CENTER);
        setSpacing(14);
        setPadding(new Insets(28, 36, 28, 36));
        setMaxWidth(360);

        // ── Title ─────────────────────────────────────────────────────────
        String outcome;
        if (playerRole == PlayerRole.HIDER) {
            outcome = caught ? "You were caught! 😞" : "You escaped! 🎉";
        } else {
            outcome = caught ? "You found the hider! 🎉" : "The hider escaped! 😞";
        }

        Label titleLabel = new Label(outcome);
        titleLabel.getStyleClass().add("popup-title");
        titleLabel.setWrapText(true);

        // ── Details ───────────────────────────────────────────────────────
        String playerDesc    = (playerRole == PlayerRole.HIDER) ? "You hid at" : "You searched";
        String computerDesc  = (playerRole == PlayerRole.HIDER) ? "Computer searched" : "Computer hid at";

        Label playerMoveLabel   = new Label(playerDesc + " cell " + (playerLocation + 1));
        Label computerMoveLabel = new Label(computerDesc + " cell " + (computerLocation + 1));
        playerMoveLabel.getStyleClass().add("popup-detail");
        computerMoveLabel.getStyleClass().add("popup-detail");

        // ── Score earned this round ────────────────────────────────────────
        int absPayoff = (int) Math.abs(payoff);
        String scoreLine;
        if (caught) {
            if (playerRole == PlayerRole.HIDER) {
                scoreLine = "Computer scores " + absPayoff + " point(s)";
            } else {
                scoreLine = "You score " + absPayoff + " point(s)";
            }
        } else {
            if (playerRole == PlayerRole.HIDER) {
                scoreLine = "You score " + absPayoff + " point(s)";
            } else {
                scoreLine = "Computer scores " + absPayoff + " point(s)";
            }
        }

        Label scoreLabel = new Label(scoreLine);
        scoreLabel.getStyleClass().add("popup-score");

        // ── Next Round button ─────────────────────────────────────────────
        Button nextBtn = new Button("Next Round");
        nextBtn.getStyleClass().add("generate-btn");
        nextBtn.setMaxWidth(Double.MAX_VALUE);
        nextBtn.setOnAction(e -> onNextRound.run());

        getChildren().addAll(titleLabel, playerMoveLabel, computerMoveLabel, scoreLabel, nextBtn);
    }
}
