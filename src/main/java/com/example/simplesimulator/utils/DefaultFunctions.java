package com.example.simplesimulator.utils;

import java.util.*;

public class DefaultFunctions {

  private static final Map<String, Map<String, String>> DEFAULT_INPUT_FUNCTIONS = new HashMap<>();
  private static final Map<String, Map<String, String>> DEFAULT_OUTPUT_FUNCTIONS = new HashMap<>();

  static {
    Map<String, String> rabbitsInput = new HashMap<>();
    rabbitsInput.put("Rabbit Default", "Rabbits * 100/100");
    rabbitsInput.put("Rabbit Birth", "0.1 * Rabbits + 2");
    rabbitsInput.put("Rabbit Growth", "0.05 * Rabbits");
    DEFAULT_INPUT_FUNCTIONS.put("Rabbits", rabbitsInput);

    Map<String, String> rabbitsOutput = new HashMap<>();
    rabbitsOutput.put("Rabbit Default", "Rabbits * 10/100 + Foxes * 12");
    rabbitsOutput.put("Rabbit Death", "0.05 * Rabbits + 0.01 * Foxes");
    DEFAULT_OUTPUT_FUNCTIONS.put("Rabbits", rabbitsOutput);

    Map<String, String> foxesInput = new HashMap<>();
    foxesInput.put("Fox Default", "Foxes * 30/100");
    foxesInput.put("Fox Growth", "0.05 * Rabbits * Foxes");
    DEFAULT_INPUT_FUNCTIONS.put("Foxes", foxesInput);

    Map<String, String> foxesOutput = new HashMap<>();
    foxesOutput.put("Fox Default", "Foxes * 5/100");
    foxesOutput.put("Fox Death", "0.1 * Foxes");
    DEFAULT_OUTPUT_FUNCTIONS.put("Foxes", foxesOutput);
  }

  public static Map<String, Map<String, String>> getInputFunctions() {
    return DEFAULT_INPUT_FUNCTIONS;
  }

  public static Map<String, Map<String, String>> getOutputFunctions() {
    return DEFAULT_OUTPUT_FUNCTIONS;
  }
}
