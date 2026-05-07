package com.example.hideseek.ui;

import com.example.hideseek.ui.config.PlayerRole;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

public class PayoffMatrix extends GridPane {

    // The payoff matrix is represented from the human player's point of view.
    // Rows = human player's strategies, Columns = computer's strategies.
    public PayoffMatrix(double[][] payoffMatrix, PlayerRole role) {
        this.getStyleClass().add("payoff-matrix");
        String playerHeader   = role == PlayerRole.HIDER ? "H" : "S";
        String computerHeader = role == PlayerRole.HIDER ? "S" : "H";

        // Corner label: e.g. "H\S" when human is Hider
        Label corner = new Label("%s\\%s".formatted(playerHeader, computerHeader));
        corner.getStyleClass().add("matrix-corner");
        this.add(corner, 0, 0);

        for (int i = 1; i <= payoffMatrix.length; i++) {
            // Row headers — human player's strategies (left column)
            Label rowHeader = new Label(playerHeader + i);
            rowHeader.getStyleClass().add("matrix-header");
            this.add(rowHeader, 0, i);

            // Column headers — computer's strategies (top row)
            Label colHeader = new Label(computerHeader + i);
            colHeader.getStyleClass().add("matrix-header");
            this.add(colHeader, i, 0);
        }

        for (int i = 0; i < payoffMatrix.length; i++) {
            for (int j = 0; j < payoffMatrix[0].length; j++) {
                Label cell = new Label("%.2f".formatted(payoffMatrix[i][j]));
                cell.getStyleClass().add("matrix-cell");
                this.add(cell, j + 1, i + 1);
            }
        }
    }
}
