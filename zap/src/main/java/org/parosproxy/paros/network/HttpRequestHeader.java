package org.parosproxy.paros.network;

import java.io.UnsupportedEncodingException;
import java.net.HttpCookie;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLEncoder;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HttpRequestHeader extends HttpHeader {

    public static final String ACCEPT = "accept";

    public static final String ORIGIN = "origin";

    private static final long serialVersionUID = 4156598327921777493L;
    private static final Logger LOGGER = LogManager.getLogger(HttpRequestHeader.class);

    public static final String CONNECT = "CONNECT";
    public static final String DELETE = "DELETE";
    public static final String GET = "GET";
    public static final String HEAD = "HEAD";
    public static final String OPTIONS = "OPTIONS";
    public static final String PATCH = "PATCH";
    public static final String POST = "POST";
    public static final String PUT = "PUT";
    public static final String TRACE = "TRACE";
    public static final String TRACK = "TRACK";

    public static final String[] METHODS = {
        CONNECT, DELETE, GET, HEAD, OPTIONS, PATCH, POST, PUT, TRACE, TRACK
    };
    public static final String HOST = "host";
    private static final Pattern patternRequestLine =
            Pattern.compile(p_METHOD + p_SP + p_URI + p_SP + p_VERSION, Pattern.CASE_INSENSITIVE);

    private static final Pattern patternImage =
            Pattern.compile(
                    "\\.(bmp|ico|jpg|jpeg|gif|tiff|tif|png|svg)\\z", Pattern.CASE_INSENSITIVE);
    private static final Pattern patternPartialRequestLine =
            Pattern.compile(
                    "\\A *(OPTIONS|GET|HEAD|POST|PUT|DELETE|TRACE|CONNECT)\\b",
                    Pattern.CASE_INSENSITIVE);
    private static final Pattern PATTERN_CSS =
            Pattern.compile("\\.css\\z", Pattern.CASE_INSENSITIVE);

    private static String defaultUserAgent;

    private String mMethod;
    private URI mUri;
    private String mHostName;
    private InetAddress senderAddress;
    private InetSocketAddress localAddress;

    private int mHostPort;

    private boolean mIsSecure;

    public HttpRequestHeader() {
        super();
        mMethod = "";
        mHostName = "";
        mHostPort = 80;
    }

    public HttpRequestHeader(String data, boolean isSecure) throws HttpMalformedHeaderException {
        setMessage(data, isSecure);
    }

    public HttpRequestHeader(String data) throws HttpMalformedHeaderException {
        setMessage(data);
    }

    @Override
    public void clear() {
        super.clear();

        mMethod = "";
        mUri = null;
        mHostName = "";
        setHostPort(-1);
    }

    public HttpRequestHeader(String method, URI uri, String version)
            throws HttpMalformedHeaderException {
        this(method + " " + uri.toString() + " " + version.toUpperCase(Locale.ROOT) + CRLF + CRLF);

        try {
            setHeader(
                    HOST,
                    uri.getHost()
                            + (uri.getPort() > 0 ? ":" + Integer.toString(uri.getPort()) : ""));

        } catch (URIException e) {
            LOGGER.error(e.getMessage(), e);
        }

        setHeader(USER_AGENT, defaultUserAgent);
        setHeader(PRAGMA, "no-cache");

        if (version.equalsIgnoreCase(HTTP11)) {
            setHeader(CACHE_CONTROL, "no-cache");
        }

        if (method.equalsIgnoreCase(POST) || method.equalsIgnoreCase(PUT)) {
            setHeader(CONTENT_TYPE, "application/x-www-form-urlencoded");
        }

        setHeader(ACCEPT_ENCODING, null);
    }

    @Deprecated
    public HttpRequestHeader(String method, URI uri, String version, ConnectionParam params)
            throws HttpMalformedHeaderException {
        this(method, uri, version);
    }

    public void setMessage(String data, boolean isSecure) throws HttpMalformedHeaderException {
        super.setMessage(data);

        try {
            parse(isSecure);

        } catch (HttpMalformedHeaderException e) {
            mMalformedHeader = true;
            LOGGER.debug("Malformed header: {}", data, e);

            throw e;

        } catch (Exception e) {
            LOGGER.error("Failed to parse:\n{}", data, e);
            mMalformedHeader = true;
            throw new HttpMalformedHeaderException(e.getMessage());
        }
    }

    @Override
    public void setMessage(String data) throws HttpMalformedHeaderException {
        this.setMessage(data, false);
    }

    public String getMethod() {
        return mMethod;
    }

    public void setMethod(String method) {
        mMethod = method.toUpperCase(Locale.ROOT);
    }

    public URI getURI() {
        return mUri;
    }

    public void setURI(URI uri) throws URIException {

        if (uri.getScheme() == null || uri.getScheme().equals("")) {
            mUri = new URI(HTTP + ":

        } else {
            mUri = uri;
        }

        if (uri.getScheme().equalsIgnoreCase(HTTPS)) {
            mIsSecure = true;

        } else {
            mIsSecure = false;
        }

        setHostPort(mUri.getPort());
    }

    @Deprecated
    public boolean getSecure() {
        return mIsSecure;
    }

    public boolean isSecure() {
        return mIsSecure;
    }

    public void setSecure(boolean isSecure) throws URIException {
        mIsSecure = isSecure;

        if (mUri == null) {

            return;
        }

        URI newUri = mUri;

        if (isSecure() && mUri.getScheme().equalsIgnoreCase(HTTP)) {
            newUri = new URI(mUri.toString().replaceFirst(HTTP, HTTPS), true);

        } else if (!isSecure() && mUri.getScheme().equalsIgnoreCase(HTTPS)) {
            newUri = new URI(mUri.toString().replaceFirst(HTTPS, HTTP), true);
        }

        if (newUri != mUri) {
            mUri = newUri;
            setHostPort(mUri.getPort());
        }
    }

    @Override
    public void setVersion(String version) {
        mVersion = version.toUpperCase(Locale.ROOT);
    }

    @Override
    public int getContentLength() {
        if (mContentLength == -1) {
            return 0;
        }

        return mContentLength;
    }

    private void parse(boolean isSecure) throws URIException, HttpMalformedHeaderException {

        mIsSecure = isSecure;
        Matcher matcher = patternRequestLine.matcher(mStartLine);
        if (!matcher.find()) {
            mMalformedHeader = true;
            throw new HttpMalformedHeaderException(
                    "Failed to find pattern " + patternRequestLine + " in: " + mStartLine);
        }

        mMethod = matcher.group(1);
        String sUri = matcher.group(2);
        mVersion = matcher.group(3);

        if (mMethod.equalsIgnoreCase(CONNECT)) {
            parseHostName(sUri);
            mUri = URI.fromAuthority(sUri);

        } else {
            mUri = parseURI(sUri);

            if (mUri.getScheme() == null || mUri.getScheme().equals("")) {
                mUri = new URI(HTTP + ":
            }

            if (isSecure() && mUri.getScheme().equalsIgnoreCase(HTTP)) {
                mUri = new URI(mUri.toString().replaceFirst(HTTP, HTTPS), true);
            }

            if (mUri.getScheme().equalsIgnoreCase(HTTPS)) {
                setSecure(true);
            }
            mHostName = mUri.getHost();
            setHostPort(mUri.getPort());
        }
    }

    private void parseHostName(String hostHeader) {

        if (hostHeader == null) {
            return;
        }

        int port = -1;
        int pos;
        if ((pos = hostHeader.indexOf(':', 2)) > -1) {
            mHostName = hostHeader.substring(0, pos).trim();
            try {
                port = Integer.parseInt(hostHeader.substring(pos + 1));
            } catch (NumberFormatException e) {
            }

        } else {
            mHostName = hostHeader.trim();
        }

        setHostPort(port);
    }

    public String getHostName() {
        String hostName = mHostName;
        try {

            hostName = ((mUri.getHost() != null) ? mUri.getHost() : mHostName);

        } catch (URIException e) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.warn(e);
            }
        }

        return hostName;
    }

    public int getHostPort() {
        return mHostPort;
    }

    private void setHostPort(int port) {
        if (port > -1) {
            mHostPort = port;

        } else if (this.isSecure()) {
            mHostPort = 443;

        } else {
            mHostPort = 80;
        }
    }

    @Override
    public boolean isImage() {
        return isSpecificType(patternImage);
    }

    public boolean isCss() {
        return isSpecificType(PATTERN_CSS);
    }

    private boolean isSpecificType(Pattern pattern) {
        if (getURI() == null) {
            return false;
        }

        try {

            final String path = getURI().getPath();
            if (path != null) {
                return (pattern.matcher(path).find());
            }

        } catch (URIException e) {
            LOGGER.error(e.getMessage(), e);
        }

        return false;
    }

    public static boolean isRequestLine(String data) {
        return patternPartialRequestLine.matcher(data).find();
    }

    @Override
    public String getPrimeHeader() {
        return getMethod() + " " + getURI().toString() + " " + getVersion();
    }

    private static final String DELIM = "<>#\"";
    private static final String UNWISE = "{}|\\^[]`";
    private static final String DELIM_UNWISE = DELIM + UNWISE;

    public static URI parseURI(String sUri) throws URIException {
        URI uri;

        int len = sUri.length();
        StringBuilder sb = new StringBuilder(len);
        char[] charray = new char[1];
        String s;

        for (int i = 0; i < len; i++) {
            char ch = sUri.charAt(i);

            if (DELIM_UNWISE.indexOf(ch) >= 0) {

                charray[0] = ch;
                s = new String(charray);
                try {
                    s = URLEncoder.encode(s, "UTF8");

                } catch (UnsupportedEncodingException e1) {
                }

                sb.append(s);

            } else if (ch == '%') {

                try {
                    String hex = sUri.substring(i + 1, i + 3);
                    Integer.parseInt(hex, 16);
                    sb.append(ch);

                } catch (Exception e) {
                    charray[0] = ch;
                    s = new String(charray);
                    try {
                        s = URLEncoder.encode(s, "UTF8");

                    } catch (UnsupportedEncodingException e1) {
                    }
                    sb.append(s);
                }

            } else if (ch == ' ') {

                sb.append("%20");

            } else {
                sb.append(ch);
            }
        }

        uri = new URI(sb.toString(), true);
        return uri;
    }

    public void setGetParams(TreeSet<HtmlParameter> getParams) {
        if (mUri == null) {
            return;
        }

        if (getParams.isEmpty()) {
            try {
                mUri.setQuery("");

            } catch (URIException e) {
                LOGGER.error(e.getMessage(), e);
            }

            return;
        }

        StringBuilder sbQuery = new StringBuilder();
        for (HtmlParameter parameter : getParams) {
            if (parameter.getType() != HtmlParameter.Type.url) {
                continue;
            }

            sbQuery.append(parameter.getName());
            sbQuery.append('=');
            sbQuery.append(parameter.getValue());
            sbQuery.append('&');
        }

        if (sbQuery.length() <= 2) {
            try {
                mUri.setQuery("");

            } catch (URIException e) {
                LOGGER.error(e.getMessage(), e);
            }

            return;
        }

        String query = sbQuery.substring(0, sbQuery.length() - 1);

        try {

            mUri.setQuery(query);

        } catch (URIException e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public void setCookies(List<HttpCookie> cookies) {
        if (cookies.isEmpty()) {
            setHeader(HttpHeader.COOKIE, null);
        }

        StringBuilder sbData = new StringBuilder();

        for (HttpCookie c : cookies) {
            sbData.append(c.getName());
            sbData.append('=');
            sbData.append(c.getValue());
            sbData.append("; ");
        }

        if (sbData.length() <= 3) {
            setHeader(HttpHeader.COOKIE, null);
            return;
        }

        final String data = sbData.substring(0, sbData.length() - 2);
        setHeader(HttpHeader.COOKIE, data);
    }

    public void setCookieParams(TreeSet<HtmlParameter> cookieParams) {
        if (cookieParams.isEmpty()) {
            setHeader(HttpHeader.COOKIE, null);
        }

        StringBuilder sbData = new StringBuilder();

        for (HtmlParameter parameter : cookieParams) {
            if (parameter.getType() != HtmlParameter.Type.cookie) {
                continue;
            }

            String cookieName = parameter.getName();
            if (!cookieName.isEmpty()) {
                sbData.append(cookieName);
                sbData.append('=');
            }
            sbData.append(parameter.getValue());
            sbData.append("; ");
        }

        if (sbData.length() <= 2) {
            setHeader(HttpHeader.COOKIE, null);
            return;
        }

        final String data = sbData.substring(0, sbData.length() - 2);
        setHeader(HttpHeader.COOKIE, data);
    }

    public TreeSet<HtmlParameter> getCookieParams() {
        TreeSet<HtmlParameter> set = new TreeSet<>();

        for (String cookieLine : getHeaderValues(HttpHeader.COOKIE)) {

            if (cookieLine.toUpperCase().startsWith(HttpHeader.COOKIE.toUpperCase() + ":")) {

                cookieLine = cookieLine.substring(HttpHeader.COOKIE.length() + 1);
            }

            if (cookieLine.isEmpty()) {

                continue;
            }

            String[] cookieArray = cookieLine.split(";");
            for (String cookie : cookieArray) {
                set.add(new HtmlParameter(cookie));
            }
        }

        return set;
    }

    public List<HttpCookie> getHttpCookies() {
        List<HttpCookie> cookies = new LinkedList<>();

        TreeSet<HtmlParameter> ts = getCookieParams();
        Iterator<HtmlParameter> it = ts.iterator();
        while (it.hasNext()) {
            HtmlParameter htmlParameter = it.next();
            if (!htmlParameter.getName().isEmpty()) {
                try {
                    cookies.add(new HttpCookie(htmlParameter.getName(), htmlParameter.getValue()));

                } catch (IllegalArgumentException e) {

                    LOGGER.debug("{} {}", e.getMessage(), htmlParameter.getName());
                }
            }
        }

        return cookies;
    }

    public void setSenderAddress(InetAddress inetAddress) {
        this.senderAddress = inetAddress;
    }

    public InetAddress getSenderAddress() {
        return senderAddress;
    }

    public void setLocalAddress(InetSocketAddress address) {
        localAddress = address;
    }

    public InetSocketAddress getLocalAddress() {
        return localAddress;
    }

    public static void setDefaultUserAgent(String defaultUserAgent) {
        HttpRequestHeader.defaultUserAgent = defaultUserAgent;
    }

    public static String getDefaultUserAgent() {
        return defaultUserAgent;
    }
}
