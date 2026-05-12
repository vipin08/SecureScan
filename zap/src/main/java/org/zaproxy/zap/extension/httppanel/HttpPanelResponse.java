package org.zaproxy.zap.extension.httppanel;

import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.extension.httppanel.component.split.response.ResponseSplitComponent;
import org.zaproxy.zap.view.HttpPanelManager;

public class HttpPanelResponse extends HttpPanel {
    private static final long serialVersionUID = 1L;

    private static final String RESPONSE_KEY = "response.";

    public HttpPanelResponse(boolean isEditable, String configurationKey) {
        super(isEditable, configurationKey + RESPONSE_KEY);

        HttpPanelManager.getInstance().addResponsePanel(this);
        this.setHideable(false);
    }

    @Override
    protected void initComponents() {
        addComponent(
                new ResponseSplitComponent<>(), Model.getSingleton().getOptionsParam().getConfig());
    }

    @Override
    protected void initSpecial() {}
}
