package utils;

import models.Movie;
import models.User;
import models.Rating;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestionnaire de base de données SQLite locale
 */
public class DatabaseManager {
    private static final String DB_PATH = "data/smartrecommender.db";
    private static Connection connection;
    
    /**
     * Initialise la connexion et crée les tables si nécessaire
     */
    public static void initialize() {
        try {
            // Chargement du driver SQLite
            Class.forName("org.sqlite.JDBC");
            
            // Connexion à la base de données (création automatique si elle n'existe pas)
            connection = DriverManager.getConnection("jdbc:sqlite:" + DB_PATH);
            System.out.println("✓ Connexion à la base de données établie");
            
            // Création des tables
            createTables();
            
            // Insertion de données de démonstration si la DB est vide
            if (isEmpty()) {
                DataSeeder.seedDatabase();
                System.out.println("✓ Données de démonstration chargées");
            }
            
        } catch (Exception e) {
            System.err.println("Erreur lors de l'initialisation de la base de données: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Crée les tables si elles n'existent pas
     */
    private static void createTables() throws SQLException {
        Statement stmt = connection.createStatement();
        
        // Table Movies
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS movies (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                genre TEXT NOT NULL,
                year INTEGER NOT NULL,
                director TEXT,
                description TEXT,
                average_rating REAL DEFAULT 0.0,
                total_ratings INTEGER DEFAULT 0,
                poster_url TEXT
            )
        """);
        
        // Table Users
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                email TEXT UNIQUE NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);
        
        // Table Ratings
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS ratings (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                movie_id INTEGER NOT NULL,
                score REAL NOT NULL CHECK(score >= 0 AND score <= 5),
                timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id),
                FOREIGN KEY (movie_id) REFERENCES movies(id),
                UNIQUE(user_id, movie_id)
            )
        """);
        
        // Table Movie_Actors (relation many-to-many)
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS movie_actors (
                movie_id INTEGER NOT NULL,
                actor_name TEXT NOT NULL,
                FOREIGN KEY (movie_id) REFERENCES movies(id)
            )
        """);
        
        stmt.close();
        System.out.println("✓ Tables créées avec succès");
    }
    
    /**
     * Vérifie si la base de données est vide
     */
    private static boolean isEmpty() throws SQLException {
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM movies");
        int count = rs.getInt("count");
        rs.close();
        stmt.close();
        return count == 0;
    }
    
    /**
     * Récupère la connexion à la base de données
     */
    public static Connection getConnection() {
        return connection;
    }
    
    /**
     * Ferme la connexion à la base de données
     */
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Connexion à la base de données fermée");
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la fermeture de la connexion: " + e.getMessage());
        }
    }
    
    // ==================== MOVIES ====================
    
    /**
     * Récupère tous les films
     */
    public static List<Movie> getAllMovies() throws SQLException {
        List<Movie> movies = new ArrayList<>();
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM movies ORDER BY title");
        
        while (rs.next()) {
            Movie movie = extractMovieFromResultSet(rs);
            loadActors(movie);
            movies.add(movie);
        }
        
        rs.close();
        stmt.close();
        return movies;
    }
    
    /**
     * Récupère un film par son ID
     */
    public static Movie getMovieById(int id) throws SQLException {
        PreparedStatement pstmt = connection.prepareStatement("SELECT * FROM movies WHERE id = ?");
        pstmt.setInt(1, id);
        ResultSet rs = pstmt.executeQuery();
        
        Movie movie = null;
        if (rs.next()) {
            movie = extractMovieFromResultSet(rs);
            loadActors(movie);
        }
        
        rs.close();
        pstmt.close();
        return movie;
    }
    
    /**
     * Recherche des films par titre
     */
    public static List<Movie> searchMovies(String query) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        PreparedStatement pstmt = connection.prepareStatement(
            "SELECT * FROM movies WHERE title LIKE ? OR genre LIKE ? OR director LIKE ? ORDER BY average_rating DESC"
        );
        String searchPattern = "%" + query + "%";
        pstmt.setString(1, searchPattern);
        pstmt.setString(2, searchPattern);
        pstmt.setString(3, searchPattern);
        
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            Movie movie = extractMovieFromResultSet(rs);
            loadActors(movie);
            movies.add(movie);
        }
        
        rs.close();
        pstmt.close();
        return movies;
    }
    
    /**
     * Récupère les films par genre
     */
    public static List<Movie> getMoviesByGenre(String genre) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        PreparedStatement pstmt = connection.prepareStatement(
            "SELECT * FROM movies WHERE genre = ? ORDER BY average_rating DESC"
        );
        pstmt.setString(1, genre);
        
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            Movie movie = extractMovieFromResultSet(rs);
            loadActors(movie);
            movies.add(movie);
        }
        
        rs.close();
        pstmt.close();
        return movies;
    }
    
    /**
     * Récupère les films les mieux notés
     */
    public static List<Movie> getTopRatedMovies(int limit) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        PreparedStatement pstmt = connection.prepareStatement(
            "SELECT * FROM movies WHERE total_ratings > 0 ORDER BY average_rating DESC, total_ratings DESC LIMIT ?"
        );
        pstmt.setInt(1, limit);
        
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            Movie movie = extractMovieFromResultSet(rs);
            loadActors(movie);
            movies.add(movie);
        }
        
        rs.close();
        pstmt.close();
        return movies;
    }
    
    /**
     * Charge les acteurs d'un film
     */
    private static void loadActors(Movie movie) throws SQLException {
        PreparedStatement pstmt = connection.prepareStatement(
            "SELECT actor_name FROM movie_actors WHERE movie_id = ?"
        );
        pstmt.setInt(1, movie.getId());
        ResultSet rs = pstmt.executeQuery();
        
        while (rs.next()) {
            movie.addActor(rs.getString("actor_name"));
        }
        
        rs.close();
        pstmt.close();
    }
    
    /**
     * Extrait un objet Movie d'un ResultSet
     */
    private static Movie extractMovieFromResultSet(ResultSet rs) throws SQLException {
        Movie movie = new Movie();
        movie.setId(rs.getInt("id"));
        movie.setTitle(rs.getString("title"));
        movie.setGenre(rs.getString("genre"));
        movie.setYear(rs.getInt("year"));
        movie.setDirector(rs.getString("director"));
        movie.setDescription(rs.getString("description"));
        movie.setAverageRating(rs.getDouble("average_rating"));
        movie.setTotalRatings(rs.getInt("total_ratings"));
        movie.setPosterUrl(rs.getString("poster_url"));
        return movie;
    }
    
    // ==================== USERS ====================
    
    /**
     * Crée un nouvel utilisateur
     */
    public static User createUser(String username, String email) throws SQLException {
        PreparedStatement pstmt = connection.prepareStatement(
            "INSERT INTO users (username, email) VALUES (?, ?)",
            Statement.RETURN_GENERATED_KEYS
        );
        pstmt.setString(1, username);
        pstmt.setString(2, email);
        pstmt.executeUpdate();
        
        ResultSet rs = pstmt.getGeneratedKeys();
        int userId = rs.getInt(1);
        rs.close();
        pstmt.close();
        
        return new User(userId, username, email);
    }
    
    /**
     * Récupère un utilisateur par son username
     */
    public static User getUserByUsername(String username) throws SQLException {
        PreparedStatement pstmt = connection.prepareStatement("SELECT * FROM users WHERE username = ?");
        pstmt.setString(1, username);
        ResultSet rs = pstmt.executeQuery();
        
        User user = null;
        if (rs.next()) {
            user = new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("email")
            );
            loadUserRatings(user);
        }
        
        rs.close();
        pstmt.close();
        return user;
    }
    
    /**
     * Récupère tous les utilisateurs
     */
    public static List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM users");
        
        while (rs.next()) {
            User user = new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("email")
            );
            loadUserRatings(user);
            users.add(user);
        }
        
        rs.close();
        stmt.close();
        return users;
    }
    
    /**
     * Charge les évaluations d'un utilisateur
     */
    private static void loadUserRatings(User user) throws SQLException {
        PreparedStatement pstmt = connection.prepareStatement(
            "SELECT movie_id, score FROM ratings WHERE user_id = ?"
        );
        pstmt.setInt(1, user.getId());
        ResultSet rs = pstmt.executeQuery();
        
        while (rs.next()) {
            user.addRating(rs.getInt("movie_id"), rs.getDouble("score"));
        }
        
        rs.close();
        pstmt.close();
    }
    
    // ==================== RATINGS ====================
    
    /**
     * Ajoute ou met à jour une évaluation
     */
    public static void addOrUpdateRating(int userId, int movieId, double score) throws SQLException {
        PreparedStatement pstmt = connection.prepareStatement(
            "INSERT INTO ratings (user_id, movie_id, score) VALUES (?, ?, ?) " +
            "ON CONFLICT(user_id, movie_id) DO UPDATE SET score = ?, timestamp = CURRENT_TIMESTAMP"
        );
        pstmt.setInt(1, userId);
        pstmt.setInt(2, movieId);
        pstmt.setDouble(3, score);
        pstmt.setDouble(4, score);
        pstmt.executeUpdate();
        pstmt.close();
        
        // Mise à jour de la moyenne du film
        updateMovieRating(movieId);
    }
    
    /**
     * Met à jour la note moyenne d'un film
     */
    private static void updateMovieRating(int movieId) throws SQLException {
        PreparedStatement pstmt = connection.prepareStatement(
            "UPDATE movies SET " +
            "average_rating = (SELECT AVG(score) FROM ratings WHERE movie_id = ?), " +
            "total_ratings = (SELECT COUNT(*) FROM ratings WHERE movie_id = ?) " +
            "WHERE id = ?"
        );
        pstmt.setInt(1, movieId);
        pstmt.setInt(2, movieId);
        pstmt.setInt(3, movieId);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    /**
     * Récupère toutes les évaluations
     */
    public static List<Rating> getAllRatings() throws SQLException {
        List<Rating> ratings = new ArrayList<>();
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM ratings");
        
        while (rs.next()) {
            Rating rating = new Rating(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("movie_id"),
                rs.getDouble("score")
            );
            ratings.add(rating);
        }
        
        rs.close();
        stmt.close();
        return ratings;
    }
}
