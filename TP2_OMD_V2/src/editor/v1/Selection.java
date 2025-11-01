package editor.v1;

public class Selection {
    private int debut;
    private int fin;

    public Selection() { this(0,0); }
    public Selection(int debut, int fin) { this.debut = debut; this.fin = fin; }

    public int getDebut() { return debut; }
    public int getFin()   { return fin;   }
    public void setDebut(int pos) { this.debut = pos; }
    public void setFin(int pos)   { this.fin   = pos; }

    // Lecture du texte selectionne via le buffer
    public String getTexte(Buffer b) {
        return b.substring(getDebut(), getFin());
    }
}
