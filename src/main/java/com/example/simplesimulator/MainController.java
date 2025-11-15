package com.example.simplesimulator;

import static com.example.simplesimulator.utils.HelpText.HELP_TEXT;

import com.example.simplesimulator.engine.SimulationEngine;
import com.example.simplesimulator.engine.SimulationEngine.Result;
import com.example.simplesimulator.model.Coefficient;
import com.example.simplesimulator.model.Flow;
import com.example.simplesimulator.model.FlowType;
import com.example.simplesimulator.model.Relation;
import com.example.simplesimulator.model.Stock;
import com.example.simplesimulator.ui.CoefficientEditor;
import com.example.simplesimulator.ui.FlowFunctionDialog;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.chart.XYChart.Series;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javax.imageio.ImageIO;

public class MainController {

  @FXML
  private AnchorPane canvasPane;

  @FXML
  private Pane diagramPane;

  @FXML
  private TableView<Result> tableView;

  @FXML
  private LineChart<Number, Number> lineChart;

  @FXML
  private Button addFlowButton;
  @FXML
  private Button addCoefficientButton;
  @FXML
  private Button addRelationButton;
  @FXML
  private Button deleteButton;

  private Node selectedNode = null;
  private boolean relationMode = false;
  private Node relationSource = null;

  private final ObservableList<Stock> stocks = FXCollections.observableArrayList();
  private final ObservableList<Flow> flows = FXCollections.observableArrayList();
  private final List<Relation> relations = new ArrayList<>();

  @FXML
  public void initialize() {
    tableView.getColumns().clear();
    addCoefficientButton.setDisable(true);
    deleteButton.setDisable(true);

    NumberAxis yAxis = (NumberAxis) lineChart.getYAxis();
    yAxis.setAutoRanging(false);
    yAxis.setLowerBound(-2000);
    yAxis.setUpperBound(2000);
    yAxis.setTickUnit(500);

    addFlowButton.disableProperty().bind(Bindings.isEmpty(stocks));
    addRelationButton.disableProperty().bind(Bindings.isEmpty(stocks).or(Bindings.isEmpty(flows)));

    if (addRelationButton != null) {
      addRelationButton.setText("Relation");
    }

    diagramPane.setOnMouseClicked(e -> {
      if (selectedNode != null) {
        removeHighlight(selectedNode);
        selectedNode = null;
        addCoefficientButton.setDisable(true);
      }

      if (relationMode) {
        relationMode = false;
        relationSource = null;
        if (addRelationButton != null) {
          addRelationButton.setText("Relation");
        }
      }
    });
  }

  @FXML
  public void addStock() {
    Stock newStock = promptForStockDetails(null);
    if (newStock != null) {
      diagramPane.getChildren().add(newStock);
      stocks.add(newStock);
      makeInteractive(newStock, diagramPane, () -> editStock(newStock));
    }
  }

  @FXML
  public void addFlow() {
    if (stocks.isEmpty()) {
      return;
    }

    Stock target = promptForStockSelection();
    if (target == null) {
      return;
    }

    String flowName = promptForFlowName("Flow", "Enter flow name:");
    if (flowName == null || flowName.isBlank()) {
      return;
    }

    FlowType type = promptForFlowType();
    if (type == null) {
      return;
    }

    String function = promptForFlowFunction(type,
        target.getName(), null);
    if (function == null || function.isBlank()) {
      return;
    }

    Flow flow = new Flow(target, flowName, type, function);

    diagramPane.getChildren().add(flow);
    flows.add(flow);

    makeInteractive(flow, diagramPane, () -> editFlow(flow));
  }

  @FXML
  public void addCoefficient() {
    if (selectedNode instanceof Flow flow) {
      Optional<String> updated = CoefficientEditor.editCoefficients(flow.getFunction(),
          stocks.stream().map(Stock::getName).toList());
      updated.ifPresent(flow::setFunction);
    } else {
      showAlert(Alert.AlertType.WARNING, "No Flow Selected",
          "Please select a flow to edit its coefficients.");
    }
  }

  @FXML
  public void addRelation() {
    relationMode = !relationMode;
    relationSource = null;

    if (relationMode) {
      if (addRelationButton != null) {
        addRelationButton.setText("Relation: Select source");
      }
    } else {
      if (addRelationButton != null) {
        addRelationButton.setText("Relation");
      }
    }
  }

  @FXML
  public void resetCanvas() {
    diagramPane.getChildren().clear();
    stocks.clear();
    flows.clear();
    relations.clear();
    selectedNode = null;

    tableView.getItems().clear();
    tableView.getColumns().clear();

    lineChart.getData().clear();

    addCoefficientButton.setDisable(true);
    deleteButton.setDisable(true);

    showAlert(Alert.AlertType.INFORMATION, "Reset Complete",
        "Canvas, table, and chart have been cleared.");
  }

  @FXML
  public void deleteTool() {
    if (selectedNode == null) {
      showAlert(Alert.AlertType.INFORMATION, null,
          "No element is selected to delete.");
      return;
    }

    String objectType;
    String objectName;

    if (selectedNode instanceof Stock stock) {
      objectType = "Stock";
      objectName = stock.getName();
    } else if (selectedNode instanceof Flow flow) {
      objectType = "Flow";
      objectName = flow.getName();
    } else if (selectedNode instanceof Relation relation) {
      objectType = "Relation";
      objectName =
          "from " + getNodeName(relation.getSource()) + " to " + getNodeName(relation.getTarget());
    } else {
      objectType = "Object";
      objectName = "selected";
    }

    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
    confirm.setTitle("Delete Confirmation");
    confirm.setHeaderText("Are you sure you want to delete this " + objectType + "?");
    confirm.setContentText(objectName);

    Optional<ButtonType> result = confirm.showAndWait();

    if (result.isPresent() && result.get() == ButtonType.OK) {
      deleteSelected();
    }
  }

  @FXML
  public void deleteSelected() {
    if (selectedNode == null) {
      return;
    }

    if (selectedNode instanceof Stock stock) {
      List<Flow> attachedFlows = flows.stream()
          .filter(f -> f.getStock() == stock)
          .toList();
      attachedFlows.forEach(this::deleteFlow);

      List<Relation> attachedRelations = relations.stream()
          .filter(r -> r.getSource() == stock || r.getTarget() == stock)
          .toList();
      attachedRelations.forEach(r -> {
        diagramPane.getChildren().remove(r);
        relations.remove(r);
        r.dispose();
      });

      diagramPane.getChildren().remove(stock);
      stocks.remove(stock);
    } else if (selectedNode instanceof Flow flow) {
      deleteFlow(flow);
    } else if (selectedNode instanceof Relation relation) {
      diagramPane.getChildren().remove(relation);
      relations.remove(relation);
      relation.dispose();
    }

    selectedNode = null;
    addCoefficientButton.setDisable(true);
    deleteButton.setDisable(true);
  }

  @FXML
  public void runSimulation() {
    tableView.getColumns().clear();

    if (!validateSimulationInputs()) {
      return;
    }

    int totalTime = promptForSimulationTime();

    setupTableColumns();

    List<SimulationEngine.Result> results = runSimulationEngine(totalTime);

    populateTableView(results);

    Map<String, Series<Number, Number>> seriesMap = prepareChartData(results);

    adjustChartYAxis(seriesMap);

    updateLineChart(seriesMap);

    setStockColor(results);
  }

  @FXML
  public void exportSnapshot() {

    WritableImage snapshot = canvasPane.snapshot(new SnapshotParameters(), null);

    FileChooser fileChooser = new FileChooser();
    fileChooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("PNG files (*.png)", "*.png")
    );

    fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));

    fileChooser.setInitialFileName("simulation_snapshot.png");

    File file = fileChooser.showSaveDialog(canvasPane.getScene().getWindow());

    if (file != null) {
      try {
        if (!file.getName().toLowerCase().endsWith(".png")) {
          file = new File(file.getAbsolutePath() + ".png");
        }

        ImageIO.write(SwingFXUtils.fromFXImage(snapshot, null), "png", file);

        showAlert(Alert.AlertType.INFORMATION, "Export Successful",
            "Snapshot saved as:\n" + file.getAbsolutePath());

      } catch (IOException e) {
        showAlert(Alert.AlertType.ERROR, "Export Failed",
            "Could not save snapshot.\n" +
                "Please check that you have write permission to the selected folder and try again.\n"
                +
                "Error: " + e.getMessage());
      }
    }
  }

  @FXML
  public void showAbout() {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("About");
    alert.setHeaderText("Simulation System");
    alert.setContentText(
        "Created by Mariya Lichanova\nFaculty Number: 2201262025\nCourse: Information Modeling");
    alert.showAndWait();
  }

  @FXML
  public void showHelp() {
    TextArea textArea = new TextArea(HELP_TEXT);
    textArea.setWrapText(true);
    textArea.setEditable(false);
    textArea.setPrefSize(520, 520);

    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("Help");
    alert.setHeaderText("Instructions");
    alert.getDialogPane().setContent(textArea);
    alert.showAndWait();
  }

  private Stock createStock(String name, double value) {
    double startX = 50 + Math.random() * 100;
    double startY = 50 + Math.random() * 200;
    return new Stock(name, value, startX, startY);
  }

  private void editStock(Stock stock) {
    Stock updatedStock = promptForStockDetails(stock);
    if (updatedStock != null) {
      stock.setName(updatedStock.getName());
      stock.setInitialValue(updatedStock.getInitialValue());
    }
  }

  private Stock promptForStockDetails(Stock existingStock) {
    String name = promptForStockName(existingStock);
    if (name == null) {
      return null;
    }

    Double value = promptForStockValue(existingStock);
    if (value == null) {
      return null;
    }

    Stock target;

    if (existingStock != null) {
      existingStock.setName(name);
      existingStock.setInitialValue(value);
      target = existingStock;
    } else {
      target = createStock(name, value);
    }

    if (!promptForMinAndMaxValues(target)) {
      return null;
    }

    return target;
  }

  private String promptForStockName(Stock existingStock) {
    String initialName = existingStock != null ? existingStock.getName() : "Rabbits";

    while (true) {
      TextInputDialog nameDialog = new TextInputDialog(initialName);
      nameDialog.setHeaderText(existingStock != null ? "Edit stock name:" : "Enter stock name:");
      Optional<String> nameOptional = nameDialog.showAndWait();
      if (nameOptional.isEmpty()) {
        return null;
      }

      String name = nameOptional.get().trim();

      if (name.isEmpty()) {
        showAlert(Alert.AlertType.ERROR, "Invalid Stock Name",
            "Stock name cannot be empty. Please enter a valid name.");
        continue;
      }

      if (existingStock == null || !name.equals(existingStock.getName())) {
        if (isDuplicateStockName(name)) {
          continue;
        }
      }

      return name;
    }
  }

  private boolean isDuplicateStockName(String name) {
    if (stocks.stream().anyMatch(stock -> stock.getName().equals(name))) {
      showAlert(Alert.AlertType.ERROR, "Duplicate Stock Name",
          "A stock with the name \"" + name + "\" already exists. Please choose a different name.");
      return true;
    }

    return false;
  }

  private Double promptForStockValue(Stock existingStock) {
    String initialValue =
        existingStock != null ? String.valueOf(existingStock.getInitialValue()) : "1000";

    while (true) {
      TextInputDialog valueDialog = new TextInputDialog(initialValue);
      valueDialog.setHeaderText(
          existingStock != null ? "Edit initial value:" : "Enter initial value:");
      Optional<String> valueOptional = valueDialog.showAndWait();
      if (valueOptional.isEmpty()) {
        return null;
      }

      try {
        return Double.parseDouble(valueOptional.get());
      } catch (NumberFormatException e) {
        showAlert(Alert.AlertType.ERROR, "Invalid Value",
            "Please enter a valid numeric value.");
      }
    }
  }

  private Stock promptForStockSelection() {
    ChoiceDialog<String> stockChoice = new ChoiceDialog<>(stocks.get(0).getName(),
        stocks.stream().map(Stock::getName).toList());
    stockChoice.setHeaderText("Select stock for the flow:");
    String targetName = stockChoice.showAndWait().orElse(null);
    return stocks.stream().filter(s -> s.getName().equals(targetName)).findFirst().orElse(null);
  }

  private boolean promptForMinAndMaxValues(Stock stock) {
    double minValue;

    while (true) {
      var minDialog = new TextInputDialog(
          stock.getMinValue() == Double.NEGATIVE_INFINITY ? ""
              : Double.toString(stock.getMinValue())
      );

      minDialog.setHeaderText("Enter MIN allowed value for " + stock.getName() + ":");
      Optional<String> minOpt = minDialog.showAndWait();
      if (minOpt.isEmpty()) {
        return false;
      }

      String minInput = minOpt.get().trim();
      if (minInput.isBlank()) {
        showAlert(Alert.AlertType.ERROR, "Invalid Input",
            "MIN value is required. Please enter a valid number.");
        continue;
      }

      try {
        minValue = Double.parseDouble(minInput);
        break;
      } catch (NumberFormatException e) {
        showAlert(Alert.AlertType.ERROR, "Invalid Input",
            "Please enter a valid numeric value for MIN.");
      }
    }

    double maxValue;
    while (true) {
      var maxDialog = new TextInputDialog(
          stock.getMaxValue() == Double.POSITIVE_INFINITY ? ""
              : Double.toString(stock.getMaxValue())
      );

      maxDialog.setHeaderText("Enter MAX allowed value for " + stock.getName() + ":");
      Optional<String> maxOpt = maxDialog.showAndWait();
      if (maxOpt.isEmpty()) {
        return false;
      }

      String maxInput = maxOpt.get().trim();
      if (maxInput.isBlank()) {
        showAlert(Alert.AlertType.ERROR, "Invalid Input",
            "MAX value is required. Please enter a valid number.");
        continue;
      }

      try {
        maxValue = Double.parseDouble(maxInput);
        if (maxValue <= minValue) {
          showAlert(Alert.AlertType.ERROR, "Invalid Input",
              "MAX value must be greater than MIN value.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        showAlert(Alert.AlertType.ERROR, "Invalid Input",
            "Please enter a valid numeric value for MAX.");
      }
    }

    stock.setMinValue(minValue);
    stock.setMaxValue(maxValue);
    return true;
  }

  private void setStockColor(List<Result> results) {
    for (var stock : stocks) {
      double finalValue = results.get(results.size() - 1).get(stock.getName());

      Color color;
      if (Double.isNaN(finalValue)) {
        color = Color.GRAY;
      } else if (finalValue == Double.POSITIVE_INFINITY) {
        color = Color.RED;
      } else if (finalValue == Double.NEGATIVE_INFINITY) {
        color = Color.YELLOW;
      } else if (finalValue < stock.getMinValue()) {
        color = Color.YELLOW;
      } else if (finalValue > stock.getMaxValue()) {
        color = Color.RED;
      } else {
        color = Color.LIMEGREEN;
      }

      stock.getRectangle().setFill(color);
    }
  }

  private void editFlow(Flow flow) {
    String newName = promptForFlowName(flow.getName(), "Edit flow name:");
    if (newName == null || newName.isBlank()) {
      return;
    }

    flow.setName(newName);
    flow.getLabel().setText(newName);

    String newFunction = promptForFlowFunction(flow.getType(), flow.getStock().getName(),
        flow.getFunction());
    if (newFunction == null || newFunction.isBlank()) {
      return;
    }

    flow.setFunction(newFunction);
  }

  private String promptForFlowName(String defaultName, String headerText) {
    TextInputDialog nameDialog = new TextInputDialog(defaultName);
    nameDialog.setHeaderText(headerText);
    Optional<String> result = nameDialog.showAndWait();

    if (result.isEmpty()) {
      return null;
    }

    String trimmedResult = result.get().trim();
    if (trimmedResult.isEmpty()) {
      showAlert(Alert.AlertType.ERROR, "Invalid Flow Name",
          "Flow name cannot be empty. Please enter a valid name.");
      return null;
    }

    return trimmedResult;
  }

  private FlowType promptForFlowType() {
    ChoiceDialog<FlowType> typeChoice = new ChoiceDialog<>(FlowType.INPUT, FlowType.INPUT,
        FlowType.OUTPUT);
    typeChoice.setHeaderText("Select flow type:");
    Optional<FlowType> result = typeChoice.showAndWait();
    return result.orElse(null);
  }

  private String promptForFlowFunction(FlowType type, String stockName, String currentFunction) {
    if (stocks.isEmpty()) {
      showAlert(Alert.AlertType.WARNING, "No Stocks Available",
          "Please add stocks before defining a flow function.");
      return null;
    }

    List<String> validNames = stocks.stream().map(Stock::getName).toList();

    return FlowFunctionDialog.showDialog(
        validNames,
        currentFunction,
        type,
        stockName
    ).orElse(null);
  }

  private void handleRelationClick(Node clicked) {
    if (relationSource == null) {
      relationSource = clicked;
      if (selectedNode != null) {
        removeHighlight(selectedNode);
      }
      selectedNode = relationSource;
      highlightNode(selectedNode);
      if (addRelationButton != null) {
        addRelationButton.setText("Relation: Select target");
      }
      return;
    }

    if (clicked == relationSource) {
      relationSource = null;
      if (selectedNode != null) {
        removeHighlight(selectedNode);
      }
      selectedNode = null;
      if (addRelationButton != null) {
        addRelationButton.setText("Relation");
      }
      relationMode = false;
      return;
    }

    Node sourceNode = relationSource instanceof Flow f ? f.getCoefficient() : relationSource;
    Node targetNode = clicked instanceof Flow f ? f.getCoefficient() : clicked;

    if (relationSource instanceof Stock) {
      sourceNode = relationSource;
    }

    if (!isValidRelation(sourceNode, targetNode)) {
      showAlert(Alert.AlertType.ERROR, "Invalid Relation",
          "This connection is not allowed.");
      return;
    }

    Relation r = new Relation(sourceNode, targetNode);
    relations.add(r);
    diagramPane.getChildren().add(0, r);
    makeInteractive(r, diagramPane, () -> {
    });

    relationMode = false;
    relationSource = null;
    if (addRelationButton != null) {
      addRelationButton.setText("Relation");
    }

    if (selectedNode != null) {
      removeHighlight(selectedNode);
      selectedNode = null;
    }
  }

  private boolean isValidRelation(Node source, Node target) {
    if (source instanceof Stock && target instanceof Coefficient) {
      return true;
    }

    if (source instanceof Coefficient && target instanceof Flow) {
      return true;
    }

    return source instanceof Coefficient && target instanceof Coefficient;
  }

  private void deleteFlow(Flow flow) {
    List<Relation> attached = relations.stream()
        .filter(
            r -> r.getSource() == flow.getCoefficient() || r.getTarget() == flow.getCoefficient())
        .toList();

    attached.forEach(r -> {
      diagramPane.getChildren().remove(r);
      relations.remove(r);
      r.dispose();
    });

    flow.getStock().removeFlow(flow);

    diagramPane.getChildren().remove(flow);
    flows.remove(flow);
  }

  private boolean validateSimulationInputs() {
    if (stocks.isEmpty()) {
      showAlert(AlertType.WARNING, "No Stocks Found",
          "Please add at least one stock before running the simulation.");
      return false;
    }

    if (flows.isEmpty()) {
      showAlert(AlertType.WARNING, "No Flows Found",
          "Please add at least one flow before running the simulation.");
      return false;
    }

    return true;
  }

  private int promptForSimulationTime() {
    TextInputDialog timeDialog = new TextInputDialog("12");
    timeDialog.setHeaderText("Enter total simulation time (e.g., years):");
    return Integer.parseInt(timeDialog.showAndWait().orElse("12"));
  }

  private void setupTableColumns() {
    TableColumn<SimulationEngine.Result, Integer> yearColumn = new TableColumn<>("Year");
    yearColumn.setCellValueFactory(
        cellData -> new SimpleObjectProperty<>((int) cellData.getValue().getTime()));
    tableView.getColumns().add(yearColumn);

    stocks.forEach(stock -> {
      TableColumn<SimulationEngine.Result, Double> stockColumn = new TableColumn<>(stock.getName());
      stockColumn.setCellValueFactory(cellData ->
          new SimpleDoubleProperty(cellData.getValue().get(stock.getName())).asObject());
      tableView.getColumns().add(stockColumn);
    });
  }

  private List<SimulationEngine.Result> runSimulationEngine(int totalTime) {
    return SimulationEngine.runSimulation(
        new ArrayList<>(stocks),
        new ArrayList<>(flows),
        totalTime
    );
  }

  private void populateTableView(List<SimulationEngine.Result> results) {
    tableView.setItems(FXCollections.observableArrayList(results));
  }

  private Map<String, Series<Number, Number>> prepareChartData(
      List<SimulationEngine.Result> results) {
    Map<String, Series<Number, Number>> seriesMap = new HashMap<>();

    for (Stock s : stocks) {
      XYChart.Series<Number, Number> series = new XYChart.Series<>();
      series.setName(s.getName());
      seriesMap.put(s.getName(), series);
    }

    for (SimulationEngine.Result r : results) {
      for (Stock s : stocks) {
        double value = r.get(s.getName());
        seriesMap.get(s.getName()).getData().add(new XYChart.Data<>(r.getTime(), value));
      }
    }

    return seriesMap;
  }

  private void adjustChartYAxis(Map<String, Series<Number, Number>> seriesMap) {
    List<Double> allValues = new ArrayList<>();
    seriesMap.values().forEach(series ->
        series.getData().forEach(data -> allValues.add(data.getYValue().doubleValue())));

    if (!allValues.isEmpty()) {
      double minY = Collections.min(allValues);
      double maxY = Collections.max(allValues);
      NumberAxis yAxis = (NumberAxis) lineChart.getYAxis();

      double range = maxY - minY;
      double tickUnit = Math.pow(10, Math.floor(Math.log10(Math.max(range / 10, 1))));

      yAxis.setLowerBound(minY > 0 ? 0 : Math.floor(minY / tickUnit) * tickUnit);
      double calculatedUpperBound = Math.ceil(maxY / tickUnit) * tickUnit;
      double additionalUpperBound = tickUnit * 4;
      yAxis.setUpperBound(
          calculatedUpperBound + (calculatedUpperBound < additionalUpperBound ? additionalUpperBound
              : 0));
      yAxis.setTickUnit(tickUnit);
    }
  }

  private void updateLineChart(Map<String, Series<Number, Number>> seriesMap) {
    Platform.runLater(() -> {
      lineChart.getData().clear();
      lineChart.getData().addAll(seriesMap.values());
    });
  }

  private String getNodeName(Node node) {
    if (node instanceof Stock s) {
      return s.getName();
    }
    if (node instanceof Flow f) {
      return f.getName();
    }
    if (node instanceof Relation r) {
      return "relation";
    }
    return "object";
  }

  private void highlightNode(Node node) {
    if (node instanceof Stock stock) {
      stock.getRectangle().setStroke(Color.RED);
      stock.getRectangle().setStrokeWidth(2);
    } else if (node instanceof Flow flow) {
      flow.getLine().setStroke(Color.RED);
      flow.getLine().setStrokeWidth(3);
    } else if (node instanceof Relation rel) {
      rel.select();
    }
  }

  private void removeHighlight(Node node) {
    if (node instanceof Stock stock) {
      stock.getRectangle().setStroke(Color.BLACK);
      stock.getRectangle().setStrokeWidth(1);
    } else if (node instanceof Flow flow) {
      flow.getLine().setStroke(Color.BLACK);
      flow.getLine().setStrokeWidth(3);
    } else if (node instanceof Relation rel) {
      rel.deselect();
    }
  }

  private <T extends Node> void makeInteractive(T node, Pane parentPane, Runnable editAction) {
    node.setOnMousePressed(e -> {
      double offsetX = e.getX();
      double offsetY = e.getY();
      node.setUserData(new double[]{offsetX, offsetY});
    });

    node.setOnMouseDragged(e -> {
      double[] offset = (double[]) node.getUserData();

      double newX = e.getSceneX() - parentPane.localToScene(0, 0).getX() - offset[0];
      double newY = e.getSceneY() - parentPane.localToScene(0, 0).getY() - offset[1];

      newX = Math.max(0,
          Math.min(parentPane.getWidth() - node.getBoundsInParent().getWidth(), newX));
      newY = Math.max(0,
          Math.min(parentPane.getHeight() - node.getBoundsInParent().getHeight(), newY));

      node.setLayoutX(newX);
      node.setLayoutY(newY);
    });

    if (node instanceof Relation r) {
      r.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
        if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 1) {
          if (selectedNode != null) {
            removeHighlight(selectedNode);
          }

          selectedNode = r;
          highlightNode(selectedNode);
          addCoefficientButton.setDisable(false);
          deleteButton.setDisable(false);

          e.consume();
        }
      });

      return;
    }

    node.setOnMouseClicked(e -> {
      if (e.getClickCount() == 2) {
        editAction.run();
        e.consume();
        return;
      }

      Node clickTarget = node;

      if (node instanceof Flow flow) {
        clickTarget = flow.getCoefficient();
      }

      if (relationMode) {
        handleRelationClick(clickTarget);
        e.consume();
        return;
      }

      e.consume();
      if (selectedNode != null) {
        removeHighlight(selectedNode);
      }

      selectedNode = node;
      highlightNode(selectedNode);
      addCoefficientButton.setDisable(!(selectedNode instanceof Flow));
      deleteButton.setDisable(false);
    });
  }

  private void showAlert(Alert.AlertType type, String header, String content) {
    Alert alert = new Alert(type);
    alert.setHeaderText(header);
    alert.setContentText(content);
    alert.showAndWait();
  }
}