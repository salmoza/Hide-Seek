package com.example.hideseek;

import com.example.hideseek.controller.GameController;
import com.example.hideseek.ui.GameView;
import com.example.hideseek.ui.LP.Constraint;
import com.example.hideseek.ui.LP.ConstraintType;
import com.example.hideseek.ui.LP.LP;
import com.example.hideseek.ui.LP.OptimizationDirection;
import com.example.hideseek.ui.config.CellDifficulty;
import com.example.hideseek.ui.config.GameMode;
import com.example.hideseek.ui.config.InputConfiguration;
import com.example.hideseek.ui.config.PlayerRole;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GameViewMockApplication extends Application {
    @Override
    public void start(Stage stage) {
        InputConfiguration configuration = new InputConfiguration(8, PlayerRole.HIDER, GameMode.SIMULATION, false, false);

        List<CellDifficulty> cellDifficulties = List.of(
                CellDifficulty.EASY,
                CellDifficulty.NEUTRAL,
                CellDifficulty.HARD,
                CellDifficulty.EASY,
                CellDifficulty.HARD,
                CellDifficulty.NEUTRAL,
                CellDifficulty.EASY,
                CellDifficulty.HARD
        );

        double[][] payoff = new double[][]{
                {0.0, 1.5, -0.5, 2.0},
                {2.0, 0.0, 0.5, -1.0},
                {-1.0, 1.0, 3.0, 0.25},
                {1.2, -0.8, 0.0, 1.0}
        };

        LP playerLp = buildLPFromPayoff(payoff, OptimizationDirection.MAXIMIZE);
        LP computerLp = buildLPFromPayoff(payoff, OptimizationDirection.MINIMIZE);

        double[] probabilities = new double[]{0.25, 0.30, 0.20, 0.25};

        GameView view = new GameView(
                configuration,
                cellDifficulties,
                payoff,
                playerLp,
                "x",
                computerLp,
                "y",
                1.375,
                probabilities,
                new GameController()
        );

        Scene scene = new Scene(view);
        scene.getStylesheets().add(Objects.requireNonNull(
                GameViewMockApplication.class.getResource("setup.css")
        ).toExternalForm());

        stage.setTitle("Hide & Seek - Game View Mock");
        stage.setScene(scene);
        stage.setFullScreen(true);
        stage.show();
    }

    private static LP buildLPFromPayoff(double[][] payoff, OptimizationDirection direction) {
        int rows = payoff.length;
        int cols = payoff[0].length;

        List<Constraint> constraints = new ArrayList<>();

        for (int j = 0; j < cols; j++) {
            double[] coeffs = new double[rows + 1];
            coeffs[0] = 1.0;
            for (int i = 0; i < rows; i++) {
                coeffs[i + 1] = -payoff[i][j];
            }
            constraints.add(new Constraint(coeffs, ConstraintType.GEQ, 0.0));
        }

        double[] norm = new double[rows + 1];
        norm[0] = 0.0;
        for (int i = 0; i < rows; i++) {
            norm[i + 1] = 1.0;
        }
        constraints.add(new Constraint(norm, ConstraintType.EQ, 1.0));

        double[] objective = new double[rows + 1];
        objective[0] = 1.0;

        return new LP(direction, objective, constraints);
    }

    public static void main(String[] args) {
        launch();
    }
}

