package com.example.simplesimulator;

import com.example.simplesimulator.model.Coefficient;
import com.example.simplesimulator.model.Flow;
import com.example.simplesimulator.model.Relation;
import com.example.simplesimulator.engine.SimulationEngine;
import com.example.simplesimulator.engine.SimulationEngine.Result;
import com.example.simplesimulator.model.Stock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

public class MainController {

  @FXML
  private AnchorPane canvasPane;

  @FXML
  private Pane diagramPane;

  @FXML
  private TableView<Result> tableView;
  @FXML
  private TableColumn<Result, Double> timeColumn;
  @FXML
  private TableColumn<SimulationEngine.Result, Double> rabbitsColumn;
  @FXML
  private TableColumn<SimulationEngine.Result, String> rabbitsStatusColumn;
  @FXML
  private TableColumn<SimulationEngine.Result, Double> foxesColumn;
  @FXML
  private TableColumn<SimulationEngine.Result, String> foxesStatusColumn;

  @FXML
  private LineChart<Number, Number> lineChart;

  private List<Stock> stocks = new ArrayList<>();
  private List<Coefficient> coefficients = new ArrayList<>();
  private List<Flow> flows = new ArrayList<>();
  private List<Relation> relations = new ArrayList<>();

  @FXML
  public void initialize() {
    timeColumn.setCellValueFactory(new PropertyValueFactory<>("time"));
    rabbitsColumn.setCellValueFactory(new PropertyValueFactory<>("rabbits"));
    foxesColumn.setCellValueFactory(new PropertyValueFactory<>("foxes"));

    NumberAxis yAxis = (NumberAxis) lineChart.getYAxis();
    yAxis.setAutoRanging(false);
    yAxis.setLowerBound(-2000);
    yAxis.setUpperBound(2000);
    yAxis.setTickUnit(500);
  }

  @FXML
  private void addStock() {
    Stock s = new Stock("Rabbits", 1000, 600, 1200, 50, 50);
    stocks.add(s);
    drawStock(s);
  }

  private void drawStock(Stock s) {
    Rectangle rect = new Rectangle(100, 50);
    rect.setX(s.getX());
    rect.setY(s.getY());
    rect.setStroke(Color.BLACK);
    rect.setFill(getStockColor(s.getValue(), s.getMinThreshold(), s.getMaxThreshold()));
    diagramPane.getChildren().add(rect);

    Text text = new Text(s.getX() + 10, s.getY() + 30, s.getName() + "\n" + (int) s.getValue());
    diagramPane.getChildren().add(text);

    s.setRectangle(rect);
  }

  private Color getStockColor(double value, double min, double max) {
    if (value < min) {
      return Color.YELLOW;
    } else if (value > max) {
      return Color.RED;
    } else {
      return Color.LIMEGREEN;
    }
  }

  @FXML
  public void addFlow() {
    Circle flow = new Circle(40, 40, 20);
    flow.setStyle("-fx-fill: #ffe082; -fx-stroke: #f57f17; -fx-stroke-width: 2;");
    canvasPane.getChildren().add(flow);
    makeDraggable(flow);
  }

  @FXML
  public void addCoefficient() {
    Circle coef = new Circle(60, 60, 15);
    coef.setStyle("-fx-fill: #c8e6c9; -fx-stroke: #2e7d32; -fx-stroke-width: 2;");
    canvasPane.getChildren().add(coef);
    makeDraggable(coef);
  }

  @FXML
  public void addRelation() {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setHeaderText(null);
    alert.setContentText("Relation tool: connect elements (to be implemented)");
    alert.showAndWait();
  }

  @FXML
  public void selectTool() {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setHeaderText(null);
    alert.setContentText("Selection tool activated");
    alert.showAndWait();
  }

  @FXML
  public void deleteTool() {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setHeaderText(null);
    alert.setContentText("Click on an element to delete (to be implemented)");
    alert.showAndWait();
  }

  @FXML
  public void runSimulation() {
    double rabbits0 = Double.parseDouble(
        new TextInputDialog("1000").showAndWait().orElse("1000"));
    double foxes0 = Double.parseDouble(
        new TextInputDialog("50").showAndWait().orElse("50"));
    int totalTime = Integer.parseInt(
        new TextInputDialog("12").showAndWait().orElse("12"));

    double rabbitsMin = 6000, rabbitsMax = 10000;
    double foxesMin = 40, foxesMax = 100;

    List<SimulationEngine.Result> results = SimulationEngine.runSimulation(
        rabbits0, foxes0, totalTime, rabbitsMin, rabbitsMax, foxesMin, foxesMax
    );

    tableView.setItems(FXCollections.observableArrayList(results));

    XYChart.Series<Number, Number> rabbitsSeries = new XYChart.Series<>();
    rabbitsSeries.setName("Rabbits");

    XYChart.Series<Number, Number> foxesSeries = new XYChart.Series<>();
    foxesSeries.setName("Foxes");

    List<Double> allValues = new ArrayList<>();

    for (SimulationEngine.Result r : results) {
      rabbitsSeries.getData().add(new XYChart.Data<>(r.time, r.rabbits));
      foxesSeries.getData().add(new XYChart.Data<>(r.time, r.foxes));
      allValues.add(r.rabbits);
      allValues.add(r.foxes);
    }

    double minY = Collections.min(allValues);
    double maxY = Collections.max(allValues);

    NumberAxis yAxis = (NumberAxis) lineChart.getYAxis();

    double range = maxY - minY;
    double tickUnit = Math.pow(10, Math.floor(Math.log10(range / 10)));

    yAxis.setLowerBound(minY > 0 ? 0 : Math.floor(minY / tickUnit) * tickUnit);

    double calculatedUpperBound = Math.ceil(maxY / tickUnit) * tickUnit;
    double additionalUpperBound = tickUnit * 4;
    yAxis.setUpperBound(
        calculatedUpperBound + (calculatedUpperBound < additionalUpperBound ? additionalUpperBound
            : 0));
    yAxis.setTickUnit(tickUnit);

    Platform.runLater(() -> {
      lineChart.getData().clear();
      lineChart.getData().addAll(rabbitsSeries, foxesSeries);
    });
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

  private void makeDraggable(Node... nodes) {
    for (Node node : nodes) {
      final double[] offset = new double[2];
      node.setOnMousePressed((MouseEvent e) -> {
        offset[0] = e.getSceneX() - node.getLayoutX();
        offset[1] = e.getSceneY() - node.getLayoutY();
      });
      node.setOnMouseDragged((MouseEvent e) -> {
        node.setLayoutX(e.getSceneX() - offset[0]);
        node.setLayoutY(e.getSceneY() - offset[1]);
      });
    }
  }
}