package models;

import java.util.ArrayList;
import java.util.List;

/**
 * Modèle représentant un film
 */
public class Movie {
    private int id;
    private String title;
    private String genre;
    private int year;
    private String director;
    private String description;
    private double averageRating;
    private int totalRatings;
    private String posterUrl;
    private List<String> actors;
    
    public Movie() {
        this.actors = new ArrayList<>();
        this.averageRating = 0.0;
        this.totalRatings = 0;
    }
    
    public Movie(int id, String title, String genre, int year, String director, String description) {
        this();
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.year = year;
        this.director = director;
        this.description = description;
    }
    
    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getYear() { return year; }
    public String getDirector() { return director; }
    public String getDescription() { return description; }
    public double getAverageRating() { return averageRating; }
    public int getTotalRatings() { return totalRatings; }
    public String getPosterUrl() { return posterUrl; }
    public List<String> getActors() { return actors; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setYear(int year) { this.year = year; }
    public void setDirector(String director) { this.director = director; }
    public void setDescription(String description) { this.description = description; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
    public void setTotalRatings(int totalRatings) { this.totalRatings = totalRatings; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }
    public void setActors(List<String> actors) { this.actors = actors; }
    
    public void addActor(String actor) {
        this.actors.add(actor);
    }
    
    /**
     * Met à jour la note moyenne avec une nouvelle note
     */
    public void updateRating(double newRating) {
        double totalScore = averageRating * totalRatings;
        totalRatings++;
        averageRating = (totalScore + newRating) / totalRatings;
    }
    
    @Override
    public String toString() {
        return String.format("%s (%d) - %s - %.1f⭐", title, year, genre, averageRating);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Movie movie = (Movie) obj;
        return id == movie.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
