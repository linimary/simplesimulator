package com.example.simplesimulator.ui;

import com.example.simplesimulator.utils.ExpressionValidator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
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
      Label label = new Label(var + " coefficient:");
      TextField tf = new TextField("1.0");
      fields.put(var, tf);
      grid.add(label, 0, row);
      grid.add(tf, 1, row);
      row++;
    }

    dialog.getDialogPane().setContent(grid);
    dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

    Optional<ButtonType> result = dialog.showAndWait();
    if (result.isPresent() && result.get() == ButtonType.OK) {
      String updatedFormula = formula;
      for (Map.Entry<String, TextField> entry : fields.entrySet()) {
        String var = entry.getKey();
        String coeff = entry.getValue().getText().trim();
        updatedFormula = updatedFormula.replaceAll(
            "\\b" + Pattern.quote(var) + "\\b",
            "(" + coeff + " * " + var + ")"
        );
      }

      if (!ExpressionValidator.isValidExpression(updatedFormula, validNames)) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText("Invalid Formula");
        alert.setContentText("The updated formula is invalid. Please try again.");
        alert.showAndWait();
        return Optional.empty();
      }

      return Optional.of(updatedFormula);
    }

    return Optional.empty();
  }

}