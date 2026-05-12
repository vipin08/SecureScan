package org.parosproxy.paros.core.scanner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;

public class VariantUserDefined implements Variant {

    private static Map<String, int[][]> injectionPointMap = new HashMap<>();

    private int headerLength;
    private int bodyLength;

    private int[][] injectionPoints = null;

    private static final Logger LOGGER = LogManager.getLogger(VariantUserDefined.class);

    private static final String SHORT_NAME = "userdefined";

    @Override
    public String getShortName() {
        return SHORT_NAME;
    }

    public VariantUserDefined() {
        super();
    }

    public static void setInjectionPoints(String url, int[][] injectionPoints) {

        injectionPointMap.put(url, injectionPoints);
    }

    @Override
    public void setMessage(HttpMessage msg) {
        if (msg == null) {
            throw new IllegalArgumentException("Parameter message must not be null.");
        }
        headerLength = msg.getRequestHeader().toString().length();
        bodyLength = msg.getRequestBody().toString().length();
        String url = msg.getRequestHeader().getURI().toString();
        this.injectionPoints = injectionPointMap.get(url);
    }

    @Override
    public List<NameValuePair> getParamList() {
        List<NameValuePair> list = new ArrayList<>();
        if (this.injectionPoints != null) {
            for (int i = 0; i < this.injectionPoints.length; i++) {
                if (isInHeader(this.injectionPoints[i]) || isInBody(this.injectionPoints[i])) {
                    list.add(new NameValuePair(NameValuePair.TYPE_UNDEFINED, "", "", i));
                } else {
                    LOGGER.warn(
                            "Invalid injection point: {}",
                            java.util.Arrays.toString(this.injectionPoints[i]));
                }
            }
        }
        return list;
    }

    @Override
    public String setParameter(
            HttpMessage msg, NameValuePair originalPair, String param, String value) {
        int[] injPoint = this.injectionPoints[originalPair.getPosition()];
        if (isInHeader(injPoint)) {
            String header = msg.getRequestHeader().toString();
            StringBuilder sb = new StringBuilder(header.length());
            sb.append(header.substring(0, injPoint[0]));
            sb.append(value);
            sb.append(header.substring(injPoint[1]));
            try {
                msg.getRequestHeader().setMessage(sb.toString());
            } catch (HttpMalformedHeaderException e) {
                LOGGER.error(e.getMessage(), e);
            }
        } else {
            String body = msg.getRequestBody().toString();
            StringBuilder sb = new StringBuilder(body.length());
            sb.append(body.substring(0, injPoint[0] - headerLength));
            sb.append(value);
            sb.append(body.substring(injPoint[1] - headerLength));
            msg.getRequestBody().setBody(sb.toString());
        }
        return "value";
    }

    @Override
    public String setEscapedParameter(
            HttpMessage msg, NameValuePair originalPair, String param, String value) {
        return this.setParameter(msg, originalPair, param, value);
    }

    private boolean isInHeader(int[] injPoint) {
        return injPoint[0] <= headerLength && injPoint[1] <= headerLength;
    }

    private boolean isInBody(int[] injPoint) {
        return injPoint[0] > headerLength
                && injPoint[1] > headerLength
                && injPoint[0] - headerLength <= bodyLength
                && injPoint[1] - headerLength <= bodyLength;
    }
}
