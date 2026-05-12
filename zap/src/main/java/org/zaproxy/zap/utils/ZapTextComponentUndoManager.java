package org.zaproxy.zap.utils;

import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.text.Document;
import javax.swing.text.JTextComponent;
import javax.swing.undo.CannotRedoException;
import javax.swing.undo.CannotUndoException;
import javax.swing.undo.UndoManager;
import org.parosproxy.paros.Constant;

public class ZapTextComponentUndoManager extends UndoManager implements PropertyChangeListener {

    public enum UndoManagerPolicy {

        DEFAULT,

        ALWAYS_ENABLED,

        ALWAYS_DISABLED
    }

    private static final long serialVersionUID = -5728632360771625298L;

    private final JTextComponent textComponent;

    private final UndoAction undoAction;
    private final RedoAction redoAction;

    private boolean enabled;

    private UndoManagerPolicy policy;

    public ZapTextComponentUndoManager(JTextComponent textComponent) {
        super();

        if (textComponent == null) {
            throw new NullPointerException("The textComponent must not be null.");
        }

        this.textComponent = textComponent;

        this.undoAction = new UndoAction(this);
        this.redoAction = new RedoAction(this);

        this.enabled = false;
        this.policy = null;

        setUndoManagerPolicy(UndoManagerPolicy.DEFAULT);
    }

    public final void setUndoManagerPolicy(UndoManagerPolicy policy) throws NullPointerException {
        if (policy == null) {
            throw new NullPointerException("The policy must not be null.");
        }

        if (this.policy == policy) {
            return;
        }

        final UndoManagerPolicy oldPolicy = this.policy;
        this.policy = policy;

        if (oldPolicy == UndoManagerPolicy.DEFAULT) {
            this.textComponent.removePropertyChangeListener("editable", this);
            this.textComponent.removePropertyChangeListener("enabled", this);
        }

        if (this.policy == UndoManagerPolicy.DEFAULT) {
            this.textComponent.addPropertyChangeListener("editable", this);
            this.textComponent.addPropertyChangeListener("enabled", this);
        }

        handleUndoManagerPolicy();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final String propertyName = evt.getPropertyName();

        if ("document".equals(propertyName)) {
            if (this.enabled) {
                ((Document) evt.getOldValue()).removeUndoableEditListener(this);
                ((Document) evt.getNewValue()).addUndoableEditListener(this);

                if (policy == UndoManagerPolicy.DEFAULT) {
                    handleUndoManagerDefaultPolicy();
                }
            }
        } else if (policy == UndoManagerPolicy.DEFAULT
                && ("editable".equals(propertyName) || "enabled".equals(propertyName))) {
            handleUndoManagerDefaultPolicy();
        }
    }

    private void setEnabled(boolean enabled) {
        if (enabled != this.enabled) {
            this.enabled = enabled;

            if (enabled) {
                this.textComponent.addPropertyChangeListener("document", this);

                this.textComponent.getDocument().addUndoableEditListener(this);

                this.textComponent.getActionMap().put(UndoAction.ACTION_NAME, undoAction);
                this.textComponent.getActionMap().put(RedoAction.ACTION_NAME, redoAction);

                this.textComponent.getInputMap().put(UndoAction.KEY_STROKE, UndoAction.ACTION_NAME);
                this.textComponent.getInputMap().put(RedoAction.KEY_STROKE, RedoAction.ACTION_NAME);
            } else {
                this.textComponent.removePropertyChangeListener("document", this);

                this.textComponent.getDocument().removeUndoableEditListener(this);

                this.textComponent.getActionMap().remove(UndoAction.ACTION_NAME);
                this.textComponent.getActionMap().remove(RedoAction.ACTION_NAME);

                this.textComponent.getInputMap().remove(UndoAction.KEY_STROKE);
                this.textComponent.getInputMap().remove(RedoAction.KEY_STROKE);
            }
        }
    }

    private void handleUndoManagerPolicy() {
        switch (policy) {
            case ALWAYS_DISABLED:
                this.setEnabled(false);
                break;
            case ALWAYS_ENABLED:
                this.setEnabled(true);
                break;
            case DEFAULT:
            default:
                handleUndoManagerDefaultPolicy();
        }
    }

    private void handleUndoManagerDefaultPolicy() {
        this.setEnabled(this.textComponent.isEditable() && this.textComponent.isEnabled());
    }

    private static final class UndoAction extends AbstractAction {

        private static final long serialVersionUID = 6681683056944213164L;

        public static final String ACTION_NAME = "Undo";
        public static final KeyStroke KEY_STROKE =
                KeyStroke.getKeyStroke(Constant.ACCELERATOR_UNDO);

        private UndoManager undoManager;

        public UndoAction(UndoManager undoManager) {
            super(ACTION_NAME);

            this.undoManager = undoManager;
        }

        @Override
        public void actionPerformed(ActionEvent evt) {
            try {
                if (undoManager.canUndo()) {
                    undoManager.undo();
                }
            } catch (CannotUndoException e) {
            }
        }
    }

    private static final class RedoAction extends AbstractAction {

        private static final long serialVersionUID = -7098526742716575130L;

        public static final String ACTION_NAME = "Redo";
        public static final KeyStroke KEY_STROKE =
                KeyStroke.getKeyStroke(Constant.ACCELERATOR_REDO);

        private UndoManager undoManager;

        public RedoAction(UndoManager undoManager) {
            super(ACTION_NAME);

            this.undoManager = undoManager;
        }

        @Override
        public void actionPerformed(ActionEvent evt) {
            try {
                if (undoManager.canRedo()) {
                    undoManager.redo();
                }
            } catch (CannotRedoException e) {
            }
        }
    }
}
