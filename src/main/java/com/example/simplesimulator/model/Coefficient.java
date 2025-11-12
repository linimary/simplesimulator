package com.example.simplesimulator.model;

import javafx.scene.shape.Rectangle;

public class Coefficient {

  private String name;
  private double value;
  private double x, y;
  private Rectangle rectangle;

  public Coefficient(String name, double value, double x, double y) {
    this.name = name;
    this.value = value;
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
