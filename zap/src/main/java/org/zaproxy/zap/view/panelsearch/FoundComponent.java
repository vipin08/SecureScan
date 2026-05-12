package org.zaproxy.zap.view.panelsearch;

import java.util.ArrayList;
import java.util.List;

public class FoundComponent {
    private final Object component;
    private final List<Object> parents;

    public FoundComponent(Object component) {
        this.component = component;
        this.parents = new ArrayList<>();
    }

    public Object getComponent() {
        return component;
    }

    public <T> T getComponentCasted() {
        return Generic.uncheckedCast(component);
    }

    public void addParent(Object parent) {
        parents.add(parent);
    }

    public List<Object> getParents() {
        return new ArrayList<>(parents);
    }

    public <T> T getParentAsCasted(int index) {
        return Generic.uncheckedCast(parents.get(index));
    }
}
