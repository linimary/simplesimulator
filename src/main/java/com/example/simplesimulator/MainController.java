package com.example.simplesimulator;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

public class MainController {

  @FXML
  private AnchorPane canvasPane;

  @FXML
  public void addStock() {
    Rectangle rect = new Rectangle(100, 60);
    rect.setLayoutX(100);
    rect.setLayoutY(100);
    rect.setStyle("-fx-fill: #b3e5fc; -fx-stroke: #0277bd; -fx-stroke-width: 2;");
    Text label = new Text("Stock");
    label.setLayoutX(120);
    label.setLayoutY(90);
    canvasPane.getChildren().addAll(label, rect);
    makeDraggable(rect, label);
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
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setHeaderText("Simulation");
    alert.setContentText("Simulation logic will go here (Euler’s method).");
    alert.showAndWait();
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