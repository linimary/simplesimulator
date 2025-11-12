package com.example.simplesimulator.model;

public class Stock extends Element {

  private double value;

  public Stock(String name, double value) {
    super(name);
    this.value = value;
  }

  public double getValue() {
    return value;
  }

  public void setValue(double value) {
    this.value = value;
  }
}
