package editor.v1;

public class Refaire implements Commande {
    private final GestionnaireHistorique historique;

    public Refaire(GestionnaireHistorique historique) {
        this.historique = historique;
    }

    @Override
    public void executer() {
        historique.redo();
    }
}