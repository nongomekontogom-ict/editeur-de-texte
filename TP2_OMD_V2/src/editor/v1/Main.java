package editor.v1;

import java.util.Scanner;

public class Main {

    // lit une ligne en étant tolérant à l'absence de stdin - VERSION CORRIGÉE
    private static String safeNextLine(Scanner in, String prompt) {
        try {
            System.out.print(prompt);
            if (in.hasNextLine()) {
                return in.nextLine();
            } else {
                System.out.println("\n[INFO] Aucune entrée disponible (stdin fermé). Fin du mode console.");
                return null;
            }
        } catch (Exception e) {
            System.out.println("\n[INFO] Erreur de lecture. Fin du mode console.");
            return null;
        }
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        Buffer buffer = new Buffer();
        Selection selection = new Selection(0, 0);
        PressePapier pressePapier = new PressePapier();
        Editeur editeur = new Editeur(buffer, selection, pressePapier);

        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   MINI-EDITEUR DE TEXTE - VERSION 2 CONSOLE          ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");
        System.out.println("Démarrage en mode Console...\n");

        boolean continuer = true;
        while (continuer) {
            afficherEtat(editeur);
            afficherMenu();

            String choix = safeNextLine(in, "Votre choix: ");
            if (choix == null) {
                continuer = false;
                continue;
            }
            choix = choix.trim();

            switch (choix) {
                case "1" -> {
                    String texte = safeNextLine(in, "Entrez le texte à insérer: ");
                    if (texte == null) {
                        continuer = false;
                        continue;
                    }
                    if (texte.isEmpty()) {
                        System.out.println(" Le texte ne peut pas être vide.");
                        continue;
                    }
                    
                    editeur.sauvegarderEtat();
                    int position = selection.getDebut();
                    buffer.inserer(texte, position);
                    selection.setDebut(position + texte.length());
                    selection.setFin(position + texte.length());
                    
                    System.out.println(" Texte inséré à la position " + position);
                }

                case "2" -> {
                    String sDeb = safeNextLine(in, "Position de début: ");
                    if (sDeb == null) {
                        continuer = false;
                        continue;
                    }
                    String sFin = safeNextLine(in, "Position de fin: ");
                    if (sFin == null) {
                        continuer = false;
                        continue;
                    }
                    
                    try {
                        int deb = Integer.parseInt(sDeb.trim());
                        int fin = Integer.parseInt(sFin.trim());
                        
                        // Validation des positions
                        int maxPos = editeur.getBuffer().length();
                        if (deb < 0 || fin < 0 || deb > maxPos || fin > maxPos) {
                            System.out.println(" Positions invalides. Doivent être entre 0 et " + maxPos);
                            continue;
                        }
                        
                        selection.setDebut(deb);
                        selection.setFin(fin);
                        System.out.println("Sélection définie: [" + deb + ", " + fin + "]");
                    } catch (NumberFormatException e) {
                        System.out.println(" Entrez des nombres valides.");
                    }
                }

                case "3" -> {
                    new Copier(editeur).executer();
                    System.out.println(" Texte copié dans le presse-papier.");
                }

                case "4" -> {
                    new Couper(editeur).executer();
                    System.out.println("  Texte coupé et copié dans le presse-papier.");
                }

                case "5" -> {
                    new Coller(editeur).executer();
                    System.out.println(" Texte collé à la position actuelle.");
                }

                case "6" -> {
                    System.out.println("\n── Déplacer la sélection (comme Shift) ──");
                    System.out.println("  1) Début ←   (−1)");
                    System.out.println("  2) Début →   (+1)");
                    System.out.println("  3) Fin   ←   (−1)");
                    System.out.println("  4) Fin   →   (+1)");
                    String m = safeNextLine(in, "Votre choix: ");
                    if (m == null) {
                        continuer = false;
                        continue;
                    }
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

                    // Afficher le résultat
                    Selection sel = editeur.getSelection();
                    System.out.println(" Sélection déplacée: [" + sel.getDebut() + ", " + sel.getFin() + "]");
                }

                case "7" -> {
                    if (editeur.getHistorique().peutUndo()) {
                        new Defaire(editeur.getHistorique()).executer();
                        System.out.println("  Défaire effectué.");
                    } else {
                        System.out.println(" Aucune action à défaire.");
                    }
                }

                case "8" -> {
                    if (editeur.getHistorique().peutRedo()) {
                        new Refaire(editeur.getHistorique()).executer();
                        System.out.println("  Refaire effectué.");
                    } else {
                        System.out.println(" Aucune action à refaire.");
                    }
                }

                case "9" -> {
                    if (!editeur.getEnregistreur().estEnEnregistrement()) {
                        new DemarrerEnregistrement(editeur.getEnregistreur()).executer();
                        System.out.println(" ENREGISTREMENT DÉMARRÉ!");
                        System.out.println("   Toutes vos actions seront maintenant enregistrées.");
                    } else {
                        System.out.println(" L'enregistrement est déjà en cours.");
                    }
                }

                case "10" -> {
                    if (editeur.getEnregistreur().estEnEnregistrement()) {
                        new ArreterEnregistrement(editeur.getEnregistreur()).executer();
                        System.out.println("  ENREGISTREMENT ARRÊTÉ!");
                    } else {
                        System.out.println(" Aucun enregistrement en cours.");
                    }
                }

                case "11" -> {
                    if (!editeur.getEnregistreur().estEnEnregistrement()) {
                        new RejouerScript(editeur.getEnregistreur()).executer();
                        System.out.println("  Script rejoué!");
                    } else {
                        System.out.println(" Arrêtez d'abord l'enregistrement avant de rejouer.");
                    }
                }

                case "12" -> {
                    System.out.println("Ouverture de l'interface graphique...");
                    try {
                        EditeurGUI.main(null);
                        continuer = false;
                    } catch (Exception e) {
                        System.out.println("Erreur lors du lancement de l'interface graphique: " + e.getMessage());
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
        Buffer buffer = ed.getBuffer();
        Selection selection = ed.getSelection();
        PressePapier pressePapier = ed.getPressePapier();
        
        System.out.println("=====================================================");
        System.out.println("CONTENU DU BUFFER:");
        System.out.println("-----------------------------------------------------");
        String texte = buffer.getTexte();
        if (texte.isEmpty()) {
            System.out.println("(vide)");
        } else {
            System.out.println(texte);
        }
        System.out.println("-----------------------------------------------------");
        System.out.println("Presse-papiers: " + (pressePapier.getContenu().isEmpty() 
                ? "(vide)" : "\"" + pressePapier.getContenu() + "\""));
        System.out.println("Sélection: [" + selection.getDebut() + ", " + selection.getFin() + "]");
        System.out.println("Longueur du buffer: " + buffer.length() + " caractères");
        
        // Informations Version 2
        System.out.println("-----------------------------------------------------");
        System.out.println("Undo disponible: " + (ed.getHistorique().peutUndo() ? "OUI" : "non"));
        System.out.println("Redo disponible: " + (ed.getHistorique().peutRedo() ? "OUI" : "non"));
        System.out.println("Enregistrement: " + (ed.getEnregistreur().estEnEnregistrement() ? "ACTIF" : "inactif"));
        System.out.println("=====================================================\n");
    }

    private static void afficherMenu() {
        System.out.println("╔═══════════════ MENU V2 ═══════════════╗");
        System.out.println("║ 1. Insérer du texte                   ║");
        System.out.println("║ 2. Définir la sélection               ║");
        System.out.println("║ 3. Copier                             ║");
        System.out.println("║ 4. Couper                             ║");
        System.out.println("║ 5. Coller                             ║");
        System.out.println("║ 6. Déplacer la sélection              ║");
        System.out.println("║────────────────────────────────────║");
        System.out.println("║ 7. Défaire (Undo)                     ║");
        System.out.println("║ 8. Refaire (Redo)                     ║");
        System.out.println("║ 9. Démarrer l'enregistrement          ║");
        System.out.println("║10. Arrêter l'enregistrement           ║");
        System.out.println("║11. Rejouer le script                  ║");
        System.out.println("║────────────────────────────────────║");
        System.out.println("║12. Interface Graphique                ║");
        System.out.println("║ 0. Quitter                            ║");
        System.out.println("╚════════════════════════════════════╝");
    }
}