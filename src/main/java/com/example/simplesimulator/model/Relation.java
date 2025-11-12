package com.example.simplesimulator.model;

import javafx.scene.shape.Line;

public class Relation {

  private Stock stock;
  private Coefficient coefficient;
  private Line connection;

  public Relation(Stock stock, Coefficient coefficient) {
    this.stock = stock;
    this.coefficient = coefficient;
  }

  public Stock getStock() {
    return stock;
  }

  public void setStock(Stock stock) {
    this.stock = stock;
  }

  public Coefficient getCoefficient() {
    return coefficient;
  }

  public void setCoefficient(Coefficient coefficient) {
    this.coefficient = coefficient;
  }

  public Line getConnection() {
    return connection;
  }

  public void setConnection(Line connection) {
    this.connection = connection;
  }
}
