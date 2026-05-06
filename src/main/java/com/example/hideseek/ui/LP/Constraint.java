package com.example.hideseek.ui.LP;

// first coefficient slot is always v, RHS is always 0 after rearranging
// e.g.  v -2p₁ +- p₂  ≥ 0 (this will be the assumed form)
public record Constraint(double[] coefficients, ConstraintType type, double rhs) {

}

