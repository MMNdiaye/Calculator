package sn.ndiaye.calculator.solvers;

import sn.ndiaye.calculator.Calculation;
import sn.ndiaye.calculator.expressions.Expression;
import sn.ndiaye.calculator.expressions.FinalValueExpression;
import sn.ndiaye.calculator.expressions.NoBracketExpression;
import sn.ndiaye.calculator.expressions.NoPriorityExpression;
import sn.ndiaye.calculator.results.SolvingResult;
import sn.ndiaye.calculator.results.SolvingResult.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

public class PriorityFirstSolver implements Solver{
    private NoPriorityExpression result;
    private BigDecimal intermediateResultValue;

    @Override
    public SolvingResult solve(Expression expression) {
        if (expression instanceof NoBracketExpression expr) {
            var exprString = expr.string();
            return calculatePriority(exprString);
        }
        return new ProgramError();
    }

    private SolvingResult calculatePriority(String expr) {
        for (int i = 0; i < expr.length(); i++) {
            String operator = String.valueOf(expr.charAt(i));
            boolean foundPriority = operator.equals("*") || operator.equals("/");
            if (foundPriority) {
                int operatorIndex = i;
                var leftNum = getLeftNumberFrom(expr, operatorIndex);
                var rightNum = getRightNumberFrom(expr, operatorIndex);
                var oneLessPriority = solveOnePriority(leftNum, rightNum, operator);
                return replacePriority(
                        expr.substring(0, leftNum.index),
                        expr.substring(rightNum.index + 1),
                        oneLessPriority
                );
            }
        }

        result = new NoPriorityExpression(expr);
        return new Success(result);
    }

    private NumberSubString getLeftNumberFrom(String expr, int initialIndex) {
        NumberSubString leftNum = new NumberSubString();
        leftNum.index = initialIndex;
        leftNum.numberString = "";

        for (int i = initialIndex - 1; i >= 0; i--) {
            char value = expr.charAt(i);
            boolean hasReachedNumberLimit = List.of('+', '-', '*', '/').contains(value);
            if (hasReachedNumberLimit)
                break;

            leftNum.index--;
            leftNum.numberString = value + leftNum.numberString;
        }

        return leftNum;
    }

    private NumberSubString getRightNumberFrom(String expr, int initialIndex) {
        NumberSubString rightNum = new NumberSubString();
        rightNum.index = initialIndex;
        rightNum.numberString = "";

        for (int i = initialIndex + 1; i < expr.length(); i++) {
            char value = expr.charAt(i);
            boolean hasReachedNumberLimit = List.of('+', '-', '*', '/').contains(value);
            if (hasReachedNumberLimit)
                break;

            rightNum.index++;
            rightNum.numberString += value;
        }

        return rightNum;
    }



    private SolvingResult solveOnePriority(NumberSubString leftNum, NumberSubString rightNum,
                                           String operator){
        if (leftNum.isEmpty() || rightNum.isEmpty())
            return new SyntaxError();

        SolvingResult intermediateResult = calculateLocally(
                new BigDecimal(leftNum.numberString),
                new BigDecimal(rightNum.numberString),
                operator
        );

        return intermediateResult;

    }

    private SolvingResult calculateLocally(BigDecimal num1, BigDecimal num2, String operator) {
        try {
            intermediateResultValue = Calculation.calculate(num1, num2, operator)
                    .orElseThrow(() -> new IllegalArgumentException());
        } catch (ArithmeticException e) {
            return new MathError();
        } catch (IllegalArgumentException e) {
            return new SyntaxError();
        } catch (Exception e) {
            return new ProgramError();
        }
        return new Success(
                new NoBracketExpression(intermediateResultValue.toString()));
    }

    private SolvingResult replacePriority(String alreadySolvedExpr, String leftToSolveExpr, SolvingResult prioSolving) {
        if (prioSolving instanceof Success success
            && success.expression() instanceof NoBracketExpression result) {
            String oneLessPrioExpr = alreadySolvedExpr
                        + result.string()
                        + leftToSolveExpr;
                return calculatePriority(oneLessPrioExpr);
            }

        return prioSolving;
    }

    class NumberSubString {
        int index;
        String numberString;

        boolean isEmpty() {
            return numberString.isEmpty();
        }
    }
}
