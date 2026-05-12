package org.zaproxy.zap.model;

import org.zaproxy.zap.extension.httppanel.Message;

public interface MessageLocation extends Comparable<MessageLocation> {

    Class<? extends Message> getTargetMessageClass();

    String getDescription();

    String getValue();

    boolean overlaps(MessageLocation otherLocation);
}
