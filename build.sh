#!/bin/bash

# Script de compilation et création du JAR pour SmartRecommender
echo "==================================="
echo "SmartRecommender - Build Script"
echo "==================================="

# Couleurs
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Créer les dossiers nécessaires
echo -e "${YELLOW}Création des dossiers...${NC}"
mkdir -p bin
mkdir -p data
mkdir -p lib

# Télécharger SQLite JDBC si nécessaire
if [ ! -f "lib/sqlite-jdbc-3.46.0.0.jar" ]; then
    echo -e "${YELLOW}Téléchargement de SQLite JDBC...${NC}"
    wget -q https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.46.0.0/sqlite-jdbc-3.46.0.0.jar -O lib/sqlite-jdbc-3.46.0.0.jar
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ SQLite JDBC téléchargé${NC}"
    else
        echo -e "${RED}✗ Erreur lors du téléchargement de SQLite JDBC${NC}"
        exit 1
    fi
fi

# Compiler le projet
echo -e "${YELLOW}Compilation du projet...${NC}"
javac -d bin -cp "lib/*" -sourcepath src src/main/Main.java

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Compilation réussie${NC}"
else
    echo -e "${RED}✗ Erreur de compilation${NC}"
    exit 1
fi

# Copier les ressources
echo -e "${YELLOW}Copie des ressources...${NC}"
cp -r resources bin/

# Créer le JAR
echo -e "${YELLOW}Création du fichier JAR...${NC}"
cd bin
jar cfm ../SmartRecommender.jar ../MANIFEST.MF .
cd ..

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ JAR créé avec succès: SmartRecommender.jar${NC}"
else
    echo -e "${RED}✗ Erreur lors de la création du JAR${NC}"
    exit 1
fi

echo ""
echo -e "${GREEN}==================================="
echo "Build terminé avec succès!"
echo "===================================${NC}"
echo ""
echo "Pour lancer l'application:"
echo "  java -jar SmartRecommender.jar"
echo ""
