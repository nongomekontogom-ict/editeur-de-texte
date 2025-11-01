package editor.v1;

public class Couper implements Commande {
    private final Editeur editeur;

    public Couper(Editeur e) { this.editeur = e; }

    @Override
    public void executer() {
        editeur.sauvegarderEtat();
        Selection sel = editeur.getSelection();
        Buffer b = editeur.getBuffer();
        String texte = sel.getTexte(b);
        editeur.getPressePapier().setContenu(texte);
        b.supprimer(sel.getDebut(), sel.getFin());
        // UX V1: caret au debut de l'ancienne selection
        sel.setFin(sel.getDebut());
        editeur.enregistrerCommande(this);
    }
}