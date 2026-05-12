package org.zaproxy.zap.extension.brk;

import org.zaproxy.zap.extension.httppanel.Message;

public interface BreakpointsUiManagerInterface {

    Class<? extends Message> getMessageClass();

    Class<? extends BreakpointMessageInterface> getBreakpointClass();

    String getType();

    void handleAddBreakpoint(Message aMessage);

    void handleEditBreakpoint(BreakpointMessageInterface breakpoint);

    void handleRemoveBreakpoint(BreakpointMessageInterface breakpoint);

    void reset();
}
