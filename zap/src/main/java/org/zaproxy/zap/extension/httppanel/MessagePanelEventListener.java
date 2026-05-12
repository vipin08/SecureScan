package org.zaproxy.zap.extension.httppanel;

import java.util.EventListener;

public interface MessagePanelEventListener extends EventListener {

    void componentChanged(ComponentChangedEvent event);

    void viewSelected(MessageViewSelectedEvent event);
}
