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

public class BrowseView {
    
    private VBox root;
    private MovieController movieController;
    private UserController userController;
    private User currentUser;
    private MainView mainView;
    
    private TextField txtSearch;
    private ComboBox<String> cbGenre;
    private FlowPane moviesGrid;
    
    public BrowseView(MovieController movieController, UserController userController, User currentUser, MainView mainView) {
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
        
        Label lblTitle = new Label("🎥 Parcourir les Films");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 28));
        lblTitle.setTextFill(Color.WHITE);
        
        HBox searchBar = createSearchBar();
        
        moviesGrid = new FlowPane();
        moviesGrid.setHgap(20);
        moviesGrid.setVgap(20);
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(moviesGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #141414; -fx-background-color: #141414;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        root.getChildren().addAll(lblTitle, searchBar, scrollPane);
        
        loadAllMovies();
    }
    
    private HBox createSearchBar() {
        HBox searchBar = new HBox(15);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(10));
        searchBar.setStyle("-fx-background-color: #1F1F1F; -fx-background-radius: 10;");
        
        Label lblSearch = new Label("🔍");
        lblSearch.setFont(Font.font(20));
        
        txtSearch = new TextField();
        txtSearch.setPromptText("Rechercher un film, genre, réalisateur...");
        txtSearch.setPrefWidth(400);
        txtSearch.setStyle("""
            -fx-background-color: #2A2A2A;
            -fx-text-fill: white;
            -fx-prompt-text-fill: #888888;
            -fx-font-size: 14px;
            -fx-padding: 10;
            -fx-background-radius: 5;
            -fx-border-width: 0;
        """);
        
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> performSearch());
        
        Label lblGenre = new Label("Genre:");
        lblGenre.setTextFill(Color.WHITE);
        lblGenre.setFont(Font.font("System", FontWeight.BOLD, 14));
        
        cbGenre = new ComboBox<>();
        cbGenre.getItems().add("Tous les genres");
        try {
            cbGenre.getItems().addAll(movieController.getAllGenres());
        } catch (Exception e) {
            e.printStackTrace();
        }
        cbGenre.setValue("Tous les genres");
        cbGenre.setStyle("""
            -fx-background-color: #2A2A2A;
            -fx-text-fill: white;
            -fx-font-size: 14px;
        """);
        
        cbGenre.setOnAction(e -> performSearch());
        
        Button btnReset = new Button("Réinitialiser");
        btnReset.setStyle("""
            -fx-background-color: #E50914;
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-padding: 10 20;
            -fx-background-radius: 5;
            -fx-cursor: hand;
        """);
        btnReset.setOnAction(e -> {
            txtSearch.clear();
            cbGenre.setValue("Tous les genres");
            loadAllMovies();
        });
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        searchBar.getChildren().addAll(lblSearch, txtSearch, lblGenre, cbGenre, spacer, btnReset);
        return searchBar;
    }
    
    private void performSearch() {
        moviesGrid.getChildren().clear();
        
        try {
            List<Movie> movies;
            String searchQuery = txtSearch.getText().trim();
            String selectedGenre = cbGenre.getValue();
            
            if (!searchQuery.isEmpty()) {
                movies = movieController.searchMovies(searchQuery);
                
                if (!selectedGenre.equals("Tous les genres")) {
                    movies = movies.stream()
                            .filter(m -> m.getGenre().equals(selectedGenre))
                            .toList();
                }
            } else if (!selectedGenre.equals("Tous les genres")) {
                movies = movieController.getMoviesByGenre(selectedGenre);
            } else {
                movies = movieController.getAllMovies();
            }
            
            if (movies.isEmpty()) {
                Label lblNoResults = new Label("Aucun film trouvé");
                lblNoResults.setTextFill(Color.web("#AAAAAA"));
                lblNoResults.setFont(Font.font(16));
                moviesGrid.getChildren().add(lblNoResults);
            } else {
                for (Movie movie : movies) {
                    moviesGrid.getChildren().add(createMovieCard(movie));
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            Label lblError = new Label("Erreur lors de la recherche");
            lblError.setTextFill(Color.RED);
            moviesGrid.getChildren().add(lblError);
        }
    }
    
    private void loadAllMovies() {
        moviesGrid.getChildren().clear();
        
        try {
            List<Movie> movies = movieController.getAllMovies();
            for (Movie movie : movies) {
                moviesGrid.getChildren().add(createMovieCard(movie));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        loadAllMovies();
    }
    
    public VBox getRoot() {
        return root;
    }
}
