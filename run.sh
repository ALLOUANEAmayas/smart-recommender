#!/bin/bash

# Script de lancement de SmartRecommender
echo "==================================="
echo "   SmartRecommender"
echo "   Système de Recommandation Intelligent"
echo "==================================="
echo ""

# Vérifier si le JAR existe
if [ ! -f "SmartRecommender.jar" ]; then
    echo "[ERREUR] SmartRecommender.jar n'existe pas!"
    echo "Veuillez d'abord compiler le projet avec ./build.sh"
    exit 1
fi

# Lancer l'application
echo "Lancement de l'application..."
java -jar SmartRecommender.jar

if [ $? -ne 0 ]; then
    echo ""
    echo "[ERREUR] Erreur lors du lancement"
    echo "Vérifiez que Java 17+ est installé"
fi
