package sn.ndiaye.calculator.solvers;

import sn.ndiaye.calculator.Calculation;
import sn.ndiaye.calculator.expressions.Expression;
import sn.ndiaye.calculator.expressions.FinalValueExpression;
import sn.ndiaye.calculator.expressions.NoPriorityExpression;
import sn.ndiaye.calculator.results.SolvingResult;
import sn.ndiaye.calculator.results.SolvingResult.*;

import java.math.BigDecimal;
import java.util.Scanner;

public class NoPrioritySolver implements Solver {
    private Scanner numbersSc;
    private Scanner operatorsSc;
    private BigDecimal calcAggregator;

    @Override
    public SolvingResult solve(Expression expression) {
        if (expression instanceof NoPriorityExpression simpleExpr) {
            String exprString = simpleExpr.string();
             return calculate(exprString);
        }
        return new ProgramError();
    }

    private SolvingResult calculate(String expr) {
        initScannersOf(expr);
        initAggregator();
        return solveSequentially();
    }

    private void initScannersOf(String expr) {
        numbersSc = new Scanner(expr).useDelimiter("[\\+\\-\\*\\/]");
        operatorsSc = new Scanner(expr).useDelimiter("\\d+");
    }

    private void initAggregator() {
        String initialNum = numbersSc.next();
        calcAggregator = new BigDecimal(initialNum);
    }

    private SolvingResult solveSequentially() {
        while (numbersSc.hasNext()) {
            String operator = operatorsSc.next();
            BigDecimal nextNumber = new BigDecimal(numbersSc.next());
            SolvingResult intermediateResult = aggregate(nextNumber, operator);
            if (!(intermediateResult instanceof EmptySuccess))
                return intermediateResult;
        }
        var finalResult = new FinalValueExpression(calcAggregator.toString());
        return new Success(finalResult);
    }

    private SolvingResult aggregate(BigDecimal number, String operator) {
        try {
            calcAggregator = Calculation.calculate(calcAggregator, number, operator)
                    .orElseThrow(() -> new IllegalArgumentException());
        } catch (ArithmeticException e) {
            return new MathError();
        } catch (IllegalArgumentException e) {
            return new SyntaxError();
        } catch (Exception e) {
            return new ProgramError();
        }
        return new EmptySuccess();
    }

}
