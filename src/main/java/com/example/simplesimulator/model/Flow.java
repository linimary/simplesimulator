package com.example.simplesimulator.model;

import javafx.scene.Group;
import javafx.scene.control.Alert;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;

public class Flow extends Group {

  private Stock stock;

  private String name;

  private FlowType type;

  private Text label;

  private Line line;

  private Group lineGroup;

  public Flow(Stock stock, String name, FlowType type) {
    if (isFlowTypeAlreadyExists(stock, type)) {
      return;
    }

    this.stock = stock;
    this.name = name;
    this.type = type;

    line = new Line();
    line.setStroke(Color.BLACK);
    line.setStrokeWidth(3);

    label = new Text(name);
    label.setStyle("-fx-font-size: 10px;");

    lineGroup = new Group(line, label);
    getChildren().add(lineGroup);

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
      startX = stockX - 50;
      startY = stockY + stockHeight / 2;
      endX = stockX;
    } else {
      startX = stockX + stockWidth;
      startY = stockY + stockHeight / 2;
      endX = stockX + stockWidth + 50;
    }
    endY = startY;

    line.setStartX(startX);
    line.setStartY(startY);
    line.setEndX(endX);
    line.setEndY(endY);

    double midX = (startX + endX) / 2;
    double midY = (startY + endY) / 2;
    label.setX(midX - label.getLayoutBounds().getWidth() / 2);
    label.setY(midY - label.getLayoutBounds().getHeight() / 2);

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
}
