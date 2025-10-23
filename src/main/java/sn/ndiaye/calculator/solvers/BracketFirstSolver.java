package sn.ndiaye.calculator.solvers;

import sn.ndiaye.calculator.expressions.Expression;
import sn.ndiaye.calculator.expressions.FinalValueExpression;
import sn.ndiaye.calculator.expressions.NoBracketExpression;
import sn.ndiaye.calculator.expressions.RawExpression;
import sn.ndiaye.calculator.results.SolvingResult;
import sn.ndiaye.calculator.results.SolvingResult.*;

import java.util.NoSuchElementException;

public class BracketFirstSolver implements Solver{
    private PriorityFirstSolver priorityFirstSolver;
    private NoPrioritySolver noPrioritySolver;
    private NoBracketExpression noBracketExpression;

    public BracketFirstSolver() {
        this.priorityFirstSolver = new PriorityFirstSolver();
        this.noPrioritySolver = new NoPrioritySolver();
    }

    @Override
    public SolvingResult solve(Expression expression) {
        if (expression instanceof RawExpression expr) {
            String exprString = expr.string();
            return calculate(exprString);
        }
        return new ProgramError();
    }

    private SolvingResult calculate(String expr) {
        for (int i = 0; i < expr.length(); i++) {
            char val = expr.charAt(i);
            if (val == '(') {
                SolvingResult result = calculate(expr.substring(i + 1));
                if (result instanceof Success) {
                    Expression solvedExpr = noPrioritySolver.solvedExpression();
                    if (solvedExpr instanceof FinalValueExpression finalExp) {
                        String solvedExprString = finalExp.string();
                        String oneLessBracketExpr = expr.substring(0, i)
                                + solvedExprString
                                + expr.substring(i + solvedExprString.length() + 2);
                        return calculate(oneLessBracketExpr);
                    }
                }

                return result;
            }

            if (val == ')') {
                SolvingResult prioritySolve = priorityFirstSolver
                        .solve(new NoBracketExpression(expr.substring(0, i)));
                if (prioritySolve instanceof Success)
                    return noPrioritySolver
                            .solve(priorityFirstSolver.solvedExpression());
            }
        }
        noBracketExpression = new NoBracketExpression(expr);
        return new Success();
    }

    @Override
    public Expression solvedExpression() throws NoSuchElementException {
        if (noBracketExpression != null)
            return noBracketExpression;
        throw new NoSuchElementException();
    }
}
