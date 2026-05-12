package org.zaproxy.zap.extension.httppanel;

import java.util.EventObject;
import org.zaproxy.zap.extension.httppanel.component.HttpPanelComponentInterface;

@SuppressWarnings("serial")
public class ComponentChangedEvent extends EventObject {

    private static final long serialVersionUID = 4097248911533000241L;

    private final HttpPanelComponentInterface oldComponent;
    private final HttpPanelComponentInterface newComponent;

    public ComponentChangedEvent(
            Object source,
            HttpPanelComponentInterface oldComponent,
            HttpPanelComponentInterface newComponent) {
        super(source);

        this.oldComponent = oldComponent;
        this.newComponent = newComponent;
    }

    public HttpPanelComponentInterface getOldComponent() {
        return oldComponent;
    }

    public HttpPanelComponentInterface getNewComponent() {
        return newComponent;
    }
}
