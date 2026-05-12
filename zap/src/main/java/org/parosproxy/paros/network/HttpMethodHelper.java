package org.parosproxy.paros.network;

import java.util.regex.Pattern;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpMethod;
import org.apache.commons.httpclient.HttpVersion;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.apache.commons.httpclient.methods.ByteArrayRequestEntity;
import org.apache.commons.httpclient.methods.EntityEnclosingMethod;
import org.apache.commons.httpclient.params.HttpMethodParams;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Deprecated
public class HttpMethodHelper {

    private static final Logger logger = LogManager.getLogger(HttpMethodHelper.class);

    private static final String OPTIONS = "OPTIONS";
    private static final String GET = "GET";
    private static final String HEAD = "HEAD";
    private static final String POST = "POST";
    private static final String PUT = "PUT";
    private static final String DELETE = "DELETE";
    private static final String TRACE = "TRACE";

    private static final String CRLF = "\r\n";
    private static final String LF = "\n";
    private static final Pattern patternCRLF = Pattern.compile("\\r\\n", Pattern.MULTILINE);
    private static final Pattern patternLF = Pattern.compile("\\n", Pattern.MULTILINE);

    public HttpMethod createRequestMethodNew(HttpRequestHeader header, HttpBody body)
            throws URIException {
        HttpMethod httpMethod = null;

        String method = header.getMethod();
        URI uri = header.getURI();
        String version = header.getVersion();

        httpMethod = new GenericMethod(method);

        httpMethod.setURI(uri);
        HttpMethodParams httpParams = httpMethod.getParams();

        httpParams.setVersion(HttpVersion.HTTP_1_0);
        if (version.equalsIgnoreCase(HttpHeader.HTTP11)) {
            httpParams.setVersion(HttpVersion.HTTP_1_1);
        }

        int pos = 0;

        Pattern pattern = patternCRLF;

        String msg = header.getHeadersAsString();
        if ((pos = msg.indexOf(CRLF)) < 0) {
            if ((pos = msg.indexOf(LF)) < 0) {
                pattern = patternLF;
            }
        } else {
            pattern = patternCRLF;
        }

        String[] split = pattern.split(msg);
        String token = null;
        String name = null;
        String value = null;

        for (int i = 0; i < split.length; i++) {
            token = split[i];
            if (token.equals("")) {
                continue;
            }

            if ((pos = token.indexOf(":")) < 0) {
                return null;
            }
            name = token.substring(0, pos).trim();
            value = token.substring(pos + 1).trim();
            httpMethod.addRequestHeader(name, value);
        }

        if (body != null && body.length() > 0) {
            EntityEnclosingMethod generic = (EntityEnclosingMethod) httpMethod;
            generic.setRequestEntity(new ByteArrayRequestEntity(body.getBytes()));
        }

        httpMethod.setFollowRedirects(false);
        return httpMethod;
    }

    public HttpMethod createRequestMethod(HttpRequestHeader header, HttpBody body)
            throws URIException {
        return createRequestMethod(header, body, null);
    }

    HttpMethod createRequestMethod(HttpRequestHeader header, HttpBody body, HttpMethodParams params)
            throws URIException {
        HttpMethod httpMethod = null;

        String method = header.getMethod();
        URI uri = header.getURI();
        String version = header.getVersion();

        if (method == null || method.trim().length() < 3) {
            throw new URIException("Invalid HTTP method: " + method);
        }

        if (method.equalsIgnoreCase(GET)) {

            httpMethod = new org.zaproxy.zap.ZapGetMethod();
        } else if (method.equalsIgnoreCase(POST)) {
            httpMethod = new org.zaproxy.zap.network.ZapPostMethod();
        } else if (method.equalsIgnoreCase(DELETE)) {
            httpMethod = new org.zaproxy.zap.network.ZapDeleteMethod();
        } else if (method.equalsIgnoreCase(PUT)) {
            httpMethod = new org.zaproxy.zap.network.ZapPutMethod();
        } else if (method.equalsIgnoreCase(HEAD)) {
            httpMethod = new org.zaproxy.zap.network.ZapHeadMethod();
        } else if (method.equalsIgnoreCase(OPTIONS)) {
            httpMethod = new org.zaproxy.zap.network.ZapOptionsMethod();
        } else if (method.equalsIgnoreCase(TRACE)) {
            httpMethod = new org.zaproxy.zap.network.ZapTraceMethod(uri.toString());
        } else {
            httpMethod = new GenericMethod(method);
        }

        try {
            httpMethod.setURI(uri);
        } catch (Exception e1) {
            throw new URIException("Failed to set URI [" + uri + "]: " + e1.getMessage());
        }

        if (params != null) {
            httpMethod.setParams(params);
        }

        HttpMethodParams httpParams = httpMethod.getParams();

        httpParams.setVersion(HttpVersion.HTTP_1_0);
        if (version.equalsIgnoreCase(HttpHeader.HTTP11)) {
            httpParams.setVersion(HttpVersion.HTTP_1_1);
        }

        int pos = 0;

        Pattern pattern = patternCRLF;
        String delimiter = header.getLineDelimiter();

        if (delimiter.equals(LF)) {
            delimiter = LF;
            pattern = patternLF;
        }

        String msg = header.getHeadersAsString();

        String[] split = pattern.split(msg);
        String token = null;
        String name = null;
        String value = null;

        for (int i = 0; i < split.length; i++) {
            token = split[i];
            if (token.equals("")) {
                continue;
            }

            if ((pos = token.indexOf(":")) < 0) {
                return null;
            }
            name = token.substring(0, pos).trim();
            value = token.substring(pos + 1).trim();
            httpMethod.addRequestHeader(name, value);
        }

        if (body != null && body.length() > 0 && (httpMethod instanceof EntityEnclosingMethod)) {
            EntityEnclosingMethod post = (EntityEnclosingMethod) httpMethod;
            post.setRequestEntity(new ByteArrayRequestEntity(body.getBytes()));
        }

        httpMethod.setFollowRedirects(false);
        return httpMethod;
    }

    public static void updateHttpRequestHeaderSent(
            HttpRequestHeader req, HttpMethod httpMethodSent) {

        if (!httpMethodSent.hasBeenUsed()) {
            return;
        }

        StringBuilder sb = new StringBuilder(200);
        String name = null;
        String value = null;

        sb.append(req.getPrimeHeader()).append(CRLF);

        Header[] header = httpMethodSent.getRequestHeaders();
        for (int i = 0; i < header.length; i++) {
            name = header[i].getName();
            value = header[i].getValue();
            sb.append(name).append(": ").append(value).append(CRLF);
        }

        sb.append(CRLF);
        try {
            req.setMessage(sb.toString());
        } catch (HttpMalformedHeaderException e) {
            logger.error(e.getMessage(), e);
        }
    }

    private static String getHttpResponseHeaderAsString(HttpMethod httpMethod) {
        StringBuilder sb = new StringBuilder(200);
        String name = null;
        String value = null;

        sb.append(httpMethod.getStatusLine().toString()).append(CRLF);

        Header[] header = httpMethod.getResponseHeaders();
        for (int i = 0; i < header.length; i++) {
            name = header[i].getName();
            value = header[i].getValue();
            sb.append(name).append(": ").append(value).append(CRLF);
        }

        sb.append(CRLF);
        return sb.toString();
    }

    public static HttpResponseHeader getHttpResponseHeader(HttpMethod httpMethod)
            throws HttpMalformedHeaderException {
        return new HttpResponseHeader(getHttpResponseHeaderAsString(httpMethod));
    }
}
