package editor.v1;

public class PressePapier {
    private String contenu = "";

    public String getContenu() { return contenu; }
    public void setContenu(String texte) { this.contenu = (texte == null ? "" : texte); }
    public void vider() { this.contenu = ""; }
}
