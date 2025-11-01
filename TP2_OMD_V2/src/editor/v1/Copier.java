package editor.v1;

public class Copier implements Commande {
    private final Editeur editeur;

    public Copier(Editeur e) { this.editeur = e; }

    @Override
    public void executer() {
        Selection sel = editeur.getSelection();
        String texte = sel.getTexte(editeur.getBuffer());
        editeur.getPressePapier().setContenu(texte);
        editeur.enregistrerCommande(this);
    }
}