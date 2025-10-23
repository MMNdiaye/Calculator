package sn.ndiaye.calculator.results;

import java.math.BigDecimal;

public sealed interface SolvingResult {
    final class MathError implements SolvingResult{}
    final class SyntaxError implements SolvingResult{}
    final class ProgramError implements SolvingResult{}
    final class Success implements SolvingResult{
        private BigDecimal result;
    }
}
