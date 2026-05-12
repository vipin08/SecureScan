package org.zaproxy.zap.view.messagelocation;

import java.util.EventListener;

public interface HighlightChangedListener<T> extends EventListener {

    void highlightChanged(HighlightChangedEvent<T> event);
}
