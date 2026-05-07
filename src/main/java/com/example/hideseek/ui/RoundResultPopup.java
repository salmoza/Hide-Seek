package com.example.hideseek.ui;

import com.example.hideseek.model.GameWorld;
import com.example.hideseek.ui.config.PlayerRole;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;


public class RoundResultPopup extends VBox {

    public RoundResultPopup(int playerLocation,
                            int computerLocation,
                            PlayerRole playerRole,
                            boolean caught,
                            double payoff,
                            boolean proximityBonus,
                            GameWorld world,
                            Runnable onNextRound) {

        getStyleClass().add("round-popup");
        setAlignment(Pos.CENTER);
        setSpacing(0);
        setPadding(new Insets(0));
        setMaxWidth(480);
        setMinWidth(400);

        // ── Outcome banner (full-width colored strip) ──────────────────────
        boolean playerWon = (caught && playerRole == PlayerRole.SEEKER)
                         || (!caught && playerRole == PlayerRole.HIDER);

        String outcomeText;
        String bannerStyle;
        if (playerRole == PlayerRole.HIDER) {
            if (caught) {
                outcomeText  = "YOU WERE CAUGHT";
                bannerStyle  = "popup-banner-lose";
            } else {
                outcomeText  = "YOU ESCAPED!";
                bannerStyle  = "popup-banner-win";
            }
        } else {
            if (caught) {
                outcomeText  = "YOU FOUND THE HIDER!";
                bannerStyle  = "popup-banner-win";
            } else {
                outcomeText  = "THE HIDER ESCAPED";
                bannerStyle  = "popup-banner-lose";
            }
        }

        Label outcomeLabel = new Label(outcomeText);
        outcomeLabel.getStyleClass().addAll("popup-outcome-label", bannerStyle + "-text");
        outcomeLabel.setMaxWidth(Double.MAX_VALUE);
        outcomeLabel.setAlignment(Pos.CENTER);
        outcomeLabel.setWrapText(true);

        HBox banner = new HBox(outcomeLabel);
        banner.setAlignment(Pos.CENTER);
        banner.setPadding(new Insets(22, 28, 22, 28));
        banner.getStyleClass().addAll("popup-banner", bannerStyle);

        // ── Body section ───────────────────────────────────────────────────
        VBox body = new VBox(16);
        body.getStyleClass().add("popup-body");
        body.setPadding(new Insets(24, 28, 24, 28));
        body.setAlignment(Pos.CENTER_LEFT);

        // ── Move details ───────────────────────────────────────────────────
        String playerDesc   = (playerRole == PlayerRole.HIDER) ? "You hid at"        : "You searched at";
        String computerDesc = (playerRole == PlayerRole.HIDER) ? "Computer searched" : "Computer hid at";

        Label movesTitle = new Label("MOVES THIS ROUND");
        movesTitle.getStyleClass().add("popup-section-title");

        VBox movesBox = new VBox(8);
        movesBox.getStyleClass().add("popup-moves-box");
        movesBox.setPadding(new Insets(12));

        HBox playerRow = makeIconRow("▶", playerDesc + "  " + cellLabel(playerLocation, world), "popup-move-player");
        HBox compRow   = makeIconRow("◆", computerDesc + "  " + cellLabel(computerLocation, world), "popup-move-computer");
        movesBox.getChildren().addAll(playerRow, compRow);

        body.getChildren().addAll(movesTitle, movesBox);

        // ── Proximity info ─────────────────────────────────────────────────
        if (proximityBonus && !caught) {
            int hiderCell  = (playerRole == PlayerRole.HIDER) ? playerLocation  : computerLocation;
            int seekerCell = (playerRole == PlayerRole.HIDER) ? computerLocation : playerLocation;
            int dist       = world.distance(hiderCell, seekerCell);
            double mult    = GameWorld.proximityMultiplier(dist);

            if (mult < 1.0) {
                String distType = world.isTwoD() ? "Manhattan distance" : "cell(s) away";
                Label proxTitle = new Label("PROXIMITY PENALTY");
                proxTitle.getStyleClass().add("popup-section-title");

                HBox proxRow = makeIconRow(
                    "⚠",
                    "Seeker was " + dist + " " + distType
                    + "  →  score × " + mult,
                    "popup-proximity"
                );
                VBox proxBox = new VBox(8, proxRow);
                proxBox.getStyleClass().add("popup-proximity-box");
                proxBox.setPadding(new Insets(12));

                body.getChildren().addAll(proxTitle, proxBox);
            }
        }

        // ── Score ──────────────────────────────────────────────────────────
        double absPayoff = Math.abs(payoff);
        boolean playerScores = (caught && playerRole == PlayerRole.SEEKER)
                            || (!caught && playerRole == PlayerRole.HIDER);

        String scorer     = playerScores ? "YOU SCORE" : "COMPUTER SCORES";
        String pointsText = String.format("%.2f  point(s)", absPayoff);

        Label scoreTitle = new Label(scorer);
        scoreTitle.getStyleClass().add("popup-section-title");

        Label scoreAmount = new Label(pointsText);
        scoreAmount.getStyleClass().addAll("popup-score-amount",
                playerScores ? "popup-score-player" : "popup-score-computer");
        scoreAmount.setMaxWidth(Double.MAX_VALUE);
        scoreAmount.setAlignment(Pos.CENTER);

        body.getChildren().addAll(scoreTitle, scoreAmount);

        // ── Next Round button ──────────────────────────────────────────────
        Region spacer = new Region();
        spacer.setMinHeight(4);

        Button nextBtn = new Button("Next Round  ▶");
        nextBtn.getStyleClass().add("popup-next-btn");
        nextBtn.setMaxWidth(Double.MAX_VALUE);
        nextBtn.setOnAction(e -> onNextRound.run());

        body.getChildren().addAll(spacer, nextBtn);

        getChildren().addAll(banner, body);
    }

    private HBox makeIconRow(String icon, String text, String textStyleClass) {
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("popup-row-icon");

        Label textLabel = new Label(text);
        textLabel.getStyleClass().addAll("popup-row-text", textStyleClass);
        textLabel.setWrapText(true);

        HBox row = new HBox(10, iconLabel, textLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private String cellLabel(int index, GameWorld world) {
        if (!world.isTwoD()) return "Cell " + (index + 1);
        int[] rc = world.toRowCol(index);
        return "Cell " + (index + 1) + "  (R" + (rc[0] + 1) + ", C" + (rc[1] + 1) + ")";
    }
}

