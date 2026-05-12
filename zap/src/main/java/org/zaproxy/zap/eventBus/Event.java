package org.zaproxy.zap.eventBus;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import org.zaproxy.zap.model.Target;

public class Event {

    private EventPublisher publisher;
    private String eventType;
    private Target target;
    private Map<String, String> parameters;

    public Event(EventPublisher publisher, String eventType, Target target) {
        this(publisher, eventType, target, Collections.emptyMap());
    }

    public Event(
            EventPublisher publisher,
            String eventType,
            Target target,
            Map<String, String> parameters) {
        super();
        this.publisher = publisher;
        this.eventType = eventType;
        this.target = target;
        this.parameters = Objects.requireNonNull(parameters);
    }

    public EventPublisher getPublisher() {
        return publisher;
    }

    public String getEventType() {
        return eventType;
    }

    public Target getTarget() {
        return target;
    }

    public Map<String, String> getParameters() {
        return parameters;
    }

    public void setPublisher(EventPublisher publisher) {
        this.publisher = publisher;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public void setTarget(Target target) {
        this.target = target;
    }

    public void setParameters(Map<String, String> parameters) {
        this.parameters = Objects.requireNonNull(parameters);
    }
}
