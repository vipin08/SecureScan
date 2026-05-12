package org.zaproxy.zap.extension.httppanel.view.impl.models.http.response;

import static org.mockito.BDDMockito.given;

import org.parosproxy.paros.network.HttpResponseHeader;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.BodyByteHttpPanelViewModelTest;
import org.zaproxy.zap.network.HttpResponseBody;

class ResponseBodyByteHttpPanelViewModelUnitTest
        extends BodyByteHttpPanelViewModelTest<HttpResponseHeader, HttpResponseBody> {

    @Override
    protected ResponseBodyByteHttpPanelViewModel createModel() {
        return new ResponseBodyByteHttpPanelViewModel();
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
}
