package org.zaproxy.zap.extension.httppanel.view.impl.models.http.response;

import org.zaproxy.zap.extension.httppanel.view.impl.models.http.AbstractHttpByteHttpPanelViewModel;

public class ResponseBodyByteHttpPanelViewModel extends AbstractHttpByteHttpPanelViewModel {

    @Override
    public byte[] getData() {
        if (httpMessage == null) {
            return new byte[0];
        }

        return httpMessage.getResponseBody().getContent();
    }

    @Override
    public void setData(byte[] data) {
        if (httpMessage == null) {
            return;
        }

        httpMessage.getResponseBody().setContent(data);
    }
}
