package editor.v1;

import java.util.Stack;

public class GestionnaireHistorique {
    private final Stack<Memento> pileUndo = new Stack<>();
    private final Stack<Memento> pileRedo = new Stack<>();
    private final Editeur editeur;

    public GestionnaireHistorique(Editeur editeur) {
        this.editeur = editeur;
    }

    public void sauvegarderEtat() {
        Memento memento = new Memento(
            editeur.getBuffer().getTexte(),
            editeur.getSelection().getDebut(),
            editeur.getSelection().getFin(),
            editeur.getPressePapier().getContenu()
        );
        pileUndo.push(memento);
        pileRedo.clear(); // Clear redo stack when new action is performed
    }

    public void undo() {
        if (!pileUndo.isEmpty()) {
            Memento currentState = new Memento(
                editeur.getBuffer().getTexte(),
                editeur.getSelection().getDebut(),
                editeur.getSelection().getFin(),
                editeur.getPressePapier().getContenu()
            );
            pileRedo.push(currentState);
            
            Memento previousState = pileUndo.pop();
            restaurerEtat(previousState);
        }
    }

    public void redo() {
        if (!pileRedo.isEmpty()) {
            Memento currentState = new Memento(
                editeur.getBuffer().getTexte(),
                editeur.getSelection().getDebut(),
                editeur.getSelection().getFin(),
                editeur.getPressePapier().getContenu()
            );
            pileUndo.push(currentState);
            
            Memento nextState = pileRedo.pop();
            restaurerEtat(nextState);
        }
    }

    private void restaurerEtat(Memento memento) {
        // Restaurer le buffer
        Buffer buffer = editeur.getBuffer();
        String currentText = buffer.getTexte();
        if (!currentText.equals(memento.getBufferContent())) {
            buffer.supprimer(0, buffer.length());
            buffer.inserer(memento.getBufferContent(), 0);
        }

        // Restaurer la sélection
        Selection selection = editeur.getSelection();
        selection.setDebut(memento.getSelectionStart());
        selection.setFin(memento.getSelectionEnd());

        // Restaurer le presse-papiers
        PressePapier pressePapier = editeur.getPressePapier();
        pressePapier.setContenu(memento.getClipboardContent());
    }

    public void vider() {
        pileUndo.clear();
        pileRedo.clear();
    }

    public boolean peutUndo() { return !pileUndo.isEmpty(); }
    public boolean peutRedo() { return !pileRedo.isEmpty(); }
}