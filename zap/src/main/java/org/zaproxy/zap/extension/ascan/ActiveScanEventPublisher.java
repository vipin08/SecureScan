package org.zaproxy.zap.extension.ascan;

import org.zaproxy.zap.ZAP;
import org.zaproxy.zap.model.ScanEventPublisher;
import org.zaproxy.zap.model.Target;
import org.zaproxy.zap.users.User;

public class ActiveScanEventPublisher extends ScanEventPublisher {

    private static ActiveScanEventPublisher publisher = null;

    @Override
    public String getPublisherName() {
        return ActiveScanEventPublisher.class.getCanonicalName();
    }

    public static synchronized ActiveScanEventPublisher getPublisher() {
        if (publisher == null) {
            publisher = new ActiveScanEventPublisher();
            ZAP.getEventBus().registerPublisher(publisher, getEvents());
        }
        return publisher;
    }

    public static void publishScanEvent(String event, int scanId) {
        ActiveScanEventPublisher publisher = getPublisher();
        publisher.publishScanEvent(publisher, event, scanId);
    }

    public static void publishScanEvent(String event, int scanId, Target target, User user) {
        ActiveScanEventPublisher publisher = getPublisher();
        publisher.publishScanEvent(publisher, event, scanId, target, user);
    }

    public static void publishScanProgressEvent(int scanId, int scanProgress) {
        ActiveScanEventPublisher publisher = getPublisher();
        publisher.publishScanProgressEvent(publisher, scanId, scanProgress);
    }
}
