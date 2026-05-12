package org.zaproxy.zap.view.messagecontainer;

import java.util.List;
import org.zaproxy.zap.extension.httppanel.Message;

public interface MultipleMessagesContainer<T extends Message> extends SingleMessageContainer<T> {

    @Override
    T getMessage();

    int getNumberOfMessages();

    List<T> getMessages();
}
