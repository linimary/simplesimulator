package com.example.simplesimulator.model;

public abstract class Element {

  protected String name;

  public Element(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
}

