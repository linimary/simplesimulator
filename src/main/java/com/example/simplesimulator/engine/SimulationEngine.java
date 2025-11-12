package com.example.simplesimulator.engine;

import java.util.ArrayList;
import java.util.List;

public class SimulationEngine {

  public static class Result {

    public double time;
    public double rabbits;
    public double foxes;
    public String rabbitsStatus;
    public String foxesStatus;

    public Result(double time, double rabbits, double foxes, String rabbitsStatus,
        String foxesStatus) {
      this.time = time;
      this.rabbits = rabbits;
      this.foxes = foxes;
      this.rabbitsStatus = rabbitsStatus;
      this.foxesStatus = foxesStatus;
    }

    public double getTime() {
      return time;
    }

    public double getRabbits() {
      return rabbits;
    }

    public double getFoxes() {
      return foxes;
    }

    public String getRabbitsStatus() {
      return rabbitsStatus;
    }

    public String getFoxesStatus() {
      return foxesStatus;
    }
  }

  public static List<Result> runSimulation(double rabbits0, double foxes0, int years,
      double rabbitsMin, double rabbitsMax,
      double foxesMin, double foxesMax) {
    double rabbits = rabbits0;
    double foxes = foxes0;

    List<Result> results = new ArrayList<>();

    String rabbitsStatus = getStatus(rabbits, rabbitsMin, rabbitsMax);
    String foxesStatus = getStatus(foxes, foxesMin, foxesMax);
    results.add(new Result(0, rabbits, foxes, rabbitsStatus, foxesStatus));

    for (int t = 1; t <= years; t++) {
      double rabbitsNet = rabbits * 1.0 - (rabbits * 0.1 + foxes * 12);
      double foxesNet = foxes * 0.3 - foxes * 0.05;

      rabbits += rabbitsNet;
      foxes += foxesNet;

      rabbitsStatus = getStatus(rabbits, rabbitsMin, rabbitsMax);
      foxesStatus = getStatus(foxes, foxesMin, foxesMax);

      results.add(new Result(t, rabbits, foxes, rabbitsStatus, foxesStatus));
    }

    return results;
  }

  private static String getStatus(double value, double min, double max) {
    if (value < min) {
      return "YELLOW";
    } else if (value > max) {
      return "RED";
    } else {
      return "GREEN";
    }
  }

}