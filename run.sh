#!/bin/bash

# Script de lancement rapide pour Dauphine Pharmacie

echo "=== Dauphine Pharmacie ==="
echo ""

# Configuration de la variable d'environnement
export DB_URL="jdbc:sqlite:sgpa.db"
echo "✓ Variable DB_URL configurée: $DB_URL"
echo ""

# Lancement de l'application
echo "Lancement de l'application..."
mvn clean javafx:run
