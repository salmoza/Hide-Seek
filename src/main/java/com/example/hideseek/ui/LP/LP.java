package com.example.hideseek.ui.LP;

import java.util.List;

public record LP(OptimizationDirection direction,
                 double[] objectiveCoefficients,
                 List<Constraint> constraints) {
}
