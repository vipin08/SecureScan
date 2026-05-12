package org.zaproxy.zap.view.messagecontainer;

import java.awt.Component;
import org.zaproxy.zap.extension.httppanel.Message;

public interface MessageContainer<T extends Message> {

    Class<T> getMessageClass();

    String getName();

    Component getComponent();

    boolean isEmpty();
}
