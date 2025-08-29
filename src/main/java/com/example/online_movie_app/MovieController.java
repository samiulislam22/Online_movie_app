package com.example.online_movie_app;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.File;
import java.util.Comparator;
import java.util.List;

public class MovieController {

    // Top bar
    @FXML private TextField searchField;
    @FXML private Label genreTitle;
    @FXML private Button searchBtn;
    @FXML private ComboBox<String> genreBox;
    @FXML private Button watchLaterBtn;
    @FXML private Button trailerBtn;

    // Movie rows (HBox for horizontal scrolling)
    @FXML private HBox popularRow;
    @FXML private HBox genreRow;
    @FXML private HBox recentRow;

    private final MovieDAO movieDAO = new MovieDAO();   // TMDb-backed DAO
    private final WatchLaterManager watchLaterManager = new WatchLaterManager();
    private WatchLaterController watchLaterController;

    @FXML
    public void initialize() {
        try {
            // 1) Popular
            List<Movie> popular = movieDAO.getAllMovies();
            loadRow(popularRow, popular);

            // 2) Genre
            List<String> genres = movieDAO.getDistinctGenreTokens();
            genreBox.getItems().setAll(genres);
            if (!genres.isEmpty()) {
                genreBox.getSelectionModel().select("Action");
                onGenrePicked();
            }

            // 3) Recent movies
            List<Movie> recent = movieDAO.getRecentMovies();
            loadRow(recentRow, recent);

            // 4) React to genre changes
            genreBox.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && !newVal.isBlank()) {
                    genreTitle.setText("Browse by Genre: " + newVal);
                    onGenrePicked();
                }
            });

            // 5) Search
            searchBtn.setOnAction(e -> {
                String q = searchField.getText();
                if (q == null || q.isBlank()) return;
                List<Movie> results = movieDAO.searchMovies(q);
                loadRow(popularRow, results); // replace popular with search results
            });

            // 6) Watch Later / Trailer buttons
            watchLaterBtn.setOnAction(e -> openWindow("watch_later.fxml", "Watch Later"));
            trailerBtn.setOnAction(e -> openWindow("trailer_browser.fxml", "Trailers"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void onGenrePicked() {
        String g = genreBox.getValue();
        if (g == null || g.isBlank()) {
            genreRow.getChildren().clear();
            return;
        }

        genreTitle.setText("Browse by Genre: " + g);

        List<Movie> byGenre = movieDAO.getMoviesByGenre(g);
        byGenre.sort(Comparator.comparingDouble(Movie::getRating).reversed());
        loadRow(genreRow, byGenre);
    }

    /** Render posters into a row (HBox) */
    private void loadRow(HBox row, List<Movie> movies) {
        row.getChildren().clear();
        int added = 0;

        for (Movie m : movies) {
            String path = m.getPosterPath();
            if (path == null || path.isBlank()) continue;

            try {
                Image img = (path.startsWith("http://") || path.startsWith("https://"))
                        ? new Image(path, 180, 270, true, true, true)
                        : new Image(new File(path).toURI().toString(), 180, 270, true, true, true);

                ImageView poster = new ImageView(img);
                poster.setFitWidth(180);
                poster.setFitHeight(270);
                poster.setPreserveRatio(true);
                poster.setSmooth(true);

                Tooltip.install(poster, new Tooltip(m.getTitle()));
                poster.setOnMouseClicked(e -> showMovieDetails(m));

                row.getChildren().add(poster);
                added++;
            } catch (Exception ignore) {}
        }

        if (added == 0) {
            row.getChildren().add(new Label("No titles found."));
        }
    }

    private void showMovieDetails(Movie movie) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(movie.getTitle());

        // Poster
        Image img = new Image(
                movie.getPosterPath().startsWith("http") ? movie.getPosterPath() :
                        new File(movie.getPosterPath()).toURI().toString(),
                200, 300, true, true
        );
        ImageView posterView = new ImageView(img);

        // Details
        String details = String.format(
                "Genres: %s%nCast: %s%nDuration: %s%n%n%s",
                safe(movie.getGenre()),
                safe(movie.getCast()),
                safe(movie.getDuration()),
                safe(movie.getPlot())
        );
        Label text = new Label(details);
        text.setWrapText(true);
        text.setMaxWidth(400);
        text.setStyle("-fx-text-fill: white;");

        HBox content = new HBox(20, posterView, text);
        content.setStyle("-fx-background-color: #141414; -fx-padding: 20;");
        dialog.getDialogPane().setContent(content);

        // Buttons
        ButtonType playTrailerBtn = new ButtonType("Play Trailer");
        ButtonType closeBtn = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);

        if (watchLaterManager.contains(movie)) {
            ButtonType removeLaterBtn = new ButtonType("Remove from Watch Later");
            dialog.getDialogPane().getButtonTypes().addAll(removeLaterBtn, playTrailerBtn, closeBtn);

            dialog.setResultConverter(type -> {
                if (type == removeLaterBtn) {
                    watchLaterManager.remove(movie);
                    refreshWatchLaterUI();
                } else if (type == playTrailerBtn) {
                    openTrailerWindow(movie.getTrailerPath());
                }
                return null;
            });
        } else {
            ButtonType addLaterBtn = new ButtonType("Add to Watch Later");
            dialog.getDialogPane().getButtonTypes().addAll(addLaterBtn, playTrailerBtn, closeBtn);

            dialog.setResultConverter(type -> {
                if (type == addLaterBtn) {
                    watchLaterManager.add(movie);
                    refreshWatchLaterUI();
                } else if (type == playTrailerBtn) {
                    String trailerUrl = movieDAO.fetchTrailer(movie.getId());
                    if (trailerUrl != null && !trailerUrl.isBlank()) {
                        openTrailerWindow(trailerUrl);
                    } else {
                        showError("Trailer not found", "No trailer available for this movie.");
                    }
                }
                return null;
            });
        }

        dialog.showAndWait();
    }

    private void openWindow(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();

            if ("watch_later.fxml".equals(fxml)) {
                watchLaterController = loader.getController();
            }

            Scene scene = new Scene(root);

            String css = getClass().getResource("dark.css").toExternalForm();
            if (!scene.getStylesheets().contains(css)) {
                scene.getStylesheets().add(css);
            }

            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.sizeToScene();
            stage.setResizable(true);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Error loading window: " + title, e.getMessage());
        }
    }

    private void showError(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void refreshWatchLaterUI() {
        if (watchLaterController != null) {
            watchLaterController.initialize();
        }
    }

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

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
