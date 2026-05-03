# 🔧 GUIDE DE DÉPANNAGE - SmartRecommender

## ⚠️ Problèmes Courants et Solutions

### 1. "javac not found" ou "java not found"

**Problème :** Java n'est pas installé ou pas dans le PATH

**Solution :**
1. Télécharger et installer Java JDK 17+ depuis :
   - https://www.oracle.com/java/technologies/downloads/
   - Ou OpenJDK : https://adoptium.net/

2. Vérifier l'installation :
```bash
java -version
javac -version
```

3. Ajouter Java au PATH si nécessaire :
   - Windows : Panneau de configuration → Système → Variables d'environnement
   - Linux/Mac : Ajouter dans ~/.bashrc ou ~/.zshrc :
     ```bash
     export JAVA_HOME=/path/to/java
     export PATH=$JAVA_HOME/bin:$PATH
     ```

---

### 2. "Error: JavaFX runtime components are missing"

**Problème :** JavaFX n'est pas inclus dans votre JDK

**Solution A - Utiliser un JDK avec JavaFX :**
- Télécharger Liberica JDK (Full) qui inclut JavaFX : https://bell-sw.com/pages/downloads/

**Solution B - Ajouter JavaFX manuellement :**
1. Télécharger JavaFX SDK : https://gluonhq.com/products/javafx/
2. Extraire dans un dossier (ex: C:\javafx-sdk-21)
3. Compiler avec :
```bash
javac --module-path C:\javafx-sdk-21\lib --add-modules javafx.controls,javafx.fxml -d bin -sourcepath src src/main/Main.java
```
4. Exécuter avec :
```bash
java --module-path C:\javafx-sdk-21\lib --add-modules javafx.controls,javafx.fxml -cp bin main.Main
```

---

### 3. "sqlite-jdbc not found"

**Problème :** Le driver SQLite n'est pas téléchargé

**Solution :**
1. Télécharger manuellement :
   - URL : https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.46.0.0/sqlite-jdbc-3.46.0.0.jar
   - Placer dans le dossier `lib/`

2. Ou utiliser Maven/Gradle (voir section ci-dessous)

---

### 4. Base de données ne se crée pas

**Problème :** Permissions ou chemin incorrect

**Solution :**
1. Vérifier que le dossier `data/` existe
2. Donner les permissions en écriture :
```bash
chmod 777 data/
```
3. Vérifier le chemin dans DatabaseManager.java :
```java
private static final String DB_PATH = "data/smartrecommender.db";
```

---

### 5. "Cannot find symbol" lors de la compilation

**Problème :** Dépendances ou imports manquants

**Solution :**
1. Vérifier tous les imports dans les fichiers Java
2. Compiler dans l'ordre :
```bash
# D'abord les models
javac -d bin src/models/*.java

# Puis les utils
javac -cp "bin:lib/*" -d bin src/utils/*.java

# Puis les controllers
javac -cp "bin:lib/*" -d bin src/controllers/*.java

# Puis les views
javac -cp "bin:lib/*" -d bin src/views/*.java

# Enfin Main
javac -cp "bin:lib/*" -d bin src/main/Main.java
```

---

### 6. Interface graphique ne s'affiche pas correctement

**Problème :** CSS non chargé ou problèmes de rendu

**Solution :**
1. Vérifier que `resources/styles/main.css` existe
2. Commenter la ligne CSS dans Main.java temporairement :
```java
// scene.getStylesheets().add(getClass().getResource("/resources/styles/main.css").toExternalForm());
```
3. Vérifier la résolution d'écran (minimum 1200x800)

---

### 7. "Unsupported class file major version"

**Problème :** Version de Java incompatible

**Solution :**
Le projet nécessite Java 17+. Si vous avez Java 11 :
1. Mettre à jour vers Java 17+
2. Ou modifier le code pour être compatible Java 11 :
   - Remplacer les `switch expressions` par des `switch statements`
   - Remplacer les `text blocks (""")` par des strings normaux

---

### 8. Recommandations vides

**Problème :** Pas assez de données ou utilisateur sans notes

**Solution :**
- C'est normal pour un nouvel utilisateur
- Noter au moins 3 films pour obtenir des recommandations
- Les recommandations hybrides devraient toujours fonctionner

---

### 9. Performance lente

**Problème :** Trop de calculs ou base de données lourde

**Solution :**
1. Réduire le nombre de films dans DataSeeder
2. Optimiser les requêtes SQL avec des index :
```sql
CREATE INDEX idx_ratings_user ON ratings(user_id);
CREATE INDEX idx_ratings_movie ON ratings(movie_id);
```
3. Mettre en cache les recommandations

---

## 🔨 Compilation Alternative avec Maven

Si les scripts ne fonctionnent pas, créer un `pom.xml` :

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>com.smartrecommender</groupId>
    <artifactId>SmartRecommender</artifactId>
    <version>1.0.0</version>
    
    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <javafx.version>21</javafx.version>
    </properties>
    
    <dependencies>
        <!-- JavaFX -->
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-controls</artifactId>
            <version>${javafx.version}</version>
        </dependency>
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-fxml</artifactId>
            <version>${javafx.version}</version>
        </dependency>
        
        <!-- SQLite -->
        <dependency>
            <groupId>org.xerial</groupId>
            <artifactId>sqlite-jdbc</artifactId>
            <version>3.46.0.0</version>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
            </plugin>
            <plugin>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-maven-plugin</artifactId>
                <version>0.0.8</version>
                <configuration>
                    <mainClass>main.Main</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

Puis compiler avec :
```bash
mvn clean package
mvn javafx:run
```

---

## 🆘 Support d'Urgence pour la Soutenance

### Si rien ne fonctionne le jour J :

**Plan B - Présentation du code sans exécution :**
1. Montrer l'architecture des fichiers
2. Expliquer le code source principal
3. Montrer les algorithmes dans RecommendationEngine.java
4. Expliquer le schéma de base de données
5. Utiliser des diagrammes au tableau

**Plan C - Vidéo de démonstration :**
- Enregistrer une vidéo de la démo avant le jour J
- La montrer si l'application ne lance pas

---

## 📞 Checklist Finale Avant la Soutenance

- [ ] L'application compile sans erreurs
- [ ] L'application se lance et affiche l'interface
- [ ] La base de données se crée automatiquement
- [ ] On peut noter un film
- [ ] Les recommandations s'affichent
- [ ] Les graphiques fonctionnent
- [ ] Le changement d'utilisateur marche
- [ ] BACKUP du projet sur clé USB + cloud

---

## 💡 Astuces de Dernière Minute

1. **Avoir plusieurs versions prêtes :**
   - Version JAR compilée
   - Code source complet
   - Version avec Maven (si possible)

2. **Tester sur l'ordinateur de présentation :**
   - Si possible, tester 30 min avant
   - Vérifier Java et JavaFX

3. **Internet :**
   - Le projet fonctionne 100% offline
   - Pas besoin d'internet pour la démo

4. **Screenshots :**
   - Prendre des captures d'écran de chaque page
   - Les avoir dans une présentation PowerPoint
   - Backup si la démo échoue

---

## 🎯 En Cas de Panique

**RESTE CALME !** 

Si quelque chose ne marche pas :
1. Respire
2. Explique le problème calmement
3. Montre le code à la place
4. Utilise les screenshots
5. Continue ta présentation

Le jury évalue aussi ta capacité à gérer l'imprévu ! 💪

---

Bonne chance ! Tu as fait un excellent travail ! 🚀
