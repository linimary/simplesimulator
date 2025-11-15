package com.example.simplesimulator.model;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.QuadCurve;

public class Relation extends Group {

  private Node source;
  private Node target;

  private final QuadCurve curve;
  private final Polygon arrowHead;

  private double curveFactor = 0.6;

  public Relation(Node source, Node target) {
    this.source = source;
    this.target = target;

    curve = new QuadCurve();
    curve.setStroke(Color.BLUE);
    curve.setStrokeWidth(2);
    curve.setFill(Color.TRANSPARENT);

    arrowHead = new Polygon();
    arrowHead.setFill(Color.BLUE);

    curve.setMouseTransparent(false);
    arrowHead.setMouseTransparent(false);

    this.setPickOnBounds(false);

    getChildren().addAll(curve, arrowHead);

    this.setOnMouseClicked(e -> {
      if (e.getButton() == MouseButton.SECONDARY) {
        TextInputDialog dialog = new TextInputDialog(Double.toString(curveFactor));
        dialog.setTitle("Set Curve Factor");
        dialog.setHeaderText("Adjust Curve Height");
        dialog.setContentText("Enter new curve factor (0 = straight, 1 = very curved):");

        dialog.showAndWait().ifPresent(input -> {
          try {
            double factor = Double.parseDouble(input);
            setCurveFactor(factor);
          } catch (NumberFormatException ex) {
            System.err.println("Invalid number: " + input);
          }
        });
        e.consume();
      }
    });

    updatePosition();
    addNodeListeners();
  }

  private void updatePosition() {
    if (source == null || target == null) return;

    double startX = getNodeCenterX(source);
    double startY = getNodeCenterY(source);
    double endX = getNodeCenterX(target);
    double endY = getNodeCenterY(target);

    double midX = (startX + endX) / 2;
    double midY = (startY + endY) / 2;

    double dx = endX - startX;
    double dy = endY - startY;

    double offsetX = -dy * curveFactor;
    double offsetY = dx * curveFactor;

    if (offsetY > 0) {
      offsetY = -offsetY;
    }
    if (offsetX > 0) {
      offsetX = -offsetX;
    }

    double controlX = midX + offsetX;
    double controlY = midY + offsetY;

    curve.setStartX(startX);
    curve.setStartY(startY);
    curve.setEndX(endX);
    curve.setEndY(endY);
    curve.setControlX(controlX);
    curve.setControlY(controlY);

    updateArrowHead();
  }

  private void updateArrowHead() {
    double radius = 7;

    double dx = curve.getEndX() - curve.getControlX();
    double dy = curve.getEndY() - curve.getControlY();
    double length = Math.sqrt(dx * dx + dy * dy);

    double unitX = dx / length;
    double unitY = dy / length;

    double arrowTipX = curve.getEndX() - unitX * radius;
    double arrowTipY = curve.getEndY() - unitY * radius;

    double angle = Math.atan2(dy, dx);

    double arrowLength = 10;
    double arrowWidth = 6;

    double x1 = arrowTipX - arrowLength * Math.cos(angle) + arrowWidth * Math.sin(angle);
    double y1 = arrowTipY - arrowLength * Math.sin(angle) - arrowWidth * Math.cos(angle);

    double x2 = arrowTipX - arrowLength * Math.cos(angle) - arrowWidth * Math.sin(angle);
    double y2 = arrowTipY - arrowLength * Math.sin(angle) + arrowWidth * Math.cos(angle);

    arrowHead.getPoints().clear();
    arrowHead.getPoints().addAll(arrowTipX, arrowTipY, x1, y1, x2, y2);
  }

  private double getNodeCenterX(Node node) {
    if (node instanceof Circle c) {
      return c.getCenterX() + node.getLayoutX();
    } else {
      return node.getLayoutX() + node.getBoundsInParent().getWidth() / 2;
    }
  }

  private double getNodeCenterY(Node node) {
    if (node instanceof Circle c) {
      return c.getCenterY() + node.getLayoutY();
    } else {
      return node.getLayoutY() + node.getBoundsInParent().getHeight() / 2;
    }
  }

  private void addNodeListeners() {
    source.layoutXProperty().addListener((obs, oldV, newV) -> updatePosition());
    source.layoutYProperty().addListener((obs, oldV, newV) -> updatePosition());
    target.layoutXProperty().addListener((obs, oldV, newV) -> updatePosition());
    target.layoutYProperty().addListener((obs, oldV, newV) -> updatePosition());
  }

  public void select() {
    this.getChildren().forEach(node -> {
      if (node instanceof QuadCurve) {
        ((QuadCurve) node).setStroke(Color.RED);
        ((QuadCurve) node).setStrokeWidth(3);
      } else if (node instanceof Polygon) {
        ((Polygon) node).setFill(Color.RED);
      }
    });
  }

  public void deselect() {
    this.getChildren().forEach(node -> {
      if (node instanceof QuadCurve) {
        ((QuadCurve) node).setStroke(Color.BLUE);
        ((QuadCurve) node).setStrokeWidth(2);
      } else if (node instanceof Polygon) {
        ((Polygon) node).setFill(Color.BLUE);
      }
    });
  }

  public Node getSource() {
    return source;
  }

  public Node getTarget() {
    return target;
  }

  public void dispose() {
    source = null;
    target = null;
  }

  public void setCurveFactor(double factor) {
    this.curveFactor = factor;
    updatePosition();
  }
}

