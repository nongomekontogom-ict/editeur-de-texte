# Mini-Editeur de Texte - Version 2

## Contexte du Projet

Ce projet a été réalisé dans le cadre du Travail Pratique n°2 (TP2) du cours de OMD pour l'année universitaire 2024/2025. L'objectif principal était de concevoir et d'implémenter un mini-éditeur de texte en Java, en mettant l'accent sur les principes de la conception orientée-objet et l'application de Patrons de Conception.

Cette version, V2, étend la version précédente avec des fonctionnalités avancées de gestion de l'historique et d'enregistrement des commandes.

## Fonctionnalités Implémentées (Version 2)

La version 2 du Mini-Editeur implémente toutes les fonctionnalités de la version 1, plus les nouvelles fonctionnalités avancées décrites ci-dessous :

- **Fonctionnalités de base (V1)** :
  - Buffer de Texte : Stockage et manipulation du contenu textuel.
  - Sélection : Définition d'une zone de texte à l'aide d'indices de début et de fin.
  - Presse-papiers : Stockage temporaire du texte copié ou coupé.
  - Copier : Copie le texte sélectionné dans le presse-papiers.
  - Couper : Copie le texte sélectionné dans le presse-papiers et l'efface du buffer.
  - Coller : Remplace le texte sélectionné par le contenu du presse-papiers.
  - Déplacer Sélection : Commandes pour ajuster les indices de début et de fin de la sélection.

- **Nouvelles fonctionnalités (V2)** :
  - Défaire/Refaire (Undo/Redo) : Annulation et rétablissement des actions précédentes.
  - Enregistrement/Rejeu : Enregistrement des commandes exécutées et possibilité de les rejouer.
  - Gestion d'historique : Maintien d'un historique complet des modifications.

Le projet propose deux interfaces utilisateur pour interagir avec le modèle d'édition :
1. Interface Graphique (GUI) : Une interface Swing étendue avec les nouvelles fonctionnalités.
2. Interface Console : Un menu textuel enrichi avec les options Défaire/Refaire et Enregistrement.

## Architecture et Patrons de Conception

L'architecture du projet conserve la structure MVC de la version 1 et étend l'utilisation du Patron de Conception Commande avec l'ajout du Patron Memento.

### 1. Modèle (Récepteur du Pattern)

Ces classes représentent les données et l'état de l'éditeur. Elles sont manipulées par le Editeur.

- **Buffer** : Contient le texte brut (StringBuilder). Fournit les primitives inserer(String t, int pos) et supprimer(int debut, int fin).
- **Selection** : Représente la zone de texte sélectionnée via ses indices de début et de fin. Permet d'extraire le texte sélectionné à partir du Buffer.
- **PressePapier** : Stocke le contenu textuel temporaire pour les opérations de Copier/Couper/Coller.
- **Editeur** : Récepteur central. Centralise l'accès au Buffer, à la Selection et au PressePapier. Contient les méthodes de haut niveau (ex: remplacerSelectionPar) qui sont appelées par les Commandes.
- **Historique** : Nouvelle classe gérant la pile des commandes pour le Défaire/Refaire.
- **Enregistreur** : Nouvelle classe responsable de l'enregistrement et du rejeu des commandes.

### 2. Commandes (Pattern Commande)

Le pattern Commande est étendu avec le support du Défaire/Refaire via le Patron Memento.

- **Interface Commande** : Définit les opérations à exécuter (executer(), defaire()).
- **Commandes Concrètes** : Copier, Couper, Coller, Deplacer. Implémentent l'interface Commande en appelant les méthodes de Editeur (Récepteur) et gèrent leur état via Memento.
- **Memento** : Capture et restaure l'état de l'éditeur pour permettre le Défaire/Refaire.

### 3. Interface utilisateur (Invocateurs)

Ces classes sont responsables de l'interaction avec l'utilisateur et de la création/déclenchement des commandes.

- **Invocateur** : Déclenche l'exécution de la Commande sans connaître les détails de l'opération ou du Récepteur à travers les boutons.
- **Main** : Interface console (menu textuel). Initialise le modèle et crée les commandes concrètes pour les exécuter suite au choix de l'utilisateur.
- **EditeurGUI** : Interface graphique Swing étendue. Elle crée les commandes et les associe à des Declencheur (boutons) pour l'exécution, avec ajout des boutons Défaire/Refaire et Enregistrement.
- **Declencheur** : Classe générique représentant un bouton, un menu ou un raccourci. Il possède une référence à une Commande qu'il exécute lors de l'appel à declencher().

## Fonctionnalités principales

Description des différentes fonctions

- **Fonctionnalités de base (V1)** :
  - Insérer : Ajoute du texte à la position sélectionnée (remplace la sélection si elle existe).
  - Copier : Copie le texte sélectionné dans le presse-papiers.
  - Couper : Copie la sélection dans le presse-papiers et la supprime du buffer.
  - Coller : Remplace le texte sélectionné par le contenu du presse-papiers.
  - Déplacer la sélection : Fait glisser le début ou la fin de la sélection (comme Shift + Flèches).
  - Effacer la sélection : Supprime la portion sélectionnée.

- **Nouvelles fonctionnalités (V2)** :
  - Défaire : Annule la dernière action effectuée.
  - Refaire : Rétablit la dernière action annulée.
  - Démarrer enregistrement : Commence l'enregistrement des commandes.
  - Arrêter enregistrement : Termine l'enregistrement.
  - Rejouer : Exécute la séquence de commandes enregistrée.

## Interface graphique Swing

Caractéristiques :
- Zone de texte lecture seule (non modifiable manuellement).
- Sélection visible mais non manipulable par la souris (via un caret personnalisé).
- Commandes accessibles via des boutons : Insérer, Copier, Couper, Coller, Effacer, Déplacer.
- **Nouveaux boutons** : Défaire, Refaire, Démarrer Enregistrement, Arrêter Enregistrement, Rejouer.
- Panneau latéral pour ajuster manuellement la sélection (début/fin).
- Barre d'état indiquant : la sélection courante [début, fin], le contenu du presse-papiers, et l'état de l'enregistrement.
- Bouton de retour vers le mode console.

## Structure du projet

TP2_Commande_V2/
└── src/
    └── editor/
        └── v2/
            ├── Buffer.java
            ├── Selection.java
            ├── PressePapier.java
            ├── Editeur.java
            ├── Historique.java
            ├── Enregistreur.java
            ├── Commande.java
            ├── Copier.java
            ├── Couper.java
            ├── Coller.java
            ├── Deplacer.java
            ├── Memento.java
            ├── Declencheur.java
            ├── Main.java         ← Interface console (Point d'entrée)
            └── EditeurGUI.java   ← Interface graphique Swing

## Compilation et exécution

### Prérequis

Java Development Kit (JDK) 8 ou supérieur.

### Compilation

Etant donné que les classes sont organisées dans le package editor.v2, la compilation doit respecter la structure des packages :

mkdir -p bin
javac -d bin src/editor/v2/*.java

### Exécution

#### Mode Console

java -cp bin editor.v2.Main

#### Mode Graphique (GUI)

java -cp bin editor.v2.EditeurGUI

(Note : L'option du menu console permet également de basculer vers l'interface graphique.)

