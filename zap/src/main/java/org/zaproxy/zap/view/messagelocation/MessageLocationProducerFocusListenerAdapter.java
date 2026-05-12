package org.zaproxy.zap.view.messagelocation;

import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.ArrayList;
import java.util.List;

public class MessageLocationProducerFocusListenerAdapter implements FocusListener {

    private final List<MessageLocationProducerFocusListener> focusListeners;
    private final MessageLocationProducer source;

    public MessageLocationProducerFocusListenerAdapter(MessageLocationProducer source) {
        this.source = source;
        focusListeners = new ArrayList<>(5);
    }

    public boolean hasFocusListeners() {
        return !focusListeners.isEmpty();
    }

    public void addFocusListener(MessageLocationProducerFocusListener focusListener) {
        focusListeners.add(focusListener);
    }

    public void removeFocusListener(MessageLocationProducerFocusListener focusListener) {
        focusListeners.remove(focusListener);
    }

    @Override
    public void focusGained(FocusEvent e) {
        if (focusListeners.isEmpty()) {
            return;
        }

        MessageLocationProducerFocusEvent event = new MessageLocationProducerFocusEvent(source, e);
        for (MessageLocationProducerFocusListener focusListener : focusListeners) {
            focusListener.focusGained(event);
        }
    }

    @Override
    public void focusLost(FocusEvent e) {
        if (focusListeners.isEmpty()) {
            return;
        }

        MessageLocationProducerFocusEvent event = new MessageLocationProducerFocusEvent(source, e);
        for (MessageLocationProducerFocusListener focusListener : focusListeners) {
            focusListener.focusLost(event);
        }
    }
}
