package org.zaproxy.zap.view.popup;

import java.awt.Component;
import javax.swing.Action;
import javax.swing.Icon;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;

public class ExtensionPopupMenuItemMessageContainer extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 5123729066062943072L;

    public ExtensionPopupMenuItemMessageContainer() {
        super();
    }

    public ExtensionPopupMenuItemMessageContainer(String text) {
        super(text);
    }

    public ExtensionPopupMenuItemMessageContainer(String text, Icon icon) {
        super(text, icon);
    }

    public ExtensionPopupMenuItemMessageContainer(Action action) {
        super(action);
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        return false;
    }

    @Override
    public boolean isEnableForMessageContainer(MessageContainer<?> invoker) {
        return true;
    }
}
