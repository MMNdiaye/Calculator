package sn.ndiaye.calculator.solvers;

import sn.ndiaye.calculator.expressions.*;
import sn.ndiaye.calculator.results.BracketFindingResult;
import sn.ndiaye.calculator.results.BracketFindingResult.*;
import sn.ndiaye.calculator.results.SolvingResult;
import sn.ndiaye.calculator.results.SolvingResult.*;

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
        var findingOpeningBracketResult = findOpeningBracketIn(expr);
        switch (findingOpeningBracketResult) {
            case NoBracketFound noBr -> {
                return new Success(new NoBracketExpression(expr));
            }

            case FoundOpeningBracket opBr -> {
                return solveInnerBracketExprFrom(expr,opBr.index());
            }

            case FoundUnexpectedClosingBracket errBr -> {
                return new SyntaxError();
            }

            default -> {return new ProgramError();}
        }
    }

    private BracketFindingResult findOpeningBracketIn(String expr) {
        for (int i = 0; i < expr.length(); i++) {
                char val = expr.charAt(i);
                if (val == '(')
                    return new FoundOpeningBracket(i);
                if (val == ')')
                    return new FoundUnexpectedClosingBracket();
            }
        return new NoBracketFound();
    }

    private SolvingResult solveInnerBracketExprFrom(String expr, int opBrIndex) {
        var findingClosingBracketResult =
                findClosingBracketIn(expr.substring(opBrIndex + 1));
        switch (findingClosingBracketResult) {
            case NoBracketFound noBr -> {
                return new SyntaxError();
            }

            case FoundOpeningBracket innerOpBr -> {
                // We searched a bracket from a substring starting after opening bracket
                int innerOpBrIndex = opBrIndex + 1 + innerOpBr.index();
                var foundClosingBracket =
                        findClosingBracketIn(expr.substring(innerOpBrIndex + 1));
                if (foundClosingBracket instanceof NoBracketFound)
                    return new SyntaxError();

                if (foundClosingBracket instanceof FoundClosingBracket clsBr) {
                    // We searched clsBrIndex from a substring starting after opening bracket
                    int clsBrIndex = innerOpBrIndex + 1 + clsBr.index();
                    return solveOneBracket(expr, innerOpBrIndex, clsBrIndex);
                }


            }

            case FoundClosingBracket clsBr -> {
                // We searched clsBrIndex from a substring starting after opening bracket
                int clsBrIndex = opBrIndex + 1 + clsBr.index();
                return solveOneBracket
                        (expr, opBrIndex, clsBrIndex);

            }

            default -> {return new ProgramError();}
        }

        return new ProgramError();
    }

    private SolvingResult solveOneBracket(String expr, int opBrIndex, int clsBrIndex) {
        String exprToSolve =
                expr.substring(opBrIndex + 1, clsBrIndex);
        NoBracketExpression subExpr = new NoBracketExpression(exprToSolve);
        SolvingResult solvingPriorities = priorityFirstSolver.solve(subExpr);
        if (solvingPriorities instanceof Success noPriority
                && noPriority.expression() instanceof NoPriorityExpression noPrioExpr) {
            SolvingResult solvingExpr = noPrioritySolver.solve(noPrioExpr);
            if (solvingExpr instanceof Success result
                && result.expression() instanceof FinalValueExpression finalResult) {
                    return calculate(
                            expr.substring(0, opBrIndex)
                            + finalResult.string()
                            + expr.substring(clsBrIndex + 1)
                    );
                }

                return solvingExpr;
            }
        return solvingPriorities;
    }




    private BracketFindingResult findClosingBracketIn(String expr) {
        for (int i = 0; i < expr.length(); i++) {
                char val = expr.charAt(i);
                if (val == '(')
                    return new FoundOpeningBracket(i);
                if (val == ')')
                    return new FoundClosingBracket(i);
        }
        return new NoBracketFound();
    }



}
