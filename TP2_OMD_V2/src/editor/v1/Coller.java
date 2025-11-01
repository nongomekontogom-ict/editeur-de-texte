package editor.v1;

public class Coller implements Commande {
    private final Editeur editeur;

    public Coller(Editeur e) { this.editeur = e; }

    @Override
    public void executer() {
        editeur.sauvegarderEtat();
        String clip = editeur.getPressePapier().getContenu();
        editeur.remplacerSelectionPar(clip);
        editeur.enregistrerCommande(this);
    }
}