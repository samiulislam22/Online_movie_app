package com.example.online_movie_app;

import javafx.fxml.FXML;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

public class TrailerController {

    @FXML private WebView trailerWebView;

    /** Called automatically when FXML is loaded */
    @FXML
    public void initialize() {
        // Ensure WebView has a dark background by default
        trailerWebView.setStyle("-fx-background-color: black;");
    }

    /** Load a trailer URL into the WebView */
    public void loadTrailer(String url) {
        WebEngine engine = trailerWebView.getEngine();

        if (url == null || url.isBlank()) {
            // Show fallback HTML styled for dark mode
            engine.loadContent(
                    "<html style='background-color:black; color:white; text-align:center;'>" +
                            "<h2>🚫 Trailer not available</h2>" +
                            "</html>"
            );
        } else {
            // Handle YouTube or direct MP4
            if (url.contains("youtube.com") || url.contains("youtu.be")) {
                engine.load(url); // YouTube embeds automatically
            } else {
                // Play MP4 in HTML5 video player
                engine.loadContent(
                        "<html style='background-color:black; text-align:center;'>" +
                                "<video width='800' height='450' controls autoplay>" +
                                "<source src='" + url + "' type='video/mp4'>" +
                                "Your browser does not support the video tag." +
                                "</video>" +
                                "</html>"
                );
            }
        }
    }
    public void stopTrailer() {
        if (trailerWebView != null) {
            trailerWebView.getEngine().load(null);  // ✅ clears YouTube player
        }
    }

}
