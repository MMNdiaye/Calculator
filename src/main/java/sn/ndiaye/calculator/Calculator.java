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

    public Calculator(NoPrioritySolver noPrioritySolver, PriorityFirstSolver priorityFirstSolver, BracketFirstSolver bracketFirstSolver) {
        this.priorityFirstSolver = priorityFirstSolver;
        this.bracketFirstSolver = bracketFirstSolver;
        this.noPrioritySolver = noPrioritySolver;
    }

    public SolvingResult calculate(RawExpression expr){
        SolvingResult solvingBracket = bracketFirstSolver.solve(expr);
        if (!(solvingBracket instanceof Success))
            return solvingBracket;

       Expression noBracketExpr = bracketFirstSolver.solvedExpression();
       if (!(noBracketExpr instanceof NoBracketExpression))
           return new ProgramError();

       SolvingResult solvingPriorities = priorityFirstSolver.solve(expr);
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

    public BigDecimal getResult() {
        return result;
    }
}
