package editor.v1;

// Declencheur generique : bouton / menu / raccourci
public class Declencheur {
    private Commande commande;
    private String label;
    private String shortcut; // optionnel
    private String source;   // "button" | "menu" | "shortcut"

    public Declencheur(String label, String source, String shortcut) {
        this.label = label;
        this.source = source;
        this.shortcut = shortcut;
    }

    public void setCommande(Commande c) { this.commande = c; }

    public void declencher() {
        if (commande != null) commande.executer();
    }

    @Override public String toString() {
        return "Declencheur{" + label + ", source=" + source + ", shortcut=" + shortcut + "}";
    }
}
