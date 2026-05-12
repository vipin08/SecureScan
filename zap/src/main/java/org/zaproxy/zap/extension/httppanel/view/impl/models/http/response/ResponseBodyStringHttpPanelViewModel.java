package org.zaproxy.zap.extension.httppanel.view.impl.models.http.response;

import org.zaproxy.zap.extension.httppanel.view.impl.models.http.AbstractHttpStringHttpPanelViewModel;

public class ResponseBodyStringHttpPanelViewModel extends AbstractHttpStringHttpPanelViewModel {

    @Override
    public String getData() {
        if (httpMessage == null) {
            return "";
        }

        return httpMessage.getResponseBody().toString();
    }

    @Override
    public void setData(String data) {
        if (httpMessage == null) {
            return;
        }

        httpMessage.setResponseBody(data);
    }
}
