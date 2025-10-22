package sn.ndiaye.calculator;

import java.math.BigDecimal;
import java.util.Optional;

public class Calculation {

    public static Optional<BigDecimal> calculate(BigDecimal num1, BigDecimal num2, String operator) {

       BigDecimal result = switch (operator) {
           case "+" : yield num1.add(num2);
           case "-" : yield num1.subtract(num2);
           case "*" : yield num1.multiply(num2);
           case "/" : yield num1.divide(num2);
           default : yield null;
        };

       return Optional.of(result);

    }
}
