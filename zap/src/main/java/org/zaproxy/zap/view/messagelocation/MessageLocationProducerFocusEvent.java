package org.zaproxy.zap.view.messagelocation;

import java.awt.event.FocusEvent;
import java.util.EventObject;

public class MessageLocationProducerFocusEvent extends EventObject {

    private static final long serialVersionUID = 2267507082811701439L;

    private final FocusEvent focusEvent;

    public MessageLocationProducerFocusEvent(MessageLocationProducer source, FocusEvent event) {
        super(source);
        this.focusEvent = event;
    }

    @Override
    public MessageLocationProducer getSource() {
        return (MessageLocationProducer) super.getSource();
    }

    public FocusEvent getFocusEvent() {
        return focusEvent;
    }
}
