package main;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import views.MainView;
import utils.DatabaseManager;

/**
 * Application principale - Système de Recommandation Intelligent
 * @author Amayas
 */
public class Main extends Application {
    
    private static final String APP_TITLE = "SmartRecommender - Système de Recommandation Intelligent";
    private static final int WINDOW_WIDTH = 1400;
    private static final int WINDOW_HEIGHT = 900;
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialisation de la base de données
            DatabaseManager.initialize();
            
            // Création de la vue principale
            MainView mainView = new MainView();
            Scene scene = new Scene(mainView.getRoot(), WINDOW_WIDTH, WINDOW_HEIGHT);
            
            // Chargement du CSS
            scene.getStylesheets().add(getClass().getResource("/resources/styles/main.css").toExternalForm());
            
            // Configuration de la fenêtre
            primaryStage.setTitle(APP_TITLE);
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1200);
            primaryStage.setMinHeight(800);
            primaryStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur lors du démarrage de l'application: " + e.getMessage());
        }
    }
    
    @Override
    public void stop() {
        // Fermeture propre de la base de données
        DatabaseManager.close();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
