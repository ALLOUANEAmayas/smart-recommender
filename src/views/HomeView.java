package views;

import controllers.MovieController;
import controllers.UserController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import models.Movie;
import models.User;

import java.util.List;

/**
 * Vue d'accueil avec les films populaires et recommandations rapides
 */
public class HomeView {
    
    private VBox root;
    private MovieController movieController;
    private UserController userController;
    private User currentUser;
    private MainView mainView;
    
    public HomeView(MovieController movieController, UserController userController, User currentUser, MainView mainView) {
        this.movieController = movieController;
        this.userController = userController;
        this.currentUser = currentUser;
        this.mainView = mainView;
        
        initializeComponents();
    }
    
    private void initializeComponents() {
        root = new VBox(30);
        root.setStyle("-fx-background-color: #141414;");
        root.setPadding(new Insets(30));
        
        // Section hero
        VBox hero = createHeroSection();
        
        // Films les mieux notés
        VBox topRated = createTopRatedSection();
        
        // Recommandations rapides
        VBox recommendations = createQuickRecommendations();
        
        ScrollPane scrollPane = new ScrollPane();
        VBox content = new VBox(30);
        content.getChildren().addAll(hero, topRated, recommendations);
        scrollPane.setContent(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #141414; -fx-background-color: #141414;");
        
        root.getChildren().add(scrollPane);
    }
    
    private VBox createHeroSection() {
        VBox hero = new VBox(15);
        hero.setStyle("-fx-background-color: linear-gradient(to bottom, #1a1a1a, #141414); -fx-background-radius: 10; -fx-padding: 40;");
        hero.setAlignment(Pos.CENTER);
        
        Label lblWelcome = new Label("Bienvenue, " + currentUser.getUsername() + " ! 🎬");
        lblWelcome.setFont(Font.font("System", FontWeight.BOLD, 36));
        lblWelcome.setTextFill(Color.WHITE);
        
        Label lblSubtitle = new Label("Découvrez des films qui correspondent à vos goûts");
        lblSubtitle.setFont(Font.font("System", FontWeight.NORMAL, 18));
        lblSubtitle.setTextFill(Color.web("#AAAAAA"));
        
        // Stats de l'utilisateur
        HBox stats = new HBox(40);
        stats.setAlignment(Pos.CENTER);
        stats.setPadding(new Insets(20, 0, 0, 0));
        
        VBox stat1 = createStatBox(String.valueOf(currentUser.getTotalRatings()), "Films notés");
        VBox stat2 = createStatBox(String.format("%.1f", currentUser.getAverageRating()), "Note moyenne");
        
        try {
            int totalMovies = movieController.getAllMovies().size();
            VBox stat3 = createStatBox(String.valueOf(totalMovies), "Films disponibles");
            stats.getChildren().addAll(stat1, stat2, stat3);
        } catch (Exception e) {
            stats.getChildren().addAll(stat1, stat2);
        }
        
        hero.getChildren().addAll(lblWelcome, lblSubtitle, stats);
        return hero;
    }
    
    private VBox createStatBox(String value, String label) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        
        Label lblValue = new Label(value);
        lblValue.setFont(Font.font("System", FontWeight.BOLD, 32));
        lblValue.setTextFill(Color.web("#E50914"));
        
        Label lblLabel = new Label(label);
        lblLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        lblLabel.setTextFill(Color.web("#AAAAAA"));
        
        box.getChildren().addAll(lblValue, lblLabel);
        return box;
    }
    
    private VBox createTopRatedSection() {
        VBox section = new VBox(20);
        
        Label lblTitle = new Label("🏆 Films les mieux notés");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        lblTitle.setTextFill(Color.WHITE);
        
        FlowPane moviesGrid = new FlowPane();
        moviesGrid.setHgap(20);
        moviesGrid.setVgap(20);
        
        try {
            List<Movie> topMovies = movieController.getTopRatedMovies(6);
            for (Movie movie : topMovies) {
                VBox movieCard = createMovieCard(movie);
                moviesGrid.getChildren().add(movieCard);
            }
        } catch (Exception e) {
            Label lblError = new Label("Erreur lors du chargement des films");
            lblError.setTextFill(Color.RED);
            section.getChildren().add(lblError);
        }
        
        section.getChildren().addAll(lblTitle, moviesGrid);
        return section;
    }
    
    private VBox createQuickRecommendations() {
        VBox section = new VBox(20);
        
        Label lblTitle = new Label("⭐ Recommandations pour vous");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        lblTitle.setTextFill(Color.WHITE);
        
        FlowPane moviesGrid = new FlowPane();
        moviesGrid.setHgap(20);
        moviesGrid.setVgap(20);
        
        try {
            List<Movie> recommendations = movieController.getHybridRecommendations(currentUser, 6);
            
            if (recommendations.isEmpty()) {
                Label lblNoRecs = new Label("Notez quelques films pour obtenir des recommandations personnalisées !");
                lblNoRecs.setFont(Font.font("System", FontWeight.NORMAL, 16));
                lblNoRecs.setTextFill(Color.web("#AAAAAA"));
                section.getChildren().addAll(lblTitle, lblNoRecs);
            } else {
                for (Movie movie : recommendations) {
                    VBox movieCard = createMovieCard(movie);
                    moviesGrid.getChildren().add(movieCard);
                }
                section.getChildren().addAll(lblTitle, moviesGrid);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return section;
    }
    
    private VBox createMovieCard(Movie movie) {
        VBox card = new VBox(10);
        card.setStyle("""
            -fx-background-color: #1F1F1F;
            -fx-background-radius: 8;
            -fx-padding: 15;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 10, 0, 0, 2);
        """);
        card.setPrefWidth(200);
        card.setPrefHeight(280);
        
        // Poster placeholder avec couleur basée sur le genre
        StackPane poster = new StackPane();
        poster.setPrefHeight(180);
        poster.setStyle("-fx-background-color: " + getGenreColor(movie.getGenre()) + "; -fx-background-radius: 5;");
        
        Label lblPoster = new Label("🎬");
        lblPoster.setFont(Font.font(60));
        poster.getChildren().add(lblPoster);
        
        // Titre
        Label lblTitle = new Label(movie.getTitle());
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblTitle.setTextFill(Color.WHITE);
        lblTitle.setWrapText(true);
        lblTitle.setMaxWidth(180);
        
        // Genre et année
        Label lblInfo = new Label(movie.getGenre() + " • " + movie.getYear());
        lblInfo.setFont(Font.font("System", FontWeight.NORMAL, 12));
        lblInfo.setTextFill(Color.web("#AAAAAA"));
        
        // Note
        HBox rating = new HBox(5);
        rating.setAlignment(Pos.CENTER_LEFT);
        Label lblStar = new Label("⭐");
        Label lblRating = new Label(String.format("%.1f", movie.getAverageRating()));
        lblRating.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblRating.setTextFill(Color.web("#FFD700"));
        rating.getChildren().addAll(lblStar, lblRating);
        
        card.getChildren().addAll(poster, lblTitle, lblInfo, rating);
        
        // Effet hover
        card.setOnMouseEntered(e -> {
            card.setStyle(card.getStyle() + "-fx-scale-x: 1.05; -fx-scale-y: 1.05;");
        });
        
        card.setOnMouseExited(e -> {
            card.setStyle(card.getStyle().replace("-fx-scale-x: 1.05; -fx-scale-y: 1.05;", ""));
        });
        
        // Click pour voir les détails
        card.setOnMouseClicked(e -> mainView.showMovieDetails(movie));
        
        return card;
    }
    
    private String getGenreColor(String genre) {
        return switch (genre.toLowerCase()) {
            case "action" -> "#8B0000";
            case "sci-fi" -> "#0066CC";
            case "drama" -> "#4B0082";
            case "comedy" -> "#FF6347";
            case "horror" -> "#2F4F4F";
            case "romance" -> "#FF1493";
            case "thriller" -> "#1C1C1C";
            case "animation" -> "#FF8C00";
            case "fantasy" -> "#9370DB";
            case "crime" -> "#8B4513";
            default -> "#333333";
        };
    }
    
    public void refresh() {
        // Recharger la vue si nécessaire
        root.getChildren().clear();
        initializeComponents();
    }
    
    public VBox getRoot() {
        return root;
    }
}
