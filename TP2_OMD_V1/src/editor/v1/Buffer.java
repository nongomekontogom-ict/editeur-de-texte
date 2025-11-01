package editor.v1;

public class Buffer {
    private final StringBuilder texte = new StringBuilder();

    public Buffer() { }
    public Buffer(String initial) { if (initial != null) texte.append(initial); }

    public String getTexte() { return texte.toString(); }
    public int length() { return texte.length(); }

    public void inserer(String t, int position) {
        if (t == null) t = "";
        if (position < 0) position = 0;
        if (position > texte.length()) position = texte.length();
        texte.insert(position, t);
    }

    public void supprimer(int debut, int fin) {
        if (debut < 0) debut = 0;
        if (fin > texte.length()) fin = texte.length();
        if (debut > fin) { int tmp = debut; debut = fin; fin = tmp; }
        if (debut < fin) texte.delete(debut, fin);
    }

    public String substring(int debut, int fin) {
        if (debut < 0) debut = 0;
        if (fin > texte.length()) fin = texte.length();
        if (debut > fin) { int tmp = debut; debut = fin; fin = tmp; }
        return texte.substring(debut, fin);
    }
}
