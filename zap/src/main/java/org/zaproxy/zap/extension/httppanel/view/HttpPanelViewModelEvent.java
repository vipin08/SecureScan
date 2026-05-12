package org.zaproxy.zap.extension.httppanel.view;

import java.util.EventObject;

public class HttpPanelViewModelEvent extends EventObject {

    private static final long serialVersionUID = 8346389985762067349L;

    public HttpPanelViewModelEvent(HttpPanelViewModel source) {
        super(source);
    }
}
