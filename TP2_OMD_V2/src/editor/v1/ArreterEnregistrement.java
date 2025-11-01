package editor.v1;

public class ArreterEnregistrement implements Commande {
    private final Enregistreur enregistreur;

    public ArreterEnregistrement(Enregistreur enregistreur) {
        this.enregistreur = enregistreur;
    }

    @Override
    public void executer() {
        enregistreur.arreterEnregistrement();
    }
}