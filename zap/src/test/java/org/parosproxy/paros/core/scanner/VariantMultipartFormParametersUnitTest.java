package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.zaproxy.zap.core.scanner.InputVector.PayloadFormat;
import org.zaproxy.zap.core.scanner.InputVectorBuilder;

class VariantMultipartFormParametersUnitTest {

    private static final String CRLF = "\r\n";
    private static final String DEFAULT_PARAM_CONTENT = "anonymous" + CRLF + "anonymous2";
    private static final String DEFAULT_FILE_NAME = "file.ext";
    private static final String DEFAULT_CONTENT_TYPE = "text/plain";
    private static final String DEFAULT_FILE_PARAM_CONTENT = "contents of the file";

    @Test
    void shouldHaveParametersListEmptyByDefault() {

        VariantMultipartFormParameters variant = new VariantMultipartFormParameters();

        List<NameValuePair> parameters = variant.getParamList();

        assertThat(parameters, is(empty()));
    }

    @Test
    void shouldNotAllowToModifyReturnedParametersList() {

        VariantMultipartFormParameters variant = new VariantMultipartFormParameters();
        NameValuePair param =
                new NameValuePair(NameValuePair.TYPE_MULTIPART_DATA_PARAM, "name", "fred", 1);

        assertThrows(UnsupportedOperationException.class, () -> variant.getParamList().add(param));
    }

    @Test
    void shouldFailToExtractParametersFromUndefinedMessage() {

        VariantMultipartFormParameters variant = new VariantMultipartFormParameters();
        HttpMessage undefinedMessage = null;

        assertThrows(IllegalArgumentException.class, () -> variant.setMessage(undefinedMessage));
    }

    @Test
    void shouldExtractParametersFromAllParts() {

        VariantMultipartFormParameters variant = new VariantMultipartFormParameters();

        variant.setMessage(createMessage());

        assertThat(variant.getParamList().size(), is(equalTo(4)));
        assertThat(variant.getParamList().get(0).getPosition(), is(equalTo(1)));
        assertThat(variant.getParamList().get(0).getName(), is(equalTo("person")));
        assertThat(variant.getParamList().get(0).getValue(), is(equalTo(DEFAULT_PARAM_CONTENT)));
        assertThat(
                variant.getParamList().get(0).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_PARAM)));
        assertThat(variant.getParamList().get(1).getPosition(), is(equalTo(2)));
        assertThat(variant.getParamList().get(1).getName(), is(equalTo("somefile")));
        assertThat(variant.getParamList().get(1).getValue(), is(equalTo(DEFAULT_FILE_NAME)));
        assertThat(
                variant.getParamList().get(1).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_NAME)));
        assertThat(variant.getParamList().get(2).getPosition(), is(equalTo(3)));
        assertThat(variant.getParamList().get(2).getName(), is(equalTo("somefile")));
        assertThat(variant.getParamList().get(2).getValue(), is(equalTo(DEFAULT_CONTENT_TYPE)));
        assertThat(
                variant.getParamList().get(2).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_CONTENTTYPE)));
        assertThat(variant.getParamList().get(3).getPosition(), is(equalTo(4)));
        assertThat(variant.getParamList().get(3).getName(), is(equalTo("somefile")));
        assertThat(
                variant.getParamList().get(3).getValue(), is(equalTo(DEFAULT_FILE_PARAM_CONTENT)));
        assertThat(
                variant.getParamList().get(3).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_PARAM)));
    }

    @Test
    void shouldExtractParametersFromAllPartsHandlingLocaleProperly() {
        Locale defaultLocale = Locale.getDefault();
        try {

            VariantMultipartFormParameters variant = new VariantMultipartFormParameters();
            Locale.setDefault(new Locale.Builder().setLanguageTag("tr").build());
            HttpMessage msg = createMessage();
            msg.getRequestHeader()
                    .setHeader(
                            HttpHeader.CONTENT_TYPE,
                            "MULTIPART/FORM-DATA; --------------------------d74496d66958873e");

            variant.setMessage(msg);

            assertThat(variant.getParamList().size(), is(equalTo(4)));
            assertThat(variant.getParamList().get(0).getPosition(), is(equalTo(1)));
            assertThat(variant.getParamList().get(0).getName(), is(equalTo("person")));
            assertThat(
                    variant.getParamList().get(0).getValue(), is(equalTo(DEFAULT_PARAM_CONTENT)));
            assertThat(
                    variant.getParamList().get(0).getType(),
                    is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_PARAM)));
            assertThat(variant.getParamList().get(1).getPosition(), is(equalTo(2)));
            assertThat(variant.getParamList().get(1).getName(), is(equalTo("somefile")));
            assertThat(variant.getParamList().get(1).getValue(), is(equalTo(DEFAULT_FILE_NAME)));
            assertThat(
                    variant.getParamList().get(1).getType(),
                    is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_NAME)));
            assertThat(variant.getParamList().get(2).getPosition(), is(equalTo(3)));
            assertThat(variant.getParamList().get(2).getName(), is(equalTo("somefile")));
            assertThat(variant.getParamList().get(2).getValue(), is(equalTo(DEFAULT_CONTENT_TYPE)));
            assertThat(
                    variant.getParamList().get(2).getType(),
                    is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_CONTENTTYPE)));
            assertThat(variant.getParamList().get(3).getPosition(), is(equalTo(4)));
            assertThat(variant.getParamList().get(3).getName(), is(equalTo("somefile")));
            assertThat(
                    variant.getParamList().get(3).getValue(),
                    is(equalTo(DEFAULT_FILE_PARAM_CONTENT)));
            assertThat(
                    variant.getParamList().get(3).getType(),
                    is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_PARAM)));
        } finally {
            Locale.setDefault(defaultLocale);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"multipart/form-data", "multipart/form-data;", "multipart/form-data; "})
    void shouldExtractParametersFromAllPartsEvenIfContentTypeDoesNotDefineBoundary(
            String contentType) {

        VariantMultipartFormParameters variant = new VariantMultipartFormParameters();

        HttpMessage msg = createMessage();
        msg.getRequestHeader().setHeader(HttpHeader.CONTENT_TYPE, contentType);
        variant.setMessage(msg);

        assertThat(variant.getParamList().size(), is(equalTo(4)));
        assertThat(variant.getParamList().get(0).getPosition(), is(equalTo(1)));
        assertThat(variant.getParamList().get(0).getName(), is(equalTo("person")));
        assertThat(variant.getParamList().get(0).getValue(), is(equalTo(DEFAULT_PARAM_CONTENT)));
        assertThat(
                variant.getParamList().get(0).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_PARAM)));
        assertThat(variant.getParamList().get(1).getPosition(), is(equalTo(2)));
        assertThat(variant.getParamList().get(1).getName(), is(equalTo("somefile")));
        assertThat(variant.getParamList().get(1).getValue(), is(equalTo(DEFAULT_FILE_NAME)));
        assertThat(
                variant.getParamList().get(1).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_NAME)));
        assertThat(variant.getParamList().get(2).getPosition(), is(equalTo(3)));
        assertThat(variant.getParamList().get(2).getName(), is(equalTo("somefile")));
        assertThat(variant.getParamList().get(2).getValue(), is(equalTo(DEFAULT_CONTENT_TYPE)));
        assertThat(
                variant.getParamList().get(2).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_CONTENTTYPE)));
        assertThat(variant.getParamList().get(3).getPosition(), is(equalTo(4)));
        assertThat(variant.getParamList().get(3).getName(), is(equalTo("somefile")));
        assertThat(
                variant.getParamList().get(3).getValue(), is(equalTo(DEFAULT_FILE_PARAM_CONTENT)));
        assertThat(
                variant.getParamList().get(3).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_PARAM)));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "foo",
                "--foo",
                "--foo" + HttpHeader.CRLF,
                "--",
                "--" + HttpHeader.CRLF,
                "------",
                "------" + HttpHeader.CRLF,
                "----------",
                "----------" + HttpHeader.CRLF
            })
    void shouldNotExtractParametersIfBoundaryNotIdentified(String body) {

        VariantMultipartFormParameters variant = new VariantMultipartFormParameters();

        HttpMessage msg = createMessage();
        msg.getRequestHeader().setHeader(HttpHeader.CONTENT_TYPE, "multipart/form-data");
        msg.setRequestBody(body);
        variant.setMessage(msg);

        assertThat(variant.getParamList().size(), is(equalTo(0)));
    }

    @Test
    void shouldExtractParametersFromAllPartsEventIfTheyContainRegexChars() {

        VariantMultipartFormParameters variant = new VariantMultipartFormParameters();
        HttpMessage message = createBaseMessage();
        StringBuilder bodySb = new StringBuilder(320);
        bodySb.append("--------------------------d74496d66958873e").append(CRLF);
        bodySb.append("Content-Disposition: form-data; name=\"param[]\"").append(CRLF);
        bodySb.append(CRLF);
        bodySb.append("paramContent[]").append(CRLF);
        bodySb.append("--------------------------d74496d66958873e").append(CRLF);
        bodySb.append("Content-Disposition: form-data; name=\"somefile[]\"; filename=\"file[]\"")
                .append(CRLF);
        bodySb.append("Content-Type: ContentType[]").append(CRLF);
        bodySb.append(CRLF);
        bodySb.append("filecontent[]").append(CRLF);
        bodySb.append("--------------------------d74496d66958873e--").append(CRLF);
        message.setRequestBody(bodySb.toString());

        variant.setMessage(message);

        assertThat(variant.getParamList().size(), is(equalTo(4)));
        assertThat(variant.getParamList().get(0).getPosition(), is(equalTo(1)));
        assertThat(variant.getParamList().get(0).getName(), is(equalTo("param[]")));
        assertThat(variant.getParamList().get(0).getValue(), is(equalTo("paramContent[]")));
        assertThat(
                variant.getParamList().get(0).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_PARAM)));
        assertThat(variant.getParamList().get(1).getPosition(), is(equalTo(2)));
        assertThat(variant.getParamList().get(1).getName(), is(equalTo("somefile[]")));
        assertThat(variant.getParamList().get(1).getValue(), is(equalTo("file[]")));
        assertThat(
                variant.getParamList().get(1).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_NAME)));
        assertThat(variant.getParamList().get(2).getPosition(), is(equalTo(3)));
        assertThat(variant.getParamList().get(2).getName(), is(equalTo("somefile[]")));
        assertThat(variant.getParamList().get(2).getValue(), is(equalTo("ContentType[]")));
        assertThat(
                variant.getParamList().get(2).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_CONTENTTYPE)));
        assertThat(variant.getParamList().get(3).getPosition(), is(equalTo(4)));
        assertThat(variant.getParamList().get(3).getName(), is(equalTo("somefile[]")));
        assertThat(variant.getParamList().get(3).getValue(), is(equalTo("filecontent[]")));
        assertThat(
                variant.getParamList().get(3).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_PARAM)));
    }

    @Test
    void shouldExtractParametersFromAllPartsEvenIfSomeAreEmpty() {

        VariantMultipartFormParameters variant = new VariantMultipartFormParameters();
        HttpMessage message = createBaseMessage();
        StringBuilder bodySb = new StringBuilder();
        bodySb.append("--------------------------d74496d66958873e").append(CRLF);
        bodySb.append("Content-Disposition: form-data; name=\"param\"").append(CRLF);
        bodySb.append("--------------------------d74496d66958873e").append(CRLF);
        bodySb.append("Content-Disposition: form-data; name=\"somefile\"; filename=\"file\"")
                .append(CRLF);
        bodySb.append("Content-Type: ContentType").append(CRLF);
        bodySb.append(CRLF);
        bodySb.append("filecontent").append(CRLF);
        bodySb.append("--------------------------d74496d66958873e--").append(CRLF);
        message.setRequestBody(bodySb.toString());

        variant.setMessage(message);

        assertThat(variant.getParamList().get(0).getPosition(), is(equalTo(1)));
        assertThat(variant.getParamList().get(0).getName(), is(equalTo("somefile")));
        assertThat(variant.getParamList().get(0).getValue(), is(equalTo("file")));
        assertThat(
                variant.getParamList().get(0).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_NAME)));
        assertThat(variant.getParamList().get(1).getPosition(), is(equalTo(2)));
        assertThat(variant.getParamList().get(1).getName(), is(equalTo("somefile")));
        assertThat(variant.getParamList().get(1).getValue(), is(equalTo("ContentType")));
        assertThat(
                variant.getParamList().get(1).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_CONTENTTYPE)));
        assertThat(variant.getParamList().get(2).getPosition(), is(equalTo(3)));
        assertThat(variant.getParamList().get(2).getName(), is(equalTo("somefile")));
        assertThat(variant.getParamList().get(2).getValue(), is(equalTo("filecontent")));
        assertThat(
                variant.getParamList().get(2).getType(),
                is(equalTo(NameValuePair.TYPE_MULTIPART_DATA_FILE_PARAM)));
    }

    @Test
    void shouldExtractParametersWhenBoundyHasMixedCapitalization()
            throws HttpMalformedHeaderException {

        VariantMultipartFormParameters variant = new VariantMultipartFormParameters();
        HttpRequestHeader reqHdr =
                new HttpRequestHeader(
                        """
                        POST https:
                        host: 127.0.0.1:8000
                        User-Agent: curl/8.7.1
                        Accept: *
        HttpMessage message = createBaseMessage();
        StringBuilder bodySb = new StringBuilder(320);
        bodySb.append("--------------------------d74496d66958873e").append(CRLF);
        bodySb.append("Content-Disposition: form-data; name=\"person\"").append(CRLF);
        bodySb.append(CRLF);
        bodySb.append(paramContent).append(CRLF);
        bodySb.append("--------------------------d74496d66958873e").append(CRLF);
        bodySb.append("Content-Disposition: form-data; name=\"somefile\"; filename=\"")
                .append(fileName)
                .append("\"")
                .append(CRLF);
        bodySb.append("Content-Type: ").append(contentType).append(CRLF);
        bodySb.append(CRLF);
        bodySb.append(fileParamContent).append(CRLF);
        bodySb.append("--------------------------d74496d66958873e--").append(CRLF);
        message.setRequestBody(bodySb.toString());
        return message;
    }
}
