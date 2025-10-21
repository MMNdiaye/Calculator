package sn.ndiaye.calculator;

import java.math.BigDecimal;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        String expression = "1 + 2 * (4 - 3) / 5";
        expression = expression.replaceAll("\\s+", "");
        String bracketlessExpression = evaluateParenthesisOf(expression);
        String result = evaluatePriority(bracketlessExpression);

    }


    public static String evaluateParenthesisOf(String expression) {
        for (int i = 0; i < expression.length(); i++) {
            char val = expression.charAt(i);
            if (val == '(') {
                String result = evaluateParenthesisOf(expression.substring(i + 1));
                return expression.substring(0, i)
                        + evaluatePriority(result)
                        + expression.substring(i + result.length() + 2);
            }

            if (val == ')') {
                return expression.substring(0, i);
            }
        }
        return expression;
    }

    public static String evaluatePriority(String expression) {
        for (int i = 0; i < expression.length(); i++) {
            String val = String.valueOf(expression.charAt(i));
            if (val.equals("*") || val.equals("/")) {
                int leftNumIndex = i;
                int rightNumIndex = i;

                String leftNum = "";
                for (int j = i - 1; j > 0; j--) {
                    char value = expression.charAt(j);
                    if (value == '+' || value == '-' || value == '*' || value == '/')
                        break;

                    leftNum = value + leftNum;
                    leftNumIndex--;
                }

                String rightNum = "";
                for (int j = i + 1; j < expression.length(); j++) {
                    char value = expression.charAt(j);
                    if (value == '+' || value == '-' || value == '*' || value == '/')
                        break;

                    rightNum += value;
                    rightNumIndex++;
                }

                return evaluatePriority(
                        expression.substring(0, leftNumIndex)
                                + calculate(leftNum, rightNum, val)
                                +expression.substring(rightNumIndex + 1));

            }
        }

       return calculate(expression).toString();
    }

    private static BigDecimal calculate(String expression) {
        Scanner numbersSc = new Scanner(expression).useDelimiter("[\\+\\-\\*\\/]");
        Scanner operatorsSc = new Scanner(expression).useDelimiter("\\d+");
        BigDecimal aggr = new BigDecimal(numbersSc.next());
        while (numbersSc.hasNext()) {
            String operator = operatorsSc.next();
            String number = numbersSc.next();
            aggr = calculate(aggr.toString(), number, operator);
        }

        return aggr;
    }

    private static BigDecimal calculate(String leftNum, String rightNum, String operator) {
        BigDecimal num1 = new BigDecimal(leftNum);
        BigDecimal num2 = new BigDecimal(rightNum);
        switch (operator) {
            case "+" -> {return num1.add(num2);}
            case "-" -> {return num1.subtract(num2);}
            case "*" -> {return num1.multiply(num2);}
            case "/" -> {return num1.divide(num2);}
        }

        throw new RuntimeException("Syntax error");
    }
}
