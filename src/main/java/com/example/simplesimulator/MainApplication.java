package com.example.simplesimulator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApplication extends Application {

  @Override
  public void start(Stage primaryStage) throws Exception {
    FXMLLoader loader = new FXMLLoader(
        getClass().getResource("/com/example/simplesimulator/main-view.fxml"));
    Scene scene = new Scene(loader.load());
    primaryStage.setTitle("Mathematical Model Simulator");
    primaryStage.setScene(scene);
    primaryStage.setWidth(1000);
    primaryStage.setHeight(700);
    primaryStage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}