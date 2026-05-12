package org.zaproxy.zap.view.panelsearch;

public abstract class ComponentWithTitle {
    public abstract Object getComponent();

    public abstract void setTitle(String title);

    public abstract String getTitle();
}
