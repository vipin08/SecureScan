package org.zaproxy.zap.utils;

import javax.swing.JTextField;
import javax.swing.text.Document;
import org.jdesktop.swingx.prompt.PromptSupport;
import org.zaproxy.zap.utils.ZapTextComponentUndoManager.UndoManagerPolicy;

public class ZapTextField extends JTextField {

    private static final long serialVersionUID = 483350845803973996L;

    private ZapTextComponentUndoManager undoManager;

    public ZapTextField() {
        this(null, null, 0);
    }

    public ZapTextField(int columns) {
        this(null, null, columns);
    }

    public ZapTextField(String text) {
        this(null, text, 0);
    }

    public ZapTextField(String text, int columns) {
        this(null, text, columns);
    }

    public ZapTextField(Document doc, String text, int columns) {
        super(doc, text, columns);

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

    public void setPrompt(String promptText) {
        PromptSupport.setPrompt(promptText, this);
    }
}
