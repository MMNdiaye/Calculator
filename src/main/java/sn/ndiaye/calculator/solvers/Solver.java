package sn.ndiaye.calculator.solvers;

import sn.ndiaye.calculator.expressions.Expression;
import sn.ndiaye.calculator.results.SolvingResult;

public interface Solver {
    SolvingResult solve(Expression expression);
    Expression solvedExpression();
}
