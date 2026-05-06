package com.example.hideseek.model;
import com.example.hideseek.ui.LP.*;
import com.example.hideseek.ui.config.PlayerRole;
import com.example.lpsolver.simplexSolver.*;
import com.example.lpsolver.simplexSolver.DS.Matrix;
import com.example.lpsolver.simplexSolver.DS.Vector;
import java.util.*;

//  Formulates and solves the Hide & Seek game as a Linear Programming problem.
//  The game is a zero-sum game. We solve the COMPUTER's optimal mixed strategy.

//   If human is HIDER → computer is SEEKER → computer minimizes its max loss ── minimize v
//   If human is SEEKER → computer is HIDER → computer maximizes its min gain ── maximize v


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
        double[] objective = new double[n];
        for (int i = 0; i < n; i++) objective[i] = 1.0;

        List<Constraint> constraints = new ArrayList<>();
        for (int j = 0; j < n; j++) {
            double[] coeffs = new double[n];
            for (int i = 0; i < n; i++) coeffs[i] = shifted[i][j]; // positive now!

            constraints.add(new Constraint(coeffs, ConstraintType.GEQ, 1.0)); // GEQ with positive RHS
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
            System.arraycopy(shifted[i], 0, coeffs, 0, n);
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
        // total = original vars + surplus vars + artificial vars
        int totalVars = numVars + numConstraints + numConstraints;

        double[][] Adata = new double[numConstraints][totalVars];
        double[] bdata = new double[numConstraints];

        Set<Integer> artificialPos = new HashSet<>();

        for (int i = 0; i < numConstraints; i++) {
            // original variables
            System.arraycopy(constraints.get(i).coefficients(), 0, Adata[i], 0, numVars);

            // surplus variable (for GEQ: -1, for LEQ: +1)
            Adata[i][numVars + i] = (constraints.get(i).type() == ConstraintType.GEQ) ? -1.0 : 1.0;

            // artificial variable (always +1, always needed for GEQ)
            if (constraints.get(i).type() == ConstraintType.GEQ) {
                int artificialCol = numVars + numConstraints + i;
                Adata[i][artificialCol] = 1.0;
                artificialPos.add(artificialCol); // column index!
            }

            bdata[i] = constraints.get(i).rhs();
        }

        // extend objective with zeros for surplus and artificial vars
        double[] extObjective = Arrays.copyOf(objective, totalVars);

        Matrix A = new Matrix(Adata);
        Vector x = Vector.colVector(new double[totalVars]);
        Vector c = Vector.colVector(extObjective);
        Vector b = Vector.colVector(bdata);


        Tableau finalTableau;
        if (artificialPos.isEmpty()) {
            StandardSimplexSolver solver = new StandardSimplexSolver();
            OnePhaseSolution solution = solver.solve(A, x, c, b);
            finalTableau = solution.tableaus().getLast();
        } else {
            TwoPhaseAdaptor solver = new TwoPhaseAdaptor();
            TwoPhaseSolution solution = solver.solve(A, x, c, b, artificialPos);
            finalTableau = solution.phase2().tableaus().getLast();
        }

        int[] basicIndices = finalTableau.basicIndices();
        double[][] augmented = finalTableau.augmentedMatrix();
        int lastCol = augmented[0].length - 1;

        double[] result = new double[numVars];
        for (int i = 0; i < basicIndices.length; i++) {
            if (basicIndices[i] >= 0 && basicIndices[i] < numVars) {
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
            probabilities[i] = (sum >  0) ? solution[i] / sum : 1.0 / n;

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