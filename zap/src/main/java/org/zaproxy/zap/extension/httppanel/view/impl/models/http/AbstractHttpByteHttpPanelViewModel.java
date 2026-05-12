package org.zaproxy.zap.extension.httppanel.view.impl.models.http;

import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.extension.httppanel.view.AbstractByteHttpPanelViewModel;

public abstract class AbstractHttpByteHttpPanelViewModel extends AbstractByteHttpPanelViewModel {

    protected HttpMessage httpMessage;

    @Override
    public void setMessage(Message aMessage) {
        httpMessage = (HttpMessage) aMessage;

        super.setMessage(aMessage);
    }
}
