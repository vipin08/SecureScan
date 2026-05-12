package org.zaproxy.zap.view;

import java.awt.Component;
import java.awt.Container;

public class ComponentMaximiser {

    private final Container container;

    private Component containerChild;

    private Container parentMaximisedComponent;

    private Component maximisedComponent;

    public ComponentMaximiser(Container container) {
        if (container == null) {
            throw new IllegalArgumentException("Parameter container must not be null.");
        }
        this.container = container;
    }

    public void maximiseComponent(Component component) {
        if (component == null) {
            throw new IllegalArgumentException("Parameter component must not be null.");
        }

        if (maximisedComponent != null) {
            return;
        }

        maximisedComponent = component;
        parentMaximisedComponent = component.getParent();
        containerChild = container.getComponent(0);

        parentMaximisedComponent.remove(component);
        container.remove(containerChild);
        container.add(component);

        container.validate();
    }

    public void unmaximiseComponent() {
        if (maximisedComponent == null) {
            return;
        }

        container.remove(maximisedComponent);
        container.add(containerChild);
        parentMaximisedComponent.add(maximisedComponent);
        container.validate();

        containerChild = null;
        parentMaximisedComponent = null;
        maximisedComponent = null;
    }

    public boolean isComponentMaximised() {
        return maximisedComponent != null;
    }

    public Component getMaximisedComponent() {
        return maximisedComponent;
    }
}
