package editor.v1;

public class DemarrerEnregistrement implements Commande {
    private final Enregistreur enregistreur;

    public DemarrerEnregistrement(Enregistreur enregistreur) {
        this.enregistreur = enregistreur;
    }

    @Override
    public void executer() {
        enregistreur.demarrerEnregistrement();
    }
}