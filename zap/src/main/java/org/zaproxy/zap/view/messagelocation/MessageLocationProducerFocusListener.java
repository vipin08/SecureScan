package org.zaproxy.zap.view.messagelocation;

import java.util.EventListener;

public interface MessageLocationProducerFocusListener extends EventListener {

    void focusGained(MessageLocationProducerFocusEvent event);

    void focusLost(MessageLocationProducerFocusEvent event);
}
