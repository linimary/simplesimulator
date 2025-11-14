package com.example.simplesimulator.ui;

import com.example.simplesimulator.utils.ExpressionValidator;

import java.util.*;
import java.util.regex.*;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class CoefficientEditor {

  public static Optional<String> editCoefficients(String formula, List<String> validNames) {

    List<String> variables = ExpressionValidator.getVariables(formula).stream()
        .distinct()
        .filter(validNames::contains)
        .toList();

    if (variables.isEmpty()) {
      Alert alert = new Alert(Alert.AlertType.INFORMATION);
      alert.setHeaderText("No editable variables found");
      alert.setContentText("The formula has no known variables to edit.");
      alert.showAndWait();
      return Optional.of(formula);
    }

    Dialog<ButtonType> dialog = new Dialog<>();
    dialog.setTitle("Edit Coefficients");
    dialog.setHeaderText("Adjust the coefficients for each variable");

    GridPane grid = new GridPane();
    grid.setHgap(10);
    grid.setVgap(10);
    grid.setPadding(new Insets(20));

    Map<String, TextField> fields = new HashMap<>();
    int row = 0;

    for (String var : variables) {
      double existing = extractCoefficient(formula, var);

      Label label = new Label(var + " coefficient:");
      TextField tf = new TextField(String.valueOf(existing));

      fields.put(var, tf);
      grid.add(label, 0, row);
      grid.add(tf, 1, row);

      row++;
    }

    dialog.getDialogPane().setContent(grid);
    dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

    Optional<ButtonType> result = dialog.showAndWait();
    if (result.isPresent() && result.get() == ButtonType.OK) {

      String updated = formula;

      for (String var : variables) {
        double newCoeff = Double.parseDouble(fields.get(var).getText().trim());
        updated = applyCoefficientClean(updated, var, newCoeff);
      }

      if (!ExpressionValidator.isValidExpression(updated, validNames)) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText("Invalid Formula");
        alert.setContentText("The updated formula is invalid.");
        alert.showAndWait();
        return Optional.empty();
      }

      return Optional.of(updated);
    }

    return Optional.empty();
  }

  private static double extractCoefficient(String expr, String var) {

    Pattern p1 = Pattern.compile(String.format("(\\d+(?:\\.\\d+)?)\\s*\\*\\s*(%s)", var));
    Matcher m1 = p1.matcher(expr);
    if (m1.find()) {
      return Double.parseDouble(m1.group(1));
    }

    Pattern p2 = Pattern.compile(String.format("(%s)\\s*\\*\\s*(\\d+(?:\\.\\d+)?)", var));
    Matcher m2 = p2.matcher(expr);
    if (m2.find()) {
      return Double.parseDouble(m2.group(2));
    }

    return 1.0;
  }

  private static String applyCoefficientClean(String expr, String var, double newCoeff) {

    expr = expr.replaceAll(
        String.format("(\\d+(?:\\.\\d+)?)\\s*\\*\\s*(%s)", var),
        var
    );

    expr = expr.replaceAll(
        String.format("(%s)\\s*\\*\\s*(\\d+(?:\\.\\d+)?)", var),
        var
    );

    expr = expr.replaceAll(
        String.format("\\b(%s)\\b", var),
        newCoeff + " * " + var
    );

    return expr;
  }
}