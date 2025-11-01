package editor.v1;

public class RejouerScript implements Commande {
    private final Enregistreur enregistreur;

    public RejouerScript(Enregistreur enregistreur) {
        this.enregistreur = enregistreur;
    }

    @Override
    public void executer() {
        enregistreur.rejouerScript();
    }
}