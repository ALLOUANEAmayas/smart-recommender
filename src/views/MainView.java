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
import models.User;

/**
 * Vue principale de l'application avec navigation
 */
public class MainView {
    
    private BorderPane root;
    private MovieController movieController;
    private UserController userController;
    
    private HomeView homeView;
    private BrowseView browseView;
    private RecommendationsView recommendationsView;
    private StatisticsView statisticsView;
    
    private User currentUser;
    
    // Navigation buttons
    private Button btnHome;
    private Button btnBrowse;
    private Button btnRecommendations;
    private Button btnStatistics;
    private Label lblCurrentUser;
    
    public MainView() {
        this.movieController = new MovieController();
        this.userController = new UserController();
        
        // Charger l'utilisateur par défaut (Amayas)
        this.currentUser = userController.login("Amayas");
        
        initializeComponents();
        setupLayout();
        showHome();
    }
    
    private void initializeComponents() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #141414;");
        
        // Créer les vues
        homeView = new HomeView(movieController, userController, currentUser, this);
        browseView = new BrowseView(movieController, userController, currentUser, this);
        recommendationsView = new RecommendationsView(movieController, userController, currentUser, this);
        statisticsView = new StatisticsView(movieController, userController, currentUser);
    }
    
    private void setupLayout() {
        // Header avec navigation
        VBox header = createHeader();
        root.setTop(header);
    }
    
    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: #000000; -fx-border-color: #E50914; -fx-border-width: 0 0 2 0;");
        header.setPadding(new Insets(15, 30, 15, 30));
        
        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER_LEFT);
        
        // Logo / Titre
        Label lblTitle = new Label("🎬 SmartRecommender");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 28));
        lblTitle.setTextFill(Color.web("#E50914"));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Utilisateur connecté
        lblCurrentUser = new Label("👤 " + currentUser.getUsername());
        lblCurrentUser.setFont(Font.font("System", FontWeight.NORMAL, 14));
        lblCurrentUser.setTextFill(Color.WHITE);
        
        // Bouton déconnexion
        Button btnLogout = new Button("Changer d'utilisateur");
        btnLogout.setStyle("""
            -fx-background-color: transparent;
            -fx-text-fill: #E50914;
            -fx-font-size: 12px;
            -fx-cursor: hand;
            -fx-border-color: #E50914;
            -fx-border-radius: 5;
            -fx-padding: 5 15 5 15;
        """);
        btnLogout.setOnAction(e -> showLoginDialog());
        
        topBar.getChildren().addAll(lblTitle, spacer, lblCurrentUser, btnLogout);
        
        // Menu de navigation
        HBox navigation = createNavigation();
        
        header.getChildren().addAll(topBar, navigation);
        return header;
    }
    
    private HBox createNavigation() {
        HBox nav = new HBox(0);
        nav.setPadding(new Insets(20, 0, 0, 0));
        nav.setAlignment(Pos.CENTER_LEFT);
        
        btnHome = createNavButton("🏠 Accueil");
        btnBrowse = createNavButton("🎥 Parcourir");
        btnRecommendations = createNavButton("⭐ Recommandations");
        btnStatistics = createNavButton("📊 Statistiques");
        
        btnHome.setOnAction(e -> showHome());
        btnBrowse.setOnAction(e -> showBrowse());
        btnRecommendations.setOnAction(e -> showRecommendations());
        btnStatistics.setOnAction(e -> showStatistics());
        
        nav.getChildren().addAll(btnHome, btnBrowse, btnRecommendations, btnStatistics);
        return nav;
    }
    
    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("""
            -fx-background-color: transparent;
            -fx-text-fill: #FFFFFF;
            -fx-font-size: 14px;
            -fx-font-weight: bold;
            -fx-cursor: hand;
            -fx-padding: 10 20 10 20;
            -fx-border-width: 0 0 2 0;
            -fx-border-color: transparent;
        """);
        
        btn.setOnMouseEntered(e -> {
            if (!btn.getStyle().contains("border-color: #E50914")) {
                btn.setStyle(btn.getStyle() + "-fx-text-fill: #E50914;");
            }
        });
        
        btn.setOnMouseExited(e -> {
            if (!btn.getStyle().contains("border-color: #E50914")) {
                btn.setStyle(btn.getStyle().replace("-fx-text-fill: #E50914;", "-fx-text-fill: #FFFFFF;"));
            }
        });
        
        return btn;
    }
    
    private void setActiveButton(Button activeBtn) {
        btnHome.setStyle(btnHome.getStyle().replace("border-color: #E50914", "border-color: transparent"));
        btnBrowse.setStyle(btnBrowse.getStyle().replace("border-color: #E50914", "border-color: transparent"));
        btnRecommendations.setStyle(btnRecommendations.getStyle().replace("border-color: #E50914", "border-color: transparent"));
        btnStatistics.setStyle(btnStatistics.getStyle().replace("border-color: #E50914", "border-color: transparent"));
        
        activeBtn.setStyle(activeBtn.getStyle() + "-fx-border-color: #E50914;");
    }
    
    public void showHome() {
        setActiveButton(btnHome);
        homeView.refresh();
        root.setCenter(homeView.getRoot());
    }
    
    public void showBrowse() {
        setActiveButton(btnBrowse);
        browseView.refresh();
        root.setCenter(browseView.getRoot());
    }
    
    public void showRecommendations() {
        setActiveButton(btnRecommendations);
        recommendationsView.refresh();
        root.setCenter(recommendationsView.getRoot());
    }
    
    public void showStatistics() {
        setActiveButton(btnStatistics);
        statisticsView.refresh();
        root.setCenter(statisticsView.getRoot());
    }
    
    public void showMovieDetails(models.Movie movie) {
        MovieDetailsView detailsView = new MovieDetailsView(movie, movieController, userController, currentUser, this);
        root.setCenter(detailsView.getRoot());
    }
    
    private void showLoginDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Connexion");
        dialog.setHeaderText("Sélectionnez votre utilisateur");
        
        ButtonType loginButtonType = new ButtonType("Se connecter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(loginButtonType, ButtonType.CANCEL);
        
        ComboBox<String> cbUsers = new ComboBox<>();
        try {
            userController.getAllUsers().forEach(u -> cbUsers.getItems().add(u.getUsername()));
            cbUsers.setValue(currentUser.getUsername());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        VBox content = new VBox(10);
        content.getChildren().addAll(new Label("Utilisateur:"), cbUsers);
        dialog.getDialogPane().setContent(content);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) {
                return cbUsers.getValue();
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(username -> {
            User newUser = userController.login(username);
            if (newUser != null) {
                currentUser = newUser;
                lblCurrentUser.setText("👤 " + currentUser.getUsername());
                
                // Mettre à jour toutes les vues
                homeView = new HomeView(movieController, userController, currentUser, this);
                browseView = new BrowseView(movieController, userController, currentUser, this);
                recommendationsView = new RecommendationsView(movieController, userController, currentUser, this);
                statisticsView = new StatisticsView(movieController, userController, currentUser);
                
                showHome();
            }
        });
    }
    
    public BorderPane getRoot() {
        return root;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
}
