package org.zaproxy.zap.eventBus;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SimpleEventBusUnitTest {

    SimpleEventBus seb;

    @BeforeEach
    void setUp() throws Exception {
        seb = new SimpleEventBus();
    }

    @Test
    void consumerOfAllEventsShouldReceiveThem() {

        TestEventPublisher pub = new TestEventPublisher("Pub1");
        TestEventConsumer cons = new TestEventConsumer();
        Event event1 = new Event(pub, "Event1", null);
        Event event2 = new Event(pub, "Event2", null);
        Event event3 = new Event(pub, "Event3", null);

        seb.registerPublisher(pub, new String[] {"Event1", "Event2", "Event3"});
        seb.registerConsumer(cons, "Pub1");
        seb.publishSyncEvent(pub, event1);
        seb.publishSyncEvent(pub, event2);
        seb.publishSyncEvent(pub, event3);

        assertTrue(cons.getEvents().contains(event1));
        assertTrue(cons.getEvents().contains(event2));
        assertTrue(cons.getEvents().contains(event3));
    }

    @Test
    void consumerOfSomeEventsShouldReceiveJustThem() {

        TestEventPublisher pub = new TestEventPublisher("Pub1");
        TestEventConsumer cons = new TestEventConsumer();
        Event event1 = new Event(pub, "Event1", null);
        Event event2 = new Event(pub, "Event2", null);
        Event event3 = new Event(pub, "Event3", null);

        seb.registerPublisher(pub, new String[] {"Event1", "Event2", "Event3"});
        seb.registerConsumer(cons, "Pub1", new String[] {"Event1", "Event2"});
        seb.publishSyncEvent(pub, event1);
        seb.publishSyncEvent(pub, event2);
        seb.publishSyncEvent(pub, event3);

        assertTrue(cons.getEvents().contains(event1));
        assertTrue(cons.getEvents().contains(event2));
        assertFalse(cons.getEvents().contains(event3));
    }

    @Test
    void consumerShouldNotReceiveEventsForOtherPublishers() {

        TestEventPublisher pub1 = new TestEventPublisher("Pub1");
        TestEventPublisher pub2 = new TestEventPublisher("Pub2");
        TestEventConsumer cons = new TestEventConsumer();
        Event eventp1e1 = new Event(pub1, "Event1", null);
        Event eventp1e2 = new Event(pub1, "Event2", null);
        Event eventp1e3 = new Event(pub1, "Event3", null);
        Event eventp2e1 = new Event(pub2, "Event1", null);
        Event eventp2e2 = new Event(pub2, "Event2", null);
        Event eventp2e3 = new Event(pub2, "Event3", null);

        seb.registerPublisher(pub1, new String[] {"Event1", "Event2", "Event3"});
        seb.registerPublisher(pub2, new String[] {"Event1", "Event2", "Event3"});
        seb.registerConsumer(cons, "Pub1");
        seb.publishSyncEvent(pub1, eventp1e1);
        seb.publishSyncEvent(pub1, eventp1e2);
        seb.publishSyncEvent(pub1, eventp1e3);
        seb.publishSyncEvent(pub2, eventp2e1);
        seb.publishSyncEvent(pub2, eventp2e2);
        seb.publishSyncEvent(pub2, eventp2e3);

        assertTrue(cons.getEvents().contains(eventp1e1));
        assertTrue(cons.getEvents().contains(eventp1e2));
        assertTrue(cons.getEvents().contains(eventp1e3));
        assertFalse(cons.getEvents().contains(eventp2e1));
        assertFalse(cons.getEvents().contains(eventp2e2));
        assertFalse(cons.getEvents().contains(eventp2e3));
    }

    @Test
    void consumerShouldNotReceiveEventsAfterDisconnectingFromPublisher() {

        TestEventPublisher pub = new TestEventPublisher("Pub1");
        TestEventConsumer cons = new TestEventConsumer();
        Event event1 = new Event(pub, "Event1", null);
        Event event2 = new Event(pub, "Event2", null);
        Event event3 = new Event(pub, "Event3", null);

        seb.registerPublisher(pub, new String[] {"Event1", "Event2", "Event3"});
        seb.registerConsumer(cons, "Pub1");
        seb.publishSyncEvent(pub, event1);
        seb.publishSyncEvent(pub, event2);
        seb.unregisterConsumer(cons, "Pub1");
        seb.publishSyncEvent(pub, event3);

        assertTrue(cons.getEvents().contains(event1));
        assertTrue(cons.getEvents().contains(event2));
        assertFalse(cons.getEvents().contains(event3));
    }

    @Test
    void consumerShouldNotReceiveEventsAfterDisconnectingFromAllPublishers() {

        TestEventPublisher pub1 = new TestEventPublisher("Pub1");
        TestEventPublisher pub2 = new TestEventPublisher("Pub2");
        TestEventPublisher pub3 = new TestEventPublisher("Pub3");
        TestEventConsumer cons = new TestEventConsumer();
        Event eventp1e1 = new Event(pub1, "Event1", null);
        Event eventp1e2 = new Event(pub1, "Event2", null);
        Event eventp1e3 = new Event(pub1, "Event3", null);
        Event eventp2e1 = new Event(pub2, "Event1", null);
        Event eventp2e2 = new Event(pub2, "Event2", null);
        Event eventp2e3 = new Event(pub2, "Event3", null);
        Event eventp3e3 = new Event(pub3, "Event3", null);

        seb.registerPublisher(pub1, new String[] {"Event1", "Event2", "Event3"});
        seb.registerPublisher(pub2, new String[] {"Event1", "Event2", "Event3"});
        seb.registerPublisher(pub3, new String[] {"Event3"});
        seb.registerConsumer(cons, "Pub1");
        seb.registerConsumer(cons, "Pub2");
        seb.publishSyncEvent(pub1, eventp1e1);
        seb.publishSyncEvent(pub1, eventp1e2);
        seb.publishSyncEvent(pub2, eventp2e1);
        seb.publishSyncEvent(pub2, eventp2e2);
        seb.unregisterConsumer(cons);
        seb.publishSyncEvent(pub1, eventp1e3);
        seb.publishSyncEvent(pub2, eventp2e3);
        seb.publishSyncEvent(pub3, eventp3e3);

        assertTrue(cons.getEvents().contains(eventp1e1));
        assertTrue(cons.getEvents().contains(eventp1e2));
        assertTrue(cons.getEvents().contains(eventp2e1));
        assertTrue(cons.getEvents().contains(eventp2e2));
        assertFalse(cons.getEvents().contains(eventp1e3));
        assertFalse(cons.getEvents().contains(eventp2e3));
        assertFalse(cons.getEvents().contains(eventp3e3));
    }

    @Test
    void consumersShouldReceiveEventsEvenIfRegisteredBeforePublisher() {

        TestEventConsumer consumer1 = new TestEventConsumer();
        TestEventConsumer consumer2 = new TestEventConsumer();
        seb.registerConsumer(consumer1, "publisher");
        seb.registerConsumer(consumer2, "publisher");
        TestEventPublisher publisher = new TestEventPublisher("publisher");
        Event event = new Event(publisher, "event", null);

        seb.registerPublisher(publisher, new String[] {"event"});
        seb.publishSyncEvent(publisher, event);

        assertThat(consumer1.getEvents(), contains(event));
        assertThat(consumer2.getEvents(), contains(event));
    }

    @Test
    void consumerShouldBeAbleToRemoveItselfDuringEventConsumption() {

        TestEventPublisher publisher = new TestEventPublisher("publisher");
        TestEventConsumer consumer1 =
                new TestEventConsumer() {

                    @Override
                    public void eventReceived(Event event) {
                        super.eventReceived(event);
                        seb.unregisterConsumer(this);
                    }
                };
        TestEventConsumer consumer2 = new TestEventConsumer();
        seb.registerPublisher(publisher, new String[] {"event"});
        seb.registerConsumer(consumer1, "publisher");
        seb.registerConsumer(consumer2, "publisher");
        Event event1 = new Event(publisher, "event", null);
        Event event2 = new Event(publisher, "event", null);

        seb.publishSyncEvent(publisher, event1);
        seb.publishSyncEvent(publisher, event2);

        assertThat(consumer1.getEvents(), contains(event1));
        assertThat(consumer2.getEvents(), contains(event1, event2));
    }

    @Test
    void shouldReportEventPublishersAndEvents() {

        TestEventPublisher publisher1 = new TestEventPublisher("publisher-1");
        seb.registerPublisher(publisher1, new String[] {"event-p1-1", "event-p1-2", "event-p1-3"});
        TestEventPublisher publisher2 = new TestEventPublisher("publisher-2");
        seb.registerPublisher(publisher2, new String[] {"event-p2-1", "event-p2-2"});

        Set<String> pubNames = seb.getPublisherNames();
        Set<String> p1Events = seb.getEventTypesForPublisher("publisher-1");
        Set<String> p2Events = seb.getEventTypesForPublisher("publisher-2");
        Set<String> p3Events = seb.getEventTypesForPublisher("publisher-3");

        assertThat(pubNames, contains("publisher-2", "publisher-1"));
        assertThat(p1Events, contains("event-p1-1", "event-p1-2", "event-p1-3"));
        assertThat(p2Events, contains("event-p2-1", "event-p2-2"));
        assertThat(p3Events, hasSize(0));
    }

    @Test
    void shouldReportCurrentEventPublishersAndEvents() {

        TestEventPublisher publisher1 = new TestEventPublisher("publisher-1");
        seb.registerPublisher(publisher1, new String[] {"event-p1-1", "event-p1-2", "event-p1-3"});
        TestEventPublisher publisher2 = new TestEventPublisher("publisher-2");
        seb.registerPublisher(publisher2, new String[] {"event-p2-1", "event-p2-2"});
        seb.unregisterPublisher(publisher1);

        Set<String> pubNames = seb.getPublisherNames();
        Set<String> p1Events = seb.getEventTypesForPublisher("publisher-1");
        Set<String> p2Events = seb.getEventTypesForPublisher("publisher-2");
        Set<String> p3Events = seb.getEventTypesForPublisher("publisher-3");

        assertThat(pubNames, contains("publisher-2"));
        assertThat(p2Events, contains("event-p2-1", "event-p2-2"));
        assertThat(p1Events, hasSize(0));
        assertThat(p3Events, hasSize(0));
    }

    private class TestEventConsumer implements EventConsumer {

        private List<Event> events = new ArrayList<>();

        @Override
        public void eventReceived(Event event) {
            this.events.add(event);
        }

        List<Event> getEvents() {
            return events;
        }
    }

    private class TestEventPublisher implements EventPublisher {

        private String name;

        TestEventPublisher(String name) {
            this.name = name;
        }

        @Override
        public String getPublisherName() {
            return this.name;
        }
    }
}
