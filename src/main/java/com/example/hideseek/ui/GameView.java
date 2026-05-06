package com.example.hideseek.ui;

import com.example.hideseek.controller.GameController;
import com.example.hideseek.ui.LP.LP;
import com.example.hideseek.ui.config.CellDifficulty;
import com.example.hideseek.ui.config.InputConfiguration;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.VBox;

import java.util.List;


public class GameView extends VBox {
    //TODO wrap views into scroll pane
    ResultView resultView;
    OneDimensionalWorld oneDimensionalWorld;
    PayoffMatrix payoffMatrix;
    LPView playerLp;
    LPSolutionView computerLp;

    // TODO wrap these into gameConfiguration record
    public GameView(InputConfiguration configuration,
                    List<CellDifficulty> cellDifficulties,
                    double[][] payoffMatrix,
                    LP playerlp,
                    String playerSymbol,
                    LP computerLp,
                    String computerSymbol,
                    double optimalValue,
                    double[] probabilities,
                    GameController controller
    ) {
        this.getStyleClass().add("game-view");
        this.setPadding(new Insets(12));
        this.setSpacing(12);
        this.setFillWidth(true);

        resultView = new ResultView(configuration.role(), controller);
        resultView.setMaxWidth(Double.MAX_VALUE);

        oneDimensionalWorld = new OneDimensionalWorld(configuration.n(), cellDifficulties, configuration.role());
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

        this.playerLp = new LPView(playerlp, playerSymbol);
        this.computerLp = new LPSolutionView(computerLp, computerSymbol, optimalValue, probabilities);

        ScrollPane playerLpScroll = new ScrollPane(playerLp);
        playerLpScroll.getStyleClass().addAll("game-scroll", "game-sidebar-scroll");
        playerLpScroll.setFitToWidth(true);
        playerLpScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        ScrollPane computerLpScroll = new ScrollPane(this.computerLp);
        computerLpScroll.getStyleClass().addAll("game-scroll", "game-sidebar-scroll");
        computerLpScroll.setFitToWidth(true);
        computerLpScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        TabPane tabPane = new TabPane();
        tabPane.setMaxWidth(Double.MAX_VALUE);

        Tab playerLpTab = new Tab("Player's Lp");
        playerLpTab.setContent(playerLpScroll);
        playerLpTab.setClosable(false);
        Tab computerLpTab = new Tab("Computer's Lp");
        computerLpTab.setContent(computerLpScroll);
        computerLpTab.setClosable(false);
        tabPane.getTabs().addAll(playerLpTab, computerLpTab);

        VBox content = new VBox(12, resultView, worldScrollPane, payOffScroll, tabPane);
        content.setFillWidth(true);
        content.setMaxWidth(Double.MAX_VALUE);

        ScrollPane pageScroll = new ScrollPane(content);
        pageScroll.getStyleClass().addAll("game-scroll", "center-scroll");
        pageScroll.setFitToWidth(true);
        pageScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pageScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        this.getChildren().add(pageScroll);

    }

    public void update(int playerRoundsWon, int playerTotalScore, int computerRoundsWon, int computerTotalScore) {
        resultView.update(playerRoundsWon, playerTotalScore, computerRoundsWon, computerTotalScore);
    }

    public void interactiveMode() {
        oneDimensionalWorld.disable();
    }
}
