package com.example.online_movie_app;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class MovieDAO {

    // === Configure your key here ===
    private static final String API_KEY = "08b07e3465d6981cd8fc6eae3d5d6bd3";
    private static final String BASE = "https://api.themoviedb.org/3";
    private static final String IMG = "https://image.tmdb.org/t/p/w500";

    // genre id <-> name maps (lazy loaded)
    private final Map<Integer, String> idToName = new HashMap<>();
    private final Map<String, Integer> nameToId = new HashMap<>();

    // alias so "Sci-Fi" in your UI maps to TMDb "Science Fiction"
    private static final Map<String, String> GENRE_ALIAS = Map.of(
            "sci-fi".toLowerCase(Locale.ROOT), "Science Fiction"
    );

    // --------------------------- Public API ---------------------------

    public List<Movie> getRecentMovies() {
        String url = BASE + "/movie/now_playing?api_key=" + API_KEY + "&language=en-US&page=1";
        return fetchMovieList(url);
    }


    /** Popular movies (page 1). */
    public List<Movie> getAllMovies() {
        ensureGenres();
        String url = BASE + "/movie/popular?api_key=" + API_KEY + "&language=en-US&page=1";
        return fetchMovieList(url);
    }

    /** Distinct genre names (from TMDb), with "Sci-Fi" alias added. */
    public List<String> getDistinctGenreTokens() {
        ensureGenres();
        Set<String> names = new LinkedHashSet<>(idToName.values());
        if (names.remove("Science Fiction")) {
            names.add("Sci-Fi");
            names.add("Science Fiction");
        }
        return new ArrayList<>(names);
    }

    /** Movies for a given genre name using /discover/movie. */
    public List<Movie> getMoviesByGenre(String genreName) {
        ensureGenres();
        if (genreName == null || genreName.isBlank()) return Collections.emptyList();

        // Normalize
        String normalized = genreName.trim().toLowerCase(Locale.ROOT);

        // Handle "Sci-Fi" → "Science Fiction"
        if (normalized.equals("sci-fi")) {
            normalized = "science fiction";
        }

        Integer gid = nameToId.get(normalized);
        if (gid == null) return Collections.emptyList();

        String url = BASE + "/discover/movie?api_key=" + API_KEY +
                "&language=en-US&sort_by=popularity.desc&with_genres=" + gid + "&page=1";

        return fetchMovieList(url);
    }


    /** Title search using /search/movie. */
    public List<Movie> searchMovies(String query) {
        ensureGenres();
        if (query == null || query.isBlank()) return Collections.emptyList();
        String q = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        String url = BASE + "/search/movie?api_key=" + API_KEY + "&language=en-US&include_adult=false&query=" + q + "&page=1";
        return fetchMovieList(url);
    }

    // --------------------------- Internals ---------------------------

    private synchronized void ensureGenres() {
        if (!idToName.isEmpty()) return;
        try {
            String url = BASE + "/genre/movie/list?api_key=" + API_KEY + "&language=en-US";
            JsonObject obj = getJson(url);
            JsonArray arr = obj.getAsJsonArray("genres");
            for (JsonElement e : arr) {
                JsonObject g = e.getAsJsonObject();
                int id = safeInt(g, "id");
                String name = safeString(g, "name");
                if (id > 0 && name != null && !name.isBlank()) {
                    idToName.put(id, name);
                    nameToId.put(name.toLowerCase(Locale.ROOT), id);
                }
            }
            if (nameToId.containsKey("science fiction")) {
                nameToId.put("sci-fi", nameToId.get("science fiction"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private List<Movie> fetchMovieList(String url) {
        try {
            JsonObject obj = getJson(url);
            JsonArray results = obj.getAsJsonArray("results");
            List<Movie> out = new ArrayList<>();
            for (JsonElement e : results) {
                Movie m = parseMovie(e.getAsJsonObject());
                if (m != null) out.add(m);
            }
            return out;
        } catch (Exception ex) {
            ex.printStackTrace();
            return Collections.emptyList();
        }
    }

    private Movie parseMovie(JsonObject o) {
        try {
            int id = safeInt(o, "id");
            String title = safeString(o, "title");
            String overview = safeString(o, "overview");
            double rating = safeDouble(o, "vote_average");

            String posterPath = safeString(o, "poster_path");
            String posterUrl = (posterPath == null || posterPath.isBlank()) ? "" : (IMG + posterPath);

            String genres = "";
            if (o.has("genre_ids") && o.get("genre_ids").isJsonArray()) {
                List<String> names = new ArrayList<>();
                for (JsonElement g : o.getAsJsonArray("genre_ids")) {
                    int gid = g.getAsInt();
                    String name = idToName.get(gid);
                    if (name != null) names.add(name);
                }
                genres = String.join(", ", names);
            }
            return new Movie(id, title, genres, "", "", overview, posterUrl, fetchTrailer(id), rating);
        } catch (Exception ex) {
            return null;
        }
    }

    private JsonObject getJson(String url) throws Exception {
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setRequestMethod("GET");
        con.setConnectTimeout(10000);
        con.setReadTimeout(15000);
        try (InputStreamReader in = new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(in).getAsJsonObject();
        }
    }
    /** Fetch first YouTube trailer for a movie */
    public String fetchTrailer(int movieId) {
        try {
            String url = BASE + "/movie/" + movieId + "/videos?api_key=" + API_KEY + "&language=en-US";
            JsonObject obj = getJson(url);
            JsonArray results = obj.getAsJsonArray("results");

            for (JsonElement elem : results) {
                JsonObject video = elem.getAsJsonObject();
                if ("YouTube".equals(video.get("site").getAsString())
                        && "Trailer".equals(video.get("type").getAsString())) {
                    return "https://www.youtube.com/embed/" + video.get("key").getAsString();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ""; // fallback if no trailer found
    }

    private static String safeString(JsonObject o, String key) {
        return (o.has(key) && !o.get(key).isJsonNull()) ? o.get(key).getAsString() : "";
    }

    private static int safeInt(JsonObject o, String key) {
        return (o.has(key) && !o.get(key).isJsonNull()) ? o.get(key).getAsInt() : 0;
    }

    private static double safeDouble(JsonObject o, String key) {
        return (o.has(key) && !o.get(key).isJsonNull()) ? o.get(key).getAsDouble() : 0.0;
    }
}
