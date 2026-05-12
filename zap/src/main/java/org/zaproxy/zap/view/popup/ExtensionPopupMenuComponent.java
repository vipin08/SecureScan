package org.zaproxy.zap.view.popup;

import java.awt.Component;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;

public interface ExtensionPopupMenuComponent {

    boolean isEnableForComponent(Component invoker);

    boolean isEnableForMessageContainer(MessageContainer<?> invoker);

    @Deprecated(since = "2.15.0")
    int getMenuIndex();

    @Deprecated(since = "2.15.0")
    boolean precedeWithSeparator();

    @Deprecated(since = "2.15.0")
    boolean succeedWithSeparator();

    boolean isSafe();

    void dismissed(ExtensionPopupMenuComponent selectedMenuComponent);

    default int getWeight() {
        return MenuWeights.MENU_DEFAULT_WEIGHT;
    }
}
