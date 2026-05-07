package com.example.hideseek.ui.config;


public record InputConfiguration(int n,
                                  PlayerRole role,
                                  GameMode mode,
                                  boolean proximityBonus,
                                  boolean twoDWorld) {

    /** Total number of cells: N in 1D, N*N in 2D. */
    public int totalCells() {
        return twoDWorld ? n * n : n;
    }
}
