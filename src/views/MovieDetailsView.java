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

public class MovieDetailsView {
    
    private VBox root;
    private Movie movie;
    private MovieController movieController;
    private UserController userController;
    private User currentUser;
    private MainView mainView;
    
    public MovieDetailsView(Movie movie, MovieController movieController, UserController userController, User currentUser, MainView mainView) {
        this.movie = movie;
        this.movieController = movieController;
        this.userController = userController;
        this.currentUser = currentUser;
        this.mainView = mainView;
        
        initializeComponents();
    }
    
    private void initializeComponents() {
        root = new VBox(20);
        root.setStyle("-fx-background-color: #141414;");
        root.setPadding(new Insets(30));
        
        // Bouton retour
        Button btnBack = new Button("← Retour");
        btnBack.setStyle("""
            -fx-background-color: transparent;
            -fx-text-fill: white;
            -fx-font-size: 16px;
            -fx-cursor: hand;
            -fx-border-color: #E50914;
            -fx-border-width: 2;
            -fx-border-radius: 5;
            -fx-padding: 10 20;
        """);
        btnBack.setOnAction(e -> mainView.showHome());
        
        ScrollPane scrollPane = new ScrollPane();
        VBox content = new VBox(30);
        
        // Header du film
        HBox header = createHeader();
        
        // Section de notation
        VBox ratingSection = createRatingSection();
        
        // Films similaires
        VBox similarMovies = createSimilarMoviesSection();
        
        content.getChildren().addAll(header, ratingSection, similarMovies);
        scrollPane.setContent(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #141414; -fx-background-color: #141414;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        root.getChildren().addAll(btnBack, scrollPane);
    }
    
    private HBox createHeader() {
        HBox header = new HBox(40);
        header.setStyle("-fx-background-color: #1F1F1F; -fx-background-radius: 10; -fx-padding: 40;");
        
        // Poster
        StackPane poster = new StackPane();
        poster.setPrefSize(250, 350);
        poster.setStyle("-fx-background-color: " + getGenreColor(movie.getGenre()) + "; -fx-background-radius: 8;");
        Label lblPoster = new Label("🎬");
        lblPoster.setFont(Font.font(100));
        poster.getChildren().add(lblPoster);
        
        // Informations
        VBox info = new VBox(15);
        HBox.setHgrow(info, Priority.ALWAYS);
        
        Label lblTitle = new Label(movie.getTitle());
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 36));
        lblTitle.setTextFill(Color.WHITE);
        lblTitle.setWrapText(true);
        
        Label lblYear = new Label(String.valueOf(movie.getYear()));
        lblYear.setFont(Font.font("System", FontWeight.NORMAL, 20));
        lblYear.setTextFill(Color.web("#AAAAAA"));
        
        // Genre badge
        HBox genreBadge = new HBox();
        Label lblGenre = new Label(movie.getGenre());
        lblGenre.setStyle("""
            -fx-background-color: #E50914;
            -fx-text-fill: white;
            -fx-padding: 5 15;
            -fx-background-radius: 15;
            -fx-font-weight: bold;
        """);
        genreBadge.getChildren().add(lblGenre);
        
        // Réalisateur
        Label lblDirector = new Label("Réalisé par " + movie.getDirector());
        lblDirector.setFont(Font.font("System", FontWeight.NORMAL, 16));
        lblDirector.setTextFill(Color.web("#CCCCCC"));
        
        // Acteurs
        if (!movie.getActors().isEmpty()) {
            Label lblActorsTitle = new Label("Acteurs principaux:");
            lblActorsTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
            lblActorsTitle.setTextFill(Color.web("#AAAAAA"));
            
            Label lblActors = new Label(String.join(", ", movie.getActors()));
            lblActors.setFont(Font.font("System", FontWeight.NORMAL, 14));
            lblActors.setTextFill(Color.WHITE);
            lblActors.setWrapText(true);
            
            info.getChildren().addAll(lblActorsTitle, lblActors);
        }
        
        // Description
        Label lblDescTitle = new Label("Synopsis:");
        lblDescTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblDescTitle.setTextFill(Color.web("#AAAAAA"));
        
        Label lblDescription = new Label(movie.getDescription());
        lblDescription.setFont(Font.font("System", FontWeight.NORMAL, 14));
        lblDescription.setTextFill(Color.WHITE);
        lblDescription.setWrapText(true);
        lblDescription.setMaxWidth(600);
        
        // Note moyenne
        HBox ratingBox = new HBox(10);
        ratingBox.setAlignment(Pos.CENTER_LEFT);
        
        Label lblStarIcon = new Label("⭐");
        lblStarIcon.setFont(Font.font(30));
        
        Label lblRating = new Label(String.format("%.1f / 5.0", movie.getAverageRating()));
        lblRating.setFont(Font.font("System", FontWeight.BOLD, 28));
        lblRating.setTextFill(Color.web("#FFD700"));
        
        Label lblTotalRatings = new Label("(" + movie.getTotalRatings() + " évaluations)");
        lblTotalRatings.setFont(Font.font("System", FontWeight.NORMAL, 14));
        lblTotalRatings.setTextFill(Color.web("#AAAAAA"));
        
        ratingBox.getChildren().addAll(lblStarIcon, lblRating, lblTotalRatings);
        
        info.getChildren().addAll(lblTitle, lblYear, genreBadge, lblDirector, lblDescTitle, lblDescription, ratingBox);
        
        header.getChildren().addAll(poster, info);
        return header;
    }
    
    private VBox createRatingSection() {
        VBox section = new VBox(15);
        section.setStyle("-fx-background-color: #1F1F1F; -fx-background-radius: 10; -fx-padding: 30;");
        
        Label lblTitle = new Label("⭐ Votre Évaluation");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        lblTitle.setTextFill(Color.WHITE);
        
        // Vérifier si l'utilisateur a déjà noté
        Double userRating = userController.getUserRatingForMovie(currentUser, movie.getId());
        
        if (userRating != null) {
            Label lblCurrentRating = new Label("Vous avez noté ce film: " + String.format("%.1f ⭐", userRating));
            lblCurrentRating.setFont(Font.font("System", FontWeight.BOLD, 18));
            lblCurrentRating.setTextFill(Color.web("#FFD700"));
            section.getChildren().addAll(lblTitle, lblCurrentRating);
        }
        
        Label lblInstruction = new Label("Notez ce film de 0 à 5 étoiles:");
        lblInstruction.setFont(Font.font("System", FontWeight.NORMAL, 16));
        lblInstruction.setTextFill(Color.web("#CCCCCC"));
        
        // Slider pour la note
        Slider ratingSlider = new Slider(0, 5, userRating != null ? userRating : 3.0);
        ratingSlider.setShowTickLabels(true);
        ratingSlider.setShowTickMarks(true);
        ratingSlider.setMajorTickUnit(1);
        ratingSlider.setMinorTickCount(0);
        ratingSlider.setSnapToTicks(true);
        ratingSlider.setPrefWidth(400);
        ratingSlider.setStyle("""
            -fx-control-inner-background: #2A2A2A;
        """);
        
        Label lblCurrentValue = new Label(String.format("%.0f ⭐", ratingSlider.getValue()));
        lblCurrentValue.setFont(Font.font("System", FontWeight.BOLD, 24));
        lblCurrentValue.setTextFill(Color.web("#FFD700"));
        
        ratingSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            lblCurrentValue.setText(String.format("%.0f ⭐", newVal.intValue()));
        });
        
        Button btnSubmit = new Button(userRating != null ? "Modifier ma note" : "Soumettre ma note");
        btnSubmit.setStyle("""
            -fx-background-color: #E50914;
            -fx-text-fill: white;
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-padding: 15 40;
            -fx-background-radius: 5;
            -fx-cursor: hand;
        """);
        
        btnSubmit.setOnAction(e -> {
            try {
                double rating = ratingSlider.getValue();
                movieController.rateMovie(currentUser, movie, rating);
                
                // Recharger le film
                movie = movieController.getMovieById(movie.getId());
                
                // Afficher confirmation
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Note enregistrée");
                alert.setHeaderText(null);
                alert.setContentText("Votre note de " + String.format("%.0f", rating) + " étoiles a été enregistrée !");
                alert.showAndWait();
                
                // Recharger la vue
                root.getChildren().clear();
                initializeComponents();
                
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText(null);
                alert.setContentText("Erreur lors de l'enregistrement: " + ex.getMessage());
                alert.showAndWait();
            }
        });
        
        HBox ratingControls = new HBox(20);
        ratingControls.setAlignment(Pos.CENTER_LEFT);
        ratingControls.getChildren().addAll(ratingSlider, lblCurrentValue);
        
        section.getChildren().addAll(lblTitle, lblInstruction, ratingControls, btnSubmit);
        return section;
    }
    
    private VBox createSimilarMoviesSection() {
        VBox section = new VBox(20);
        
        Label lblTitle = new Label("🎬 Films Similaires");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        lblTitle.setTextFill(Color.WHITE);
        
        FlowPane moviesGrid = new FlowPane();
        moviesGrid.setHgap(20);
        moviesGrid.setVgap(20);
        
        List<Movie> similarMovies = movieController.getSimilarMovies(movie, 6);
        
        if (similarMovies.isEmpty()) {
            Label lblNoSimilar = new Label("Aucun film similaire trouvé");
            lblNoSimilar.setTextFill(Color.web("#AAAAAA"));
            section.getChildren().addAll(lblTitle, lblNoSimilar);
        } else {
            for (Movie similar : similarMovies) {
                moviesGrid.getChildren().add(createSmallMovieCard(similar));
            }
            section.getChildren().addAll(lblTitle, moviesGrid);
        }
        
        return section;
    }
    
    private VBox createSmallMovieCard(Movie movie) {
        VBox card = new VBox(10);
        card.setStyle("""
            -fx-background-color: #1F1F1F;
            -fx-background-radius: 8;
            -fx-padding: 15;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 10, 0, 0, 2);
        """);
        card.setPrefWidth(180);
        card.setPrefHeight(250);
        
        StackPane poster = new StackPane();
        poster.setPrefHeight(150);
        poster.setStyle("-fx-background-color: " + getGenreColor(movie.getGenre()) + "; -fx-background-radius: 5;");
        Label lblPoster = new Label("🎬");
        lblPoster.setFont(Font.font(50));
        poster.getChildren().add(lblPoster);
        
        Label lblTitle = new Label(movie.getTitle());
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 13));
        lblTitle.setTextFill(Color.WHITE);
        lblTitle.setWrapText(true);
        lblTitle.setMaxWidth(160);
        
        Label lblInfo = new Label(movie.getGenre() + " • " + movie.getYear());
        lblInfo.setFont(Font.font("System", FontWeight.NORMAL, 11));
        lblInfo.setTextFill(Color.web("#AAAAAA"));
        
        HBox rating = new HBox(5);
        rating.setAlignment(Pos.CENTER_LEFT);
        Label lblStar = new Label("⭐");
        Label lblRating = new Label(String.format("%.1f", movie.getAverageRating()));
        lblRating.setFont(Font.font("System", FontWeight.BOLD, 13));
        lblRating.setTextFill(Color.web("#FFD700"));
        rating.getChildren().addAll(lblStar, lblRating);
        
        card.getChildren().addAll(poster, lblTitle, lblInfo, rating);
        
        card.setOnMouseEntered(e -> card.setStyle(card.getStyle() + "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"));
        card.setOnMouseExited(e -> card.setStyle(card.getStyle().replace("-fx-scale-x: 1.05; -fx-scale-y: 1.05;", "")));
        card.setOnMouseClicked(e -> {
            mainView.showMovieDetails(movie);
        });
        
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
    
    public VBox getRoot() {
        return root;
    }
}
