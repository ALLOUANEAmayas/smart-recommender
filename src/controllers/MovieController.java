package controllers;

import models.Movie;
import models.User;
import utils.DatabaseManager;
import utils.RecommendationEngine;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrôleur pour gérer les opérations liées aux films
 */
public class MovieController {
    
    /**
     * Récupère tous les films
     */
    public List<Movie> getAllMovies() throws SQLException {
        return DatabaseManager.getAllMovies();
    }
    
    /**
     * Récupère un film par son ID
     */
    public Movie getMovieById(int id) throws SQLException {
        return DatabaseManager.getMovieById(id);
    }
    
    /**
     * Recherche des films
     */
    public List<Movie> searchMovies(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            return getAllMovies();
        }
        return DatabaseManager.searchMovies(query.trim());
    }
    
    /**
     * Récupère les films par genre
     */
    public List<Movie> getMoviesByGenre(String genre) throws SQLException {
        return DatabaseManager.getMoviesByGenre(genre);
    }
    
    /**
     * Récupère les films les mieux notés
     */
    public List<Movie> getTopRatedMovies(int limit) throws SQLException {
        return DatabaseManager.getTopRatedMovies(limit);
    }
    
    /**
     * Note un film
     */
    public void rateMovie(User user, Movie movie, double rating) throws SQLException {
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("La note doit être entre 0 et 5");
        }
        
        DatabaseManager.addOrUpdateRating(user.getId(), movie.getId(), rating);
        
        // Mettre à jour l'utilisateur localement
        user.addRating(movie.getId(), rating);
    }
    
    /**
     * Obtient la note d'un utilisateur pour un film
     */
    public Double getUserRating(User user, Movie movie) {
        return user.getRating(movie.getId());
    }
    
    /**
     * Recommandations collaboratives
     */
    public List<Movie> getCollaborativeRecommendations(User user, int limit) {
        return RecommendationEngine.getRecommendations(user, limit);
    }
    
    /**
     * Recommandations basées sur le contenu
     */
    public List<Movie> getContentBasedRecommendations(User user, int limit) {
        return RecommendationEngine.getContentBasedRecommendations(user, limit);
    }
    
    /**
     * Recommandations hybrides
     */
    public List<Movie> getHybridRecommendations(User user, int limit) {
        return RecommendationEngine.getHybridRecommendations(user, limit);
    }
    
    /**
     * Films similaires
     */
    public List<Movie> getSimilarMovies(Movie movie, int limit) {
        return RecommendationEngine.getSimilarMovies(movie, limit);
    }
    
    /**
     * Récupère tous les genres disponibles
     */
    public List<String> getAllGenres() throws SQLException {
        return getAllMovies().stream()
                .map(Movie::getGenre)
                .distinct()
                .sorted()
                .toList();
    }
}
