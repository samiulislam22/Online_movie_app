package com.example.online_movie_app;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class WatchLaterManager {

    private static final String FILE_PATH = "watchlater.json";
    private final List<Movie> watchLaterList = new ArrayList<>();
    private final Gson gson = new Gson();

    public WatchLaterManager() {
        loadFromFile();  // Load saved list at startup
    }

    /** Add a movie and persist */
    public void add(Movie movie) {
        // Prevent duplicates by checking ID
        for (Movie m : watchLaterList) {
            if (m.getId() == movie.getId()) {
                return; // already exists, do nothing
            }
        }

        watchLaterList.add(movie);
        saveToFile();
    }

    /** Remove a movie and persist */
    public void remove(Movie movie) {
        watchLaterList.removeIf(m -> m.getId() == movie.getId());
        saveToFile();
    }


    /** Get all movies */
    public List<Movie> getAll() {
        return new ArrayList<>(watchLaterList); // return copy
    }

    /** Save to JSON file */
    private void saveToFile() {
        try (FileWriter writer = new FileWriter(FILE_PATH)) {
            gson.toJson(watchLaterList, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Load from JSON file */
    private void loadFromFile() {
        try {
            File file = new File(FILE_PATH);
            if (!file.exists()) return;

            try (FileReader reader = new FileReader(file)) {
                Type listType = new TypeToken<ArrayList<Movie>>() {}.getType();
                List<Movie> loaded = gson.fromJson(reader, listType);
                if (loaded != null) {
                    watchLaterList.clear();
                    watchLaterList.addAll(loaded);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /** Check if a movie is already in Watch Later */
    public boolean contains(Movie movie) {
        for (Movie m : watchLaterList) {
            if (m.getId() == movie.getId()) {
                return true;
            }
        }
        return false;
    }

}
