package com.example.simplesimulator.model;

import javafx.scene.shape.Rectangle;

public class Stock {

  private String name;
  private double value;
  private double minThreshold;
  private double maxThreshold;
  private double x, y;
  private Rectangle rectangle;

  public Stock(String name, double value, double min, double max, double x, double y) {
    this.name = name;
    this.value = value;
    this.minThreshold = min;
    this.maxThreshold = max;
    this.x = x;
    this.y = y;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public double getValue() {
    return value;
  }

  public void setValue(double value) {
    this.value = value;
  }

  public double getMinThreshold() {
    return minThreshold;
  }

  public void setMinThreshold(double minThreshold) {
    this.minThreshold = minThreshold;
  }

  public double getMaxThreshold() {
    return maxThreshold;
  }

  public void setMaxThreshold(double maxThreshold) {
    this.maxThreshold = maxThreshold;
  }

  public double getX() {
    return x;
  }

  public void setX(double x) {
    this.x = x;
  }

  public double getY() {
    return y;
  }

  public void setY(double y) {
    this.y = y;
  }

  public Rectangle getRectangle() {
    return rectangle;
  }

  public void setRectangle(Rectangle rectangle) {
    this.rectangle = rectangle;
  }
}
