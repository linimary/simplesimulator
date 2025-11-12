package com.example.simplesimulator.model;

import javafx.scene.shape.Line;

public class Flow {

  private Stock from;
  private Stock to;
  private double rate;
  private Line arrow;

  public Flow(Stock from, Stock to, double rate) {
    this.from = from;
    this.to = to;
    this.rate = rate;
  }

  public Stock getFrom() {
    return from;
  }

  public void setFrom(Stock from) {
    this.from = from;
  }

  public Stock getTo() {
    return to;
  }

  public void setTo(Stock to) {
    this.to = to;
  }

  public double getRate() {
    return rate;
  }

  public void setRate(double rate) {
    this.rate = rate;
  }

  public Line getArrow() {
    return arrow;
  }

  public void setArrow(Line arrow) {
    this.arrow = arrow;
  }
}
