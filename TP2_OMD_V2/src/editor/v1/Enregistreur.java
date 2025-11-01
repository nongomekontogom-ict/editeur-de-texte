package editor.v1;

import java.util.ArrayList;
import java.util.List;

public class Enregistreur {
    private final List<Commande> script = new ArrayList<>();
    private boolean enEnregistrement = false;
    public Enregistreur(Editeur editeur) {
    }

    public void demarrerEnregistrement() {
        script.clear();
        enEnregistrement = true;
        System.out.println("[ENREGISTREUR] Démarrage de l'enregistrement");
    }

    public void arreterEnregistrement() {
        enEnregistrement = false;
        System.out.println("[ENREGISTREUR] Arrêt de l'enregistrement - " + script.size() + " actions enregistrées");
    }

    public void enregistrerCommande(Commande commande) {
        if (enEnregistrement && commande != null) {
            // Ne pas enregistrer les commandes Défaire/Refaire pour éviter les boucles infinies
            if (commande instanceof Defaire || commande instanceof Refaire) {
                System.out.println("[ENREGISTREUR] Commande " + commande.getClass().getSimpleName() + " ignorée (évite les boucles)");
                return;
            }
            
            script.add(commande);
            System.out.println("[ENREGISTREUR] Commande enregistrée: " + commande.getClass().getSimpleName() + " (total: " + script.size() + ")");
        }
    }

    public void rejouerScript() {
        enEnregistrement = false; // Arrêter l'enregistrement pendant le rejeu
        System.out.println("[ENREGISTREUR] Rejeu du script - " + script.size() + " actions à exécuter");
        
        for (int i = 0; i < script.size(); i++) {
            Commande commande = script.get(i);
            try {
                System.out.println("[ENREGISTREUR] Exécution action " + (i+1) + "/" + script.size() + ": " + commande.getClass().getSimpleName());
                commande.executer();
            } catch (Exception e) {
                System.err.println("[ENREGISTREUR] Erreur lors de l'exécution de l'action " + (i+1) + ": " + e.getMessage());
            }
        }
        
        System.out.println("[ENREGISTREUR] Script rejoué avec succès");
    }

    public boolean estEnEnregistrement() { return enEnregistrement; }
    public void viderScript() { script.clear(); }
    public int getNombreActions() { return script.size(); }
}