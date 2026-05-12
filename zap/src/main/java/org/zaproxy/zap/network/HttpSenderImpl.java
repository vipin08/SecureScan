package org.zaproxy.zap.network;

import java.io.IOException;
import java.nio.file.Path;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpSender;

public interface HttpSenderImpl<T extends HttpSenderContext> {

    boolean isGlobalStateEnabled();

    void addListener(HttpSenderListener listener);

    void removeListener(HttpSenderListener listener);

    T createContext(HttpSender parent, int initiator);

    default T getContext(HttpSender httpSender) {
        return null;
    }

    default void sendAndReceive(T ctx, HttpRequestConfig config, HttpMessage msg, Path file)
            throws IOException {}

    default void sendAndReceive(
            HttpSender parent, HttpRequestConfig config, HttpMessage msg, Path file)
            throws IOException {}

    default Object saveState() {
        return null;
    }

    default void restoreState(Object implState) {}
}
