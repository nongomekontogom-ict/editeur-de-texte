package editor.v1;

import java.util.Scanner;

public class Main {

    // lit une ligne en étant tolérant à l'absence de stdin
    private static String safeNextLine(Scanner in, String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.out.println("\n[INFO] Aucune entrée disponible (stdin fermé). Fin du mode console.");
            return null;
        }
        return in.nextLine();
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        Buffer buffer = new Buffer();
        Selection selection = new Selection(0, 0);
        PressePapier pressePapier = new PressePapier();
        Editeur editeur = new Editeur(buffer, selection, pressePapier);

        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   MINI-EDITEUR DE TEXTE - VERSION 1 CONSOLE          ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");
        System.out.println("Démarrage en mode Console...\n");

        boolean continuer = true;
        while (continuer) {
            afficherEtat(editeur);
            afficherMenu();

            String choix = safeNextLine(in, "Votre choix: ");
            if (choix == null) return; // stdin absent → on sort proprement
            choix = choix.trim();

            switch (choix) {
                case "1" -> {
                    String texte = safeNextLine(in, "Entrez le texte à insérer: ");
                    if (texte == null) return;
                    
                    // Supprimer la sélection actuelle si elle existe
                    int deb = selection.getDebut();
                    int fin = selection.getFin();
                    if (deb != fin) {
                        buffer.supprimer(deb, fin);
                    }
                    
                    // Insérer le nouveau texte
                    buffer.inserer(texte, deb);
                    
                    // Mettre à jour la sélection après insertion
                    int newPos = deb + texte.length();
                    selection.setDebut(newPos);
                    selection.setFin(newPos);
                    System.out.println(" Texte inséré.");
                }

                case "2" -> {
                    String sDeb = safeNextLine(in, "Position de début: ");
                    if (sDeb == null) return;
                    String sFin = safeNextLine(in, "Position de fin: ");
                    if (sFin == null) return;
                    try {
                        int deb = Integer.parseInt(sDeb.trim());
                        int fin = Integer.parseInt(sFin.trim());
                        
                        // Validation des limites
                        int max = buffer.length();
                        deb = Math.max(0, Math.min(deb, max));
                        fin = Math.max(0, Math.min(fin, max));
                        
                        if (deb > fin) {
                            int temp = deb;
                            deb = fin;
                            fin = temp;
                        }
                        
                        selection.setDebut(deb);
                        selection.setFin(fin);
                        System.out.println(" Sélection définie: [" + deb + ", " + fin + "]");
                    } catch (NumberFormatException e) {
                        System.out.println(" Entrée invalide. Veuillez entrer des nombres.");
                    }
                }

                case "3" -> {
                    if (selection.getDebut() != selection.getFin()) {
                        new Copier(editeur).executer();
                        System.out.println(" Texte copié dans le presse-papier.");
                    } else {
                        System.out.println(" Aucune sélection à copier.");
                    }
                }

                case "4" -> {
                    if (selection.getDebut() != selection.getFin()) {
                        new Couper(editeur).executer();
                        System.out.println("  Texte coupé et copié dans le presse-papier.");
                    } else {
                        System.out.println(" Aucune sélection à couper.");
                    }
                }

                case "5" -> {
                    new Coller(editeur).executer();
                    System.out.println(" Texte collé à la position actuelle.");
                }

                case "6" -> {
                    if (selection.getDebut() != selection.getFin()) {
                        buffer.supprimer(selection.getDebut(), selection.getFin());
                        selection.setFin(selection.getDebut());
                        System.out.println("  Sélection effacée.");
                    } else {
                        System.out.println(" Aucune sélection à effacer.");
                    }
                }

                case "7" -> {
                    System.out.println("\n── Déplacer la sélection (comme Shift) ──");
                    System.out.println("  1) Début ←   (−1)");
                    System.out.println("  2) Début →   (+1)");
                    System.out.println("  3) Fin   ←   (−1)");
                    System.out.println("  4) Fin   →   (+1)");
                    String m = safeNextLine(in, "Votre choix: ");
                    if (m == null) return;
                    m = m.trim();

                    boolean debut;
                    int delta;
                    switch (m) {
                        case "1" -> { debut = true;  delta = -1; }
                        case "2" -> { debut = true;  delta = +1; }
                        case "3" -> { debut = false; delta = -1; }
                        case "4" -> { debut = false; delta = +1; }
                        default -> {
                            System.out.println(" Option invalide.");
                            continue;
                        }
                    }
                    new Deplacer(editeur, debut, delta).executer();

                    // clamp simple dans [0, len]
                    int len = editeur.getBuffer().length();
                    if (debut) {
                        int d = Math.max(0, Math.min(len, editeur.getSelection().getDebut()));
                        editeur.getSelection().setDebut(d);
                    } else {
                        int f = Math.max(0, Math.min(len, editeur.getSelection().getFin()));
                        editeur.getSelection().setFin(f);
                    }
                    System.out.println("↔️  Sélection déplacée.");
                }

                case "8" -> {
                    System.out.println("Ouverture de l'interface graphique...");
                    try {
                        // Fermer le scanner avant de lancer la GUI
                        in.close();
                        EditeurGUI.main(null);
                        continuer = false;
                    } catch (Exception e) {
                        System.out.println(" Erreur lors du lancement de l'interface graphique: " + e.getMessage());
                    }
                }

                case "0" -> {
                    continuer = false;
                    System.out.println("Fermeture du mini-éditeur...");
                }

                default -> System.out.println(" Choix invalide, réessayez !");
            }

            System.out.println();
        }

        in.close();
    }

    private static void afficherEtat(Editeur ed) {
        System.out.println("=====================================================");
        System.out.println("CONTENU DU BUFFER:");
        System.out.println("-----------------------------------------------------");
        String texte = ed.getBuffer().getTexte();
        if (texte.isEmpty()) {
            System.out.println("(vide)");
        } else {
            System.out.println(texte);
            // Afficher une ligne avec des indicateurs de position
            StringBuilder positionLine = new StringBuilder();
            int deb = ed.getSelection().getDebut();
            int fin = ed.getSelection().getFin();
            for (int i = 0; i < texte.length(); i++) {
                if (i == deb && i == fin) {
                    positionLine.append("|"); // Curseur seul
                } else if (i == deb) {
                    positionLine.append("["); // Début de sélection
                } else if (i == fin) {
                    positionLine.append("]"); // Fin de sélection
                } else if (i > deb && i < fin) {
                    positionLine.append("="); // Milieu de sélection
                } else {
                    positionLine.append(" ");
                }
            }
            // Gérer le cas où la sélection est à la fin
            if (deb == fin && deb == texte.length()) {
                positionLine.append("|");
            } else if (fin == texte.length() && deb < fin) {
                positionLine.append("]");
            }
            System.out.println(positionLine.toString());
        }
        System.out.println("-----------------------------------------------------");
        
        String clipContent = ed.getPressePapier().getContenu();
        System.out.println("Presse-papiers: " + (clipContent.isEmpty() ? "(vide)" : "\"" + clipContent + "\""));
        
        int selDeb = ed.getSelection().getDebut();
        int selFin = ed.getSelection().getFin();
        System.out.println("Sélection: [" + selDeb + ", " + selFin + "] " + 
                          (selDeb == selFin ? "(curseur)" : "(longueur: " + (selFin - selDeb) + ")"));
        System.out.println("=====================================================\n");
    }

    private static void afficherMenu() {
        System.out.println("╔═══════════════ MENU ═══════════════╗");
        System.out.println("║ 1. Insérer du texte                ║");
        System.out.println("║ 2. Définir la sélection            ║");
        System.out.println("║ 3. Copier                          ║");
        System.out.println("║ 4. Couper                          ║");
        System.out.println("║ 5. Coller                          ║");
        System.out.println("║ 6. Effacer la sélection            ║");
        System.out.println("║ 7. Déplacer la sélection           ║");
        System.out.println("║────────────────────────────────────║");
        System.out.println("║ 8. Interface Graphique             ║");
        System.out.println("║ 0. Quitter                         ║");
        System.out.println("╚════════════════════════════════════╝");
    }
}