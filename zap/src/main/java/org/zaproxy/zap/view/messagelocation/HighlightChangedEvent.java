package org.zaproxy.zap.view.messagelocation;

import java.util.EventObject;

@SuppressWarnings("serial")
public class HighlightChangedEvent<T> extends EventObject {

    private static final long serialVersionUID = 2706344550718757343L;

    private final T entry;
    private final MessageLocationHighlight highlightReference;

    public HighlightChangedEvent(
            Object source, T entry, MessageLocationHighlight highlightReference) {
        super(source);

        this.entry = entry;
        this.highlightReference = highlightReference;
    }

    public T getEntry() {
        return entry;
    }

    public MessageLocationHighlight getHighlightReference() {
        return highlightReference;
    }
}
