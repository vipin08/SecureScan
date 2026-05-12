package org.zaproxy.zap.extension.httppanel.view.largerequest;

import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.httppanel.Message;

@Deprecated
public class LargeRequestUtil {

    public static final int DEFAULT_MIN_CONTENT_LENGTH = 100000;

    protected static int minContentLength = DEFAULT_MIN_CONTENT_LENGTH;

    public static int getMinContentLength() {
        return minContentLength;
    }

    public static void setMinContentLength(int aMinContentLength) {
        minContentLength = aMinContentLength;
    }

    public static void restoreDefaultMinContentLength() {
        minContentLength = DEFAULT_MIN_CONTENT_LENGTH;
    }

    public static boolean isLargeRequest(Message aMessage) {
        if (aMessage instanceof HttpMessage && minContentLength > 0) {
            HttpMessage httpMessage = (HttpMessage) aMessage;
            return httpMessage.getRequestBody().length() > minContentLength;
        }

        return false;
    }
}
