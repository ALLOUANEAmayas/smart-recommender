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

public class RecommendationsView {
    
    private VBox root;
    private MovieController movieController;
    private UserController userController;
    private User currentUser;
    private MainView mainView;
    
    public RecommendationsView(MovieController movieController, UserController userController, User currentUser, MainView mainView) {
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
        
        Label lblTitle = new Label("⭐ Recommandations Intelligentes");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 28));
        lblTitle.setTextFill(Color.WHITE);
        
        ScrollPane scrollPane = new ScrollPane();
        VBox content = new VBox(40);
        
        if (currentUser.getTotalRatings() == 0) {
            VBox emptyState = createEmptyState();
            content.getChildren().add(emptyState);
        } else {
            // Recommandations hybrides (meilleur algorithme)
            VBox hybridSection = createRecommendationSection(
                "🎯 Recommandations Personnalisées",
                "Basées sur vos goûts et ceux d'utilisateurs similaires",
                movieController.getHybridRecommendations(currentUser, 8)
            );
            
            // Recommandations collaboratives
            VBox collaborativeSection = createRecommendationSection(
                "👥 Basées sur les Utilisateurs Similaires",
                "Ce que les gens comme vous ont aimé",
                movieController.getCollaborativeRecommendations(currentUser, 6)
            );
            
            // Recommandations par contenu
            VBox contentSection = createRecommendationSection(
                "🎨 Basées sur vos Préférences",
                "Films similaires à ceux que vous avez aimés",
                movieController.getContentBasedRecommendations(currentUser, 6)
            );
            
            content.getChildren().addAll(hybridSection, collaborativeSection, contentSection);
        }
        
        scrollPane.setContent(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #141414; -fx-background-color: #141414;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        root.getChildren().addAll(lblTitle, scrollPane);
    }
    
    private VBox createEmptyState() {
        VBox emptyState = new VBox(20);
        emptyState.setAlignment(Pos.CENTER);
        emptyState.setPadding(new Insets(100));
        
        Label lblIcon = new Label("🎬");
        lblIcon.setFont(Font.font(80));
        
        Label lblMessage = new Label("Commencez à noter des films !");
        lblMessage.setFont(Font.font("System", FontWeight.BOLD, 24));
        lblMessage.setTextFill(Color.WHITE);
        
        Label lblSubMessage = new Label("Notez au moins 3 films pour obtenir des recommandations personnalisées");
        lblSubMessage.setFont(Font.font("System", FontWeight.NORMAL, 16));
        lblSubMessage.setTextFill(Color.web("#AAAAAA"));
        lblSubMessage.setWrapText(true);
        lblSubMessage.setMaxWidth(500);
        lblSubMessage.setAlignment(Pos.CENTER);
        
        Button btnBrowse = new Button("Parcourir les Films");
        btnBrowse.setStyle("""
            -fx-background-color: #E50914;
            -fx-text-fill: white;
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-padding: 15 40;
            -fx-background-radius: 5;
            -fx-cursor: hand;
        """);
        btnBrowse.setOnAction(e -> mainView.showBrowse());
        
        emptyState.getChildren().addAll(lblIcon, lblMessage, lblSubMessage, btnBrowse);
        return emptyState;
    }
    
    private VBox createRecommendationSection(String title, String description, List<Movie> movies) {
        VBox section = new VBox(15);
        
        VBox header = new VBox(5);
        Label lblTitle = new Label(title);
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 22));
        lblTitle.setTextFill(Color.WHITE);
        
        Label lblDescription = new Label(description);
        lblDescription.setFont(Font.font("System", FontWeight.NORMAL, 14));
        lblDescription.setTextFill(Color.web("#AAAAAA"));
        
        header.getChildren().addAll(lblTitle, lblDescription);
        
        if (movies.isEmpty()) {
            Label lblEmpty = new Label("Aucune recommandation disponible pour le moment");
            lblEmpty.setTextFill(Color.web("#666666"));
            lblEmpty.setFont(Font.font(14));
            section.getChildren().addAll(header, lblEmpty);
        } else {
            FlowPane moviesGrid = new FlowPane();
            moviesGrid.setHgap(20);
            moviesGrid.setVgap(20);
            
            for (Movie movie : movies) {
                moviesGrid.getChildren().add(createMovieCard(movie));
            }
            
            section.getChildren().addAll(header, moviesGrid);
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
        
        StackPane poster = new StackPane();
        poster.setPrefHeight(180);
        poster.setStyle("-fx-background-color: " + getGenreColor(movie.getGenre()) + "; -fx-background-radius: 5;");
        Label lblPoster = new Label("🎬");
        lblPoster.setFont(Font.font(60));
        poster.getChildren().add(lblPoster);
        
        Label lblTitle = new Label(movie.getTitle());
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblTitle.setTextFill(Color.WHITE);
        lblTitle.setWrapText(true);
        lblTitle.setMaxWidth(180);
        
        Label lblInfo = new Label(movie.getGenre() + " • " + movie.getYear());
        lblInfo.setFont(Font.font("System", FontWeight.NORMAL, 12));
        lblInfo.setTextFill(Color.web("#AAAAAA"));
        
        HBox rating = new HBox(5);
        rating.setAlignment(Pos.CENTER_LEFT);
        Label lblStar = new Label("⭐");
        Label lblRating = new Label(String.format("%.1f", movie.getAverageRating()));
        lblRating.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblRating.setTextFill(Color.web("#FFD700"));
        rating.getChildren().addAll(lblStar, lblRating);
        
        card.getChildren().addAll(poster, lblTitle, lblInfo, rating);
        
        card.setOnMouseEntered(e -> card.setStyle(card.getStyle() + "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"));
        card.setOnMouseExited(e -> card.setStyle(card.getStyle().replace("-fx-scale-x: 1.05; -fx-scale-y: 1.05;", "")));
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
        root.getChildren().clear();
        initializeComponents();
    }
    
    public VBox getRoot() {
        return root;
    }
}
