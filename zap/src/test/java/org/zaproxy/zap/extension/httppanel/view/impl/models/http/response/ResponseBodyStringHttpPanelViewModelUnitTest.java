package org.zaproxy.zap.extension.httppanel.view.impl.models.http.response;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpResponseHeader;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.BodyStringHttpPanelViewModelTest;
import org.zaproxy.zap.network.HttpResponseBody;

class ResponseBodyStringHttpPanelViewModelUnitTest
        extends BodyStringHttpPanelViewModelTest<HttpResponseHeader, HttpResponseBody> {

    @Override
    protected ResponseBodyStringHttpPanelViewModel createModel() {
        return new ResponseBodyStringHttpPanelViewModel();
    }

    @Override
    protected Class<HttpResponseHeader> getHeaderClass() {
        return HttpResponseHeader.class;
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

    @Override
    protected void verifyBodySet(HttpMessage message, String body) {
        verify(message).setResponseBody(body);
    }
}
