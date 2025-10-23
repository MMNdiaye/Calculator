package sn.ndiaye.calculator;

import sn.ndiaye.calculator.expressions.*;
import sn.ndiaye.calculator.results.SolvingResult;
import sn.ndiaye.calculator.results.SolvingResult.*;
import sn.ndiaye.calculator.solvers.BracketFirstSolver;
import sn.ndiaye.calculator.solvers.NoPrioritySolver;
import sn.ndiaye.calculator.solvers.PriorityFirstSolver;

import java.math.BigDecimal;

public class Calculator {
    private BracketFirstSolver bracketFirstSolver;
    private PriorityFirstSolver priorityFirstSolver;
    private NoPrioritySolver  noPrioritySolver;
    private BigDecimal result;

    public Calculator() {
        this.priorityFirstSolver = new PriorityFirstSolver();
        this.bracketFirstSolver = new BracketFirstSolver();
        this.noPrioritySolver = new NoPrioritySolver();
    }

    public SolvingResult calculate(RawExpression expr){
        expr = noWhiteSpace(expr);
        SolvingResult solvingBracket = bracketFirstSolver
                .solve(expr);
        if (!(solvingBracket instanceof Success))
            return solvingBracket;

       Expression noBracketExpr = bracketFirstSolver.solvedExpression();
       if (!(noBracketExpr instanceof NoBracketExpression))
           return new ProgramError();

       SolvingResult solvingPriorities = priorityFirstSolver.solve(noBracketExpr);
       if (!(solvingPriorities instanceof Success))
           return solvingPriorities;

       Expression noPrioritiesExpr = priorityFirstSolver.solvedExpression();
       if (!(noPrioritiesExpr instanceof NoPriorityExpression))
           return new ProgramError();

       SolvingResult finalSolving = noPrioritySolver.solve(noPrioritiesExpr);
       if (!(finalSolving instanceof Success))
           return finalSolving;

       Expression finalResult = noPrioritySolver.solvedExpression();
       if (!(finalResult instanceof FinalValueExpression finalExpr))
           return new ProgramError();

       result = new BigDecimal(finalExpr.string());
       return new Success();

    }

    private RawExpression noWhiteSpace(RawExpression rawExpression) {
        String expr = rawExpression.string();
        if(expr.contains(" ")) {
            String noWhiteSpaceExpr = expr.replaceAll("\\s+", "");
            rawExpression = new RawExpression(noWhiteSpaceExpr);
        }
        return rawExpression;
    }

    public BigDecimal getResult() {
        return result;
    }
}
