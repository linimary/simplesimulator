package com.example.simplesimulator.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExpressionValidator {

  public static boolean isValidExpression(String expr, List<String> validNames) {
    if (expr.isBlank()) {
      return false;
    }

    int balance = 0;
    for (char c : expr.toCharArray()) {
      if (c == '(') {
        balance++;
      } else if (c == ')') {
        balance--;
      }
      if (balance < 0) {
        return false;
      }
    }
    if (balance != 0) {
      return false;
    }

    Matcher m = Pattern.compile("[\\p{L}_]+|[0-9]+(?:\\.[0-9]+)?|[+\\-*/()^]").matcher(expr);
    String prev = null;
    while (m.find()) {
      String token = m.group();

      boolean isVar = validNames.contains(token);
      boolean isNum = token.matches("[0-9]+(?:\\.[0-9]+)?");
      boolean isOp = token.matches("[+\\-*/^]");
      boolean isParen = token.equals("(") || token.equals(")");

      if (!isVar && !isNum && !isOp && !isParen) {
        return false;
      }

      if (prev != null) {
        boolean prevOperand =
            validNames.contains(prev) || prev.matches("[0-9]+(?:\\.[0-9]+)?") || prev.equals(")");
        boolean currOperand = isVar || isNum || token.equals("(");
        if (prevOperand && currOperand) {
          return false;
        }
      }

      prev = token;
    }

    return true;
  }

  public static List<String> getVariables(String expr) {
    List<String> vars = new ArrayList<>();
    Matcher m = Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*").matcher(expr);
    while (m.find()) {
      vars.add(m.group());
    }
    return vars;
  }
}
