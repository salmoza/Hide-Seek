package com.example.hideseek.controller;

import com.example.hideseek.HelloApplication;
import com.example.hideseek.model.GameTheoryLP;
import com.example.hideseek.model.GameWorld;
import com.example.hideseek.ui.GameView;
import com.example.hideseek.ui.SetupView;
import com.example.hideseek.ui.LP.*;
import com.example.hideseek.ui.config.CellDifficulty;
import com.example.hideseek.ui.config.InputConfiguration;
import com.example.hideseek.ui.config.PlayerRole;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.*;

public class GameController {

    private GameWorld world;
    private double[] computerProbabilities;
    private double[][] payoffMatrix;
    private InputConfiguration config;

    private int playerRoundsWon = 0;
    private int playerTotalScore = 0;
    private int computerRoundsWon = 0;
    private int computerTotalScore = 0;

    private GameView gameView;

    public void handleInputConfig(InputConfiguration configuration) {
        this.config = configuration;

        world = new GameWorld(configuration.n());
        payoffMatrix = world.buildPayoffMatrix();

        GameTheoryLP lp = new GameTheoryLP(payoffMatrix, configuration.role());
        lp.solve();
        computerProbabilities = lp.getProbabilities();
        double gameValue = lp.getGameValue();

        LP computerLpDisplay = lp.getLpFormulation();
        LP playerLpDisplay = buildPlayerLP(configuration.role(), payoffMatrix);

        String playerSymbol   = (configuration.role() == PlayerRole.HIDER) ? "h" : "s";
        String computerSymbol = (configuration.role() == PlayerRole.HIDER) ? "s" : "h";

        List<CellDifficulty> difficulties = Arrays.asList(world.getDifficulties());

        resetScores();

        gameView = new GameView(
                configuration,
                difficulties,
                payoffMatrix,
                playerLpDisplay,
                playerSymbol,
                computerLpDisplay,
                computerSymbol,
                gameValue,
                computerProbabilities,
                this
        );

        Stage stage = HelloApplication.getPrimaryStage();
        Scene scene = new Scene(gameView, stage.getScene().getWidth(), stage.getScene().getHeight());
        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/com/example/hideseek/setup.css")).toExternalForm()
        );
        stage.setScene(scene);

        if (configuration.mode().name().equals("SIMULATION")) {
            runSimulation();
        }
    }

    /**
     * Called when the human clicks a cell in interactive mode.
     */
    public void handlePlayerMove(int playerLocation) {
        int computerLocation = chooseByProbability(computerProbabilities);

        int hiderLocation  = (config.role() == PlayerRole.HIDER) ? playerLocation : computerLocation;
        int seekerLocation = (config.role() == PlayerRole.HIDER) ? computerLocation : playerLocation;

        boolean caught = (hiderLocation == seekerLocation);
        double  payoff = payoffMatrix[hiderLocation][seekerLocation];

        resolveRound(playerLocation, computerLocation);

        final int pl = playerLocation;
        final int cl = computerLocation;
        Platform.runLater(() ->
            gameView.showRoundResult(pl, cl, config.role(), caught, payoff)
        );
    }

    /**
     * Goes back to the setup screen with a fresh GameController.
     */
    public void startNewGame() {
        Stage stage = HelloApplication.getPrimaryStage();
        SetupView setupView = new SetupView();
        Scene scene = new Scene(setupView, stage.getScene().getWidth(), stage.getScene().getHeight());
        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/com/example/hideseek/setup.css")).toExternalForm()
        );
        stage.setScene(scene);
    }

    private void runSimulation() {
        Random random = new Random();
        int n = world.getN();

        for (int round = 0; round < 100; round++) {
            int playerLocation   = random.nextInt(n);
            int computerLocation = chooseByProbability(computerProbabilities);
            resolveRound(playerLocation, computerLocation);
        }

        Platform.runLater(() ->
                gameView.update(playerRoundsWon, playerTotalScore, computerRoundsWon, computerTotalScore)
        );
        gameView.interactiveMode();
    }

    private void resolveRound(int playerLocation, int computerLocation) {
        int hiderLocation  = (config.role() == PlayerRole.HIDER) ? playerLocation : computerLocation;
        int seekerLocation = (config.role() == PlayerRole.HIDER) ? computerLocation : playerLocation;

        double hiderPayoff = payoffMatrix[hiderLocation][seekerLocation];

        if (hiderLocation == seekerLocation) {
            if (config.role() == PlayerRole.SEEKER) {
                playerRoundsWon++;
                playerTotalScore += (int) Math.abs(hiderPayoff);
            } else {
                computerRoundsWon++;
                computerTotalScore += (int) Math.abs(hiderPayoff);
            }
        } else {
            if (config.role() == PlayerRole.HIDER) {
                playerRoundsWon++;
                playerTotalScore += (int) hiderPayoff;
            } else {
                computerRoundsWon++;
                computerTotalScore += (int) hiderPayoff;
            }
        }

        if (config.mode().name().equals("INTERACTIVE")) {
            final int pw = playerRoundsWon, ps = playerTotalScore;
            final int cw = computerRoundsWon, cs = computerTotalScore;
            Platform.runLater(() -> gameView.update(pw, ps, cw, cs));
        }
    }

    private int chooseByProbability(double[] probabilities) {
        double rand       = Math.random();
        double cumulative = 0.0;
        for (int i = 0; i < probabilities.length; i++) {
            cumulative += probabilities[i];
            if (rand <= cumulative) return i;
        }
        return probabilities.length - 1;
    }

    private LP buildPlayerLP(PlayerRole humanRole, double[][] matrix) {
        int n = matrix.length;
        List<Constraint> constraints = new ArrayList<>();

        if (humanRole == PlayerRole.HIDER) {
            for (int j = 0; j < n; j++) {
                double[] coeffs = new double[n + 1];
                coeffs[0] = 1.0;
                for (int i = 0; i < n; i++) coeffs[i + 1] = -matrix[i][j];
                constraints.add(new Constraint(coeffs, ConstraintType.LEQ, 0.0));
            }
            double[] sum = new double[n + 1];
            for (int i = 1; i <= n; i++) sum[i] = 1.0;
            constraints.add(new Constraint(sum, ConstraintType.EQ, 1.0));
            return new LP(OptimizationDirection.MAXIMIZE, new double[n + 1], constraints);
        } else {
            for (double[] row : matrix) {
                double[] coeffs = new double[n + 1];
                coeffs[0] = 1.0;
                for (int j = 0; j < n; j++) coeffs[j + 1] = -row[j];
                constraints.add(new Constraint(coeffs, ConstraintType.GEQ, 0.0));
            }
            double[] sum = new double[n + 1];
            for (int i = 1; i <= n; i++) sum[i] = 1.0;
            constraints.add(new Constraint(sum, ConstraintType.EQ, 1.0));
            return new LP(OptimizationDirection.MINIMIZE, new double[n + 1], constraints);
        }
    }

    public void resetScores() {
        playerRoundsWon  = 0;
        playerTotalScore = 0;
        computerRoundsWon  = 0;
        computerTotalScore = 0;
        if (gameView != null)
            gameView.update(0, 0, 0, 0);
    }
}
