package com.example.hideseek.ui;

import com.example.hideseek.ui.LP.LP;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class LPSolutionView extends VBox {

    public LPSolutionView(LP lp, String variableSymbol, double optimalValue, double[] probabilities) {
        getStyleClass().add("root");
        setSpacing(16);
        setPadding(new Insets(18));

        Label title = new Label("LP Solution");
        title.getStyleClass().add("title-label");

        LPView lpView = new LPView(lp, variableSymbol);

        Label solutionTitle = new Label("Optimal Solution");
        solutionTitle.getStyleClass().add("section-label");

        Label optimalSolution = new Label("λ = %.4f".formatted(optimalValue));
        optimalSolution.getStyleClass().add("lp-solution-value");

        VBox optimalSolutionBox = new VBox(6, solutionTitle, optimalSolution);
        optimalSolutionBox.getStyleClass().add("lp-solution-card");

        VBox variablesBox = new VBox(6);
        variablesBox.getStyleClass().add("lp-solution-card");
        Label varsTitle = new Label("Strategy Probabilities");
        varsTitle.getStyleClass().add("section-label");
        variablesBox.getChildren().add(varsTitle);

        for (int i = 0; i < probabilities.length; i++) {
            double value = probabilities[i];
            String var = variableSymbol + toSubscript(i + 1);
            Label variableValue = new Label("%s = %.4f".formatted(var, value));
            variableValue.getStyleClass().add("lp-solution-row");
            variablesBox.getChildren().add(variableValue);
        }

        getChildren().addAll(title, lpView, optimalSolutionBox, variablesBox);
    }

    private String toSubscript(int n) {
        String digits = String.valueOf(n);
        StringBuilder sb = new StringBuilder();
        for (char ch : digits.toCharArray()) {
            sb.append((char) ('₀' + (ch - '0')));
        }
        return sb.toString();
    }
}
