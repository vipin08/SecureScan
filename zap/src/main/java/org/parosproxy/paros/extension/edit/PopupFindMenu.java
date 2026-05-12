package org.parosproxy.paros.extension.edit;

import java.awt.Component;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.zaproxy.zap.view.popup.MenuWeights;

public class PopupFindMenu extends ExtensionPopupMenuItem {
    private static final long serialVersionUID = 1L;
    private JTextComponent lastInvoker = null;

    public JTextComponent getLastInvoker() {
        return lastInvoker;
    }

    public PopupFindMenu() {
        super();
        initialize();
    }

    private void initialize() {
        this.setText(Constant.messages.getString("edit.find.popup")); 
        this.setAccelerator(ExtensionEdit.getFindDefaultKeyStroke());
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (invoker instanceof JTextComponent) {
            setLastInvoker((JTextComponent) invoker);
            return true;
        } else {
            setLastInvoker(null);
            return false;
        }
    }

    @Deprecated
    public JFrame getParentFrame() {
        if (lastInvoker != null) {
            return (JFrame) SwingUtilities.getAncestorOfClass(JFrame.class, lastInvoker);
        }
        return null;
    }

    @Deprecated
    public void setParentFrame(JFrame parentFrame) {}

    public void setLastInvoker(JTextComponent lastInvoker) {
        this.lastInvoker = lastInvoker;
    }

    @Override
    public int getWeight() {
        return MenuWeights.MENU_FIND_WEIGHT;
    }
}
