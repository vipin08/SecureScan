package org.parosproxy.paros.network;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class HttpRequestHeaderUnitTest {

    @Test
    void shouldBeEmptyIfNoContents() {

        HttpRequestHeader header = new HttpRequestHeader();

        boolean empty = header.isEmpty();

        assertThat(empty, is(equalTo(true)));
    }

    @Test
    void shouldNotBeEmptyIfItHasRequestLine() throws Exception {

        HttpRequestHeader header =
                new HttpRequestHeader("GET http:

        boolean empty = header.isEmpty();

        assertThat(empty, is(equalTo(false)));
    }

    @Test
    void shouldNotBeEmptyIfItHasRequestLineAndHeaders() throws Exception {

        HttpRequestHeader header =
                new HttpRequestHeader("GET / HTTP/1.1\r\nHost: example.com\r\n\r\n");

        boolean empty = header.isEmpty();

        assertThat(empty, is(equalTo(false)));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "HTTP/0.9",
                "HTTP/1.0",
                "HTTP/1.1",
                "HTTP/1.2",
                "HTTP/2",
                "HTTP/3.0",
                "HTTP/4.5"
            })
    void shouldParseWithArbitraryHttpVersions(String version) throws Exception {

        HttpRequestHeader header =
                new HttpRequestHeader("GET http:

        String parsedVersion = header.getVersion();

        assertThat(parsedVersion, is(equalTo(version)));
    }

    @Test
    void shouldCreateConnectRequest() throws Exception {

        String data = "CONNECT example.com:443 HTTP/1.1\\r\\nHost: example.com:443\\r\\n\\r\\n";

        HttpRequestHeader header = new HttpRequestHeader(data);

        assertThat(header.getMethod(), is(equalTo("CONNECT")));
        assertThat(header.getHostName(), is(equalTo("example.com")));
        assertThat(header.getHostPort(), is(equalTo(443)));
        assertThat(header.getURI().getAuthority(), is(equalTo("example.com:443")));
        assertThat(header.getURI().getHost(), is(equalTo("example.com")));
        assertThat(header.getURI().getPort(), is(equalTo(443)));
        assertThat(header.getURI().toString(), is(equalTo("example.com:443")));
    }

    @Test
    void shouldNotBeImageIfItHasNoRequestUri() {

        HttpRequestHeader header = new HttpRequestHeader();

        boolean image = header.isImage();

        assertThat(image, is(equalTo(false)));
    }

    @Test
    void shouldNotBeImageIfRequestUriHasNoPath() throws Exception {

        HttpRequestHeader header = new HttpRequestHeader();
        header.setURI(new URI("http:

        boolean image = header.isImage();

        assertThat(image, is(equalTo(false)));
    }

    @Test
    void shouldBeImageIfRequestUriHasPathWithImageExtension() throws Exception {

        String[] extensions = {"bmp", "ico", "jpg", "jpeg", "gif", "tiff", "tif", "png"};
        HttpRequestHeader header = new HttpRequestHeader();
        for (String extension : extensions) {
            header.setURI(new URI("http:

            boolean image = header.isImage();

            assertThat(image, is(equalTo(true)));
        }
    }

    @Test
    void shouldSetCookieParam() {

        HttpRequestHeader header = new HttpRequestHeader();
        TreeSet<HtmlParameter> cookies = parameters(cookieParam("c1", "v1"));

        header.setCookieParams(cookies);

        assertThat(header.getHeader(HttpHeader.COOKIE), is(equalTo("c1=v1")));
        assertThat(header.getHeaderValues(HttpHeader.COOKIE), hasSize(1));
    }

    @Test
    void shouldSetCookieParams() {

        HttpRequestHeader header = new HttpRequestHeader();
        TreeSet<HtmlParameter> cookies =
                parameters(cookieParam("c1", "v1"), cookieParam("c2", "v2"), cookieParam("", "v3"));

        header.setCookieParams(cookies);

        assertThat(header.getHeader(HttpHeader.COOKIE), is(equalTo("v3; c1=v1; c2=v2")));
        assertThat(header.getHeaderValues(HttpHeader.COOKIE), hasSize(1));
    }

    @Test
    void shouldSetCookieParamWithEmptyName() {

        HttpRequestHeader header = new HttpRequestHeader();
        TreeSet<HtmlParameter> cookies = parameters(cookieParam("", "v1"));

        header.setCookieParams(cookies);

        assertThat(header.getHeader(HttpHeader.COOKIE), is(equalTo("v1")));
        assertThat(header.getHeaderValues(HttpHeader.COOKIE), hasSize(1));
    }

    @Test
    void shouldRemoveCookieHeaderIfEmptyCookieParam() {

        HttpRequestHeader header = new HttpRequestHeader();
        TreeSet<HtmlParameter> cookies = parameters(cookieParam("", ""));

        header.setCookieParams(cookies);

        assertThat(header.getHeaderValues(HttpHeader.COOKIE), is(empty()));
    }

    @Test
    void shouldRemoveCookieHeadersWhenSettingNoCookieParams() {

        HttpRequestHeader header = createRequestHeaderWithCookies();
        TreeSet<HtmlParameter> noCookies = new TreeSet<>();

        header.setCookieParams(noCookies);

        assertThat(header.getHeaderValues(HttpHeader.COOKIE), is(empty()));
    }

    @Test
    void shouldRemoveCookieHeadersWhenSettingNoCookieTypeParams() {

        HttpRequestHeader header = createRequestHeaderWithCookies();
        TreeSet<HtmlParameter> paramsWithoutCookies =
                parameters(urlParam("p1", "v1"), formParam("p2", "v2"));

        header.setCookieParams(paramsWithoutCookies);

        assertThat(header.getHeaderValues(HttpHeader.COOKIE), is(empty()));
    }

    @Test
    void shouldReplaceAnyCookieHeaderWhenSettingCookieParams() {

        HttpRequestHeader header = createRequestHeaderWithCookies();
        TreeSet<HtmlParameter> cookies =
                parameters(cookieParam("c1", "v1"), cookieParam("c2", "v2"), cookieParam("", "v3"));

        header.setCookieParams(cookies);

        assertThat(header.getHeader(HttpHeader.COOKIE), is(equalTo("v3; c1=v1; c2=v2")));
        assertThat(header.getHeaderValues(HttpHeader.COOKIE), hasSize(1));
    }

    @Test
    void shouldNotHaveContentLengthHeaderByDefault() throws Exception {

        URI uri = new URI("http:
        HttpRequestHeader header =
                new HttpRequestHeader(HttpRequestHeader.GET, uri, HttpHeader.HTTP11);

        assertThat(header.getHeaderValues(HttpHeader.CONTENT_LENGTH), is(empty()));
    }

    private static Stream<Arguments> falseTestCssUrls() {
        return falseTestUrls("css");
    }

    @ParameterizedTest
    @MethodSource("falseTestCssUrls")
    void isCssShouldReturnFalseWhenUrlDoesNotIndicateCss(String url) {

        HttpRequestHeader reqHeader = createRequestHeader(url);

        assertFalse(reqHeader.isCss());
    }

    private static Stream<Arguments> trueTestCssUrls() {
        return trueTestUrls("css");
    }

    @ParameterizedTest
    @MethodSource("trueTestCssUrls")
    void isCssShouldReturnTrueWhenUrlIndicatesCss(String url) {

        HttpRequestHeader reqHeader = createRequestHeader(url);

        assertTrue(reqHeader.isCss());
    }

    private static Stream<Arguments> falseTestImageUrls() {
        return falseTestUrls("gif");
    }

    @ParameterizedTest
    @MethodSource("falseTestImageUrls")
    void isImageShouldReturnFalseWhenUrlDoesNotIndicateImage(String url) {

        HttpRequestHeader reqHeader = createRequestHeader(url);

        assertFalse(reqHeader.isImage());
    }

    private static Stream<Arguments> trueTestImageUrls() {

        return trueTestUrls("bmp", "ico", "jpg", "jpeg", "gif", "tiff", "tif", "png", "svg");
    }

    @ParameterizedTest
    @MethodSource("trueTestImageUrls")
    void isImageShouldReturnTrueWhenUrlIndicatesImage(String url) {

        HttpRequestHeader reqHeader = createRequestHeader(url);

        assertTrue(reqHeader.isImage());
    }

    private static Stream<Arguments> falseTestUrls(String extension) {
        List<Arguments> urls = new ArrayList<>();

        urls.add(arguments("http:

        urls.add(arguments("http:

        urls.add(arguments("https:

        urls.add(arguments("https:

        urls.add(arguments("https:

        urls.add(
                arguments(
                        "http:
                                + extension
                                + "/file.ext?foo=bar&type=."
                                + extension));

        urls.add(arguments("https:

        urls.add(
                arguments(
                        "https:
                                + extension
                                + "=file."
                                + extension));
        return urls.stream();
    }

    private static Stream<Arguments> trueTestUrls(String... exts) {
        List<Arguments> urls = new ArrayList<>();
        for (String ext : exts) {

            urls.add(arguments("http:

            urls.add(arguments("http:

            urls.add(arguments("http:

            urls.add(
                    arguments(
                            "http:
        }
        return urls.stream();
    }

    private static HttpRequestHeader createRequestHeader(String url) {
        HttpRequestHeader hrh = new HttpRequestHeader();
        try {
            hrh.setURI(new URI(url, false));
        } catch (URIException | NullPointerException hmhe) {

        }
        return hrh;
    }

    private static HtmlParameter urlParam(String name, String value) {
        return param(HtmlParameter.Type.url, name, value);
    }

    private static HtmlParameter formParam(String name, String value) {
        return param(HtmlParameter.Type.form, name, value);
    }

    private static HtmlParameter cookieParam(String name, String value) {
        return param(HtmlParameter.Type.cookie, name, value);
    }

    private static HtmlParameter param(HtmlParameter.Type type, String name, String value) {
        return new HtmlParameter(type, name, value);
    }

    private static TreeSet<HtmlParameter> parameters(HtmlParameter... params) {
        TreeSet<HtmlParameter> parameters = new TreeSet<>();
        if (params == null || params.length == 0) {
            return parameters;
        }
        for (HtmlParameter param : params) {
            parameters.add(param);
        }
        return parameters;
    }

    private static HttpRequestHeader createRequestHeaderWithCookies() {
        try {
            HttpRequestHeader header =
                    new HttpRequestHeader(
                            "GET / HTTP/1.1\r\n"
                                    + "Cookie: cookie1=value1; cookie2=value2\r\n"
                                    + "Cookie: cookie3=value3; cookie4=value4\r\n");
            return header;
        } catch (HttpMalformedHeaderException e) {
            throw new RuntimeException(e);
        }
    }
}
