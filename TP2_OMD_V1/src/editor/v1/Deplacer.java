package editor.v1;

public class Deplacer implements Commande {
    private final Editeur editeur;
    private final boolean debut; // true = deplacer debut ; false = deplacer fin
    private final int decalage;

    public Deplacer(Editeur e, boolean debut, int decalage) {
        this.editeur = e; this.debut = debut; this.decalage = decalage;
    }

    @Override
    public void executer() {
        editeur.deplacerSelection(debut, decalage);
    }

}
