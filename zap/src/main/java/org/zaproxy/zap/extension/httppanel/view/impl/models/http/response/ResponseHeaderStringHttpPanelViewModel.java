package org.zaproxy.zap.extension.httppanel.view.impl.models.http.response;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.zaproxy.zap.extension.httppanel.InvalidMessageDataException;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.AbstractHttpStringHttpPanelViewModel;

public class ResponseHeaderStringHttpPanelViewModel extends AbstractHttpStringHttpPanelViewModel {

    private static final Logger LOGGER =
            LogManager.getLogger(ResponseHeaderStringHttpPanelViewModel.class);

    @Override
    public String getData() {
        if (httpMessage == null || httpMessage.getResponseHeader().isEmpty()) {
            return "";
        }

        return httpMessage
                .getResponseHeader()
                .toString()
                .replaceAll(HttpHeader.CRLF, HttpHeader.LF);
    }

    @Override
    public void setData(String data) {
        if (httpMessage == null) {
            return;
        }

        String header = data.replaceAll("(?<!\r)\n", HttpHeader.CRLF);
        try {
            httpMessage.setResponseHeader(header);
        } catch (HttpMalformedHeaderException e) {
            LOGGER.warn("Could not Save Header: {}", header, e);
            throw new InvalidMessageDataException(
                    Constant.messages.getString("http.panel.model.header.warn.malformed"), e);
        }
    }
}
