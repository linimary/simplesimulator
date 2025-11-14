package com.example.simplesimulator.model;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Coefficient extends Circle {

  private String name;

  public Coefficient(String name, double x, double y) {
    super(x, y, 7, Color.WHITE);
    this.name = name;
    setStroke(Color.BLACK);
    setStrokeWidth(2);
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
}
