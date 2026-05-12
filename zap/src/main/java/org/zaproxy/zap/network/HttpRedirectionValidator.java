package org.zaproxy.zap.network;

import org.apache.commons.httpclient.URI;
import org.parosproxy.paros.network.HttpMessage;

@FunctionalInterface
public interface HttpRedirectionValidator {

    boolean isValid(URI redirection);

    default void notifyMessageReceived(HttpMessage message) {}
}
