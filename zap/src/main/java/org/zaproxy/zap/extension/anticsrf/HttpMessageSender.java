package org.zaproxy.zap.extension.anticsrf;

import java.io.IOException;
import org.parosproxy.paros.network.HttpMessage;

public interface HttpMessageSender {
    void sendAndReceive(HttpMessage message) throws IOException;
}
