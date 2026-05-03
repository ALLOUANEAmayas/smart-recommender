package views;

import controllers.MovieController;
import controllers.UserController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import models.Movie;
import models.User;

import java.util.*;
import java.util.stream.Collectors;

public class StatisticsView {
    
    private VBox root;
    private MovieController movieController;
    private UserController userController;
    private User currentUser;
    
    public StatisticsView(MovieController movieController, UserController userController, User currentUser) {
        this.movieController = movieController;
        this.userController = userController;
        this.currentUser = currentUser;
        
        initializeComponents();
    }
    
    private void initializeComponents() {
        root = new VBox(30);
        root.setStyle("-fx-background-color: #141414;");
        root.setPadding(new Insets(30));
        
        Label lblTitle = new Label("📊 Statistiques et Analyses");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 28));
        lblTitle.setTextFill(Color.WHITE);
        
        ScrollPane scrollPane = new ScrollPane();
        VBox content = new VBox(30);
        
        // Stats générales
        HBox generalStats = createGeneralStats();
        
        // Graphiques
        HBox charts = new HBox(30);
        charts.getChildren().addAll(createGenreDistributionChart(), createRatingsDistributionChart());
        
        // Top films
        VBox topMovies = createTopMoviesSection();
        
        content.getChildren().addAll(generalStats, charts, topMovies);
        scrollPane.setContent(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #141414; -fx-background-color: #141414;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        root.getChildren().addAll(lblTitle, scrollPane);
    }
    
    private HBox createGeneralStats() {
        HBox stats = new HBox(30);
        stats.setAlignment(Pos.CENTER);
        stats.setPadding(new Insets(20));
        stats.setStyle("-fx-background-color: #1F1F1F; -fx-background-radius: 10;");
        
        try {
            List<Movie> allMovies = movieController.getAllMovies();
            List<User> allUsers = userController.getAllUsers();
            
            int totalMovies = allMovies.size();
            int totalUsers = allUsers.size();
            
            double avgRating = allMovies.stream()
                    .filter(m -> m.getTotalRatings() > 0)
                    .mapToDouble(Movie::getAverageRating)
                    .average()
                    .orElse(0.0);
            
            int totalRatings = allMovies.stream()
                    .mapToInt(Movie::getTotalRatings)
                    .sum();
            
            stats.getChildren().addAll(
                createStatCard("🎬", String.valueOf(totalMovies), "Films disponibles"),
                createStatCard("👥", String.valueOf(totalUsers), "Utilisateurs"),
                createStatCard("⭐", String.format("%.1f", avgRating), "Note moyenne"),
                createStatCard("📝", String.valueOf(totalRatings), "Total évaluations")
            );
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return stats;
    }
    
    private VBox createStatCard(String icon, String value, String label) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: #2A2A2A; -fx-background-radius: 8;");
        card.setPrefWidth(200);
        
        Label lblIcon = new Label(icon);
        lblIcon.setFont(Font.font(40));
        
        Label lblValue = new Label(value);
        lblValue.setFont(Font.font("System", FontWeight.BOLD, 32));
        lblValue.setTextFill(Color.web("#E50914"));
        
        Label lblLabel = new Label(label);
        lblLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        lblLabel.setTextFill(Color.web("#AAAAAA"));
        
        card.getChildren().addAll(lblIcon, lblValue, lblLabel);
        return card;
    }
    
    private VBox createGenreDistributionChart() {
        VBox chartContainer = new VBox(10);
        chartContainer.setStyle("-fx-background-color: #1F1F1F; -fx-background-radius: 10; -fx-padding: 20;");
        
        Label lblTitle = new Label("Distribution par Genre");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblTitle.setTextFill(Color.WHITE);
        
        try {
            List<Movie> movies = movieController.getAllMovies();
            Map<String, Long> genreCounts = movies.stream()
                    .collect(Collectors.groupingBy(Movie::getGenre, Collectors.counting()));
            
            PieChart chart = new PieChart();
            chart.setLegendVisible(true);
            chart.setPrefSize(400, 300);
            chart.setStyle("-fx-background-color: transparent;");
            
            genreCounts.forEach((genre, count) -> {
                PieChart.Data slice = new PieChart.Data(genre + " (" + count + ")", count);
                chart.getData().add(slice);
            });
            
            chartContainer.getChildren().addAll(lblTitle, chart);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return chartContainer;
    }
    
    private VBox createRatingsDistributionChart() {
        VBox chartContainer = new VBox(10);
        chartContainer.setStyle("-fx-background-color: #1F1F1F; -fx-background-radius: 10; -fx-padding: 20;");
        
        Label lblTitle = new Label("Distribution des Notes");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblTitle.setTextFill(Color.WHITE);
        
        try {
            CategoryAxis xAxis = new CategoryAxis();
            xAxis.setLabel("Note");
            xAxis.setTickLabelFill(Color.WHITE);
            
            NumberAxis yAxis = new NumberAxis();
            yAxis.setLabel("Nombre de films");
            yAxis.setTickLabelFill(Color.WHITE);
            
            BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
            chart.setTitle("");
            chart.setLegendVisible(false);
            chart.setPrefSize(400, 300);
            chart.setStyle("-fx-background-color: transparent;");
            
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            
            List<Movie> movies = movieController.getAllMovies();
            Map<Integer, Long> ratingGroups = movies.stream()
                    .filter(m -> m.getTotalRatings() > 0)
                    .collect(Collectors.groupingBy(
                            m -> (int) Math.floor(m.getAverageRating()),
                            Collectors.counting()
                    ));
            
            for (int i = 0; i <= 5; i++) {
                series.getData().add(new XYChart.Data<>(i + "⭐", ratingGroups.getOrDefault(i, 0L)));
            }
            
            chart.getData().add(series);
            chartContainer.getChildren().addAll(lblTitle, chart);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return chartContainer;
    }
    
    private VBox createTopMoviesSection() {
        VBox section = new VBox(15);
        section.setStyle("-fx-background-color: #1F1F1F; -fx-background-radius: 10; -fx-padding: 20;");
        
        Label lblTitle = new Label("🏆 Top 10 Films les Mieux Notés");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        lblTitle.setTextFill(Color.WHITE);
        
        VBox moviesList = new VBox(10);
        
        try {
            List<Movie> topMovies = movieController.getTopRatedMovies(10);
            int rank = 1;
            
            for (Movie movie : topMovies) {
                HBox movieRow = createMovieRow(rank++, movie);
                moviesList.getChildren().add(movieRow);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        section.getChildren().addAll(lblTitle, moviesList);
        return section;
    }
    
    private HBox createMovieRow(int rank, Movie movie) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle("-fx-background-color: #2A2A2A; -fx-background-radius: 5;");
        
        Label lblRank = new Label(String.valueOf(rank));
        lblRank.setFont(Font.font("System", FontWeight.BOLD, 24));
        lblRank.setTextFill(Color.web("#E50914"));
        lblRank.setPrefWidth(40);
        
        VBox info = new VBox(5);
        Label lblTitle = new Label(movie.getTitle());
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        lblTitle.setTextFill(Color.WHITE);
        
        Label lblInfo = new Label(movie.getGenre() + " • " + movie.getYear() + " • " + movie.getDirector());
        lblInfo.setFont(Font.font("System", FontWeight.NORMAL, 12));
        lblInfo.setTextFill(Color.web("#AAAAAA"));
        
        info.getChildren().addAll(lblTitle, lblInfo);
        HBox.setHgrow(info, Priority.ALWAYS);
        
        VBox ratingBox = new VBox(3);
        ratingBox.setAlignment(Pos.CENTER_RIGHT);
        
        Label lblRating = new Label(String.format("%.1f ⭐", movie.getAverageRating()));
        lblRating.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblRating.setTextFill(Color.web("#FFD700"));
        
        Label lblTotalRatings = new Label(movie.getTotalRatings() + " notes");
        lblTotalRatings.setFont(Font.font("System", FontWeight.NORMAL, 11));
        lblTotalRatings.setTextFill(Color.web("#888888"));
        
        ratingBox.getChildren().addAll(lblRating, lblTotalRatings);
        
        row.getChildren().addAll(lblRank, info, ratingBox);
        return row;
    }
    
    public void refresh() {
        root.getChildren().clear();
        initializeComponents();
    }
    
    public VBox getRoot() {
        return root;
    }
}
