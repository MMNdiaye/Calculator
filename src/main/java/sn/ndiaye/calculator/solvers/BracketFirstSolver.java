package sn.ndiaye.calculator.solvers;

import sn.ndiaye.calculator.expressions.Expression;
import sn.ndiaye.calculator.expressions.RawExpression;
import sn.ndiaye.calculator.results.SolvingResult;
import sn.ndiaye.calculator.results.SolvingResult.*;

public class BracketFirstSolver implements Solver{
    private PriorityFirstSolver priorityFirstSolver;
    private NoPrioritySolver noPrioritySolver;

    @Override
    public SolvingResult solve(Expression expression) {
        if (expression instanceof RawExpression expr) {
            String exprString = expr.string();
        }
        return new ProgramError();
    }

    /*private SolvingResult calculate(String expr) {
        for (int i = 0; i < expr.length(); i++) {
            char val = expr.charAt(i);
            if (val == '(') {
                SolvingResult result = calculate(expr.substring(i + 1));
                return expr.substring(0, i)
                        + evaluatePriority(result)
                        + expr.substring(i + result.length() + 2);
            }

            if (val == ')') {
                return expr.substring(0, i);
            }
        }
        return expr;
    }*/

    @Override
    public Expression solvedExpression() {
        return null;
    }
}
