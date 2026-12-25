# SmartParking

## 1. Présentation du projet

SmartParking est une application Java de gestion des parkings urbains.

Elle permet de gérer les parkings, les places, les véhicules et les stationnements, ainsi que de calculer les frais de stationnement et consulter les statistiques.

## 2. Technologies utilisées

- Java
- JDBC
- MySQL
- Maven
- IntelliJ IDEA
- Git / GitHub
- Stream API et Lambda Expressions

## 3. Fonctionnalités principales

- Gestion des parkings (ajout, modification, suppression et affichage).
- Gestion des places (STANDARD, ELECTRIQUE, PMR).
- Gestion des véhicules.
- Enregistrement de l'entrée des véhicules.
- Enregistrement de la sortie des véhicules.
- Calcul automatique des frais de stationnement.
- Gestion des exceptions.
- Affichage des statistiques et du taux d'occupation.

## 4. Architecture du projet

Le projet est organisé en plusieurs packages :

- `model` : classes représentant les entités.
- `enums` : types et états.
- `dao` : accès à la base de données.
- `service` : logique métier.
- `exception` : exceptions personnalisées.
- `util` : connexion et utilitaires.
- `app` : lancement de l'application.

## 5. Installation et exécution

1. Cloner le dépôt GitHub.
2. Créer une base de données MySQL nommée `smartparking`.
3. Exécuter le script `database/schema.sql`.
4. Exécuter éventuellement `database/data.sql` pour insérer des données de test.
5. Configurer les paramètres de connexion à la base de données.
6. Ouvrir le projet avec IntelliJ IDEA.
7. Exécuter la classe `Main`.

## 6. Équipe

Projet réalisé dans le cadre d'un travail académique en binôme.

- Membre 1 : [salma haddoute]
- Membre 2 : [hind a safir]