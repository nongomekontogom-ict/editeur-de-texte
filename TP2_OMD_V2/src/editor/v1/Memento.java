package editor.v1;

public class Memento {
    private final String bufferContent;
    private final int selectionStart;
    private final int selectionEnd;
    private final String clipboardContent;

    public Memento(String bufferContent, int selectionStart, int selectionEnd, String clipboardContent) {
        this.bufferContent = bufferContent;
        this.selectionStart = selectionStart;
        this.selectionEnd = selectionEnd;
        this.clipboardContent = clipboardContent;
    }

    public String getBufferContent() { return bufferContent; }
    public int getSelectionStart() { return selectionStart; }
    public int getSelectionEnd() { return selectionEnd; }
    public String getClipboardContent() { return clipboardContent; }
}