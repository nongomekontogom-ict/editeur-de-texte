package editor.v1;

public class Editeur {
    private final Buffer buffer;
    private final Selection selection;
    private final PressePapier pressePapier;

    public Editeur(Buffer b, Selection s, PressePapier p) {
        this.buffer = (b == null ? new Buffer() : b);
        this.selection = (s == null ? new Selection() : s);
        this.pressePapier = (p == null ? new PressePapier() : p);
    }

    public Buffer getBuffer() { return buffer; }
    public Selection getSelection() { return selection; }
    public PressePapier getPressePapier() { return pressePapier; }

    // V1: encap. de COLLAGE (remplacer la selection par un texte)
    public void remplacerSelectionPar(String texte) {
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
        if (debut) {
            selection.setDebut(selection.getDebut() + decalage);
        } else {
            selection.setFin(selection.getFin() + decalage);
        }
        // V1 minimal: pas de clamp/normalize ici (conforme a nos sequences)
    }
}
