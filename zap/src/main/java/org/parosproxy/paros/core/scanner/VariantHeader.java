package org.parosproxy.paros.core.scanner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.parosproxy.paros.network.HttpHeaderField;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;

public class VariantHeader implements Variant {

    @Deprecated
    public static final String[] injectableHeaders = {
        HttpRequestHeader.USER_AGENT, HttpRequestHeader.REFERER, HttpRequestHeader.HOST
    };

    private static final String[] injectablesTempArray = {
        HttpRequestHeader.CONTENT_LENGTH.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.PRAGMA.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.CACHE_CONTROL.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.COOKIE.toLowerCase(
                Locale.ROOT), 

        HttpRequestHeader.AUTHORIZATION.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.PROXY_AUTHORIZATION.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.CONNECTION.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.PROXY_CONNECTION.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.IF_MODIFIED_SINCE.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.IF_NONE_MATCH.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.X_CSRF_TOKEN.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.X_CSRFTOKEN.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.X_XSRF_TOKEN.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.X_ZAP_SCAN_ID.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.X_ZAP_REQUESTID.toLowerCase(
                Locale.ROOT), 
        HttpRequestHeader.X_SECURITY_PROXY.toLowerCase(
                Locale.ROOT), 
    };

    private static final HashSet<String> NON_INJECTABLE_HEADERS =
            new HashSet<>(Arrays.asList(injectablesTempArray));

    private List<NameValuePair> params = Collections.emptyList();

    private static final String SHORT_NAME = "header";

    @Override
    public String getShortName() {
        return SHORT_NAME;
    }

    @Override
    public void setMessage(HttpMessage message) {
        if (message == null) {
            throw new IllegalArgumentException("Parameter message must not be null.");
        }

        ArrayList<NameValuePair> extractedParameters = new ArrayList<>();
        List<HttpHeaderField> httpHeaders = message.getRequestHeader().getHeaders();
        for (HttpHeaderField header : httpHeaders) {
            if (!NON_INJECTABLE_HEADERS.contains(header.getName().toLowerCase(Locale.ROOT))) {
                extractedParameters.add(
                        new NameValuePair(
                                NameValuePair.TYPE_HEADER,
                                header.getName(),
                                header.getValue(),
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

    @Override
    public List<NameValuePair> getParamList() {
        return params;
    }

    @Override
    public String setParameter(
            HttpMessage msg, NameValuePair originalPair, String name, String value) {
        if (HttpRequestHeader.HOST.equalsIgnoreCase(originalPair.getName())) {
            getProperties(msg).put(HttpRequestHeader.HOST, value);
        }
        msg.getRequestHeader().setHeader(originalPair.getName(), value);
        if (value == null) {
            return "";
        }
        return originalPair.getName() + ": " + value;
    }

    @Override
    public String setEscapedParameter(
            HttpMessage msg, NameValuePair originalPair, String name, String value) {
        return setParameter(msg, originalPair, name, value);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> getProperties(HttpMessage message) {
        Object userObject = message.getUserObject();
        if (!(userObject instanceof Map)) {
            userObject = new HashMap<>();
            message.setUserObject(userObject);
        }
        return (Map<String, Object>) userObject;
    }
}
