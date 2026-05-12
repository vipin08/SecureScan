package org.zaproxy.zap.extension.httppanel.component.all;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.zaproxy.zap.extension.httppanel.component.HttpPanelComponentInterface;
import org.zaproxy.zap.extension.httppanel.component.all.request.RequestAllComponent;
import org.zaproxy.zap.extension.httppanel.component.all.response.ResponseAllComponent;
import org.zaproxy.zap.view.HttpPanelManager;
import org.zaproxy.zap.view.HttpPanelManager.HttpPanelComponentFactory;

public class ExtensionHttpPanelComponentAll extends ExtensionAdaptor {

    public static final String NAME = "ExtensionHttpPanelComponentAll";

    public ExtensionHttpPanelComponentAll() {
        super(NAME);
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("http.panel.name");
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);
        if (getView() != null) {
            HttpPanelManager panelManager = HttpPanelManager.getInstance();
            panelManager.addRequestComponentFactory(new RequestAllComponentFactory());
            panelManager.addResponseComponentFactory(new ResponseAllComponentFactory());
        }
    }

    @Override
    public boolean canUnload() {

        return false;
    }

    @Override
    public void unload() {
        if (getView() != null) {
            HttpPanelManager panelManager = HttpPanelManager.getInstance();
            panelManager.removeRequestComponentFactory(RequestAllComponentFactory.NAME);
            panelManager.removeRequestComponents(RequestAllComponent.NAME);

            panelManager.removeResponseComponentFactory(ResponseAllComponentFactory.NAME);
            panelManager.removeResponseComponents(ResponseAllComponent.NAME);
        }
    }

    private static final class ResponseAllComponentFactory implements HttpPanelComponentFactory {

        public static final String NAME = "ResponseAllComponentFactory";

        @Override
        public String getName() {
            return NAME;
        }

        @Override
        public HttpPanelComponentInterface getNewComponent() {
            return new ResponseAllComponent();
        }

        @Override
        public String getComponentName() {
            return ResponseAllComponent.NAME;
        }
    }

    private static final class RequestAllComponentFactory implements HttpPanelComponentFactory {

        public static final String NAME = "RequestAllComponentFactory";

        @Override
        public String getName() {
            return NAME;
        }

        @Override
        public HttpPanelComponentInterface getNewComponent() {
            return new RequestAllComponent();
        }

        @Override
        public String getComponentName() {
            return RequestAllComponent.NAME;
        }
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }
}
