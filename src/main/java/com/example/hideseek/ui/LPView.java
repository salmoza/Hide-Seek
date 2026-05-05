package com.example.hideseek.ui;

import com.example.hideseek.ui.LP.Constraint;
import com.example.hideseek.ui.LP.LP;
import com.example.hideseek.ui.LP.ConstraintType;
import com.example.hideseek.ui.LP.OptimizationDirection;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class LPView extends VBox {

    public LPView(LP lp) {
        this(lp, "x");
    }

    public LPView(LP lp, String variableSymbol) {
        getStyleClass().add("root");
        setSpacing(12);
        setPadding(new Insets(18));

        Label title = new Label("Linear Program (formulation)");
        title.getStyleClass().add("title-label");

        Label objective = new Label((lp.direction() == OptimizationDirection.MAXIMIZE ? "Maximize " : "Minimize ") + "λ");
        objective.getStyleClass().add("lp-objective");

        VBox container = new VBox(10, title, objective);
        container.setFillWidth(true);

        VBox constraintsBox = new VBox(6);
        constraintsBox.getStyleClass().add("lp-constraints");
        for (Constraint c : lp.constraints()) {
            constraintsBox.getChildren().add(renderConstraint(c, variableSymbol));
        }

        getChildren().addAll(container, constraintsBox);
    }

    // TODO handle first term
    private HBox renderConstraint(Constraint c, String variableSym) {
        HBox constraint = new HBox(6);
        constraint.setAlignment(Pos.CENTER_LEFT);
        constraint.getStyleClass().add("lp-constraint-row");

        // first coefficient corresponds to lambda (v)
        // it should not be zero
        double lambdaCoeff = c.coefficients()[0];
        if (lambdaCoeff != 0) {
            Label lam = new Label((lambdaCoeff == 1 ? "" : String.format("%s ", lambdaCoeff)) + "λ");
            lam.getStyleClass().add("lp-term");
            constraint.getChildren().add(lam);
        }


        for (int i = 1; i < c.coefficients().length; i++) {
            double coefficient = c.coefficients()[i];
            if (coefficient == 0) continue;
            String var = variableSym + toSubscript(i);
            String text;
            if (coefficient == 1) text = "+ " + var;
            else if (coefficient == -1) text = "- " + var;
            else text = (coefficient > 0 ? "+ " : "- ") + String.format("%.2f", Math.abs(coefficient)) + " " + var;

            Label term = new Label(text);
            term.getStyleClass().add("lp-term");
            constraint.getChildren().add(term);
        }

        String symbol = switch (c.type()) {
            case LEQ -> "≤";
            case GEQ -> "≥";
            case EQ -> "=";
        };

        Label symbolLabel = new Label(symbol);
        symbolLabel.getStyleClass().add("lp-rel");
        Label rhs = new Label(String.format("%.2f", c.rhs()));
        rhs.getStyleClass().add("lp-rhs");

        constraint.getChildren().addAll(symbolLabel, rhs);
        return constraint;
    }

    protected String toSubscript(int n) {
        String digits = String.valueOf(n);
        StringBuilder sb = new StringBuilder();
        for (char ch : digits.toCharArray()) {
            sb.append((char) ('₀' + (ch - '0')));
        }
        return sb.toString();
    }


}


