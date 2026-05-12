package org.zaproxy.zap.view.messagelocation;

import org.zaproxy.zap.model.MessageLocation;

public interface MessageLocationProducer {

    Class<? extends MessageLocation> getMessageLocationClass();

    MessageLocation getSelection();

    void addFocusListener(MessageLocationProducerFocusListener focusListener);

    void removeFocusListener(MessageLocationProducerFocusListener focusListener);

    MessageLocationHighlightsManager create();
}
