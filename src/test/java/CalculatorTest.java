import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.ndiaye.calculator.Calculator;
import sn.ndiaye.calculator.expressions.RawExpression;
import sn.ndiaye.calculator.results.SolvingResult;
import sn.ndiaye.calculator.results.SolvingResult.*;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class CalculatorTest {
    Calculator calculator;

    @BeforeEach
    void init() {
        calculator = new Calculator();
    }

    @Test
    void calculator_can_do_basic_addition() {
        RawExpression basic_addition = new RawExpression("1 + 1");
        calculator.calculate(basic_addition);
        BigDecimal result = calculator.getResult();
        assertThat(result).isEqualTo(BigDecimal.valueOf(2));
    }

    @Test
    void calculator_can_do_basic_subtraction() {
        RawExpression basic_addition = new RawExpression("1 - 1");
        calculator.calculate(basic_addition);
        BigDecimal result = calculator.getResult();
        assertThat(result).isEqualTo(BigDecimal.valueOf(0));
    }

    @Test
    void calculator_can_do_basic_multiplication() {
        RawExpression basic_addition = new RawExpression("2 * 3");
        calculator.calculate(basic_addition);
        BigDecimal result = calculator.getResult();
        assertThat(result).isEqualTo(BigDecimal.valueOf(6));
    }

    @Test
    void calculator_can_do_basic_division() {
        RawExpression basic_addition = new RawExpression("1 / 2");
        calculator.calculate(basic_addition);
        BigDecimal result = calculator.getResult();
        assertThat(result).isEqualTo(BigDecimal.valueOf(0.5));
    }

}
