package org.zaproxy.zap.extension.httppanel;

public interface DisplayedMessageChangedListener {

    void messageChanged(Message oldMessage, Message newMessage);
}
