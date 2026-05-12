package org.zaproxy.zap.extension.httppanel.view.impl.models.http.request;

import static org.mockito.BDDMockito.given;

import org.parosproxy.paros.network.HttpRequestHeader;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.BodyByteHttpPanelViewModelTest;
import org.zaproxy.zap.network.HttpRequestBody;

class RequestBodyByteHttpPanelViewModelUnitTest
        extends BodyByteHttpPanelViewModelTest<HttpRequestHeader, HttpRequestBody> {

    @Override
    protected RequestBodyByteHttpPanelViewModel createModel() {
        return new RequestBodyByteHttpPanelViewModel();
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
}
