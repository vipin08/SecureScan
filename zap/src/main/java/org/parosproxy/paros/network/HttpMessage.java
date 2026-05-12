package org.parosproxy.paros.network;

import java.net.HttpCookie;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.Vector;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.apache.commons.lang3.Strings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.eventBus.Event;
import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.extension.httpsessions.HttpSession;
import org.zaproxy.zap.model.NameValuePair;
import org.zaproxy.zap.network.HttpEncoding;
import org.zaproxy.zap.network.HttpEncodingDeflate;
import org.zaproxy.zap.network.HttpEncodingGzip;
import org.zaproxy.zap.network.HttpRequestBody;
import org.zaproxy.zap.network.HttpResponseBody;
import org.zaproxy.zap.users.User;

public class HttpMessage implements Message {

    public static final String EVENT_DATA_URI = "uri";
    public static final String EVENT_DATA_REQUEST_HEADER = "requestHeader";
    public static final String EVENT_DATA_REQUEST_BODY = "requestBody";
    public static final String EVENT_DATA_RESPONSE_HEADER = "responseHeader";
    public static final String EVENT_DATA_RESPONSE_BODY = "responseBody";

    public static final String MESSAGE_TYPE = "HTTP";

    private static final HttpEncodingsHandler DEFAULT_CONTENT_ENCODINGS_HANDLER =
            (header, body) -> {
                String encoding = header.getHeader(HttpHeader.CONTENT_ENCODING);
                if (encoding == null || encoding.isEmpty()) {
                    body.setContentEncodings(List.of());
                    return;
                }

                List<HttpEncoding> encodings = List.of();
                if (encoding.contains(HttpHeader.DEFLATE)) {
                    encodings = List.of(HttpEncodingDeflate.getSingleton());
                } else if (encoding.contains(HttpHeader.GZIP)) {
                    encodings = List.of(HttpEncodingGzip.getSingleton());
                }

                body.setContentEncodings(encodings);
            };

    private static final CharsetProvider DEFAULT_CHARSET_PROVIDER =
            (header, body) -> header.getCharset();

    private static HttpEncodingsHandler contentEncodingsHandler;
    private static CharsetProvider charsetProvider;

    private HttpRequestHeader mReqHeader = new HttpRequestHeader();
    private HttpRequestBody mReqBody = new HttpRequestBody();
    private HttpResponseHeader mResHeader = new HttpResponseHeader();
    private HttpResponseBody mResBody = new HttpResponseBody();
    private Object userObject = null;
    private int timeElapsed = 0;
    private long timeSent = 0;

    private String note = "";

    private HistoryReference historyRef = null;

    private static final Logger LOGGER = LogManager.getLogger(HttpMessage.class);

    private HttpSession httpSession = null;

    private User requestUser;

    private boolean forceIntercept = false;

    private boolean responseFromTargetHost = false;

    private static final Set<String> WARNED_CONTENT_TYPE_VALUES =
            Collections.synchronizedSet(new HashSet<>());

    public HistoryReference getHistoryRef() {
        return historyRef;
    }

    public void setHistoryRef(HistoryReference historyRef) {
        this.historyRef = historyRef;
    }

    public HttpSession getHttpSession() {
        return this.httpSession;
    }

    public void setHttpSession(HttpSession session) {
        this.httpSession = session;
    }

    public HttpMessage() {}

    public HttpMessage(URI uri) throws HttpMalformedHeaderException {
        setRequestHeader(new HttpRequestHeader(HttpRequestHeader.GET, uri, HttpHeader.HTTP11));
    }

    @Deprecated
    public HttpMessage(URI uri, ConnectionParam params) throws HttpMalformedHeaderException {
        this(uri);
    }

    public HttpMessage(HttpRequestHeader reqHeader) {
        setRequestHeader(reqHeader);
    }

    public HttpMessage(HttpRequestHeader reqHeader, HttpRequestBody reqBody) {
        setRequestHeader(reqHeader);
        setRequestBody(reqBody);
    }

    public HttpMessage(
            HttpRequestHeader reqHeader,
            HttpRequestBody reqBody,
            HttpResponseHeader resHeader,
            HttpResponseBody resBody) {
        setRequestHeader(reqHeader);
        setRequestBody(reqBody);
        setResponseHeader(resHeader);
        setResponseBody(resBody);
    }

    public HttpMessage(String reqHeader, byte[] reqBody, String resHeader, byte[] resBody)
            throws HttpMalformedHeaderException {
        setRequestHeader(reqHeader);
        setRequestBody(reqBody);
        if (resHeader != null && !resHeader.equals("")) {
            setResponseHeader(resHeader);
            setResponseBody(resBody);
        }
    }

    public HttpMessage(HttpMessage message) {
        if (message == null) {
            throw new IllegalArgumentException("The parameter message must not be null.");
        }

        message.copyRequestInto(this);
        message.copyResponseInto(this);

        setUserObject(message.getUserObject());
        setTimeSentMillis(message.getTimeSentMillis());
        setTimeElapsedMillis(message.getTimeElapsedMillis());
        setNote(message.getNote());
        setHistoryRef(message.getHistoryRef());
        setHttpSession(message.getHttpSession());
        setRequestingUser(message.getRequestingUser());
        setForceIntercept(message.isForceIntercept());
        setResponseFromTargetHost(message.isResponseFromTargetHost());
    }

    public HttpRequestHeader getRequestHeader() {
        return mReqHeader;
    }

    public void setRequestHeader(HttpRequestHeader reqHeader) {
        if (reqHeader == null) {
            throw new IllegalArgumentException("The parameter reqHeader must not be null.");
        }
        mReqHeader = reqHeader;
    }

    public HttpResponseHeader getResponseHeader() {
        return mResHeader;
    }

    public void setResponseHeader(HttpResponseHeader resHeader) {
        if (resHeader == null) {
            throw new IllegalArgumentException("The parameter resHeader must not be null.");
        }
        mResHeader = resHeader;
    }

    public HttpRequestBody getRequestBody() {
        return mReqBody;
    }

    public void setRequestBody(HttpRequestBody reqBody) {
        if (reqBody == null) {
            throw new IllegalArgumentException("The parameter reqBody must not be null.");
        }
        mReqBody = reqBody;
    }

    public HttpResponseBody getResponseBody() {
        return mResBody;
    }

    public void setResponseBody(HttpResponseBody resBody) {
        if (resBody == null) {
            throw new IllegalArgumentException("The parameter resBody must not be null.");
        }
        mResBody = resBody;
        setBodyCharset(getResponseBody(), getResponseHeader());
    }

    public void setRequestHeader(String reqHeader) throws HttpMalformedHeaderException {
        HttpRequestHeader newHeader = new HttpRequestHeader(reqHeader);
        setRequestHeader(newHeader);
    }

    public void setResponseHeader(String resHeader) throws HttpMalformedHeaderException {
        HttpResponseHeader newHeader = new HttpResponseHeader(resHeader);
        setResponseHeader(newHeader);
    }

    public static void setContentEncodings(HttpHeader header, HttpBody body) {
        var localHandler = contentEncodingsHandler;
        if (localHandler == null) {
            localHandler = DEFAULT_CONTENT_ENCODINGS_HANDLER;
        }
        localHandler.handle(header, body);
    }

    public static void setContentEncodingsHandler(HttpEncodingsHandler handler) {
        contentEncodingsHandler = handler;
    }

    public void setRequestBody(String body) {
        setContentEncodings(getRequestHeader(), getRequestBody());

        setBodyCharset(getRequestBody(), getRequestHeader());
        getRequestBody().setBody(body);
    }

    public void setRequestBody(byte[] body) {
        getRequestBody().setBody(body);
        setBodyCharset(getRequestBody(), getRequestHeader());

        setContentEncodings(getRequestHeader(), getRequestBody());
    }

    private static void setBodyCharset(HttpBody body, HttpHeader header) {
        String charset = getCharset(header, body);
        body.setCharset(charset);

        if (charset != null
                && !charset.equalsIgnoreCase(body.getCharset())
                && !isCharsetSupported(charset)) {
            String contentTypeValue = header.getNormalisedContentTypeValue();
            if (WARNED_CONTENT_TYPE_VALUES.add(contentTypeValue)) {
                LOGGER.warn(
                        "Failed to set charset {} from content-type value: {}",
                        charset,
                        header.getNormalisedContentTypeValue());
            }
        }
    }

    public static void setCharsetProvider(CharsetProvider provider) {
        charsetProvider = provider;
    }

    private static String getCharset(HttpHeader header, HttpBody body) {
        var localProvider = charsetProvider;
        if (localProvider == null) {
            localProvider = DEFAULT_CHARSET_PROVIDER;
        }
        return localProvider.get(header, body);
    }

    public static void resetWarnedContentTypeValues() {
        WARNED_CONTENT_TYPE_VALUES.clear();
    }

    private static boolean isCharsetSupported(String charset) {
        try {
            return Charset.isSupported(charset);
        } catch (IllegalArgumentException ignore) {
            return false;
        }
    }

    public void setResponseBody(String body) {
        setContentEncodings(getResponseHeader(), getResponseBody());

        setBodyCharset(getResponseBody(), getResponseHeader());
        getResponseBody().setDetermineCharset(getResponseHeader().isText());
        getResponseBody().setBody(body);
    }

    public void setResponseBody(byte[] body) {
        getResponseBody().setBody(body);
        setBodyCharset(getResponseBody(), getResponseHeader());

        setContentEncodings(getResponseHeader(), getResponseBody());
    }

    @Override
    public boolean equals(Object object) {

        if (!(object instanceof HttpMessage)) {
            return false;
        }

        HttpMessage msg = (HttpMessage) object;
        boolean result = false;

        if (!this.getRequestHeader()
                .getMethod()
                .equalsIgnoreCase(msg.getRequestHeader().getMethod())) {
            return false;
        }

        URI uri1 = this.getRequestHeader().getURI();
        URI uri2 = msg.getRequestHeader().getURI();

        if (uri1 == null) {
            if (uri2 != null) {
                return false;
            }
            return true;
        } else if (uri2 == null) {
            return false;
        }

        try {
            if (uri1.getHost() == null
                    || uri2.getHost() == null
                    || !uri1.getHost().equalsIgnoreCase(uri2.getHost())) {
                return false;
            }

            if (uri1.getPort() != uri2.getPort()) {
                return false;
            }

            String pathQuery1 = uri1.getPathQuery();
            String pathQuery2 = uri2.getPathQuery();

            if (pathQuery1 == null && pathQuery2 == null) {
                return true;
            } else if (pathQuery1 != null && pathQuery2 != null) {
                return pathQuery1.equalsIgnoreCase(pathQuery2);
            } else if (pathQuery1 == null || pathQuery2 == null) {
                return false;
            }

            if (this.getRequestHeader().getMethod().equalsIgnoreCase(HttpRequestHeader.POST)) {
                return this.getRequestBody().equals(msg.getRequestBody());
            }

            result = true;

        } catch (URIException e) {
            try {
                result =
                        this.getRequestHeader()
                                .getURI()
                                .toString()
                                .equalsIgnoreCase(msg.getRequestHeader().getURI().toString());
            } catch (Exception e1) {

                LOGGER.error(e.getMessage(), e);
            }
        }

        return result;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result =
                prime * result + getRequestHeader().getMethod().toLowerCase(Locale.ROOT).hashCode();
        URI uri = getRequestHeader().getURI();
        if (uri != null) {
            result = prime * result + uri.getPort();
            try {
                result =
                        prime * result
                                + (uri.getRawHost() == null
                                        ? 0
                                        : uri.getHost().toLowerCase(Locale.ROOT).hashCode());
            } catch (URIException e) {
                LOGGER.error("Failed to obtain the host for hashCode calculation: {}", uri, e);
            }
            result =
                    prime * result
                            + ((uri.getRawPathQuery() == null)
                                    ? 0
                                    : uri.getEscapedPathQuery()
                                            .toLowerCase(Locale.ROOT)
                                            .hashCode());
        }

        if (getRequestHeader().getMethod().equalsIgnoreCase(HttpRequestHeader.POST)) {
            result = prime * result + getRequestBody().hashCode();
        }

        return result;
    }

    public boolean equalType(HttpMessage msg) {
        boolean result = false;

        if (!this.getRequestHeader()
                .getMethod()
                .equalsIgnoreCase(msg.getRequestHeader().getMethod())) {
            return false;
        }

        URI uri1 = this.getRequestHeader().getURI();
        URI uri2 = msg.getRequestHeader().getURI();

        try {
            if (uri1.getHost() == null
                    || uri2.getHost() == null
                    || !uri1.getHost().equalsIgnoreCase(uri2.getHost())) {
                return false;
            }

            if (uri1.getPort() != uri2.getPort()) {
                return false;
            }

            String path1 = uri1.getPath();
            String path2 = uri2.getPath();

            if (path1 == null && path2 == null) {
                return true;
            }

            if (path1 != null && path2 != null && !path1.equalsIgnoreCase(path2)) {
                return false;
            } else {
                if (path1 == null || path2 == null) {
                    return false;
                }
            }

            if (!queryEquals(msg)) {
                return false;
            }

            result = true;

        } catch (URIException e) {

            LOGGER.error(e.getMessage(), e);
        }

        return result;
    }

    private boolean queryEquals(HttpMessage msg) {
        boolean result = false;

        SortedSet<String> set1 = null;
        SortedSet<String> set2 = null;

        set1 = getParamNameSet(HtmlParameter.Type.url);
        set2 = msg.getParamNameSet(HtmlParameter.Type.url);

        if (!set1.equals(set2)) {
            return false;
        }

        if (getRequestHeader().getMethod().equalsIgnoreCase(HttpRequestHeader.POST)) {

            set1 = getParamNameSet(HtmlParameter.Type.form);
            set2 = msg.getParamNameSet(HtmlParameter.Type.form);

            if (!set1.equals(set2)) {
                return false;
            }
        }

        result = true;

        return result;
    }

    public TreeSet<String> getParamNameSet(HtmlParameter.Type type) {
        TreeSet<String> set = new TreeSet<>();
        List<NameValuePair> paramList = Model.getSingleton().getSession().getParameters(this, type);

        for (NameValuePair nvp : paramList) {
            set.add(nvp.getName());
        }
        return set;
    }

    public List<String> getParameterNames(HtmlParameter.Type type) {
        List<String> list = new ArrayList<>();
        Model.getSingleton()
                .getSession()
                .getParameters(this, type)
                .forEach((nvp) -> list.add(nvp.getName()));
        return list;
    }

    private TreeSet<HtmlParameter> getParamsSet(HtmlParameter.Type type) {
        TreeSet<HtmlParameter> set = new TreeSet<>();
        List<NameValuePair> paramList = Model.getSingleton().getSession().getParameters(this, type);

        for (NameValuePair nvp : paramList) {
            set.add(new HtmlParameter(type, nvp.getName(), nvp.getValue()));
        }
        return set;
    }

    public List<HtmlParameter> getParameters(HtmlParameter.Type type) {
        List<HtmlParameter> list = new ArrayList<>();
        Model.getSingleton()
                .getSession()
                .getParameters(this, type)
                .forEach((nvp) -> list.add(new HtmlParameter(type, nvp.getName(), nvp.getValue())));
        return list;
    }

    public String[] getParamNames() {
        Vector<String> v = new Vector<>();

        SortedSet<String> pns = this.getParamNameSet(HtmlParameter.Type.url);
        Iterator<String> iterator = pns.iterator();
        while (iterator.hasNext()) {
            String name = iterator.next();
            if (name != null) {
                v.add(name);
            }
        }
        if (getRequestHeader().getMethod().equalsIgnoreCase(HttpRequestHeader.POST)) {

            pns = this.getParamNameSet(HtmlParameter.Type.form);
            iterator = pns.iterator();
            while (iterator.hasNext()) {
                String name = iterator.next();
                if (name != null) {
                    v.add(name);
                }
            }
        }
        String[] a = new String[v.size()];
        v.toArray(a);
        return a;
    }

    public TreeSet<HtmlParameter> getUrlParams() {
        return this.getParamsSet(HtmlParameter.Type.url);
    }

    public TreeSet<HtmlParameter> getFormParams() {
        final String contentType = mReqHeader.getHeader(HttpRequestHeader.CONTENT_TYPE);
        if (contentType == null
                || !Strings.CI.startsWith(
                        contentType.trim(), HttpHeader.FORM_URLENCODED_CONTENT_TYPE)) {
            return new TreeSet<>();
        }
        return this.getParamsSet(HtmlParameter.Type.form);
    }

    public void setCookieParamsAsString(String data) {
        this.getRequestHeader().setHeader(HttpHeader.COOKIE, data);
    }

    public String getCookieParamsAsString() {
        List<String> cookies = new LinkedList<>();
        if (!this.getRequestHeader().isEmpty()) {
            cookies.addAll(this.getRequestHeader().getHeaderValues(HttpHeader.COOKIE));
        }
        if (!this.getResponseHeader().isEmpty()) {
            cookies.addAll(this.getResponseHeader().getHeaderValues(HttpHeader.SET_COOKIE));
            cookies.addAll(this.getResponseHeader().getHeaderValues(HttpHeader.SET_COOKIE2));
        }

        if (cookies.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (String header : cookies) {
            sb.append(header);
        }
        return sb.toString();
    }

    public TreeSet<HtmlParameter> getCookieParams() {
        TreeSet<HtmlParameter> set = new TreeSet<>();

        if (!this.getRequestHeader().isEmpty()) {
            set.addAll(this.getRequestHeader().getCookieParams());
        }
        if (!this.getResponseHeader().isEmpty()) {
            set.addAll(this.getResponseHeader().getCookieParams());
        }

        return set;
    }

    public Object getUserObject() {
        return userObject;
    }

    public void setUserObject(Object userObject) {
        this.userObject = userObject;
    }

    public HttpMessage cloneAll() {
        HttpMessage newMsg = cloneRequest();
        copyResponseInto(newMsg);
        return newMsg;
    }

    private void copyResponseInto(HttpMessage newMsg) {
        if (!this.getResponseHeader().isEmpty()) {
            try {
                newMsg.getResponseHeader().setMessage(this.getResponseHeader().toString());
            } catch (HttpMalformedHeaderException e) {
            }
            newMsg.setResponseBody(this.getResponseBody().getBytes());
        }
    }

    public HttpMessage cloneRequest() {
        HttpMessage newMsg = new HttpMessage();
        copyRequestInto(newMsg);
        return newMsg;
    }

    private void copyRequestInto(HttpMessage newMsg) {
        if (!this.getRequestHeader().isEmpty()) {
            try {
                newMsg.getRequestHeader().setMessage(this.getRequestHeader().toString());
            } catch (HttpMalformedHeaderException e) {
                LOGGER.error(e.getMessage(), e);
            }
            newMsg.setRequestBody(this.getRequestBody().getBytes());
        }
    }

    public int getTimeElapsedMillis() {
        return timeElapsed;
    }

    public void setTimeElapsedMillis(int timeElapsed) {
        this.timeElapsed = timeElapsed;
    }

    public long getTimeSentMillis() {
        return timeSent;
    }

    public void setTimeSentMillis(long timeSent) {
        this.timeSent = timeSent;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public void mutateHttpMethod(String method) {
        try {
            URI uri = getRequestHeader().getURI();
            String body = getRequestBody().toString();
            String prevMethod = getRequestHeader().getMethod();

            if (prevMethod.equalsIgnoreCase(method)) {
                return;
            }
            if (prevMethod.equals(HttpRequestHeader.POST)) {

                if (body != null && body.length() > 0) {
                    StringBuilder sb = new StringBuilder();
                    if (uri.getQuery() != null) {
                        sb.append(uri.getQuery());
                    }

                    String[] params = body.split("&");
                    for (String param : params) {
                        if (sb.length() > 0) {
                            sb.append('&');
                        }
                        String[] nv = param.split("=");
                        if (nv.length == 1) {

                            sb.append(nv[0]);
                        } else {
                            sb.append(param);
                        }
                    }
                    uri.setQuery(sb.toString());
                }

                body = "";

                getRequestHeader().setHeader(HttpRequestHeader.CONTENT_TYPE, null);

            } else if (method.equals(HttpRequestHeader.POST)) {

                String query = uri.getQuery();
                if (query != null) {
                    StringBuilder sb = new StringBuilder();
                    String[] params = query.split("&");
                    for (String param : params) {
                        if (sb.length() > 0) {
                            sb.append('&');
                        }
                        sb.append(param);
                        String[] nv = param.split("=");
                        if (nv.length == 1) {

                            sb.append('=');
                        }
                    }
                    getRequestHeader()
                            .setHeader(
                                    HttpRequestHeader.CONTENT_TYPE,
                                    HttpRequestHeader.FORM_URLENCODED_CONTENT_TYPE);
                    body = sb.toString();
                    uri.setQuery(null);
                }
            }
            if (prevMethod.equalsIgnoreCase(HttpRequestHeader.CONNECT)) {
                String scheme;
                if (getRequestHeader().getHostPort() == 443) {
                    scheme = "https:
                } else {
                    scheme = "http:
                }
                uri = new URI(scheme + uri, true);
            } else if (method.equals(HttpRequestHeader.CONNECT)) {
                uri = URI.fromAuthority(uri.getAuthority());
            }
            getRequestHeader()
                    .setMessage(
                            method
                                    + " "
                                    + uri
                                    + " "
                                    + getRequestHeader().getVersion()
                                    + "\r\n"
                                    + getRequestHeader().getHeadersAsString());
            getRequestBody().setBody(body);
        } catch (HttpMalformedHeaderException e) {

            LOGGER.error(e.getMessage(), e);
        } catch (URIException e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public void setFormParams(TreeSet<HtmlParameter> postParams) {

        mReqBody.setFormParams(postParams);
    }

    public void setGetParams(TreeSet<HtmlParameter> getParams) {
        mReqHeader.setGetParams(getParams);
    }

    public void setCookieParams(TreeSet<HtmlParameter> cookieParams) {
        mReqHeader.setCookieParams(cookieParams);
    }

    public boolean isWebSocketUpgrade() {
        HttpHeader messageHeader = getResponseHeader();
        if (messageHeader.isEmpty()) {
            messageHeader = getRequestHeader();
        }

        if (!messageHeader.isEmpty()) {
            String connectionHeader = messageHeader.getHeader("connection");
            String upgradeHeader = messageHeader.getHeader("upgrade");

            if (upgradeHeader != null && upgradeHeader.equalsIgnoreCase("websocket")) {
                if (connectionHeader != null) {
                    for (String directive : connectionHeader.split(",")) {
                        if (directive.trim().equalsIgnoreCase("upgrade")) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public void setCookies(List<HttpCookie> cookies) {
        mReqHeader.setCookies(cookies);
    }

    @Override
    public boolean isInScope() {
        return Model.getSingleton()
                .getSession()
                .isInScope(this.getRequestHeader().getURI().toString());
    }

    public boolean isEventStream() {
        boolean isEventStream = false;
        if (!getResponseHeader().isEmpty()) {
            isEventStream = getResponseHeader().hasContentType("text/event-stream");
        } else {

            String acceptHeader = getRequestHeader().getHeader("Accept");
            if (acceptHeader != null && acceptHeader.equals("text/event-stream")) {

                isEventStream = true;
            }
        }

        return isEventStream;
    }

    @Override
    public boolean isForceIntercept() {
        String vals = this.getRequestHeader().getHeader(HttpHeader.X_SECURITY_PROXY);
        if (vals != null) {
            for (String val : vals.split(",")) {
                if (HttpHeader.SEC_PROXY_INTERCEPT.equalsIgnoreCase(val.trim())) {

                    return true;
                }
            }
        }
        return forceIntercept;
    }

    public void setForceIntercept(boolean force) {
        this.forceIntercept = force;
    }

    public User getRequestingUser() {
        return requestUser;
    }

    public void setRequestingUser(User requestUser) {
        this.requestUser = requestUser;
    }

    public boolean isResponseFromTargetHost() {
        return this.responseFromTargetHost;
    }

    public void setResponseFromTargetHost(final boolean responseFromTargetHost) {
        this.responseFromTargetHost = responseFromTargetHost;
    }

    @Override
    public Map<String, String> toEventData() {
        Map<String, String> map = new HashMap<>();
        map.put(EVENT_DATA_URI, getRequestHeader().getURI().toString());
        map.put(EVENT_DATA_REQUEST_HEADER, getRequestHeader().toString());
        map.put(EVENT_DATA_REQUEST_BODY, getRequestBody().toString());
        if (!getResponseHeader().isEmpty()) {
            map.put(EVENT_DATA_RESPONSE_HEADER, getResponseHeader().toString());
            map.put(EVENT_DATA_RESPONSE_BODY, getResponseBody().toString());
        }
        return map;
    }

    @Override
    public String getType() {
        return MESSAGE_TYPE;
    }

    public interface HttpEncodingsHandler {

        void handle(HttpHeader header, HttpBody body);
    }

    public interface CharsetProvider {
        String get(HttpHeader header, HttpBody body);
    }
}
