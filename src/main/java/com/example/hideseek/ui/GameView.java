package com.example.hideseek.ui;

import com.example.hideseek.controller.GameController;
import com.example.hideseek.ui.LP.LP;
import com.example.hideseek.ui.config.CellDifficulty;
import com.example.hideseek.ui.config.InputConfiguration;
import com.example.hideseek.ui.config.PlayerRole;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

public class GameView extends StackPane {

    ResultView           resultView;
    OneDimensionalWorld  oneDimensionalWorld;
    PayoffMatrix         payoffMatrix;
    LPView               playerLp;
    LPSolutionView       computerLp;

    // Overlay container — sits on top of everything in the StackPane
    private final VBox overlayContainer;

    public GameView(InputConfiguration configuration,
                    List<CellDifficulty> cellDifficulties,
                    double[][] payoffMatrix,
                    LP playerlp,
                    String playerSymbol,
                    LP computerLp,
                    String computerSymbol,
                    double optimalValue,
                    double[] probabilities,
                    GameController controller) {

        // ── Build inner content ───────────────────────────────────────────
        VBox content = new VBox(12);
        content.getStyleClass().add("game-view");
        content.setPadding(new Insets(12));
        content.setSpacing(12);
        content.setFillWidth(true);

        resultView = new ResultView(configuration.role(), controller);
        resultView.setMaxWidth(Double.MAX_VALUE);

        // Pass the controller to OneDimensionalWorld so cells can fire handlePlayerMove
        oneDimensionalWorld = new OneDimensionalWorld(
                configuration.n(), cellDifficulties, configuration.role(), controller);

        this.payoffMatrix = new PayoffMatrix(payoffMatrix, configuration.role());

        ScrollPane worldScrollPane = new ScrollPane(oneDimensionalWorld);
        worldScrollPane.getStyleClass().addAll("game-scroll", "world-scroll");
        worldScrollPane.setFitToHeight(true);
        worldScrollPane.setFitToWidth(true);
        worldScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        worldScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        worldScrollPane.setMaxWidth(Double.MAX_VALUE);

        ScrollPane payOffScroll = new ScrollPane(this.payoffMatrix);
        payOffScroll.getStyleClass().addAll("game-scroll", "payoff-scroll");
        payOffScroll.setFitToWidth(true);
        payOffScroll.setFitToHeight(true);
        payOffScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        payOffScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        payOffScroll.setMaxWidth(Double.MAX_VALUE);

        this.playerLp   = new LPView(playerlp, playerSymbol);
        this.computerLp = new LPSolutionView(computerLp, computerSymbol, optimalValue, probabilities);

        ScrollPane playerLpScroll = new ScrollPane(this.playerLp);
        playerLpScroll.getStyleClass().addAll("game-scroll", "game-sidebar-scroll");
        playerLpScroll.setFitToWidth(true);
        playerLpScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        ScrollPane computerLpScroll = new ScrollPane(this.computerLp);
        computerLpScroll.getStyleClass().addAll("game-scroll", "game-sidebar-scroll");
        computerLpScroll.setFitToWidth(true);
        computerLpScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        TabPane tabPane = new TabPane();
        tabPane.setMaxWidth(Double.MAX_VALUE);

        Tab playerLpTab = new Tab("Player's LP");
        playerLpTab.setContent(playerLpScroll);
        playerLpTab.setClosable(false);

        Tab computerLpTab = new Tab("Computer's LP");
        computerLpTab.setContent(computerLpScroll);
        computerLpTab.setClosable(false);

        tabPane.getTabs().addAll(playerLpTab, computerLpTab);

        VBox inner = new VBox(12, resultView, worldScrollPane, payOffScroll, tabPane);
        inner.setFillWidth(true);
        inner.setMaxWidth(Double.MAX_VALUE);

        ScrollPane pageScroll = new ScrollPane(inner);
        pageScroll.getStyleClass().addAll("game-scroll", "center-scroll");
        pageScroll.setFitToWidth(true);
        pageScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pageScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        content.getChildren().add(pageScroll);

        // ── Overlay (popup layer) ─────────────────────────────────────────
        overlayContainer = new VBox();
        overlayContainer.setAlignment(Pos.CENTER);
        overlayContainer.setVisible(false);
        // Semi-transparent dark backdrop
        overlayContainer.setStyle("-fx-background-color: rgba(0,0,0,0.45);");

        // ── Stack both layers ─────────────────────────────────────────────
        getChildren().addAll(content, overlayContainer);
    }

    // ── Public API called by GameController ──────────────────────────────

    public void update(int playerRoundsWon, int playerTotalScore,
                       int computerRoundsWon, int computerTotalScore) {
        resultView.update(playerRoundsWon, playerTotalScore, computerRoundsWon, computerTotalScore);
    }

    /**
     * Disables the world grid (called after simulation finishes so no accidental clicks).
     */
    public void interactiveMode() {
        oneDimensionalWorld.disable();
    }

    /**
     * Shows the round-result popup after an interactive round.
     * Highlights chosen cells and re-enables the grid when the player
     * clicks "Next Round".
     */
    public void showRoundResult(int playerLocation,
                                int computerLocation,
                                PlayerRole playerRole,
                                boolean caught,
                                double payoff) {
        // Highlight chosen cells on the grid
        oneDimensionalWorld.clearHighlights();
        if (caught) {
            oneDimensionalWorld.highlightCell(playerLocation, "world-cell-caught");
        } else {
            oneDimensionalWorld.highlightCell(playerLocation,   "world-cell-player-choice");
            oneDimensionalWorld.highlightCell(computerLocation, "world-cell-computer-choice");
        }

        // Build popup
        RoundResultPopup popup = new RoundResultPopup(
                playerLocation,
                computerLocation,
                playerRole,
                caught,
                payoff,
                () -> {
                    // "Next Round" pressed → hide popup, clear highlights, re-enable grid
                    overlayContainer.setVisible(false);
                    overlayContainer.getChildren().clear();
                    oneDimensionalWorld.clearHighlights();
                    oneDimensionalWorld.enable();
                }
        );

        overlayContainer.getChildren().setAll(popup);
        overlayContainer.setVisible(true);
    }
}
