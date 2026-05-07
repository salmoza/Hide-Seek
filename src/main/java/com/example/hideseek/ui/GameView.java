package com.example.hideseek.ui;

import java.util.List;

import com.example.hideseek.controller.GameController;
import com.example.hideseek.model.GameWorld;
import com.example.hideseek.ui.LP.LP;
import com.example.hideseek.ui.config.CellDifficulty;
import com.example.hideseek.ui.config.InputConfiguration;
import com.example.hideseek.ui.config.PlayerRole;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class GameView extends StackPane {

    private final ResultView  resultView;
    private final InputConfiguration config;
    private final GameWorld   world;

    // Grid — one of these is non-null
    private OneDimensionalWorld oneDWorld;
    private TwoDimensionalWorld twoDWorld;

    private final VBox overlayContainer;

    public GameView(InputConfiguration configuration,
                    List<CellDifficulty> cellDifficulties,
                    double[][] payoffMatrix,
                    LP playerLp,
                    String playerSymbol,
                    LP computerLp,
                    String computerSymbol,
                    double optimalValue,
                    double[] probabilities,
                    GameController controller) {

        this.config = configuration;
        this.world  = controller.getWorld();

        resultView = new ResultView(configuration.role(), controller);
        resultView.setMaxWidth(Double.MAX_VALUE);

        // ── World grid ────────────────────────────────────────────────────
        Node worldNode;
        if (configuration.twoDWorld()) {
            twoDWorld = new TwoDimensionalWorld(
                    configuration.n(), cellDifficulties, configuration.role(), controller);
            worldNode = twoDWorld;
        } else {
            oneDWorld = new OneDimensionalWorld(
                    configuration.n(), cellDifficulties, configuration.role(), controller);
            worldNode = oneDWorld;
        }

        ScrollPane worldScroll = scroll(worldNode, "world-scroll");
        worldScroll.setFitToHeight(!configuration.twoDWorld());

        // ── Payoff matrix ─────────────────────────────────────────────────
        PayoffMatrix pm         = new PayoffMatrix(payoffMatrix, configuration.role());
        ScrollPane payoffScroll = scroll(pm, "payoff-scroll");

        // ── LP tabs ───────────────────────────────────────────────────────
        LPView         lpView     = new LPView(playerLp, playerSymbol);
        LPSolutionView lpSolution = new LPSolutionView(computerLp, computerSymbol, optimalValue, probabilities);

        TabPane tabPane = new TabPane();
        tabPane.setMaxWidth(Double.MAX_VALUE);
        Tab playerTab = new Tab("Player's LP",   scroll(lpView,     "game-sidebar-scroll"));
        Tab compTab   = new Tab("Computer's LP", scroll(lpSolution, "game-sidebar-scroll"));
        playerTab.setClosable(false);
        compTab.setClosable(false);
        tabPane.getTabs().addAll(playerTab, compTab);

        // ── Page layout ───────────────────────────────────────────────────
        VBox inner = new VBox(12, resultView, worldScroll, payoffScroll, tabPane);
        inner.setFillWidth(true);
        inner.setPadding(new Insets(12));

        ScrollPane pageScroll = scroll(inner, "center-scroll");
        pageScroll.setFitToWidth(true);
        pageScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // ── Overlay ───────────────────────────────────────────────────────
        overlayContainer = new VBox();
        overlayContainer.setAlignment(Pos.CENTER);
        overlayContainer.setVisible(false);
        overlayContainer.setStyle("-fx-background-color: rgba(0,0,0,0.45);");

        getChildren().addAll(pageScroll, overlayContainer);
    }

    // ── Public API ────────────────────────────────────────────────────────

    public void update(int playerRoundsWon, double playerTotalScore,
                       int computerRoundsWon, double computerTotalScore) {
        resultView.update(playerRoundsWon, playerTotalScore, computerRoundsWon, computerTotalScore);
    }

    public void interactiveMode() {
        disableGrid();
    }

    public void enableGrid() {
        if (oneDWorld != null) oneDWorld.enable();
        if (twoDWorld != null) twoDWorld.enable();
    }

    public void showRoundResult(int playerLocation,
                                int computerLocation,
                                PlayerRole playerRole,
                                boolean caught,
                                double payoff) {
        clearHighlights();
        if (caught) {
            highlightCell(playerLocation, "world-cell-caught");
        } else {
            highlightCell(playerLocation,   "world-cell-player-choice");
            highlightCell(computerLocation, "world-cell-computer-choice");
        }

        RoundResultPopup popup = new RoundResultPopup(
                playerLocation,
                computerLocation,
                playerRole,
                caught,
                payoff,
                config.proximityBonus(),
                world,
                () -> {
                    overlayContainer.setVisible(false);
                    overlayContainer.getChildren().clear();
                    clearHighlights();
                    enableGrid();
                }
        );

        overlayContainer.getChildren().setAll(popup);
        overlayContainer.setVisible(true);
    }

    // ── Grid delegation ───────────────────────────────────────────────────

    private void disableGrid() {
        if (oneDWorld != null) oneDWorld.disable();
        if (twoDWorld != null) twoDWorld.disable();
    }

    private void highlightCell(int index, String css) {
        if (oneDWorld != null) oneDWorld.highlightCell(index, css);
        if (twoDWorld != null) twoDWorld.highlightCell(index, css);
    }

    private void clearHighlights() {
        if (oneDWorld != null) oneDWorld.clearHighlights();
        if (twoDWorld != null) twoDWorld.clearHighlights();
    }

    // ── Helper ────────────────────────────────────────────────────────────

    private ScrollPane scroll(Node content, String cssClass) {
        ScrollPane sp = new ScrollPane(content);
        sp.getStyleClass().addAll("game-scroll", cssClass);
        sp.setFitToWidth(true);
        sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.setMaxWidth(Double.MAX_VALUE);
        return sp;
    }
}
