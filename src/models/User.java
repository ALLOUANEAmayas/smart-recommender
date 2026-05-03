package models;

import java.util.HashMap;
import java.util.Map;

/**
 * Modèle représentant un utilisateur
 */
public class User {
    private int id;
    private String username;
    private String email;
    private Map<Integer, Double> ratings; // movieId -> rating
    
    public User() {
        this.ratings = new HashMap<>();
    }
    
    public User(int id, String username, String email) {
        this();
        this.id = id;
        this.username = username;
        this.email = email;
    }
    
    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Map<Integer, Double> getRatings() { return ratings; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setRatings(Map<Integer, Double> ratings) { this.ratings = ratings; }
    
    /**
     * Ajoute une note pour un film
     */
    public void addRating(int movieId, double rating) {
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("La note doit être entre 0 et 5");
        }
        this.ratings.put(movieId, rating);
    }
    
    /**
     * Récupère la note donnée à un film
     */
    public Double getRating(int movieId) {
        return ratings.get(movieId);
    }
    
    /**
     * Vérifie si l'utilisateur a noté un film
     */
    public boolean hasRated(int movieId) {
        return ratings.containsKey(movieId);
    }
    
    /**
     * Calcule la note moyenne de l'utilisateur
     */
    public double getAverageRating() {
        if (ratings.isEmpty()) return 0.0;
        return ratings.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }
    
    /**
     * Nombre de films notés
     */
    public int getTotalRatings() {
        return ratings.size();
    }
    
    @Override
    public String toString() {
        return String.format("%s (%d films notés)", username, getTotalRatings());
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return id == user.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
