package org.zaproxy.zap.extension.httppanel;

import java.util.Collections;
import java.util.Map;
import org.zaproxy.zap.eventBus.Event;

public interface Message {
    boolean isInScope();

    boolean isForceIntercept();

    default Map<String, String> toEventData() {
        return Collections.emptyMap();
    }

    default String getType() {
        return this.getClass().getCanonicalName();
    }
}
