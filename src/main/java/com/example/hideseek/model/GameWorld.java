package com.example.hideseek.model;
import com.example.hideseek.ui.config.CellDifficulty;

import java.security.SecureRandom;
import java.util.Random;


// Represents the linear world of N places.
// Each place has a randomly assigned difficulty and score.

public class GameWorld {

    private final int n;
    private final CellDifficulty[] difficulties;
    private final int[] scores; // hider's winning score at each place

    // Score constants
    private static final int NEUTRAL_SCORE = 1;  // diagonal = -1, off-diagonal = 1
    private static final int EASY_SCORE    = 2;  // diagonal = -1, off-diagonal = 2
    private static final int HARD_SCORE    = 1;  // diagonal = -3, off-diagonal = 1
    private static final int HARD_DIAGONAL = -3;
    private static final int DEFAULT_DIAGONAL = -1;

    public GameWorld(int n) {
        this.n = n;
        this.difficulties = new CellDifficulty[n];
        this.scores = new int[n];
        generate();
    }

    // Randomly assigns a difficulty and score to each place.

    private void generate() {
        Random random = new Random();
        CellDifficulty[] types = CellDifficulty.values(); // EASY, NEUTRAL, HARD

        for (int i = 0; i < n; i++) {
            difficulties[i] = types[random.nextInt(types.length)];
            scores[i] = switch (difficulties[i]) {
                case NEUTRAL -> NEUTRAL_SCORE;
                case EASY    -> EASY_SCORE;
                case HARD    -> HARD_SCORE;
            };
        }
    }

    /*****
     * Builds the N×N hider payoff matrix from the world.

     * Matrix[i][j] = hider's payoff when hider is at i, seeker is at j:
     *   - if i == j → hider is caught → negative diagonal value
     *   - if i != j → hider is safe  → hider's score at place i
     */
    public double[][] buildPayoffMatrix() {
        double[][] matrix = new double[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    // Hider is caught — penalty depends on difficulty
                    matrix[i][j] = (difficulties[i] == CellDifficulty.HARD)
                            ? HARD_DIAGONAL
                            : DEFAULT_DIAGONAL;
                } else {
                    // Hider is safe — wins their place's score
                    matrix[i][j] = scores[i];
                }
            }
        }
        return matrix;
    }


    public int getN() { return n; }

    public CellDifficulty[] getDifficulties() { return difficulties; }

    public int[] getScores() { return scores; }

    public CellDifficulty getDifficulty(int index) { return difficulties[index]; }

    public int getScore(int index) { return scores[index]; }
}