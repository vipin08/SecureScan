package org.zaproxy.zap.extension.httppanel.view.impl.models.http;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.parosproxy.paros.network.HttpResponseHeader;
import org.zaproxy.zap.network.HttpRequestBody;
import org.zaproxy.zap.network.HttpResponseBody;

class HttpPanelViewModelUtilsUnitTest {

    @Test
    void shouldUpdateRequestContentLength() {

        HttpMessage message = mock(HttpMessage.class);
        HttpRequestHeader requestHeader = spy(HttpRequestHeader.class);
        given(message.getRequestHeader()).willReturn(requestHeader);
        HttpRequestBody requestBody = mock(HttpRequestBody.class);
        given(message.getRequestBody()).willReturn(requestBody);
        int length = 1234;
        given(requestBody.length()).willReturn(length);

        HttpPanelViewModelUtils.updateRequestContentLength(message);

        verify(requestHeader).setContentLength(length);
    }

    @Test
    void shouldUpdateResponseContentLength() {

        HttpMessage message = mock(HttpMessage.class);
        HttpResponseHeader responseHeader = spy(HttpResponseHeader.class);
        given(message.getResponseHeader()).willReturn(responseHeader);
        HttpResponseBody responseBody = mock(HttpResponseBody.class);
        given(message.getResponseBody()).willReturn(responseBody);
        int length = 1234;
        given(responseBody.length()).willReturn(length);

        HttpPanelViewModelUtils.updateResponseContentLength(message);

        verify(responseHeader).setContentLength(length);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Header\r\n\r\nBody", "Header\r\n\r\n\r\nBody"})
    void shouldFindHeaderLimitIfPresent(String value) {

        byte[] content = value.getBytes(StandardCharsets.US_ASCII);

        int pos = HttpPanelViewModelUtils.findHeaderLimit(content);

        assertThat(pos, is(equalTo(10)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "Header\r\nBody", "Header\r\rBody", "Header\n\nBody"})
    void shouldNotFindHeaderLimitIfNotPresent(String value) {

        byte[] content = value.getBytes(StandardCharsets.US_ASCII);

        int pos = HttpPanelViewModelUtils.findHeaderLimit(content);

        assertThat(pos, is(equalTo(-1)));
    }
}
