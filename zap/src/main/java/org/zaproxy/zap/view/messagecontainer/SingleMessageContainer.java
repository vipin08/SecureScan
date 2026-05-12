package org.zaproxy.zap.view.messagecontainer;

import org.zaproxy.zap.extension.httppanel.Message;

public interface SingleMessageContainer<T extends Message> extends MessageContainer<T> {

    T getMessage();
}
