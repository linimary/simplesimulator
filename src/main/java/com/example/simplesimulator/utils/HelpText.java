package com.example.simplesimulator.utils;

public class HelpText {

  public static final String HELP_TEXT =
      "HOW TO USE THE SIMULATION TOOL\n\n" +
          "This application allows you to build simple dynamic models using\n" +
          "stocks, flows, coefficients, and relations, then simulate their behavior.\n\n" +

          "-------------------------------------------\n" +
          "1. ADDING ELEMENTS\n" +
          "-------------------------------------------\n" +

          "• Stock\n" +
          "  A stock represents a quantity that accumulates over time (e.g., Rabbits).\n" +
          "  You can set its initial value, name, and minimum/maximum thresholds.\n\n" +

          "• Flow\n" +
          "  A flow changes the value of a stock (either INPUT or OUTPUT).\n" +
          "  You can:\n" +
          "    1) Use a predefined formula, or\n" +
          "    2) Write your own custom formula.\n\n" +

          "• Coefficient\n" +
          "  A simple numeric value used inside formulas.\n\n" +

          "• Relation\n" +
          "  A relation is a graphical connection between elements (usually flowing\n" +
          "  from one node to another).\n\n" +
          "  Creating a relation:\n" +
          "    - Click “Relation”\n" +
          "    - Click on the source element, then on the target element\n" +
          "    - A line appears on the canvas connecting them\n\n" +
          "  Editing the relation factor:\n" +
          "    - Right-click the graphical relation line\n" +
          "    - A dialog will appear\n" +
          "    - Enter the curve factor (a numeric value)\n\n" +

          "-------------------------------------------\n" +
          "2. CONNECTING ELEMENTS\n" +
          "-------------------------------------------\n" +
          "• For flows, choose your stock from a drop-down menu, \n" +
          "  select the flow type, and it will appear automatically.\n" +
          "• Coefficients require selecting a flow, \n" +
          "  after which a dialog will appear to enter your value or coefficient.\n" +
          "• Relations are created by selecting the source and target elements on the canvas.\n\n" +

          "-------------------------------------------\n" +
          "3. SELECTING, MOVING, EDITING\n" +
          "-------------------------------------------\n" +
          "• Click to select.\n" +
          "• Drag to move elements.\n" +
          "• Double-click on elements to rename or change values.\n" +
          "• Right-click relations to edit curve factor.\n" +
          "• Use Delete to remove the selected element.\n" +
          "• Click Reset to clear the pane.\n\n" +

          "-------------------------------------------\n" +
          "4. RUNNING THE SIMULATION\n" +
          "-------------------------------------------\n" +
          "• Press “Run Simulation” to compute the model.\n" +
          "• The table shows values at each time step.\n" +
          "• The chart displays stock trends.\n" +
          "• Make sure formulas are valid and all necessary connections exist.\n\n" +

          "-------------------------------------------\n" +
          "5. RESET / DELETE / EXPORT\n" +
          "-------------------------------------------\n" +
          "• Reset clears everything (diagram, chart, table).\n" +
          "• Delete removes only the selected object.\n" +
          "• Export saves a PNG screenshot of the entire workspace.\n\n" +

          "-------------------------------------------\n" +
          "6. TIPS\n" +
          "-------------------------------------------\n" +
          "• Start with simple formulas.\n" +
          "• Use coefficients for parameters you expect to tune.\n" +
          "• If numbers explode unexpectedly, recheck formulas and signs.\n\n" +
          "\n-------------------------------------------\n" +
          "HAPPY USAGE!\n" +
          "-------------------------------------------\n";
}
