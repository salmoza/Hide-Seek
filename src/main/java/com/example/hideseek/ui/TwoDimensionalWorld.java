package com.example.hideseek.ui;

import java.util.ArrayList;
import java.util.List;

import com.example.hideseek.controller.GameController;
import com.example.hideseek.ui.config.CellDifficulty;
import com.example.hideseek.ui.config.PlayerRole;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;


public class TwoDimensionalWorld extends VBox {

    private final int n;
    private final List<Button> cells;

    public TwoDimensionalWorld(int n,
                               List<CellDifficulty> difficulties,
                               PlayerRole role,
                               GameController controller) {
        this.n = n;
        this.cells = new ArrayList<>(n * n);

        getStyleClass().add("world-2d");
        setSpacing(4);

        // Row-coordinate labels above each column
        GridPane grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(6);
        grid.getStyleClass().add("world-grid");

        // Column headers  (C1, C2, …)
        for (int col = 0; col < n; col++) {
            Label hdr = new Label("C" + (col + 1));
            hdr.getStyleClass().add("matrix-header");
            hdr.setMinWidth(60);
            GridPane.setConstraints(hdr, col + 1, 0);
            grid.getChildren().add(hdr);
        }

        for (int row = 0; row < n; row++) {
            // Row header  (R1, R2, …)
            Label rowHdr = new Label("R" + (row + 1));
            rowHdr.getStyleClass().add("matrix-header");
            GridPane.setConstraints(rowHdr, 0, row + 1);
            grid.getChildren().add(rowHdr);

            for (int col = 0; col < n; col++) {
                int index = row * n + col;
                CellDifficulty diff = difficulties.get(index);
                int score = mapScore(diff, role);

                Button cell = new Button(String.valueOf(score));
                cell.setMinSize(60, 60);
                cell.getStyleClass().addAll(
                        "world-cell",
                        mapDifficultyClass(diff),
                        mapRoleClass(role)
                );

                final int cellIndex = index;
                cell.setOnAction(e -> {
                    disable();
                    controller.handlePlayerMove(cellIndex);
                });

                GridPane.setConstraints(cell, col + 1, row + 1);
                grid.getChildren().add(cell);
                cells.add(cell);
            }
        }

        getChildren().add(grid);
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private String mapDifficultyClass(CellDifficulty d) {
        return switch (d) {
            case EASY    -> "world-cell-easy";
            case NEUTRAL -> "world-cell-neutral";
            case HARD    -> "world-cell-hard";
        };
    }

    private String mapRoleClass(PlayerRole r) {
        return switch (r) {
            case HIDER  -> "world-cell-hider";
            case SEEKER -> "world-cell-seeker";
        };
    }

    private int mapScore(CellDifficulty d, PlayerRole r) {
        return switch (r) {
            case HIDER  -> switch (d) { case EASY -> 2; default -> 1; };
            case SEEKER -> switch (d) { case HARD -> 3; default -> 1; };
        };
    }

    // ── Enable / disable ─────────────────────────────────────────────────

    public void disable() { cells.forEach(c -> c.setDisable(true)); }
    public void enable()  { cells.forEach(c -> c.setDisable(false)); }

    public void highlightCell(int index, String cssClass) {
        if (index >= 0 && index < cells.size())
            cells.get(index).getStyleClass().add(cssClass);
    }

    public void clearHighlights() {
        for (Button cell : cells)
            cell.getStyleClass().removeAll(
                "world-cell-player-choice",
                "world-cell-computer-choice",
                "world-cell-caught"
            );
    }
}
