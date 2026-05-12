package org.zaproxy.zap.extension.httppanel.view.impl.models.http.request;

import java.util.Arrays;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.zaproxy.zap.extension.httppanel.InvalidMessageDataException;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.AbstractHttpByteHttpPanelViewModel;

public class RequestHeaderByteHttpPanelViewModel extends AbstractHttpByteHttpPanelViewModel {

    private static final Logger LOGGER =
            LogManager.getLogger(RequestHeaderByteHttpPanelViewModel.class);

    @Override
    public byte[] getData() {
        if (httpMessage == null) {
            return new byte[0];
        }

        return httpMessage.getRequestHeader().toString().getBytes();
    }

    @Override
    public void setData(byte[] data) {
        if (httpMessage == null) {
            return;
        }

        try {
            httpMessage.setRequestHeader(new String(data));
        } catch (HttpMalformedHeaderException e) {
            if (LOGGER.isWarnEnabled()) {
                LOGGER.warn("Could not Save Header: {}", Arrays.toString(data), e);
            }
            throw new InvalidMessageDataException(
                    Constant.messages.getString("http.panel.model.header.warn.malformed"), e);
        }
    }
}
