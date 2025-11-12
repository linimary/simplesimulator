module com.example.simplesimulator {
  requires javafx.controls;
  requires javafx.fxml;

  opens com.example.simplesimulator to javafx.fxml;
  exports com.example.simplesimulator;
}