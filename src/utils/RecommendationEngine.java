package utils;

import models.Movie;
import models.User;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Système de recommandation utilisant le Collaborative Filtering
 */
public class RecommendationEngine {
    
    /**
     * Génère des recommandations pour un utilisateur basées sur le Collaborative Filtering
     * Utilise la similarité cosinus entre utilisateurs
     */
    public static List<Movie> getRecommendations(User user, int limit) {
        try {
            // Récupérer tous les utilisateurs et films
            List<User> allUsers = DatabaseManager.getAllUsers();
            List<Movie> allMovies = DatabaseManager.getAllMovies();
            
            // Trouver les utilisateurs similaires
            Map<User, Double> similarUsers = findSimilarUsers(user, allUsers);
            
            // Générer des recommandations basées sur les utilisateurs similaires
            Map<Movie, Double> movieScores = new HashMap<>();
            
            for (Movie movie : allMovies) {
                // Si l'utilisateur a déjà noté ce film, on passe
                if (user.hasRated(movie.getId())) {
                    continue;
                }
                
                // Calculer le score prédit basé sur les utilisateurs similaires
                double predictedScore = predictRating(movie, user, similarUsers);
                
                if (predictedScore > 0) {
                    movieScores.put(movie, predictedScore);
                }
            }
            
            // Trier par score et retourner les meilleurs
            return movieScores.entrySet().stream()
                    .sorted(Map.Entry.<Movie, Double>comparingByValue().reversed())
                    .limit(limit)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la génération de recommandations: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Trouve les utilisateurs similaires en utilisant la similarité cosinus
     */
    private static Map<User, Double> findSimilarUsers(User targetUser, List<User> allUsers) {
        Map<User, Double> similarities = new HashMap<>();
        
        for (User otherUser : allUsers) {
            if (otherUser.getId() == targetUser.getId()) {
                continue;
            }
            
            double similarity = calculateCosineSimilarity(targetUser, otherUser);
            if (similarity > 0) {
                similarities.put(otherUser, similarity);
            }
        }
        
        // Garder seulement les 5 utilisateurs les plus similaires
        return similarities.entrySet().stream()
                .sorted(Map.Entry.<User, Double>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
    
    /**
     * Calcule la similarité cosinus entre deux utilisateurs
     * Formule: similarity = (A · B) / (||A|| * ||B||)
     */
    private static double calculateCosineSimilarity(User user1, User user2) {
        Map<Integer, Double> ratings1 = user1.getRatings();
        Map<Integer, Double> ratings2 = user2.getRatings();
        
        // Trouver les films notés par les deux utilisateurs
        Set<Integer> commonMovies = new HashSet<>(ratings1.keySet());
        commonMovies.retainAll(ratings2.keySet());
        
        if (commonMovies.isEmpty()) {
            return 0.0;
        }
        
        // Calculer le produit scalaire
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        for (Integer movieId : commonMovies) {
            double rating1 = ratings1.get(movieId);
            double rating2 = ratings2.get(movieId);
            
            dotProduct += rating1 * rating2;
            norm1 += rating1 * rating1;
            norm2 += rating2 * rating2;
        }
        
        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }
        
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
    
    /**
     * Prédit la note qu'un utilisateur donnerait à un film
     * Utilise la moyenne pondérée des notes des utilisateurs similaires
     */
    private static double predictRating(Movie movie, User targetUser, Map<User, Double> similarUsers) {
        double weightedSum = 0.0;
        double similaritySum = 0.0;
        
        for (Map.Entry<User, Double> entry : similarUsers.entrySet()) {
            User similarUser = entry.getKey();
            double similarity = entry.getValue();
            
            if (similarUser.hasRated(movie.getId())) {
                double rating = similarUser.getRating(movie.getId());
                weightedSum += similarity * rating;
                similaritySum += similarity;
            }
        }
        
        if (similaritySum == 0.0) {
            return 0.0;
        }
        
        return weightedSum / similaritySum;
    }
    
    /**
     * Recommandations basées sur le contenu (genre similaire)
     */
    public static List<Movie> getContentBasedRecommendations(User user, int limit) {
        try {
            List<Movie> allMovies = DatabaseManager.getAllMovies();
            Map<Integer, Double> userRatings = user.getRatings();
            
            if (userRatings.isEmpty()) {
                // Si l'utilisateur n'a pas de notes, retourner les films les mieux notés
                return DatabaseManager.getTopRatedMovies(limit);
            }
            
            // Déterminer les genres préférés de l'utilisateur
            Map<String, Double> genrePreferences = new HashMap<>();
            
            for (Map.Entry<Integer, Double> entry : userRatings.entrySet()) {
                try {
                    Movie ratedMovie = DatabaseManager.getMovieById(entry.getKey());
                    if (ratedMovie != null) {
                        String genre = ratedMovie.getGenre();
                        double rating = entry.getValue();
                        genrePreferences.put(genre, genrePreferences.getOrDefault(genre, 0.0) + rating);
                    }
                } catch (SQLException e) {
                    // Ignorer ce film si erreur
                }
            }
            
            // Normaliser les préférences de genre
            double totalRating = genrePreferences.values().stream().mapToDouble(Double::doubleValue).sum();
            for (String genre : genrePreferences.keySet()) {
                genrePreferences.put(genre, genrePreferences.get(genre) / totalRating);
            }
            
            // Scorer les films non notés
            Map<Movie, Double> movieScores = new HashMap<>();
            
            for (Movie movie : allMovies) {
                if (!user.hasRated(movie.getId())) {
                    double score = genrePreferences.getOrDefault(movie.getGenre(), 0.0);
                    // Bonus pour les films bien notés
                    score *= (1 + movie.getAverageRating() / 5.0);
                    movieScores.put(movie, score);
                }
            }
            
            // Retourner les meilleurs
            return movieScores.entrySet().stream()
                    .sorted(Map.Entry.<Movie, Double>comparingByValue().reversed())
                    .limit(limit)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
            
        } catch (SQLException e) {
            System.err.println("Erreur lors des recommandations par contenu: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Recommandations hybrides (combine collaborative et content-based)
     */
    public static List<Movie> getHybridRecommendations(User user, int limit) {
        List<Movie> collaborative = getRecommendations(user, limit * 2);
        List<Movie> contentBased = getContentBasedRecommendations(user, limit * 2);
        
        // Combiner en alternant entre les deux listes
        List<Movie> hybrid = new ArrayList<>();
        Set<Integer> addedIds = new HashSet<>();
        
        int maxSize = Math.max(collaborative.size(), contentBased.size());
        
        for (int i = 0; i < maxSize && hybrid.size() < limit; i++) {
            if (i < collaborative.size()) {
                Movie movie = collaborative.get(i);
                if (addedIds.add(movie.getId())) {
                    hybrid.add(movie);
                }
            }
            
            if (hybrid.size() < limit && i < contentBased.size()) {
                Movie movie = contentBased.get(i);
                if (addedIds.add(movie.getId())) {
                    hybrid.add(movie);
                }
            }
        }
        
        return hybrid;
    }
    
    /**
     * Recommandations de films similaires à un film donné
     */
    public static List<Movie> getSimilarMovies(Movie targetMovie, int limit) {
        try {
            List<Movie> allMovies = DatabaseManager.getAllMovies();
            Map<Movie, Double> similarityScores = new HashMap<>();
            
            for (Movie movie : allMovies) {
                if (movie.getId() == targetMovie.getId()) {
                    continue;
                }
                
                double score = 0.0;
                
                // Même genre: +3 points
                if (movie.getGenre().equals(targetMovie.getGenre())) {
                    score += 3.0;
                }
                
                // Même réalisateur: +2 points
                if (movie.getDirector().equals(targetMovie.getDirector())) {
                    score += 2.0;
                }
                
                // Années proches: +1 point si < 5 ans de différence
                int yearDiff = Math.abs(movie.getYear() - targetMovie.getYear());
                if (yearDiff <= 5) {
                    score += 1.0;
                }
                
                // Acteurs communs
                long commonActors = movie.getActors().stream()
                        .filter(targetMovie.getActors()::contains)
                        .count();
                score += commonActors * 1.5;
                
                // Note similaire
                double ratingDiff = Math.abs(movie.getAverageRating() - targetMovie.getAverageRating());
                if (ratingDiff <= 0.5) {
                    score += 1.0;
                }
                
                if (score > 0) {
                    similarityScores.put(movie, score);
                }
            }
            
            return similarityScores.entrySet().stream()
                    .sorted(Map.Entry.<Movie, Double>comparingByValue().reversed())
                    .limit(limit)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche de films similaires: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
