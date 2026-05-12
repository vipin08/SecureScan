package org.zaproxy.zap.extension.httppanel.view.impl.models.http.request;

import org.zaproxy.zap.extension.httppanel.view.impl.models.http.AbstractHttpByteHttpPanelViewModel;

public class RequestBodyByteHttpPanelViewModel extends AbstractHttpByteHttpPanelViewModel {

    @Override
    public byte[] getData() {
        if (httpMessage == null) {
            return new byte[0];
        }

        return httpMessage.getRequestBody().getContent();
    }

    @Override
    public void setData(byte[] data) {
        if (httpMessage == null) {
            return;
        }

        httpMessage.getRequestBody().setContent(data);
    }
}
