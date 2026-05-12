package org.zaproxy.zap.extension.brk;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.control.Control.Mode;
import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.utils.Stats;

public class BreakpointMessageHandler2 {

    private static final Logger LOGGER = LogManager.getLogger(BreakpointMessageHandler2.class);

    protected static final Object SEMAPHORE = new Object();

    protected final BreakpointManagementInterface breakMgmt;

    protected List<BreakpointMessageInterface> enabledBreakpoints;

    protected List<BreakpointMessageInterface> enabledIgnoreRules;

    private List<String> enabledKeyBreakpoints = new ArrayList<>();

    public List<String> getEnabledKeyBreakpoints() {
        return enabledKeyBreakpoints;
    }

    public void setEnabledKeyBreakpoints(List<String> enabledKeyBreakpoints) {
        this.enabledKeyBreakpoints = enabledKeyBreakpoints;
    }

    public BreakpointMessageHandler2(BreakpointManagementInterface aBreakPanel) {
        this.breakMgmt = aBreakPanel;
    }

    public void setEnabledBreakpoints(List<BreakpointMessageInterface> breakpoints) {
        this.enabledBreakpoints = breakpoints;
    }

    public void setEnabledIgnoreRules(List<BreakpointMessageInterface> IgnoreRules) {
        this.enabledIgnoreRules = IgnoreRules;
    }

    public boolean handleMessageReceivedFromClient(Message aMessage, boolean onlyIfInScope) {
        if (!isBreakpoint(aMessage, true, onlyIfInScope)) {
            return true;
        }

        breakMgmt.breakpointHit();
        Stats.incCounter(ExtensionBreak.BREAK_POINT_HIT_STATS);
        BreakEventPublisher.getPublisher().publishHitEvent(aMessage);

        synchronized (SEMAPHORE) {
            if (breakMgmt.isHoldMessage(aMessage)) {
                BreakEventPublisher.getPublisher().publishActiveEvent(aMessage);
                setBreakDisplay(aMessage, true);
                waitUntilContinue(aMessage, true);
                BreakEventPublisher.getPublisher().publishInactiveEvent(aMessage);
            }
        }
        breakMgmt.clearAndDisableRequest();
        return !breakMgmt.isToBeDropped();
    }

    public boolean handleMessageReceivedFromServer(Message aMessage, boolean onlyIfInScope) {
        if (!isBreakpoint(aMessage, false, onlyIfInScope)) {
            return true;
        }

        breakMgmt.breakpointHit();
        Stats.incCounter(ExtensionBreak.BREAK_POINT_HIT_STATS);
        BreakEventPublisher.getPublisher().publishHitEvent(aMessage);

        synchronized (SEMAPHORE) {
            if (breakMgmt.isHoldMessage(aMessage)) {
                BreakEventPublisher.getPublisher().publishActiveEvent(aMessage);
                setBreakDisplay(aMessage, false);
                waitUntilContinue(aMessage, false);
                BreakEventPublisher.getPublisher().publishInactiveEvent(aMessage);
            }
        }
        breakMgmt.clearAndDisableResponse();
        return !breakMgmt.isToBeDropped();
    }

    private void setBreakDisplay(final Message msg, boolean isRequest) {
        breakMgmt.setMessage(msg, isRequest);
        breakMgmt.breakpointDisplayed();
    }

    private void waitUntilContinue(Message aMessage, final boolean isRequest) {

        while (breakMgmt.isHoldMessage(aMessage)) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                LOGGER.warn(e.getMessage(), e);
            }
        }
        breakMgmt.saveMessage(isRequest);
    }

    public boolean isBreakpoint(Message aMessage, boolean isRequest, boolean onlyIfInScope) {
        if (aMessage.isForceIntercept()) {

            return true;
        }

        if (isSkipOnIgnoreRules(aMessage, isRequest, onlyIfInScope)) {
            return false;
        }

        if (onlyIfInScope && !aMessage.isInScope()) {
            return false;
        }

        if (isBreakOnAllRequests(aMessage, isRequest)) {

            return true;
        } else if (isBreakOnAllResponses(aMessage, isRequest)) {

            return true;
        } else if (isBreakOnStepping(aMessage, isRequest)) {

            return true;
        }

        return isBreakOnEnabledBreakpoint(aMessage, isRequest, onlyIfInScope);
    }

    protected boolean isBreakOnAllRequests(Message aMessage, boolean isRequest) {
        return isRequest && breakMgmt.isBreakRequest();
    }

    protected boolean isBreakOnAllResponses(Message aMessage, boolean isRequest) {
        return !isRequest && breakMgmt.isBreakResponse();
    }

    protected boolean isBreakOnStepping(Message aMessage, boolean isRequest) {
        return breakMgmt.isStepping();
    }

    protected boolean isBreakOnEnabledBreakpoint(
            Message aMessage, boolean isRequest, boolean onlyIfInScope) {
        if (enabledBreakpoints.isEmpty()) {

            return false;
        }

        synchronized (enabledBreakpoints) {
            Iterator<BreakpointMessageInterface> it = enabledBreakpoints.iterator();

            while (it.hasNext()) {
                BreakpointMessageInterface breakpoint = it.next();

                if (breakpoint.match(aMessage, isRequest, onlyIfInScope)) {
                    return true;
                }
            }
        }

        return false;
    }

    protected boolean isSkipOnIgnoreRules(
            Message aMessage, boolean isRequest, boolean onlyIfInScope) {
        if (enabledIgnoreRules == null || enabledIgnoreRules.isEmpty()) {

            return false;
        }

        synchronized (enabledIgnoreRules) {
            Iterator<BreakpointMessageInterface> it = enabledIgnoreRules.iterator();

            while (it.hasNext()) {
                BreakpointMessageInterface ignoreRule = it.next();

                if (ignoreRule.isEnabled()
                        && ignoreRule.match(aMessage, isRequest, onlyIfInScope)) {
                    return true;
                }
            }
        }

        return false;
    }
}
