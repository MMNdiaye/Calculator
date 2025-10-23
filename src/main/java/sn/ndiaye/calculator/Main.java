package sn.ndiaye.calculator;

import sn.ndiaye.calculator.expressions.RawExpression;
import sn.ndiaye.calculator.results.SolvingResult;

import java.math.BigDecimal;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Calculator calculator = new Calculator();
        SolvingResult solvingResult = calculator.calculate(new RawExpression("1+1"));
        System.out.println(solvingResult);
        if (solvingResult instanceof SolvingResult.Success)
            System.out.println(calculator.getResult());

    }
}
