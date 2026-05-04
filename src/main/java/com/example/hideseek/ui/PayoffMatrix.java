package com.example.hideseek.ui;

import com.example.hideseek.ui.config.PlayerRole;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

public class PayoffMatrix extends GridPane {

    // the payoff will be represented from the human player point of view
    // it is assumed that the payoff will be that way
    public PayoffMatrix(double[][] payoffMatrix, PlayerRole role) {
        this.getStyleClass().add("payoff-matrix");
        String playerHeader = role == PlayerRole.HIDER ? "H" : "S";
        String computerHeader = role == PlayerRole.HIDER ? "S" : "H";

        Label corner = new Label("%s//%s".formatted(playerHeader, computerHeader));
        corner.getStyleClass().add("matrix-corner");
        this.add(corner, 0, 0);

        for (int i = 1; i <= payoffMatrix.length; i++) {
            Label header = new Label(playerHeader + (i));
            header.getStyleClass().add("matrix-header");
            this.add(header, 0, i);

            header = new Label(playerHeader + (i));
            header.getStyleClass().add("matrix-header");
            this.add(header, i, 0);
        }

        for (int i = 0; i < payoffMatrix.length; i++) {
            for (int j = 0; j < payoffMatrix[0].length; j++) {
                Label cell = new Label("%s".formatted(payoffMatrix[i][j]));
                cell.getStyleClass().add("matrix-cell");
                this.add(cell, j + 1, i + 1);
            }
        }
    }
}
