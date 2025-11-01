# Mini-Editeur de Texte - Version 1

## Contexte du Projet

Ce projet a été réalisé dans le cadre du Travail Pratique n°2 (TP2) du cours de OMD. L'objectif principal était de concevoir et d'implémenter un mini-éditeur de texte en Java, en mettant l'accent sur les principes de la conception orientée-objet et l'application de Patrons de Conception.

Cette version, V1, implémente les fonctionnalités d'édition de base requises par le sujet.

## Fonctionnalités Implémentées (Version 1)

La version 1 du Mini-Editeur implémente les fonctionnalités d'édition de texte décrites ci-dessous :

- Buffer de Texte : Stockage et manipulation du contenu textuel.
- Sélection : Définition d'une zone de texte à l'aide d'indices de début et de fin.
- Presse-papiers : Stockage temporaire du texte copié ou coupé.
- Copier : Copie le texte sélectionné dans le presse-papiers.
- Couper : Copie le texte sélectionné dans le presse-papiers et l'efface du buffer.
- Coller : Remplace le texte sélectionné par le contenu du presse-papiers.
- Déplacer Sélection : Commandes pour ajuster les indices de début et de fin de la sélection.

Le projet propose deux interfaces utilisateur pour interagir avec le modèle d'édition :
1. Interface Graphique (GUI) : Une interface Swing simple permettant de visualiser le buffer et d'exécuter les commandes via des boutons.
2. Interface Console : Un menu textuel permettant d'exécuter les commandes via des entrées utilisateur.

## Architecture et Patrons de Conception

L'architecture du projet est fortement inspirée du modèle Modèle-Vue-Contrôleur (MVC), bien que les composants soient étroitement liés dans cette version initiale. Le point central de la conception est l'utilisation du Patron de Conception Commande (Command Pattern).

### 1. Modèle (Récepteur du Pattern)

Ces classes représentent les données et l'état de l'éditeur. Elles sont manipulées par le Editeur.


Buffer : Contient le texte brut (StringBuilder). Fournit les primitives inserer(String t, int pos) et supprimer(int debut, int fin).
Selection : Représente la zone de texte sélectionnée via ses indices de début et de fin. Permet d'extraire le texte sélectionné à partir du Buffer.
PressePapier : Stocke le contenu textuel temporaire pour les opérations de Copier/Couper/Coller.
Editeur : Récepteur central. Centralise l'accès au Buffer, à la Selection et au PressePapier. Contient les méthodes de haut niveau (ex: remplacerSelectionPar) qui sont appelées par les Commandes.

### 2. Commandes (Pattern Commande)

Le pattern Commande encapsule chaque action utilisateur dans un objet, rendant l'application modulaire et extensible pour la future implémentation du Défaire/Refaire (Undo/Redo).


Interface Commande : Définit l'opération à exécuter (executer()). 
Commandes Concrètes :Ce sont Copier, Couper, Coller, Deplacer. Elles Implémentent l'interface Commande en appelant les méthodes de Editeur (Récepteur).



### 3. Interface utilisateur (Invocateurs)

Ces classes sont responsables de l'interaction avec l'utilisateur et de la création/déclenchement des commandes.

Invocateur : Déclenche l'exécution de la Commande sans connaître les détails de l'opération ou du Récepteur a travers les boutons


Main : Interface console (menu textuel). Initialise le modèle et crée les commandes concrètes pour les exécuter suite au choix de l'utilisateur.
EditeurGUI: Interface graphique Swing. Elle crée les commandes et les associe à des Declencheur (boutons) pour l'exécution.
Declencheur : Classe générique représentant un bouton, un menu ou un raccourci. Il possède une référence à une Commande qu'il exécute lors de l'appel à declencher().

## Fonctionnalités principales

Description des différentes fonctions

Insérer : Ajoute du texte à la position sélectionnée (remplace la sélection si elle existe).
Copier : Copie le texte sélectionné dans le presse-papiers.
Couper : Copie la sélection dans le presse-papiers et la supprime du buffer.
Coller : Remplace le texte sélectionné par le contenu du presse-papiers.
Déplacer la sélection : Fait glisser le début ou la fin de la sélection (comme Shift + Flèches).
Effacer la sélection : Supprime la portion sélectionnée (implémenté via une action directe dans la GUI/Console, mais pourrait être une Commande).

## Interface graphique Swing

Caractéristiques :
- Zone de texte lecture seule (non modifiable manuellement).
- Sélection visible mais non manipulable par la souris (via un caret personnalisé).
- Commandes accessibles via des boutons : Insérer, Copier, Couper, Coller, Effacer, Déplacer.
- Panneau latéral pour ajuster manuellement la sélection (début/fin).
- Barre d’état indiquant : la sélection courante [début, fin] et le contenu du presse-papiers.
- Bouton de retour vers le mode console.

## Structure du projet

TP2_Commande_V1/
└── README.md
└── src/
    └── editor/
        └── v1/
            ├── Buffer.java
            ├── Selection.java
            ├── PressePapier.java
            ├── Editeur.java
            ├── Commande.java
            ├── Copier.java
            ├── Couper.java
            ├── Coller.java
            ├── Deplacer.java
            ├── Declencheur.java
            ├── Main.java         ← Interface console (Point d'entrée)
            └── EditeurGUI.java   ← Interface graphique Swing

## Compilation et exécution

### Prérequis

Java Development Kit (JDK) 8 ou supérieur.

### Compilation

Etant donné que les classes sont organisées dans le package editor.v1, la compilation doit respecter la structure des packages :

mkdir -p bin
javac -d bin src/editor/v1/*.java

### Exécution

#### Mode Console

java -cp bin editor.v1.Main

#### Mode Graphique (GUI)

java -cp bin editor.v1.EditeurGUI

(Note : L'option 7 du menu console permet également de basculer vers l'interface graphique.)

## Perspectives (Version 2)

La prochaine étape du projet (Version 2) consistera à étendre l'architecture pour implémenter les fonctionnalités suivantes, qui s'appuieront naturellement sur le Patron Commande déjà en place :

- Défaire / Refaire (Undo/Redo), Enregistrer/rejouer : Nécessitera l'implémentation du patron Memento pour stocker l'état et l'historique des commandes.

