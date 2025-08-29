package com.example.online_movie_app;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class WatchLaterController {

    @FXML private TilePane watchLaterGrid;
    private final WatchLaterManager watchLaterManager = new WatchLaterManager();

    @FXML
    public void initialize() {
        refresh();
    }

    /** Reload the Watch Later list */
    private void refresh() {
        watchLaterGrid.getChildren().clear();
        List<Movie> movies = watchLaterManager.getAll();

        if (movies.isEmpty()) {
            Label emptyLabel = new Label("No movies saved in Watch Later.");
            emptyLabel.getStyleClass().add("empty-label");
            watchLaterGrid.getChildren().add(emptyLabel);
            return;
        }

        for (Movie m : movies) {
            try {
                String path = m.getPosterPath();
                if (path == null || path.isBlank()) continue;

                Image img = (path.startsWith("http://") || path.startsWith("https://"))
                        ? new Image(path, 200, 300, true, true, true)
                        : new Image(new File(path).toURI().toString(), 200, 300, true, true, true);

                ImageView poster = new ImageView(img);
                poster.setFitWidth(200);
                poster.setFitHeight(300);
                poster.setPreserveRatio(true);
                poster.setSmooth(true);

                poster.getStyleClass().add("poster");
                Tooltip.install(poster, new Tooltip(m.getTitle()));

                // Clicking poster → show dialog with remove + play trailer
                poster.setOnMouseClicked(e -> showMovieDialog(m, img));

                watchLaterGrid.getChildren().add(poster);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /** Show details dialog with Remove + Play Trailer */
    private void showMovieDialog(Movie m, Image img) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(m.getTitle());

        // Poster
        ImageView posterView = new ImageView(img);
        posterView.setFitWidth(200);
        posterView.setFitHeight(300);
        posterView.setPreserveRatio(true);

        // Details
        String details = String.format(
                "Genres: %s%nCast: %s%nDuration: %s%n%n%s",
                safe(m.getGenre()),
                safe(m.getCast()),
                safe(m.getDuration()),
                safe(m.getPlot())
        );
        Label text = new Label(details);
        text.setWrapText(true);
        text.setMaxWidth(400);
        text.setStyle("-fx-text-fill: white;");

        HBox content = new HBox(20, posterView, text);
        content.setStyle("-fx-background-color: #141414; -fx-padding: 20;");
        dialog.getDialogPane().setContent(content);

        // Buttons
        ButtonType removeBtn = new ButtonType("Remove from Watch Later");
        ButtonType playTrailerBtn = new ButtonType("Play Trailer");
        ButtonType closeBtn = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(removeBtn, playTrailerBtn, closeBtn);

        dialog.setResultConverter(type -> {
            if (type == removeBtn) {
                watchLaterManager.remove(m);
                refresh();
            } else if (type == playTrailerBtn) {
            String trailerUrl = new MovieDAO().fetchTrailer(m.getId());
            if (trailerUrl != null && !trailerUrl.isBlank()) {
                openTrailerWindow(trailerUrl);
            } else {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Trailer not found");
                alert.setHeaderText(null);
                alert.setContentText("No trailer available for this movie.");
                alert.showAndWait();
            }
        }

        return null;
        });

        dialog.showAndWait();
    }

    /** Open trailer window */
    private void openTrailerWindow(String trailerUrl) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("trailer_browser.fxml"));
            Parent root = loader.load();

            TrailerController ctrl = loader.getController();
            ctrl.loadTrailer(trailerUrl);

            Stage stage = new Stage();
            stage.setTitle("Trailer");
            stage.setScene(new Scene(root, 800, 500));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Safe null-to-empty */
    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
