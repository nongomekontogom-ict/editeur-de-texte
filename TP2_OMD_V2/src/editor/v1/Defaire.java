package editor.v1;

public class Defaire implements Commande {
    private final GestionnaireHistorique historique;

    public Defaire(GestionnaireHistorique historique) {
        this.historique = historique;
    }

    @Override
    public void executer() {
        historique.undo();
    }
}