package com.example.hideseek.ui;

import com.example.hideseek.controller.GameController;
import com.example.hideseek.ui.config.CellDifficulty;
import com.example.hideseek.ui.config.PlayerRole;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.List;

public class OneDimensionalWorld extends HBox {

    List<Button> cells;

    /**
     * Constructor used by GameView — wires each cell button back to the controller.
     */
    public OneDimensionalWorld(int n,
                               List<CellDifficulty> cellDifficulties,
                               PlayerRole role,
                               GameController controller) {
        setSpacing(10);
        getStyleClass().add("world-row");
        cells = new ArrayList<>(n);

        for (int i = 0; i < n; i++) {
            CellDifficulty difficulty = cellDifficulties.get(i);
            int score = mapScore(difficulty, role);

            Button cell = new Button(String.valueOf(score));
            cell.setMinSize(60, 60);
            cell.getStyleClass().addAll("world-cell",
                                        mapDifficultyClass(difficulty),
                                        mapRoleClass(role));

            // Capture the index for the lambda
            final int cellIndex = i;
            cell.setOnAction(e -> {
                // Disable the grid so the player can't click again until popup closes
                disable();
                controller.handlePlayerMove(cellIndex);
            });

            getChildren().add(cell);
            cells.add(cell);
        }
    }

    // -----------------------------------------------------------------------
    // Difficulty / role helpers
    // -----------------------------------------------------------------------

    private String mapDifficultyClass(CellDifficulty difficulty) {
        return switch (difficulty) {
            case EASY    -> "world-cell-easy";
            case NEUTRAL -> "world-cell-neutral";
            case HARD    -> "world-cell-hard";
        };
    }

    private String mapRoleClass(PlayerRole role) {
        return switch (role) {
            case HIDER  -> "world-cell-hider";
            case SEEKER -> "world-cell-seeker";
        };
    }

    private int mapScore(CellDifficulty difficulty, PlayerRole role) {
        return switch (role) {
            case HIDER -> switch (difficulty) {
                case EASY            -> 2;
                case NEUTRAL, HARD   -> 1;
            };
            case SEEKER -> switch (difficulty) {
                case EASY, NEUTRAL   -> 1;
                case HARD            -> 3;
            };
        };
    }

    // -----------------------------------------------------------------------
    // Enable / disable the entire grid (used between rounds)
    // -----------------------------------------------------------------------

    public void disable() {
        cells.forEach(cell -> cell.setDisable(true));
    }

    public void enable() {
        cells.forEach(cell -> cell.setDisable(false));
    }

    /**
     * Highlights the cell at the given index with a CSS class, then removes
     * the highlight after a short delay so the next round starts clean.
     */
    public void highlightCell(int index, String cssClass) {
        if (index < 0 || index >= cells.size()) return;
        Button cell = cells.get(index);
        cell.getStyleClass().add(cssClass);
    }

    public void clearHighlights() {
        for (Button cell : cells) {
            cell.getStyleClass().removeAll(
                "world-cell-player-choice",
                "world-cell-computer-choice",
                "world-cell-caught"
            );
        }
    }
}
