package org.zaproxy.zap.view.popup;

import java.awt.Component;
import org.zaproxy.zap.extension.ExtensionPopupMenu;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;

public class ExtensionPopupMenuMessageContainer extends ExtensionPopupMenu {

    private static final long serialVersionUID = 1321249475392775487L;

    public ExtensionPopupMenuMessageContainer() {
        super();
    }

    public ExtensionPopupMenuMessageContainer(String label) {
        super(label);
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        return false;
    }

    @Override
    public boolean isEnableForMessageContainer(MessageContainer<?> invoker) {
        return processExtensionPopupChildren(PopupMenuUtils.getPopupMenuInvokerWrapper(invoker));
    }
}
