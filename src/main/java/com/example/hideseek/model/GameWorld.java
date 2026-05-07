package com.example.hideseek.model;

import java.util.Random;

import com.example.hideseek.ui.config.CellDifficulty;


public class GameWorld {

    private final int n;               // side length (1D: n cells, 2D: n×n cells)
    private final int totalCells;      // n in 1D, n*n in 2D
    private final boolean proximityBonus;
    private final boolean twoD;

    private final CellDifficulty[] difficulties;
    private final int[]            scores;

    private static final int NEUTRAL_SCORE    = 1;
    private static final int EASY_SCORE       = 2;
    private static final int HARD_SCORE       = 1;
    private static final int HARD_DIAGONAL    = -3;
    private static final int DEFAULT_DIAGONAL = -1;

    public GameWorld(int n, boolean proximityBonus, boolean twoD) {
        this.n              = n;
        this.twoD           = twoD;
        this.proximityBonus = proximityBonus;
        this.totalCells     = twoD ? n * n : n;
        this.difficulties   = new CellDifficulty[totalCells];
        this.scores         = new int[totalCells];
        generate();
    }

    public GameWorld(int n, boolean proximityBonus) { this(n, proximityBonus, false); }
    public GameWorld(int n)                         { this(n, false, false); }

    private void generate() {
        Random rng = new Random();
        CellDifficulty[] types = CellDifficulty.values();
        for (int i = 0; i < totalCells; i++) {
            difficulties[i] = types[rng.nextInt(types.length)];
            scores[i] = switch (difficulties[i]) {
                case NEUTRAL -> NEUTRAL_SCORE;
                case EASY    -> EASY_SCORE;
                case HARD    -> HARD_SCORE;
            };
        }
    }

    /**
     * Builds the totalCells × totalCells hider payoff matrix.
     *
     * matrix[i][j]:
     *   i == j  → hider caught → diagonal penalty
     *   i != j  → hider escapes → scores[i] * proximityMultiplier(distance(i,j))
     */
    public double[][] buildPayoffMatrix() {
        double[][] matrix = new double[totalCells][totalCells];
        for (int i = 0; i < totalCells; i++) {
            for (int j = 0; j < totalCells; j++) {
                if (i == j) {
                    matrix[i][j] = (difficulties[i] == CellDifficulty.HARD)
                            ? HARD_DIAGONAL : DEFAULT_DIAGONAL;
                } else {
                    double base = scores[i];
                    if (proximityBonus) {
                        base *= proximityMultiplier(distance(i, j));
                    }
                    matrix[i][j] = base;
                }
            }
        }
        return matrix;
    }

    /** Distance between cell i and cell j (1D absolute or 2D Manhattan). */
    public int distance(int i, int j) {
        if (!twoD) return Math.abs(i - j);
        int ri = i / n, ci = i % n;
        int rj = j / n, cj = j % n;
        return Math.abs(ri - rj) + Math.abs(ci - cj);
    }

    /** Converts a flat cell index to (row, col) — only meaningful in 2D. */
    public int[] toRowCol(int index) {
        return new int[]{ index / n, index % n };
    }

    public static double proximityMultiplier(int distance) {
        if (distance == 1) return 0.50;
        if (distance == 2) return 0.75;
        return 1.00;
    }

    public int getN()                         { return n; }
    public int getTotalCells()                { return totalCells; }
    public boolean isTwoD()                   { return twoD; }
    public boolean isProximityBonus()         { return proximityBonus; }
    public CellDifficulty[] getDifficulties() { return difficulties; }
    public int[] getScores()                  { return scores; }
    public CellDifficulty getDifficulty(int i){ return difficulties[i]; }
    public int getScore(int i)                { return scores[i]; }
}
