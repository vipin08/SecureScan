package org.zaproxy.zap.extension.httppanel.view.impl.models.http.request;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.zaproxy.zap.extension.httppanel.InvalidMessageDataException;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.AbstractHttpByteHttpPanelViewModel;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.HttpPanelViewModelUtils;

public class RequestByteHttpPanelViewModel extends AbstractHttpByteHttpPanelViewModel {

    private static final Logger LOGGER = LogManager.getLogger(RequestByteHttpPanelViewModel.class);

    @Override
    public byte[] getData() {
        if (httpMessage == null) {
            return new byte[0];
        }

        byte[] headerBytes = httpMessage.getRequestHeader().toString().getBytes();
        byte[] bodyBytes = httpMessage.getRequestBody().getBytes();

        byte[] bytes = new byte[headerBytes.length + bodyBytes.length];

        System.arraycopy(headerBytes, 0, bytes, 0, headerBytes.length);
        System.arraycopy(bodyBytes, 0, bytes, headerBytes.length, bodyBytes.length);

        return bytes;
    }

    @Override
    public void setData(byte[] data) {
        if (httpMessage == null) {
            return;
        }

        int pos = HttpPanelViewModelUtils.findHeaderLimit(data);

        if (pos == -1) {
            if (LOGGER.isWarnEnabled()) {
                LOGGER.warn("Could not Save Header, limit not found. Header: {}", new String(data));
            }
            throw new InvalidMessageDataException(
                    Constant.messages.getString("http.panel.model.header.warn.notfound"));
        }

        try {
            httpMessage.setRequestHeader(new String(data, 0, pos));
        } catch (HttpMalformedHeaderException e) {
            if (LOGGER.isWarnEnabled()) {
                LOGGER.warn("Could not Save Header: {}", new String(data, 0, pos), e);
            }
            throw new InvalidMessageDataException(
                    Constant.messages.getString("http.panel.model.header.warn.malformed"), e);
        }

        httpMessage.getRequestBody().setBody(ArrayUtils.subarray(data, pos, data.length));
    }
}
