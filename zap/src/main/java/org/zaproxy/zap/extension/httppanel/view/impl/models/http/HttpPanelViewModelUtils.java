package org.zaproxy.zap.extension.httppanel.view.impl.models.http;

import org.parosproxy.paros.network.HttpMessage;

public final class HttpPanelViewModelUtils {

    private HttpPanelViewModelUtils() {}

    public static void updateRequestContentLength(HttpMessage message) {
        message.getRequestHeader().setContentLength(message.getRequestBody().length());
    }

    public static void updateResponseContentLength(HttpMessage message) {
        message.getResponseHeader().setContentLength(message.getResponseBody().length());
    }

    public static int findHeaderLimit(byte[] data) {
        boolean lastIsCrLf = false;
        boolean lastIsCr = false;
        boolean lastIsLf = false;

        for (int i = 0; i < data.length; ++i) {
            if (!lastIsCr && data[i] == '\r') {
                lastIsCr = true;
                lastIsLf = false;
            } else if (!lastIsLf && data[i] == '\n') {
                if (lastIsCrLf) {
                    return i + 1;
                }

                lastIsCrLf = true;
                lastIsCr = false;
                lastIsLf = true;
            } else {
                lastIsCr = false;
                lastIsLf = false;
                lastIsCrLf = false;
            }
        }

        return -1;
    }
}
