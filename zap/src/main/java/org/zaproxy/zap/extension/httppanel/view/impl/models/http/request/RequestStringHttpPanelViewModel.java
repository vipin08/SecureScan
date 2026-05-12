package org.zaproxy.zap.extension.httppanel.view.impl.models.http.request;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.zaproxy.zap.extension.httppanel.InvalidMessageDataException;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.AbstractHttpStringHttpPanelViewModel;

public class RequestStringHttpPanelViewModel extends AbstractHttpStringHttpPanelViewModel {

    private static final Logger LOGGER =
            LogManager.getLogger(RequestStringHttpPanelViewModel.class);

    @Override
    public String getData() {
        if (httpMessage == null) {
            return "";
        }

        return httpMessage.getRequestHeader().toString().replaceAll(HttpHeader.CRLF, HttpHeader.LF)
                + httpMessage.getRequestBody().toString();
    }

    @Override
    public void setData(String data) {
        if (httpMessage == null) {
            return;
        }

        String[] parts = data.split(HttpHeader.LF + HttpHeader.LF);
        String header = parts[0].replaceAll("(?<!\r)\n", HttpHeader.CRLF);

        try {
            httpMessage.setRequestHeader(header);
        } catch (HttpMalformedHeaderException e) {
            LOGGER.warn("Could not Save Header: {}", header, e);
            throw new InvalidMessageDataException(
                    Constant.messages.getString("http.panel.model.header.warn.malformed"), e);
        }

        String body = "";
        if (parts.length > 1) {
            body = data.substring(parts[0].length() + 2);
        }
        httpMessage.setRequestBody(body);
    }
}
