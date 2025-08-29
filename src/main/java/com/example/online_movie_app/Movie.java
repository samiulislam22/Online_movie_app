package com.example.online_movie_app;

public class Movie {
    private int id;
    private String title;
    private String genre;
    private String cast;
    private String duration;
    private String plot;
    private String posterPath;
    private String trailerPath;
    private double rating;

    // Constructor
    public Movie(int id, String title, String genre, String cast, String duration, String plot,
                 String posterPath, String trailerPath, double rating) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.cast = cast;
        this.duration = duration;
        this.plot = plot;
        this.posterPath = posterPath;
        this.trailerPath = trailerPath;
        this.rating = rating;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getCast() { return cast; }
    public void setCast(String cast) { this.cast = cast; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getPlot() { return plot; }
    public void setPlot(String plot) { this.plot = plot; }

    public String getPosterPath() { return posterPath; }
    public void setPosterPath(String posterPath) { this.posterPath = posterPath; }

    public String getTrailerPath() { return trailerPath; }
    public void setTrailerPath(String trailerPath) { this.trailerPath = trailerPath; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
}
