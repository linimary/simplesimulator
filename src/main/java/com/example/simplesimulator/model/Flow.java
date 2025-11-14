package com.example.simplesimulator.model;

import java.util.Map;
import javafx.scene.Group;
import javafx.scene.control.Alert;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class Flow extends Group {

  private Stock stock;

  private String name;

  private FlowType type;

  private Text label;

  private Line line;

  private String function;

  private Text functionLabel;

  private Group lineGroup;

  private Circle flowNode;

  public Flow(Stock stock, String name, FlowType type, String function) {
    if (isFlowTypeAlreadyExists(stock, type)) {
      return;
    }

    if (function == null || function.trim().isEmpty()) {
      throw new IllegalArgumentException("Function cannot be null or empty");
    }

    this.stock = stock;
    this.name = name;
    this.type = type;
    this.function = function;

    line = new Line();
    line.setStroke(Color.BLACK);
    line.setStrokeWidth(3);

    label = new Text(name);
    label.setStyle("-fx-font-size: 10px;");

    functionLabel = new Text(function);
    functionLabel.setStyle("-fx-font-size: 9px; -fx-fill: #555;");
    flowNode = new Circle(7, Color.WHITE);
    flowNode.setStroke(Color.BLACK);
    flowNode.setStrokeWidth(2);

    lineGroup = new Group(line, label, functionLabel, flowNode);
    getChildren().add(lineGroup);

    if (functionLabel.getText().length() > 20) {
      functionLabel.setVisible(false);
      lineGroup.setOnMouseEntered(event -> functionLabel.setVisible(true));
      lineGroup.setOnMouseExited(event -> functionLabel.setVisible(false));
    } else {
      functionLabel.setVisible(true);
    }

    updatePosition();

    stock.layoutXProperty().addListener((obs, oldX, newX) -> updatePosition());
    stock.layoutYProperty().addListener((obs, oldY, newY) -> updatePosition());

    stock.addFlow(this);
  }

  private void updatePosition() {
    double stockX = stock.getLayoutX();
    double stockY = stock.getLayoutY();
    double stockWidth = stock.getRectangle().getWidth();
    double stockHeight = stock.getRectangle().getHeight();

    double startX, startY, endX, endY;

    if (type == FlowType.INPUT) {
      startX = stockX - 80;
      startY = stockY + stockHeight / 2;
      endX = stockX;
    } else {
      startX = stockX + stockWidth;
      startY = stockY + stockHeight / 2;
      endX = stockX + stockWidth + 80;
    }
    endY = startY;

    line.setStartX(startX);
    line.setStartY(startY);
    line.setEndX(endX);
    line.setEndY(endY);

    double midX = (startX + endX) / 2;
    double midY = (startY + endY) / 2;
    label.setX(midX - label.getLayoutBounds().getWidth() / 2);
    label.setY(midY - label.getLayoutBounds().getHeight() / 2 - 3);
    flowNode.setCenterX(midX);
    flowNode.setCenterY(midY);

    functionLabel.setX(startX + 3);
    functionLabel.setY(startY + 17);

    lineGroup.setLayoutX(0);
    lineGroup.setLayoutY(0);
  }

  private boolean isFlowTypeAlreadyExists(Stock stock, FlowType type) {
    if (stock.hasFlowOfType(type)) {
      Alert alert = new Alert(Alert.AlertType.ERROR);
      alert.setTitle("Error Adding Flow");
      alert.setHeaderText("Flow Creation Failed");
      alert.setContentText("A flow of type " + type + " already exists for this stock.\n" +
          "If you want to update the flow, you can double-click it.");
      alert.showAndWait();
      return true;
    }
    return false;
  }

  public double evaluate(Map<String, Double> stockValues) {
    try {
      Expression e = new ExpressionBuilder(function)
          .variables(stockValues.keySet())
          .build()
          .setVariables(stockValues);
      return e.evaluate();
    } catch (Exception ex) {
      System.err.println("Error evaluating function for flow " + name + ": " + ex.getMessage());
      return 0.0;
    }
  }

  public String getFunction() {
    return function;
  }

  public void setFunction(String function) {
    this.function = function;
    functionLabel.setText(function);

    functionLabel.setVisible(functionLabel.getText().length() <= 20);

    lineGroup.setOnMouseEntered(event -> functionLabel.setVisible(true));
    lineGroup.setOnMouseExited(event -> {
      if (functionLabel.getText().length() > 20) {
        functionLabel.setVisible(false);
      }
    });
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public FlowType getType() {
    return type;
  }

  public Text getLabel() {
    return label;
  }

  public Stock getStock() {
    return stock;
  }

  public Line getLine() {
    return line;
  }

  public Circle getFlowNode() {
    return flowNode;
  }
}
