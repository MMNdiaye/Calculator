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

    public Calculator() {
        this.priorityFirstSolver = new PriorityFirstSolver();
        this.bracketFirstSolver = new BracketFirstSolver();
        this.noPrioritySolver = new NoPrioritySolver();
    }

    public SolvingResult calculate(RawExpression expr){
        expr = noWhiteSpace(expr);

        SolvingResult solvingBracket = bracketFirstSolver
                .solve(expr);
        if (!(solvingBracket instanceof Success noBrackets))
            return solvingBracket;

       SolvingResult solvingPriorities = priorityFirstSolver.solve(noBrackets.expression());
       if (!(solvingPriorities instanceof Success noPriorities))
           return solvingPriorities;

       SolvingResult finalSolving = noPrioritySolver.solve(noPriorities.expression());
       if (!(finalSolving instanceof Success finalResult))
           return finalSolving;

       if (!(finalResult.expression() instanceof FinalValueExpression finalExpr))
           return new ProgramError();

       return new Success(finalExpr);
    }

    private RawExpression noWhiteSpace(RawExpression rawExpression) {
        String expr = rawExpression.string();
        if(expr.contains(" ")) {
            String noWhiteSpaceExpr = expr.replaceAll("\\s+", "");
            rawExpression = new RawExpression(noWhiteSpaceExpr);
        }
        return rawExpression;
    }

}
