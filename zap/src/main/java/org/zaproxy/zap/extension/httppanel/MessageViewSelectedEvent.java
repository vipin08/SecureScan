package org.zaproxy.zap.extension.httppanel;

import java.util.EventObject;
import org.zaproxy.zap.extension.httppanel.view.HttpPanelView;

@SuppressWarnings("serial")
public class MessageViewSelectedEvent extends EventObject {

    private static final long serialVersionUID = 6491765319312775225L;

    private final HttpPanelView previousView;
    private final HttpPanelView currentView;

    public MessageViewSelectedEvent(
            Object source, HttpPanelView previousView, HttpPanelView currentView) {
        super(source);

        this.previousView = previousView;
        this.currentView = currentView;
    }

    public HttpPanelView getPreviousView() {
        return previousView;
    }

    public HttpPanelView getCurrentView() {
        return currentView;
    }
}
