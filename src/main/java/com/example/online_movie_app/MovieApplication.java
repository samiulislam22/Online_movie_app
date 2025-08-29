package com.example.online_movie_app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MovieApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                MovieApplication.class.getResource("/com/example/online_movie_app/movie_browser.fxml")
        );

        Parent root = loader.load();
        Scene scene = new Scene(root, 1200, 800);

        // Load default stylesheet (dark theme)
        scene.getStylesheets().add(getClass().getResource("dark.css").toExternalForm());



        stage.setTitle("Movie Browser App");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
