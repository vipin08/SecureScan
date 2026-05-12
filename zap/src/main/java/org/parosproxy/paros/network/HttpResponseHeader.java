package org.parosproxy.paros.network;

import java.net.HttpCookie;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HttpResponseHeader extends HttpHeader {

    public static final String CSP = "content-security-policy";

    public static final String CSP_REPORT_ONLY = "content-security-policy-report-only";

    public static final String XCSP = "x-content-security-policy";

    public static final String WEBKIT_CSP = "x-webkit-csp";

    public static final String SERVER = "server";

    private static final long serialVersionUID = 2812716126742059785L;
    private static final Logger LOGGER = LogManager.getLogger(HttpResponseHeader.class);

    public static final String HTTP_CLIENT_BAD_REQUEST = "HTTP/1.0 400 Bad request" + CRLF + CRLF;
    private static final String _CONTENT_TYPE_CSS = "css";
    private static final String _CONTENT_TYPE_IMAGE = "image";
    private static final String _CONTENT_TYPE_TEXT = "text";
    private static final String _CONTENT_TYPE_HTML = "html";
    private static final String _CONTENT_TYPE_JAVASCRIPT = "javascript";
    private static final String _CONTENT_TYPE_JSON = "json";
    private static final String _CONTENT_TYPE_XML = "xml";

    static final Pattern patternStatusLine =
            Pattern.compile(
                    p_VERSION + p_SP + p_STATUS_CODE + " *" + p_REASON_PHRASE,
                    Pattern.CASE_INSENSITIVE);
    private static final Pattern patternPartialStatusLine =
            Pattern.compile("\\A *" + p_VERSION, Pattern.CASE_INSENSITIVE);

    private String mStatusCodeString;
    private int mStatusCode;
    private String mReasonPhrase;

    public HttpResponseHeader() {
        mStatusCodeString = "";
        mReasonPhrase = "";
    }

    public HttpResponseHeader(String data) throws HttpMalformedHeaderException {
        super(data);
    }

    @Override
    public void clear() {
        super.clear();
        mStatusCodeString = "";
        mStatusCode = 0;
        mReasonPhrase = "";
    }

    @Override
    public void setMessage(String data) throws HttpMalformedHeaderException {
        super.setMessage(data);
        try {
            parse();
        } catch (HttpMalformedHeaderException e) {
            mMalformedHeader = true;
            throw e;
        }
    }

    @Override
    public void setVersion(String version) {
        mVersion = version.toUpperCase(Locale.ROOT);
    }

    public int getStatusCode() {
        return mStatusCode;
    }

    public void setStatusCode(int statusCode) {
        if (statusCode < 100 || statusCode > 999) {
            throw new IllegalArgumentException(
                    "The status code must be a (positive) 3 digit number.");
        }
        this.mStatusCode = statusCode;
    }

    public String getReasonPhrase() {
        return mReasonPhrase;
    }

    public void setReasonPhrase(String reasonPhrase) {
        this.mReasonPhrase = reasonPhrase != null ? reasonPhrase : "";
    }

    private void parse() throws HttpMalformedHeaderException {

        Matcher matcher = patternStatusLine.matcher(mStartLine);
        if (!matcher.find()) {
            mMalformedHeader = true;
            throw new HttpMalformedHeaderException("Failed to find pattern: " + patternStatusLine);
        }

        mVersion = matcher.group(1);
        mStatusCodeString = matcher.group(2);
        setReasonPhrase(matcher.group(3));

        try {
            mStatusCode = Integer.parseInt(mStatusCodeString);
        } catch (NumberFormatException e) {
            mMalformedHeader = true;
            throw new HttpMalformedHeaderException("Unexpected status code: " + mStatusCodeString);
        }
    }

    @Override
    public int getContentLength() {
        int len = super.getContentLength();

        if ((mStatusCode >= 100 && mStatusCode < 200)
                || mStatusCode == HttpStatusCode.NO_CONTENT
                || mStatusCode == HttpStatusCode.NOT_MODIFIED) {
            return 0;
        } else if (mStatusCode >= 200 && mStatusCode < 300) {
            return len;
        } else if (len > 0) {
            return len;
        } else {
            return 0;
        }
    }

    public static HttpResponseHeader getError(String msg) {
        HttpResponseHeader res = null;
        try {
            res = new HttpResponseHeader(msg);
        } catch (HttpMalformedHeaderException e) {
        }
        return res;
    }

    @Override
    public boolean isImage() {
        return hasContentType(_CONTENT_TYPE_IMAGE);
    }

    @Override
    public boolean isText() {
        return hasContentType(
                _CONTENT_TYPE_TEXT,
                _CONTENT_TYPE_HTML,
                _CONTENT_TYPE_JAVASCRIPT,
                _CONTENT_TYPE_JSON,
                _CONTENT_TYPE_XML);
    }

    public boolean isHtml() {
        return hasContentType(_CONTENT_TYPE_HTML);
    }

    public boolean isXml() {
        return hasContentType(_CONTENT_TYPE_XML);
    }

    public boolean isJson() {
        return hasContentType(_CONTENT_TYPE_JSON);
    }

    public boolean isJavaScript() {
        return hasContentType(_CONTENT_TYPE_JAVASCRIPT);
    }

    public boolean isCss() {
        return hasContentType(_CONTENT_TYPE_CSS);
    }

    public static boolean isStatusLine(String data) {
        return patternPartialStatusLine.matcher(data).find();
    }

    @Override
    public String getPrimeHeader() {
        String prime = getVersion() + " " + getStatusCode();
        if (getReasonPhrase() != null && !getReasonPhrase().equals("")) {
            prime = prime + " " + getReasonPhrase();
        }
        return prime;
    }

    public List<HttpCookie> getHttpCookies(String defaultDomain) {
        List<HttpCookie> cookies = new LinkedList<>();

        List<String> cookiesS = getHeaderValues(HttpHeader.SET_COOKIE);

        for (String c : cookiesS) {
            cookies.addAll(parseCookieString(c, defaultDomain));
        }

        cookiesS = getHeaderValues(HttpHeader.SET_COOKIE2);
        for (String c : cookiesS) {
            cookies.addAll(parseCookieString(c, defaultDomain));
        }

        return cookies;
    }

    private List<HttpCookie> parseCookieString(String c, String defaultDomain) {
        try {
            List<HttpCookie> parsedCookies = HttpCookie.parse(c);
            if (defaultDomain != null) {
                for (HttpCookie cookie : parsedCookies) {
                    if (cookie.getDomain() == null) {
                        cookie.setDomain(defaultDomain);
                    }
                }
            }
            return parsedCookies;
        } catch (IllegalArgumentException e) {
            if (c.indexOf(',') >= 0) {
                try {

                    List<HttpCookie> parsedCookies = HttpCookie.parse(c.replace(',', ';'));
                    if (defaultDomain != null) {
                        for (HttpCookie cookie : parsedCookies) {
                            if (cookie.getDomain() == null) {
                                cookie.setDomain(defaultDomain);
                            }
                        }
                    }
                    return parsedCookies;
                } catch (IllegalArgumentException e2) {
                    LOGGER.error("Failed to parse cookie: {}", c, e);
                }
            }
        }
        return new ArrayList<>();
    }

    @Deprecated
    public List<HttpCookie> getHttpCookies() {
        return getHttpCookies(null);
    }

    public TreeSet<HtmlParameter> getCookieParams() {
        TreeSet<HtmlParameter> set = new TreeSet<>();

        Iterator<String> cookiesIt = getHeaderValues(HttpHeader.SET_COOKIE).iterator();
        while (cookiesIt.hasNext()) {
            set.add(new HtmlParameter(cookiesIt.next()));
        }

        Iterator<String> cookies2It = getHeaderValues(HttpHeader.SET_COOKIE2).iterator();
        while (cookies2It.hasNext()) {
            set.add(new HtmlParameter(cookies2It.next()));
        }
        return set;
    }
}
