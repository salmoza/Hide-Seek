package com.example.hideseek.model;

import com.example.hideseek.ui.LP.*;
import com.example.hideseek.ui.config.PlayerRole;
import com.example.lpsolver.simplexSolver.*;
import com.example.lpsolver.simplexSolver.DS.Matrix;
import com.example.lpsolver.simplexSolver.DS.Vector;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Formulates and solves the Hide & Seek game as a Linear Programming problem.
 * The game is a zero-sum game. We solve the COMPUTER's optimal mixed strategy.

 * ── If human is HIDER → computer is SEEKER → computer minimizes its max loss ── minimize v
 *    subject to:
 *      sum_j( q_j * payoff[i][j] ) <= v   for each hider row i
 *      sum_j( q_j ) = 1
 *      q_j >= 0

 * ── If human is SEEKER → computer is HIDER → computer maximizes its min gain ── maximize v
 *    subject to:
 *      sum_i( p_i * payoff[i][j] ) >= v   for each seeker column j
 *      sum_i( p_i ) = 1
 *      p_i >= 0
 */

public class GameTheoryLP {

    private final double[][] payoffMatrix;
    private final int n;
    private final PlayerRole humanRole;

    // Results
    private double[] probabilities;
    private double gameValue;
    private LP lpFormulation;

    public GameTheoryLP(double[][] payoffMatrix, PlayerRole humanRole) {
        this.payoffMatrix = payoffMatrix;
        this.n = payoffMatrix.length;
        this.humanRole = humanRole;
    }

    // Formulates and solves the LP.
    // After calling this, use getProbabilities() and getGameValue().

    public void solve() {
        // Shift payoff matrix to ensure all values positive (required for simplex)
        double minVal = Double.MAX_VALUE;
        for (double[] row : payoffMatrix)
            for (double val : row)
                minVal = Math.min(minVal, val);

        double shift = (minVal <= 0) ? Math.abs(minVal) + 1 : 0;
        double[][] shifted = new double[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                shifted[i][j] = payoffMatrix[i][j] + shift;

        if (humanRole == PlayerRole.SEEKER) {
            solveForComputerHider(shifted, shift);
        } else {
            solveForComputerSeeker(shifted, shift);
        }
    }


    // Computer is HIDER → maximize v
    private void solveForComputerHider(double[][] shifted, double shift) {
        // Objective: minimize -sum(y_i)  →  coefficients all -1
        double[] objective = new double[n];
        for (int i = 0; i < n; i++) objective[i] = -1.0;

        // Constraints: for each column j, sum_i(shifted[i][j] * y_i) >= 1
        // Rewrite as <= for standard simplex: -sum_i(shifted[i][j] * y_i) <= -1
        List<Constraint> constraints = new ArrayList<>();
        for (int j = 0; j < n; j++) {
            double[] coeffs = new double[n];
            for (int i = 0; i < n; i++) coeffs[i] = -shifted[i][j];
            constraints.add(new Constraint(coeffs, ConstraintType.LEQ, -1.0));
        }

        lpFormulation = new LP(OptimizationDirection.MINIMIZE, objective, constraints);
        double[] solution = callSimplex(objective, constraints);
        extractHiderProbabilities(solution, shift);
    }

    //  Computer is SEEKER → minimize v
    private void solveForComputerSeeker(double[][] shifted, double shift) {
        // Objective: minimize sum(z_j)
        double[] objective = new double[n];
        for (int j = 0; j < n; j++) objective[j] = 1.0;

        // Constraints: for each row i, sum_j(shifted[i][j] * z_j) <= 1
        List<Constraint> constraints = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double[] coeffs = new double[n];
            for (int j = 0; j < n; j++) coeffs[j] = shifted[i][j];
            constraints.add(new Constraint(coeffs, ConstraintType.LEQ, 1.0));
        }

        lpFormulation = new LP(OptimizationDirection.MINIMIZE, objective, constraints);
        double[] solution = callSimplex(objective, constraints);
        extractSeekerProbabilities(solution, shift);
    }

    // Call StandardSimplexSolver
    private double[] callSimplex(double[] objective, List<Constraint> constraints) {
        int numVars = objective.length;
        int numConstraints = constraints.size();

        // Build A matrix and b vector
        double[][] Adata = new double[numConstraints][numVars];
        double[] bdata = new double[numConstraints];
        for (int i = 0; i < numConstraints; i++) {
            Adata[i] = constraints.get(i).coefficients();
            bdata[i] = constraints.get(i).rhs();
        }

        Matrix A = new Matrix(Adata);
        Vector x = Vector.colVector(new double[numVars]); // initial x = zeros
        Vector c = Vector.colVector(objective);
        Vector b = Vector.colVector(bdata);

        // Find rows with negative RHS → need artificial variables (Two-Phase)
        Set<Integer> artificialPos = new HashSet<>();
        for (int i = 0; i < numConstraints; i++) {
            if (bdata[i] < 0) artificialPos.add(i);
        }

        Tableau finalTableau;
        if (artificialPos.isEmpty()) {
            // All RHS >= 0 → standard simplex
            StandardSimplexSolver solver = new StandardSimplexSolver();
            OnePhaseSolution solution = solver.solve(A, x, c, b);
            finalTableau = solution.tableaus().getLast();
        } else {
            // Some RHS < 0 → two-phase method
            TwoPhaseAdaptor solver = new TwoPhaseAdaptor();
            TwoPhaseSolution solution = solver.solve(A, x, c, b, artificialPos);
            finalTableau = solution.phase2().tableaus().getLast();
        }

        // Extract variable values — RHS is last column of augmented matrix
        int[] basicIndices = finalTableau.basicIndices();
        double[][] augmented = finalTableau.augmentedMatrix();
        int lastCol = augmented[0].length - 1;

        double[] result = new double[numVars];
        for (int i = 0; i < basicIndices.length; i++) {
            if (basicIndices[i] < numVars) {
                result[basicIndices[i]] = augmented[i][lastCol];
            }
        }
        return result;
    }
    private void extractHiderProbabilities(double[] solution, double shift) {
        double sum = 0;
        for (double y : solution) sum += y;

        probabilities = new double[n];
        for (int i = 0; i < n; i++)
            probabilities[i] = (sum > 0) ? solution[i] / sum : 1.0 / n;

        gameValue = (sum > 0) ? (1.0 / sum) - shift : 0;
    }

    private void extractSeekerProbabilities(double[] solution, double shift) {
        double sum = 0;
        for (double z : solution) sum += z;

        probabilities = new double[n];
        for (int j = 0; j < n; j++)
            probabilities[j] = (sum > 0) ? solution[j] / sum : 1.0 / n;

        gameValue = (sum > 0) ? (1.0 / sum) - shift : 0;
    }


    // Probability distribution over locations for the computer player
    public double[] getProbabilities() { return probabilities; }

    // The game value (expected payoff at equilibrium)
    public double getGameValue() { return gameValue; }

    // The LP formulation (for display in LPView)
    public LP getLpFormulation() { return lpFormulation; }
}