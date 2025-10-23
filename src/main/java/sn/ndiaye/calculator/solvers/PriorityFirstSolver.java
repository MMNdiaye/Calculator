package sn.ndiaye.calculator.solvers;

import sn.ndiaye.calculator.Calculation;
import sn.ndiaye.calculator.expressions.Expression;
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
            String exprString = expr.string();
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
                NumberSubString leftNum = getLeftNumberFrom(expr, operatorIndex);
                NumberSubString rightNum = getRightNumberFrom(expr, operatorIndex);
                SolvingResult intermediateResult = calculateLocally(
                        new BigDecimal(leftNum.numberString),
                        new BigDecimal(rightNum.numberString),
                        operator
                );

                if (!(intermediateResult instanceof Success))
                    return intermediateResult;

                return calculatePriority(
                        expr.substring(0, leftNum.index)
                                + intermediateResultValue
                                +expr.substring(rightNum.index + 1));
            }
        }

        result = new NoPriorityExpression(expr);
        return new Success();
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
        return new Success();
    }

    @Override
    public Expression solvedExpression() throws NoSuchElementException {
        if (result  != null)
            return result;
        throw new NoSuchElementException();
    }

    class NumberSubString {
        int index;
        String numberString;
    }
}
