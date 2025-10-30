import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.ndiaye.calculator.Calculator;
import sn.ndiaye.calculator.expressions.FinalValueExpression;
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
    void calculator_do_basic_addition() {
        RawExpression basic_addition = new RawExpression("1 + 1");
        var result = (Success)calculator.calculate(basic_addition);
        var value = (FinalValueExpression)result.expression();
        assertThat(value.string()).isEqualTo("2");
    }

    @Test
    void calculator_do_basic_subtraction() {
        RawExpression basic_subtraction = new RawExpression("1 - 1");
        var result = (Success)calculator.calculate(basic_subtraction);
        var value = (FinalValueExpression)result.expression();
        assertThat(value.string()).isEqualTo("0");
    }

    @Test
    void calculator_do_basic_multiplication() {
        RawExpression basic_multiplication = new RawExpression("2 * 3");
        var result = (Success)calculator.calculate(basic_multiplication);
        var value = (FinalValueExpression)result.expression();
        assertThat(value.string()).isEqualTo("6");
    }

    @Test
    void calculator_do_basic_division() {
        RawExpression basic_division = new RawExpression("1 / 2");
        var result = (Success)calculator.calculate(basic_division);
        var value = (FinalValueExpression)result.expression();
        assertThat(value.string()).isEqualTo("0.5");
    }

    @Test
    void calculator_handle_priority() {
        RawExpression expression = new RawExpression("1 + 2 * 5 - 4 / 2");
        var result = (Success)calculator.calculate(expression);
        var value = (FinalValueExpression)result.expression();
        assertThat(value.string()).isEqualTo("9");
    }

    @Test
    void calculator_handle_unfinished_operation() {
        RawExpression expression = new RawExpression("1 + 3 /");
        var result = calculator.calculate(expression);
        assertThat(result).isInstanceOf(SyntaxError.class);
    }

    @Test
    void calculator_handle_successive_operators_syntax_error() {
        RawExpression expression = new RawExpression("1 +/ 3");
        var result = calculator.calculate(expression);
        assertThat(result).isInstanceOf(SyntaxError.class);
    }

    @Test
    void calculator_handle_division_by_zero() {
        var expression = new RawExpression("1 / 0");
        var result = calculator.calculate(expression);
        assertThat(result).isInstanceOf(MathError.class);
    }

    @Test
    void calculator_handle_single_bracket_priority() {
        var expression = new RawExpression("2 * (2+3)");
        var result = (Success)calculator.calculate(expression);
        var value = (FinalValueExpression)result.expression();
        assertThat(value.string()).isEqualTo("10");
    }

    @Test
    void calculator_handle_inner_bracket_priority() {
        var expression = new RawExpression("2 * (2 * (3 - 1))");
        var result = (Success)calculator.calculate(expression);
        var value = (FinalValueExpression)result.expression();
        assertThat(value.string()).isEqualTo("8");
    }

}
