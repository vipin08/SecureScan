package org.zaproxy.zap.extension.stdmenus;

import java.awt.Component;
import javax.swing.text.JTextComponent;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;

public class PopupCopyMenu extends ExtensionPopupMenuItem {
    private static final long serialVersionUID = 1L;
    private JTextComponent lastInvoker = null;

    public JTextComponent getLastInvoker() {
        return lastInvoker;
    }

    public PopupCopyMenu() {
        super();
        initialize();
    }

    private void initialize() {
        this.setText(Constant.messages.getString("copy.copy.popup"));
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (invoker instanceof JTextComponent && !(invoker instanceof RSyntaxTextArea)) {
            this.setEnabled(((JTextComponent) invoker).getSelectedText() != null);

            this.lastInvoker = (JTextComponent) invoker;
            return true;
        }

        this.lastInvoker = null;
        return false;
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
