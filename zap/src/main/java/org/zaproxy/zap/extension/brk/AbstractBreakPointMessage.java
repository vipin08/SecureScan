package org.zaproxy.zap.extension.brk;

public abstract class AbstractBreakPointMessage implements BreakpointMessageInterface {

    private boolean isEnabled = true;

    @Override
    public void setEnabled(boolean enabled) {
        this.isEnabled = enabled;
    }

    @Override
    public boolean isEnabled() {
        return isEnabled;
    }
}
