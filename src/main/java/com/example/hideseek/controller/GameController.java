package com.example.hideseek.controller;

import com.example.hideseek.HelloApplication;
import com.example.hideseek.model.GameTheoryLP;
import com.example.hideseek.model.GameWorld;
import com.example.hideseek.ui.GameView;
import com.example.hideseek.ui.LP.*;
import com.example.hideseek.ui.config.CellDifficulty;
import com.example.hideseek.ui.config.InputConfiguration;
import com.example.hideseek.ui.config.PlayerRole;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.*;

public class GameController {

    // Game state
    private GameWorld world;
    private double[] computerProbabilities;
    private double[][] payoffMatrix;
    private InputConfiguration config;

    // Score tracking
    private int playerRoundsWon = 0;
    private int playerTotalScore = 0;
    private int computerRoundsWon = 0;
    private int computerTotalScore = 0;

    // Reference to the view for updates
    private GameView gameView;

    public void handleInputConfig(InputConfiguration configuration) {
        this.config = configuration;

        // Build the world
        world = new GameWorld(configuration.n());
        payoffMatrix = world.buildPayoffMatrix();

        // Solve the computer's LP
        GameTheoryLP lp = new GameTheoryLP(payoffMatrix, configuration.role());
        lp.solve();
        computerProbabilities = lp.getProbabilities();
        double gameValue = lp.getGameValue();

        // Build LP formulations for display
        LP computerLpDisplay = lp.getLpFormulation();
        LP playerLpDisplay = buildPlayerLP(configuration.role(), payoffMatrix);

        // Determine variable symbols
        // Human is hider → human uses "h", computer (seeker) uses "s"
        // Human is seeker → human uses "s", computer (hider) uses "h"
        String playerSymbol = (configuration.role() == PlayerRole.HIDER) ? "h" : "s";
        String computerSymbol = (configuration.role() == PlayerRole.HIDER) ? "s" : "h";

        // Build cell difficulties list for the world display
        List<CellDifficulty> difficulties = Arrays.asList(world.getDifficulties());

        // Reset scores for new game
        resetScores();

        // Create GameView with all required data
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

        // Load game scene
        Stage stage = HelloApplication.getPrimaryStage();
        Scene scene = new Scene(gameView, stage.getScene().getWidth(), stage.getScene().getHeight());
        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/com/example/hideseek/setup.css")).toExternalForm()
        );
        stage.setScene(scene);

        // Start the appropriate mode
        if (configuration.mode().name().equals("SIMULATION")) {
            runSimulation();
        }
        // INTERACTIVE mode: player clicks on the world to choose a location
    }


     // Called when the human player picks a location (interactive mode)
     // computerMove is chosen using the computer's mixed strategy probabilities



     // Runs 100 rounds with a random human player
     private void runSimulation() {
         Random random = new Random();
         int n = world.getN();

         for (int round = 0; round < 100; round++) {
             int playerLocation = random.nextInt(n);
             int computerLocation = chooseByProbability(computerProbabilities);
             resolveRound(playerLocation, computerLocation);
         }

         // Update UI once after all rounds are done
         Platform.runLater(() ->
                 gameView.update(playerRoundsWon, playerTotalScore, computerRoundsWon, computerTotalScore)
         );
         gameView.interactiveMode();
     }


     // Determines the outcome of one round and updates scores.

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

        // Only update UI in interactive mode (simulation updates once at the end)
        if (config.mode().name().equals("INTERACTIVE")) {
            Platform.runLater(() ->
                    gameView.update(playerRoundsWon, playerTotalScore, computerRoundsWon, computerTotalScore)
            );
        }
    }


     // Picks a location index using the probability distribution (weighted random)
    private int chooseByProbability(double[] probabilities) {
        double rand = Math.random();
        double cumulative = 0.0;
        for (int i = 0; i < probabilities.length; i++) {
            cumulative += probabilities[i];
            if (rand <= cumulative) return i;
        }
        return probabilities.length - 1; // fallback
    }


    // Builds the human player's LP for display in LPView
    private LP buildPlayerLP(PlayerRole humanRole, double[][] matrix) {
        int n = matrix.length;
        List<Constraint> constraints = new ArrayList<>();

        if (humanRole == PlayerRole.HIDER) {
            // maximize lambda
            for (int j = 0; j < n; j++) {
                double[] coeffs = new double[n + 1];
                coeffs[0] = 1.0; // lambda coefficient
                for (int i = 0; i < n; i++) {
                    coeffs[i + 1] = -matrix[i][j]; // -payoff[i][j]
                }
                constraints.add(new Constraint(coeffs, ConstraintType.LEQ, 0.0));
            }
            // sum(p_i) = 1
            double[] sumCoeffs = new double[n + 1];
            sumCoeffs[0] = 0.0;
            for (int i = 1; i <= n; i++) sumCoeffs[i] = 1.0;
            constraints.add(new Constraint(sumCoeffs, ConstraintType.EQ, 1.0));

            return new LP(OptimizationDirection.MAXIMIZE, new double[n + 1], constraints);

        } else {
            // minimize lambda
            for (double[] doubles : matrix) {
                double[] coeffs = new double[n + 1];
                coeffs[0] = 1.0; // λ coefficient
                for (int j = 0; j < n; j++) {
                    coeffs[j + 1] = -doubles[j];
                }
                constraints.add(new Constraint(coeffs, ConstraintType.GEQ, 0.0));
            }
            // sum(q_j) = 1
            double[] sumCoeffs = new double[n + 1];
            sumCoeffs[0] = 0.0;
            for (int i = 1; i <= n; i++) sumCoeffs[i] = 1.0;
            constraints.add(new Constraint(sumCoeffs, ConstraintType.EQ, 1.0));

            return new LP(OptimizationDirection.MINIMIZE, new double[n + 1], constraints);
        }
    }

    public void resetScores() {
        playerRoundsWon = 0;
        playerTotalScore = 0;
        computerRoundsWon = 0;
        computerTotalScore = 0;
        if (gameView != null)
            gameView.update(0, 0, 0, 0);
    }

}