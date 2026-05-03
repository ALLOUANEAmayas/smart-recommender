package utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Classe pour insérer les données de démonstration
 */
public class DataSeeder {
    
    public static void seedDatabase() throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        
        // Insertion des films
        seedMovies(conn);
        
        // Insertion des acteurs
        seedActors(conn);
        
        // Insertion des utilisateurs
        seedUsers(conn);
        
        // Insertion des évaluations
        seedRatings(conn);
    }
    
    private static void seedMovies(Connection conn) throws SQLException {
        String sql = "INSERT INTO movies (title, genre, year, director, description, average_rating, total_ratings) VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        
        Object[][] movies = {
            {"The Shawshank Redemption", "Drama", 1994, "Frank Darabont", 
             "Deux hommes emprisonnés se lient d'amitié au fil des ans, trouvant réconfort et rédemption à travers des actes de décence commune.", 4.8, 150},
            
            {"The Godfather", "Crime", 1972, "Francis Ford Coppola",
             "Le patriarche vieillissant d'une dynastie du crime organisé transfère le contrôle de son empire clandestin à son fils réticent.", 4.7, 140},
            
            {"The Dark Knight", "Action", 2008, "Christopher Nolan",
             "Batman affronte le Joker, un criminel anarchiste qui veut plonger Gotham dans le chaos.", 4.6, 180},
            
            {"Pulp Fiction", "Crime", 1994, "Quentin Tarantino",
             "Les vies de deux tueurs à gages, d'un boxeur et d'un gangster s'entrelacent dans quatre histoires de violence et de rédemption.", 4.5, 160},
            
            {"Forrest Gump", "Drama", 1994, "Robert Zemeckis",
             "L'histoire de Forrest Gump, un homme simple d'esprit qui accomplit des choses extraordinaires.", 4.6, 155},
            
            {"Inception", "Sci-Fi", 2010, "Christopher Nolan",
             "Un voleur qui pénètre dans les rêves des gens se voit offrir une chance de retrouver sa vie en échange d'un dernier travail.", 4.5, 170},
            
            {"The Matrix", "Sci-Fi", 1999, "Lana Wachowski, Lilly Wachowski",
             "Un programmeur découvre que la réalité telle qu'il la connaît est une simulation créée par des machines.", 4.4, 165},
            
            {"Interstellar", "Sci-Fi", 2014, "Christopher Nolan",
             "Une équipe d'explorateurs voyage à travers un trou de ver dans l'espace pour assurer la survie de l'humanité.", 4.5, 145},
            
            {"The Lion King", "Animation", 1994, "Roger Allers, Rob Minkoff",
             "Le prince lion Simba et son père sont ciblés par son oncle jaloux qui veut s'emparer du trône.", 4.4, 135},
            
            {"Gladiator", "Action", 2000, "Ridley Scott",
             "Un ancien général romain se venge de l'empereur corrompu qui a assassiné sa famille.", 4.3, 140},
            
            {"The Avengers", "Action", 2012, "Joss Whedon",
             "Les super-héros de la Terre doivent s'unir pour empêcher Loki de conquérir la planète.", 4.2, 200},
            
            {"Spider-Man: No Way Home", "Action", 2021, "Jon Watts",
             "Peter Parker demande de l'aide au Docteur Strange, mais les choses tournent mal quand le multivers s'ouvre.", 4.4, 185},
            
            {"Avatar", "Sci-Fi", 2009, "James Cameron",
             "Un marine paraplégique est envoyé sur la lune Pandora dans une mission unique qui le met face à un choix déchirant.", 4.3, 175},
            
            {"Titanic", "Romance", 1997, "James Cameron",
             "Une aristocrate de dix-sept ans tombe amoureuse d'un artiste bon et pauvre à bord du luxueux et malheureux R.M.S. Titanic.", 4.2, 150},
            
            {"Jurassic Park", "Adventure", 1993, "Steven Spielberg",
             "Un parc à thème de dinosaures clonés devient un cauchemar quand les créatures s'échappent.", 4.3, 160},
            
            {"Star Wars: Episode V", "Sci-Fi", 1980, "Irvin Kershner",
             "Luke Skywalker s'entraîne avec Yoda tandis que ses amis sont poursuivis par Dark Vador.", 4.6, 155},
            
            {"The Lord of the Rings: The Return of the King", "Fantasy", 2003, "Peter Jackson",
             "Gandalf et Aragorn mènent le Monde des Hommes contre l'armée de Sauron pour détourner son attention de Frodon et Sam.", 4.7, 170},
            
            {"Fight Club", "Drama", 1999, "David Fincher",
             "Un employé de bureau insomniaque et un fabricant de savon forment un club de combat clandestin.", 4.4, 145},
            
            {"The Silence of the Lambs", "Thriller", 1991, "Jonathan Demme",
             "Une jeune agent du FBI demande l'aide d'un cannibale emprisonné pour attraper un autre tueur en série.", 4.5, 140},
            
            {"Parasite", "Thriller", 2019, "Bong Joon-ho",
             "Une famille pauvre s'incruste dans la vie d'une famille riche avec des conséquences inattendues.", 4.6, 130},
            
            {"Toy Story", "Animation", 1995, "John Lasseter",
             "Les jouets d'un garçon prennent vie et vivent leurs propres aventures quand il n'est pas là.", 4.3, 125},
            
            {"Finding Nemo", "Animation", 2003, "Andrew Stanton",
             "Un poisson-clown surprotecteur part à la recherche de son fils à travers l'océan.", 4.4, 140},
            
            {"Coco", "Animation", 2017, "Lee Unkrich",
             "Un jeune garçon aspire à devenir musicien malgré l'interdiction de sa famille.", 4.5, 135},
            
            {"The Prestige", "Mystery", 2006, "Christopher Nolan",
             "Deux magiciens rivalisent dans une quête obsessionnelle pour créer l'illusion ultime.", 4.4, 130},
            
            {"Memento", "Mystery", 2000, "Christopher Nolan",
             "Un homme souffrant de perte de mémoire à court terme tente de traquer l'assassin de sa femme.", 4.3, 125}
        };
        
        for (Object[] movie : movies) {
            pstmt.setString(1, (String) movie[0]);
            pstmt.setString(2, (String) movie[1]);
            pstmt.setInt(3, (Integer) movie[2]);
            pstmt.setString(4, (String) movie[3]);
            pstmt.setString(5, (String) movie[4]);
            pstmt.setDouble(6, (Double) movie[5]);
            pstmt.setInt(7, (Integer) movie[6]);
            pstmt.executeUpdate();
        }
        
        pstmt.close();
        System.out.println("✓ " + movies.length + " films insérés");
    }
    
    private static void seedActors(Connection conn) throws SQLException {
        String sql = "INSERT INTO movie_actors (movie_id, actor_name) VALUES (?, ?)";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        
        Object[][] actors = {
            {1, "Tim Robbins"}, {1, "Morgan Freeman"},
            {2, "Marlon Brando"}, {2, "Al Pacino"},
            {3, "Christian Bale"}, {3, "Heath Ledger"},
            {4, "John Travolta"}, {4, "Uma Thurman"},
            {5, "Tom Hanks"}, {5, "Robin Wright"},
            {6, "Leonardo DiCaprio"}, {6, "Marion Cotillard"},
            {7, "Keanu Reeves"}, {7, "Laurence Fishburne"},
            {8, "Matthew McConaughey"}, {8, "Anne Hathaway"},
            {9, "Matthew Broderick"}, {9, "James Earl Jones"},
            {10, "Russell Crowe"}, {10, "Joaquin Phoenix"},
            {11, "Robert Downey Jr."}, {11, "Chris Evans"},
            {12, "Tom Holland"}, {12, "Zendaya"},
            {13, "Sam Worthington"}, {13, "Zoe Saldana"},
            {14, "Leonardo DiCaprio"}, {14, "Kate Winslet"},
            {15, "Sam Neill"}, {15, "Laura Dern"},
            {16, "Mark Hamill"}, {16, "Harrison Ford"},
            {17, "Elijah Wood"}, {17, "Viggo Mortensen"},
            {18, "Brad Pitt"}, {18, "Edward Norton"},
            {19, "Jodie Foster"}, {19, "Anthony Hopkins"},
            {20, "Song Kang-ho"}, {20, "Lee Sun-kyun"},
            {21, "Tom Hanks"}, {21, "Tim Allen"},
            {22, "Albert Brooks"}, {22, "Ellen DeGeneres"},
            {23, "Anthony Gonzalez"}, {23, "Gael García Bernal"},
            {24, "Christian Bale"}, {24, "Hugh Jackman"},
            {25, "Guy Pearce"}, {25, "Carrie-Anne Moss"}
        };
        
        for (Object[] actor : actors) {
            pstmt.setInt(1, (Integer) actor[0]);
            pstmt.setString(2, (String) actor[1]);
            pstmt.executeUpdate();
        }
        
        pstmt.close();
        System.out.println("✓ " + actors.length + " acteurs insérés");
    }
    
    private static void seedUsers(Connection conn) throws SQLException {
        String sql = "INSERT INTO users (username, email) VALUES (?, ?)";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        
        Object[][] users = {
            {"Amayas", "amayas@smartrecommender.com"},
            {"Alice", "alice@example.com"},
            {"Bob", "bob@example.com"},
            {"Charlie", "charlie@example.com"},
            {"Diana", "diana@example.com"}
        };
        
        for (Object[] user : users) {
            pstmt.setString(1, (String) user[0]);
            pstmt.setString(2, (String) user[1]);
            pstmt.executeUpdate();
        }
        
        pstmt.close();
        System.out.println("✓ " + users.length + " utilisateurs insérés");
    }
    
    private static void seedRatings(Connection conn) throws SQLException {
        String sql = "INSERT INTO ratings (user_id, movie_id, score) VALUES (?, ?, ?)";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        
        // Évaluations variées pour créer des patterns de recommandation
        Object[][] ratings = {
            // User 1 (Amayas) - aime Sci-Fi et Action
            {1, 3, 5.0}, {1, 6, 5.0}, {1, 7, 4.5}, {1, 8, 5.0}, {1, 11, 4.5}, {1, 12, 4.0},
            // User 2 (Alice) - aime Drama et Romance
            {2, 1, 5.0}, {2, 2, 4.5}, {2, 5, 5.0}, {2, 14, 4.5}, {2, 18, 4.0},
            // User 3 (Bob) - aime Animation
            {3, 9, 5.0}, {3, 21, 5.0}, {3, 22, 4.5}, {3, 23, 5.0},
            // User 4 (Charlie) - aime Action et Thriller
            {4, 3, 4.5}, {4, 10, 4.0}, {4, 11, 5.0}, {4, 19, 4.5}, {4, 20, 5.0},
            // User 5 (Diana) - goûts variés
            {5, 1, 4.5}, {5, 6, 5.0}, {5, 17, 5.0}, {5, 23, 4.5}, {5, 24, 4.0}
        };
        
        for (Object[] rating : ratings) {
            pstmt.setInt(1, (Integer) rating[0]);
            pstmt.setInt(2, (Integer) rating[1]);
            pstmt.setDouble(3, (Double) rating[2]);
            pstmt.executeUpdate();
        }
        
        pstmt.close();
        System.out.println("✓ " + ratings.length + " évaluations insérées");
    }
}
