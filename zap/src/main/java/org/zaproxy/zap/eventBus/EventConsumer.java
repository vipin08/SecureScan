package org.zaproxy.zap.eventBus;

public interface EventConsumer {

    void eventReceived(Event event);
}
