package com.example.simplesimulator.engine;

import com.example.simplesimulator.model.Flow;
import com.example.simplesimulator.model.FlowType;
import com.example.simplesimulator.model.Stock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimulationEngine {

  public static class Result {

    private final double time;
    private final Map<String, Double> stockValues = new HashMap<>();

    public Result(double time, Map<String, Double> stockValues) {
      this.time = time;
      this.stockValues.putAll(stockValues);
    }

    public double getTime() {
      return time;
    }

    public double get(String stockName) {
      return stockValues.getOrDefault(stockName, 0.0);
    }

    public Map<String, Double> getStockValues() {
      return stockValues;
    }
  }

  public static List<Result> runSimulation(List<Stock> stocks, List<Flow> flows, int totalTime) {
    List<Result> results = new ArrayList<>();

    Map<String, Double> stockValues = new HashMap<>();
    for (Stock s : stocks) {
      stockValues.put(s.getName(), s.getInitialValue());
    }

    results.add(new Result(0, stockValues));

    for (int t = 1; t <= totalTime; t++) {
      Map<String, Double> newStockValues = new HashMap<>(stockValues);

      for (Flow f : flows) {
        double rate = f.evaluate(stockValues);
        Stock targetStock = f.getStock();

        if (f.getType() == FlowType.INPUT) {
          newStockValues.put(
              targetStock.getName(),
              newStockValues.get(targetStock.getName()) + rate
          );
        } else if (f.getType() == FlowType.OUTPUT) {
          newStockValues.put(
              targetStock.getName(),
              newStockValues.get(targetStock.getName()) - rate
          );
        }
      }

      stockValues = newStockValues;
      results.add(new Result(t, stockValues));
    }

    return results;
  }
}