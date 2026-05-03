package models;

import java.time.LocalDateTime;

/**
 * Modèle représentant une évaluation
 */
public class Rating {
    private int id;
    private int userId;
    private int movieId;
    private double score;
    private LocalDateTime timestamp;
    
    public Rating() {
        this.timestamp = LocalDateTime.now();
    }
    
    public Rating(int id, int userId, int movieId, double score) {
        this();
        this.id = id;
        this.userId = userId;
        this.movieId = movieId;
        this.score = score;
    }
    
    public Rating(int userId, int movieId, double score) {
        this();
        this.userId = userId;
        this.movieId = movieId;
        this.score = score;
    }
    
    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getMovieId() { return movieId; }
    public double getScore() { return score; }
    public LocalDateTime getTimestamp() { return timestamp; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }
    public void setScore(double score) { 
        if (score < 0 || score > 5) {
            throw new IllegalArgumentException("Le score doit être entre 0 et 5");
        }
        this.score = score; 
    }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    @Override
    public String toString() {
        return String.format("Rating[User:%d, Movie:%d, Score:%.1f]", userId, movieId, score);
    }
}
