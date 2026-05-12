package org.zaproxy.zap.extension.brk;

import org.parosproxy.paros.control.Control.Mode;
import org.zaproxy.zap.extension.httppanel.Message;

public interface BreakpointManagementInterface {

    boolean isBreakRequest();

    boolean isBreakResponse();

    boolean isBreakAll();

    void breakpointHit();

    boolean isHoldMessage(Message aMessage);

    boolean isStepping();

    boolean isToBeDropped();

    Message getMessage();

    void setMessage(Message aMessage, boolean isRequest);

    boolean isRequest();

    void saveMessage(boolean isRequest);

    void clearAndDisableRequest();

    void clearAndDisableResponse();

    void init();

    void reset();

    void sessionModeChanged(Mode mode);

    void setBreakAllRequests(boolean brk);

    void setBreakAllResponses(boolean brk);

    void setBreakAll(boolean brk);

    void step();

    void cont();

    void drop();

    void breakpointDisplayed();
}
