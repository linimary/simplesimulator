module com.example.simplesimulator {
  requires javafx.controls;
  requires javafx.fxml;
  requires exp4j;
  requires java.desktop;
  requires javafx.swing;

  opens com.example.simplesimulator to javafx.fxml;
  opens com.example.simplesimulator.model to javafx.base;
  exports com.example.simplesimulator;
  opens com.example.simplesimulator.engine to javafx.base;
}