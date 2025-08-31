package com.timbangan;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/timbangan/ui/main.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);

        // tambahkan stylesheet
        scene.getStylesheets().add(getClass().getResource("/com/timbangan/ui/styles.css").toExternalForm());

        stage.setTitle("Aplikasi Timbangan Digital");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
