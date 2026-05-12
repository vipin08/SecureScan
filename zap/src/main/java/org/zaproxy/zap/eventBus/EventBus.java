package org.zaproxy.zap.eventBus;

import java.util.Set;

public interface EventBus {

    void registerPublisher(EventPublisher publisher, String... eventTypes);

    void unregisterPublisher(EventPublisher publisher);

    void registerConsumer(EventConsumer consumer, String publisherName);

    void registerConsumer(EventConsumer consumer, String publisherName, String... eventTypes);

    void unregisterConsumer(EventConsumer consumer);

    void unregisterConsumer(EventConsumer consumer, String publisherName);

    void publishSyncEvent(EventPublisher publisher, Event event);

    Set<String> getPublisherNames();

    Set<String> getEventTypesForPublisher(String publisherName);
}
