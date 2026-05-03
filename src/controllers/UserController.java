package controllers;

import models.User;
import utils.DatabaseManager;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrôleur pour gérer les opérations liées aux utilisateurs
 */
public class UserController {
    
    /**
     * Connexion d'un utilisateur
     */
    public User login(String username) {
        try {
            User user = DatabaseManager.getUserByUsername(username);
            if (user != null) {
                System.out.println("✓ Utilisateur connecté: " + username);
                return user;
            } else {
                System.err.println("✗ Utilisateur introuvable: " + username);
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la connexion: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Création d'un nouvel utilisateur
     */
    public User createUser(String username, String email) throws SQLException {
        return DatabaseManager.createUser(username, email);
    }
    
    /**
     * Récupère tous les utilisateurs
     */
    public List<User> getAllUsers() throws SQLException {
        return DatabaseManager.getAllUsers();
    }
    
    /**
     * Récupère un utilisateur par username
     */
    public User getUserByUsername(String username) throws SQLException {
        return DatabaseManager.getUserByUsername(username);
    }
    
    /**
     * Vérifie si un utilisateur a noté un film
     */
    public boolean hasUserRatedMovie(User user, int movieId) {
        return user.hasRated(movieId);
    }
    
    /**
     * Récupère la note d'un utilisateur pour un film
     */
    public Double getUserRatingForMovie(User user, int movieId) {
        return user.getRating(movieId);
    }
    
    /**
     * Nombre total de films notés par l'utilisateur
     */
    public int getTotalRatingsCount(User user) {
        return user.getTotalRatings();
    }
    
    /**
     * Note moyenne de l'utilisateur
     */
    public double getAverageRating(User user) {
        return user.getAverageRating();
    }
}
