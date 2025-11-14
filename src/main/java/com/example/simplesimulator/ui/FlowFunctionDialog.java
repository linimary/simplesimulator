package com.example.simplesimulator.ui;

import com.example.simplesimulator.model.FlowType;
import com.example.simplesimulator.utils.DefaultFunctions;
import com.example.simplesimulator.utils.ExpressionValidator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class FlowFunctionDialog extends Dialog<String> {

  private final TextField functionField = new TextField();

  public FlowFunctionDialog(List<String> validStockNames, String initialValue, FlowType type,
      String stockName) {
    setTitle("Define Flow Function");
    setHeaderText("Use stock names below or choose a predefined formula:");

    VBox content = createDialogContent(validStockNames, initialValue, type, stockName);
    getDialogPane().setContent(content);
    getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

    Button okButton = (Button) getDialogPane().lookupButton(ButtonType.OK);
    okButton.addEventFilter(ActionEvent.ACTION, e -> {
      String expr = functionField.getText().trim();
      if (!ExpressionValidator.isValidExpression(expr, validStockNames)) {
        e.consume();
        new Alert(Alert.AlertType.ERROR,
            "Invalid expression. Check operators and stock names.\n\n" +
                "Allowed names: " + validStockNames,
            ButtonType.OK).showAndWait();
      }
    });

    setResultConverter(button -> button == ButtonType.OK ? functionField.getText().trim() : null);
  }

  private VBox createDialogContent(List<String> validStockNames, String initialValue, FlowType type,
      String stockName) {
    VBox content = new VBox(10);
    content.setPadding(new Insets(15));

    Label exampleLabel = new Label("Example: 0.1 * " + String.join(" + 0.05 * ", validStockNames));
    exampleLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

    Label variablesLabel = new Label("Variables:");
    FlowPane varPane = createVariableButtons(validStockNames);

    ComboBox<String> presetBox = createPresetBox(
        (type == FlowType.INPUT) ? DefaultFunctions.getInputFunctions()
            : DefaultFunctions.getOutputFunctions(),
        stockName,
        validStockNames
    );

    functionField.setPromptText("Enter expression (e.g. 0.1 * Rabbits)");
    if (initialValue != null && !initialValue.isBlank()) {
      functionField.setText(initialValue);
      functionField.positionCaret(initialValue.length());
    } else {
      functionField.clear();
    }

    content.getChildren().addAll(exampleLabel, variablesLabel, varPane, functionField, presetBox);
    return content;
  }

  private FlowPane createVariableButtons(List<String> validStockNames) {
    FlowPane varPane = new FlowPane(10, 10);

    for (String name : validStockNames) {
      Button b = new Button(name);
      b.setFocusTraversable(false);
      b.setOnAction(e -> insertVariable(name));
      varPane.getChildren().add(b);
    }

    return varPane;
  }

  private void insertVariable(String varName) {
    int pos = functionField.isFocused() ? functionField.getCaretPosition()
        : functionField.getText().length();
    String text = functionField.getText();

    boolean spaceBefore = pos > 0 && !Character.isWhitespace(text.charAt(pos - 1));
    boolean spaceAfter = pos < text.length() && !Character.isWhitespace(text.charAt(pos));

    String insert = (spaceBefore ? " " : "") + varName + (spaceAfter ? " " : "");

    String newText = text.substring(0, pos) + insert + text.substring(pos);
    functionField.setText(newText);
    functionField.requestFocus();
    functionField.positionCaret(pos + insert.length());
  }

  private ComboBox<String> createPresetBox(Map<String, Map<String, String>> presets,
      String stockName, List<String> validStockNames) {
    ComboBox<String> presetBox = new ComboBox<>();

    if (presets.containsKey(stockName)) {
      Map<String, String> formulas = presets.get(stockName);

      for (Map.Entry<String, String> entry : formulas.entrySet()) {
        String formulaName = entry.getKey();
        String formula = entry.getValue();

        if (new HashSet<>(validStockNames).containsAll(ExpressionValidator.getVariables(formula))) {
          presetBox.getItems().add(formulaName + " (" + formula + ")");
        }
      }
    }

    if (!presetBox.getItems().isEmpty()) {
      presetBox.setPromptText("Choose a predefined formula...");
      presetBox.setOnAction(e -> handlePresetSelection(presetBox));
    } else {
      presetBox.setVisible(false);
      presetBox.setManaged(false);
    }

    return presetBox;
  }

  private void handlePresetSelection(ComboBox<String> presetBox) {
    String selected = presetBox.getValue();

    if (selected != null) {
      int start = selected.indexOf('(');
      int end = selected.lastIndexOf(')');
      if (start >= 0 && end > start) {
        String formula = selected.substring(start + 1, end);
        functionField.setText(formula);
        functionField.positionCaret(formula.length());
      }
    }
  }

  public static Optional<String> showDialog(List<String> validStockNames, String initialValue,
      FlowType type, String stockName) {
    var dialog = new FlowFunctionDialog(validStockNames, initialValue, type,
        stockName);
    return dialog.showAndWait();
  }
}
