package com.example.hideseek.ui;

import com.example.hideseek.ui.config.CellDifficulty;
import com.example.hideseek.ui.config.PlayerRole;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.List;

public class OneDimensionalWorld extends HBox {

    // i will assume that the cell difficulty determines the values for cells
    // the difficulty is expressed with respect to seeker
    // the values are expressed in terms of human player
    List<Button> cells;

    public OneDimensionalWorld(int n, List<CellDifficulty> cellDifficulties, PlayerRole role) {
        setSpacing(10);
        getStyleClass().add("world-row");
        cells = new ArrayList<>(n);

        for (int i = 0; i < n; i++) {
            CellDifficulty difficulty = cellDifficulties.get(i);
            int score = mapScore(difficulty, role);

            Button cell = new Button(String.valueOf(score));
            cell.setMinSize(60, 60);
            cell.getStyleClass().addAll("world-cell", mapDifficultyClass(difficulty), mapRoleClass(role));

            //TODO Call add listener to call the controller once button is clicked
            getChildren().add(cell);
            cells.add(cell);
        }
    }

    private String mapDifficultyClass(CellDifficulty difficulty) {
        return switch (difficulty) {
            case EASY -> "world-cell-easy";
            case NEUTRAL -> "world-cell-neutral";
            case HARD -> "world-cell-hard";
        };
    }

    private String mapRoleClass(PlayerRole role) {
        return switch (role) {
            case HIDER -> "world-cell-hider";
            case SEEKER -> "world-cell-seeker";
        };
    }

    private int mapScore(CellDifficulty difficulty, PlayerRole role) {

        return switch (role) {
            case HIDER -> switch (difficulty) {
                case EASY -> 2;
                case NEUTRAL, HARD -> 1;
            };
            case SEEKER -> switch (difficulty) {
                case EASY, NEUTRAL -> 1;
                case HARD -> 3;
            };
        };
    }

    public void disable() {
        cells.forEach(cell -> cell.setDisable(true));
    }

    public void enable() {
        cells.forEach(cell -> cell.setDisable(false));
    }
}
