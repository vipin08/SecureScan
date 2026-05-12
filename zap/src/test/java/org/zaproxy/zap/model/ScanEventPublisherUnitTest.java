package org.zaproxy.zap.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.ZAP;
import org.zaproxy.zap.eventBus.Event;
import org.zaproxy.zap.eventBus.EventConsumer;
import org.zaproxy.zap.users.User;

class ScanEventPublisherUnitTest {

    private ScanEventPublisher pub;
    private TestConsumer sub;

    @BeforeEach
    void setUp() throws Exception {
        pub = new ScanEventPublisher() {};
        sub = new TestConsumer();
        ZAP.getEventBus().registerPublisher(pub, ScanEventPublisher.getEvents());
        ZAP.getEventBus().registerConsumer(sub, ScanEventPublisher.class.getCanonicalName());
    }

    @AfterEach
    void cleanUp() throws Exception {
        ZAP.getEventBus().unregisterPublisher(pub);
        ZAP.getEventBus().unregisterConsumer(sub);
    }

    @Test
    void shouldGetPublisherName() {

        String name = pub.getPublisherName();

        assertThat(name, is("org.zaproxy.zap.model.ScanEventPublisher"));
    }

    void assertIsBasicEvent(String event, Target target) {
        List<Event> events = sub.getEvents();
        assertThat(events.size(), is(1));
        assertThat(events.get(0).getEventType(), is(event));
        assertThat(events.get(0).getPublisher(), is(pub));
        assertThat(events.get(0).getTarget(), is(target));
        Map<String, String> params = events.get(0).getParameters();
        assertThat(params.size(), is(1));
        assertThat(params.get(ScanEventPublisher.SCAN_ID), is("1"));
    }

    @Test
    void shouldPublishBasicScanEvent() {

        String event = ScanEventPublisher.SCAN_STARTED_EVENT;

        pub.publishScanEvent(pub, event, 1);

        assertIsBasicEvent(event, null);
    }

    @Test
    void shouldPublishBasicScanEventWithNullTargetAndUser() {

        String event = ScanEventPublisher.SCAN_STARTED_EVENT;
        Target target = null;

        pub.publishScanEvent(pub, event, 1, target, null);

        assertIsBasicEvent(event, target);
    }

    @Test
    void shouldPublishBasicScanEventWithNullUrlAndUser() {

        String event = ScanEventPublisher.SCAN_STARTED_EVENT;
        String url = null;
        User user = null;

        pub.publishScanEvent(pub, event, 1, url, user);

        assertIsBasicEvent(event, null);
    }

    @Test
    void shouldFailWithNullMap() {

        String event = ScanEventPublisher.SCAN_STARTED_EVENT;

        assertThrows(
                NullPointerException.class,
                () -> pub.publishScanEvent(pub, event, 1, null, null, null));
    }

    @Test
    void shouldPublishBasicScanEventWithTarget() {

        String event = ScanEventPublisher.SCAN_PAUSED_EVENT;
        Target target = new Target();

        pub.publishScanEvent(pub, event, 1, target, null);

        assertIsBasicEvent(event, target);
    }

    @Test
    void shouldPublishBasicScanEventWithUser() {

        String event = ScanEventPublisher.SCAN_PAUSED_EVENT;
        User user = new User(0, "test", 1);
        Target target = null;

        pub.publishScanEvent(pub, event, 2, target, user);
        List<Event> events = sub.getEvents();

        assertThat(events.size(), is(1));
        assertThat(events.get(0).getEventType(), is(event));
        assertThat(events.get(0).getPublisher(), is(pub));
        assertThat(events.get(0).getTarget(), is(nullValue()));
        Map<String, String> params = events.get(0).getParameters();
        assertThat(params.size(), is(3));
        assertThat(params.get(ScanEventPublisher.SCAN_ID), is("2"));
        assertThat(params.get(ScanEventPublisher.USER_ID), is("1"));
        assertThat(params.get(ScanEventPublisher.USER_NAME), is("test"));
    }

    @Test
    void shouldPublishBasicScanEventWithUrl() {

        String event = ScanEventPublisher.SCAN_PAUSED_EVENT;

        pub.publishScanEvent(pub, event, 2, "https:
        List<Event> events = sub.getEvents();

        assertThat(events.size(), is(1));
        assertThat(events.get(0).getEventType(), is(event));
        assertThat(events.get(0).getPublisher(), is(pub));
        assertThat(events.get(0).getTarget(), is(nullValue()));
        Map<String, String> params = events.get(0).getParameters();
        assertThat(params.size(), is(2));
        assertThat(params.get(ScanEventPublisher.SCAN_ID), is("2"));
        assertThat(params.get(ScanEventPublisher.TARGET_URL), is("https:
    }

    @Test
    void shouldPublishScanProgressEvent() {

        pub.publishScanProgressEvent(pub, 2, 57);
        List<Event> events = sub.getEvents();

        assertThat(events.size(), is(1));
        assertThat(events.get(0).getEventType(), is(ScanEventPublisher.SCAN_PROGRESS_EVENT));
        assertThat(events.get(0).getPublisher(), is(pub));
        assertThat(events.get(0).getTarget(), is(nullValue()));
        Map<String, String> params = events.get(0).getParameters();
        assertThat(params.size(), is(2));
        assertThat(params.get(ScanEventPublisher.SCAN_ID), is("2"));
        assertThat(params.get(ScanEventPublisher.SCAN_PROGRESS), is("57"));
    }

    private class TestConsumer implements EventConsumer {

        private List<Event> events = new ArrayList<>();

        @Override
        public void eventReceived(Event event) {
            events.add(event);
        }

        public List<Event> getEvents() {
            return events;
        }
    }
}
