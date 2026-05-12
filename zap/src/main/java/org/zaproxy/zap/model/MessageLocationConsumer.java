package org.zaproxy.zap.model;

public interface MessageLocationConsumer {

    boolean supports(MessageLocation location);

    boolean supports(Class<? extends MessageLocation> classLocation);
}
