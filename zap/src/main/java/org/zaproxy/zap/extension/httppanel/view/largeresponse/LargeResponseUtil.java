package org.zaproxy.zap.extension.httppanel.view.largeresponse;

import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.httppanel.Message;

@Deprecated
public class LargeResponseUtil {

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

    public static boolean isLargeResponse(Message aMessage) {
        if (aMessage instanceof HttpMessage) {
            HttpMessage httpMessage = (HttpMessage) aMessage;
            if (minContentLength <= 0) {
                return false;
            }

            return httpMessage.getResponseBody().length() > minContentLength;
        }

        return false;
    }
}
