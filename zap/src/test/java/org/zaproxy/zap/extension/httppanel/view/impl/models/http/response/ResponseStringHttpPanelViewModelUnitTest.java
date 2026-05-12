package org.zaproxy.zap.extension.httppanel.view.impl.models.http.response;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpResponseHeader;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.StringHttpPanelViewModelTest;
import org.zaproxy.zap.network.HttpResponseBody;

class ResponseStringHttpPanelViewModelUnitTest
        extends StringHttpPanelViewModelTest<HttpResponseHeader, HttpResponseBody> {

    @Override
    protected ResponseStringHttpPanelViewModel createModel() {
        return new ResponseStringHttpPanelViewModel();
    }

    @Override
    protected Class<HttpResponseHeader> getHeaderClass() {
        return HttpResponseHeader.class;
    }

    @Override
    protected void prepareHeader() {
        super.prepareHeader();
        given(header.isEmpty()).willReturn(false);
    }

    @Override
    protected void verifyHeader(String header) throws HttpMalformedHeaderException {
        verify(message).setResponseHeader(header);
    }

    @Override
    protected void headerThrowsHttpMalformedHeaderException() throws HttpMalformedHeaderException {
        willThrow(HttpMalformedHeaderException.class).given(message).setResponseHeader(anyString());
    }

    @Override
    protected Class<HttpResponseBody> getBodyClass() {
        return HttpResponseBody.class;
    }

    @Override
    protected void prepareMessage() {
        given(message.getResponseHeader()).willReturn(header);
        given(message.getResponseBody()).willReturn(body);
    }

    @Test
    void shouldGetEmptyDataWithEmptyHeader() {

        given(header.isEmpty()).willReturn(true);
        model.setMessage(message);

        String data = model.getData();

        assertThat(data, is(emptyString()));
    }

    @Override
    protected void verifyBodySet(HttpMessage message, String body) {
        verify(message).setResponseBody(body);
    }

    @Override
    protected void verifyBodyNotSet(HttpMessage message) {
        verify(message, times(0)).setResponseBody(anyString());
    }
}
