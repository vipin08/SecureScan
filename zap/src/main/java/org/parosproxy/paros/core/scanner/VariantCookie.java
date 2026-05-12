package org.parosproxy.paros.core.scanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMessage;

public class VariantCookie implements Variant {

    private List<NameValuePair> params = Collections.emptyList();

    private boolean encodeCookieValues;

    private static final String SHORT_NAME = "cookie";

    public VariantCookie() {}

    public VariantCookie(boolean encodeCookieValues) {
        this.encodeCookieValues = encodeCookieValues;
    }

    @Override
    public String getShortName() {
        return SHORT_NAME;
    }

    @Override
    public void setMessage(HttpMessage message) {
        if (message == null) {
            throw new IllegalArgumentException("Parameter message must not be null.");
        }

        List<String> cookieLines = message.getRequestHeader().getHeaderValues(HttpHeader.COOKIE);
        if (cookieLines.isEmpty()) {
            params = Collections.emptyList();
            return;
        }

        ArrayList<NameValuePair> extractedParameters = new ArrayList<>();
        for (String cookieLine : cookieLines) {
            if (cookieLine.trim().isEmpty()) {
                continue;
            }

            String[] cookieArray = cookieLine.split("; ?");
            for (String cookie : cookieArray) {
                String[] nameValuePair = cookie.split("=", 2);
                boolean hasNameValuePair = nameValuePair.length == 2;
                String name = hasNameValuePair ? nameValuePair[0] : null;
                String value =
                        getUnescapedValue(!hasNameValuePair ? nameValuePair[0] : nameValuePair[1]);
                extractedParameters.add(
                        new NameValuePair(
                                NameValuePair.TYPE_COOKIE,
                                name,
                                value,
                                extractedParameters.size()));
            }
        }

        if (extractedParameters.isEmpty()) {
            params = Collections.emptyList();
        } else {
            extractedParameters.trimToSize();
            params = Collections.unmodifiableList(extractedParameters);
        }
    }

    private String getEscapedValue(String value) {
        return encodeCookieValues ? AbstractPlugin.getURLEncode(value) : value;
    }

    private String getUnescapedValue(String value) {
        return encodeCookieValues ? AbstractPlugin.getURLDecode(value) : value;
    }

    @Override
    public List<NameValuePair> getParamList() {
        return params;
    }

    @Override
    public String setParameter(
            HttpMessage msg, NameValuePair originalPair, String name, String value) {
        return setParameter(msg, originalPair, name, value, false);
    }

    @Override
    public String setEscapedParameter(
            HttpMessage msg, NameValuePair originalPair, String name, String value) {
        return setParameter(msg, originalPair, name, value, true);
    }

    private String setParameter(
            HttpMessage msg,
            NameValuePair originalPair,
            String name,
            String value,
            boolean escaped) {
        String escapedValue = value == null ? null : escaped ? value : getEscapedValue(value);
        StringBuilder cookieString = new StringBuilder();
        for (int idx = 0; idx < params.size(); idx++) {
            String cookieName = null;
            String cookieValue = null;
            if (idx == originalPair.getPosition()) {
                if (!(name == null && escapedValue == null)) {
                    cookieName = name;
                    if (escapedValue != null) {
                        cookieValue = escapedValue;
                    }
                }
            } else {
                NameValuePair param = params.get(idx);
                cookieName = param.getName();
                cookieValue = param.getValue();
                if (cookieValue != null) {
                    cookieValue = getEscapedValue(cookieValue);
                }
            }

            if (cookieString.length() != 0
                    && !((cookieName == null || cookieName.isEmpty()) && cookieValue == null)) {
                cookieString.append("; ");
            }

            if (cookieName != null && !cookieName.isEmpty()) {
                cookieString.append(cookieName);
                cookieString.append('=');
            }

            if (cookieValue != null) {
                cookieString.append(cookieValue);
            }
        }

        msg.getRequestHeader().setHeader(HttpHeader.COOKIE, null);
        if (cookieString.length() != 0) {
            msg.getRequestHeader().setHeader(HttpHeader.COOKIE, cookieString.toString());
        }

        if (escapedValue == null) {
            if (name == null || name.isEmpty()) {
                return null;
            }
            return name + "=";
        }

        if (name == null) {
            return escapedValue;
        }

        return name + "=" + escapedValue;
    }
}
