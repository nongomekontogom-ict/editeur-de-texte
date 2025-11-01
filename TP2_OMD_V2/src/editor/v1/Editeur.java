package editor.v1;

public class Editeur {
    private final Buffer buffer;
    private final Selection selection;
    private final PressePapier pressePapier;
    private final GestionnaireHistorique historique;
    private final Enregistreur enregistreur;

    public Editeur(Buffer b, Selection s, PressePapier p) {
        this.buffer = (b == null ? new Buffer() : b);
        this.selection = (s == null ? new Selection() : s);
        this.pressePapier = (p == null ? new PressePapier() : p);
        this.historique = new GestionnaireHistorique(this);
        this.enregistreur = new Enregistreur(this);
    }

    public Buffer getBuffer() { return buffer; }
    public Selection getSelection() { return selection; }
    public PressePapier getPressePapier() { return pressePapier; }
    public GestionnaireHistorique getHistorique() { return historique; }
    public Enregistreur getEnregistreur() { return enregistreur; }

    // Sauvegarder l'état avant une modification
    public void sauvegarderEtat() {
        historique.sauvegarderEtat();
    }

    // Enregistrer une commande si l'enregistrement est actif
    public void enregistrerCommande(Commande commande) {
        enregistreur.enregistrerCommande(commande);
    }

    // V1: encap. de COLLAGE (remplacer la selection par un texte)
    public void remplacerSelectionPar(String texte) {
        sauvegarderEtat();
        int debut = selection.getDebut();
        int fin   = selection.getFin();
        buffer.supprimer(debut, fin);
        buffer.inserer(texte, debut);
        // UX basique V1: placer le caret a la fin du texte insere
        int newPos = debut + (texte == null ? 0 : texte.length());
        selection.setDebut(newPos);
        selection.setFin(newPos);
    }

    // V1: encap. de DEPLACER (l'editeur orchestre sur Selection)
    public void deplacerSelection(boolean debut, int decalage) {
        sauvegarderEtat();
        if (debut) {
            selection.setDebut(selection.getDebut() + decalage);
        } else {
            selection.setFin(selection.getFin() + decalage);
        }
    }
}