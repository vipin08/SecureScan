package org.zaproxy.zap.extension.httppanel.view.impl.models.http.request;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.BodyStringHttpPanelViewModelTest;
import org.zaproxy.zap.network.HttpRequestBody;

class RequestBodyStringHttpPanelViewModelUnitTest
        extends BodyStringHttpPanelViewModelTest<HttpRequestHeader, HttpRequestBody> {

    @Override
    protected RequestBodyStringHttpPanelViewModel createModel() {
        return new RequestBodyStringHttpPanelViewModel();
    }

    @Override
    protected Class<HttpRequestHeader> getHeaderClass() {
        return HttpRequestHeader.class;
    }

    @Override
    protected Class<HttpRequestBody> getBodyClass() {
        return HttpRequestBody.class;
    }

    @Override
    protected void prepareMessage() {
        given(message.getRequestHeader()).willReturn(header);
        given(message.getRequestBody()).willReturn(body);
    }

    @Override
    protected void verifyBodySet(HttpMessage message, String body) {
        verify(message).setRequestBody(body);
    }
}
