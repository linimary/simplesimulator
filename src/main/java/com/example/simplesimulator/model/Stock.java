package com.example.simplesimulator.model;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Stock extends Group {

  private Rectangle rectangle;
  public Label nameLabel;
  public Label valueLabel;
  private String name;
  private double initialValue;

  private List<Flow> flows = new ArrayList<>();

  private double minValue = Double.NEGATIVE_INFINITY;
  private double maxValue = Double.POSITIVE_INFINITY;

  public Stock(String name, double initialValue, double x, double y) {
    this.name = name;
    this.initialValue = initialValue;

    rectangle = new Rectangle(70, 40, Color.LIGHTGREY);
    rectangle.setStroke(Color.BLACK);
    rectangle.setArcWidth(8);
    rectangle.setArcHeight(8);

    nameLabel = new Label(name);
    valueLabel = new Label(String.valueOf(initialValue));

    rectangle.setLayoutX(0);
    rectangle.setLayoutY(0);
    nameLabel.setLayoutX(15);
    nameLabel.setLayoutY(-15);
    valueLabel.setLayoutX(15);
    valueLabel.setLayoutY(40);

    getChildren().addAll(nameLabel, rectangle, valueLabel);

    setLayoutX(x);
    setLayoutY(y);
  }

  public void setInitialValue(double initialValue) {
    this.initialValue = initialValue;
    valueLabel.setText(String.valueOf(initialValue));
  }

  public boolean hasFlowOfType(FlowType type) {
    return flows.stream().anyMatch(flow -> flow.getType() == type);
  }

  public void addFlow(Flow flow) {
    flows.add(flow);
  }

  public void removeFlow(Flow flow) {
    flows.remove(flow);
  }

  public Rectangle getRectangle() {
    return rectangle;
  }

  public String getName() {
    return name;
  }

  public double getInitialValue() {
    return initialValue;
  }

  public void setName(String name) {
    this.name = name;
    nameLabel.setText(name);
  }

  public void setMinValue(double v) {
    this.minValue = v;
  }

  public void setMaxValue(double v) {
    this.maxValue = v;
  }

  public double getMinValue() {
    return minValue;
  }

  public double getMaxValue() {
    return maxValue;
  }

  @Override
  public String toString() {
    return name;
  }
}