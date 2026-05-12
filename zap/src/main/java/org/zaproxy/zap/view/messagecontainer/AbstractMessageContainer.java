package org.zaproxy.zap.view.messagecontainer;

import java.awt.Component;
import org.zaproxy.zap.extension.httppanel.Message;

public abstract class AbstractMessageContainer<T extends Message> implements MessageContainer<T> {

    private final String name;

    private final Component component;

    public AbstractMessageContainer(String name, Component component) {
        super();
        if (name == null) {
            throw new IllegalArgumentException("Parameter name must not be null.");
        }

        if (component == null) {
            throw new IllegalArgumentException("Parameter component must not be null.");
        }

        this.name = name;
        this.component = component;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Component getComponent() {
        return component;
    }
}
