package org.zaproxy.zap.extension.httppanel.view.largerequest;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpHeader;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.request.RequestStringHttpPanelViewModel;

@Deprecated
public class LargeRequestStringHttpPanelViewModel extends RequestStringHttpPanelViewModel {

    @Override
    public String getData() {
        if (httpMessage == null || httpMessage.getRequestHeader().isEmpty()) {
            return "";
        }

        return httpMessage.getRequestHeader().toString().replaceAll(HttpHeader.CRLF, HttpHeader.LF)
                + Constant.messages.getString(
                        "http.panel.view.largerequest.all.warning",
                        httpMessage.getRequestBody().length());
    }

    @Override
    public void setData(String data) {}
}
