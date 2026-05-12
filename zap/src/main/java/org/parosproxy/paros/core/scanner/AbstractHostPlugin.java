package org.parosproxy.paros.core.scanner;

public abstract class AbstractHostPlugin extends AbstractPlugin {

    @Override
    public void notifyPluginCompleted(HostProcess parent) {
        parent.pluginCompleted(this);
    }
}
