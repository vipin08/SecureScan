package org.zaproxy.zap.utils;

import javax.swing.JTextArea;
import javax.swing.text.Document;
import org.zaproxy.zap.utils.ZapTextComponentUndoManager.UndoManagerPolicy;

public class ZapTextArea extends JTextArea {

    private static final long serialVersionUID = -5473367713363097247L;

    private ZapTextComponentUndoManager undoManager;

    public ZapTextArea() {
        this(null, null, 0, 0);
    }

    public ZapTextArea(Document doc) {
        this(doc, null, 0, 0);
    }

    public ZapTextArea(String text) {
        this(null, text, 0, 0);
    }

    public ZapTextArea(int rows, int columns) {
        this(null, null, rows, columns);
    }

    public ZapTextArea(String text, int rows, int columns) {
        this(null, text, rows, columns);
    }

    public ZapTextArea(Document doc, String text, int rows, int columns) {
        super(doc, text, rows, columns);

        undoManager = new ZapTextComponentUndoManager(this);
    }

    public void discardAllEdits() {
        undoManager.discardAllEdits();
    }

    public void setEditsLimit(int limit) {
        undoManager.setLimit(limit);
    }

    public void setUndoManagerPolicy(UndoManagerPolicy policy) throws NullPointerException {
        undoManager.setUndoManagerPolicy(policy);
    }
}
