package com.example.online_movie_app;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;
import java.util.*;

public class MovieAPIService {

    private static final String API_KEY  = "08b07e3465d6981cd8fc6eae3d5d6bd3";
    private static final String BASE_URL = "https://api.themoviedb.org/3";
    private static final String IMG_BASE = "https://image.tmdb.org/t/p/w500";

    // TMDb genre-id → official name
    private static final Map<Integer, String> GENRE_MAP = new HashMap<>() {{
        put(28, "Action");
        put(12, "Adventure");
        put(16, "Animation");
        put(35, "Comedy");
        put(80, "Crime");
        put(99, "Documentary");
        put(18, "Drama");
        put(10751, "Family");
        put(14, "Fantasy");
        put(36, "History");
        put(27, "Horror");
        put(10402, "Music");
        put(9648, "Mystery");
        put(10749, "Romance");
        put(878, "Science Fiction");
        put(10770, "TV Movie");
        put(53, "Thriller");
        put(10752, "War");
        put(37, "Western");
    }};

    /** Fetch popular movies. */
    public List<Movie> fetchPopularMovies() {
        String url = BASE_URL + "/movie/popular?api_key=" + API_KEY + "&language=en-US&page=1";
        return fetchMovies(url);
    }

    /** Fetch movies by genre name (mapped to TMDb ID). */
    public List<Movie> fetchMoviesByGenre(String genreName) {
        Integer gid = GENRE_MAP.entrySet().stream()
                .filter(e -> e.getValue().equalsIgnoreCase(genreName))
                .map(Map.Entry::getKey)
                .findFirst().orElse(null);

        if (gid == null) return Collections.emptyList();
        String url = BASE_URL + "/discover/movie?api_key=" + API_KEY +
                "&with_genres=" + gid + "&language=en-US&sort_by=popularity.desc&page=1";
        return fetchMovies(url);
    }

    /** Search movies by title. */
    public List<Movie> searchMovies(String query) {
        try {
            String q = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
            String url = BASE_URL + "/search/movie?api_key=" + API_KEY + "&language=en-US&query=" + q + "&page=1";
            return fetchMovies(url);
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /** Get available genres. */
    public List<String> getAvailableGenres() {
        return new ArrayList<>(GENRE_MAP.values());
    }

    // ---------------- Internals ----------------

    private List<Movie> fetchMovies(String endpoint) {
        List<Movie> movies = new ArrayList<>();
        try {
            HttpURLConnection con = (HttpURLConnection) new URL(endpoint).openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("Accept", "application/json");
            con.setConnectTimeout(10000);
            con.setReadTimeout(10000);

            JsonObject response = JsonParser
                    .parseReader(new InputStreamReader(con.getInputStream()))
                    .getAsJsonObject();

            JsonArray results = response.getAsJsonArray("results");

            for (JsonElement elem : results) {
                JsonObject obj = elem.getAsJsonObject();

                int id = obj.get("id").getAsInt();
                String title = obj.has("title") ? obj.get("title").getAsString() : "";
                String plot  = obj.has("overview") && !obj.get("overview").isJsonNull()
                        ? obj.get("overview").getAsString() : "";
                double rating = obj.has("vote_average") ? obj.get("vote_average").getAsDouble() : 0.0;

                String posterPath = obj.has("poster_path") && !obj.get("poster_path").isJsonNull()
                        ? IMG_BASE + obj.get("poster_path").getAsString()
                        : "";

                // genres
                String genre = "";
                if (obj.has("genre_ids")) {
                    List<String> names = new ArrayList<>();
                    for (JsonElement g : obj.getAsJsonArray("genre_ids")) {
                        int gid = g.getAsInt();
                        names.add(GENRE_MAP.getOrDefault(gid, "Unknown"));
                    }
                    genre = String.join(", ", names);
                }

                movies.add(new Movie(id, title, genre, "", "", plot, posterPath, "", rating));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return movies;
    }
}
