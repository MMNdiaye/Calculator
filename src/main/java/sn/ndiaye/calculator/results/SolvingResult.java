package sn.ndiaye.calculator.results;

import sn.ndiaye.calculator.expressions.Expression;

import java.math.BigDecimal;

public sealed interface SolvingResult {
    final class MathError implements SolvingResult{}
    final class SyntaxError implements SolvingResult{}
    final class ProgramError implements SolvingResult{}
    record Success(Expression expression) implements SolvingResult{}
    final class EmptySuccess implements SolvingResult {}
}
