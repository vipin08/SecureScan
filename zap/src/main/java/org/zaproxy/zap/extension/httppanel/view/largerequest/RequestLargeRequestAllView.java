package org.zaproxy.zap.extension.httppanel.view.largerequest;

import org.parosproxy.paros.Constant;
import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.extension.httppanel.component.all.request.HttpRequestAllPanelTextView;

@Deprecated
public class RequestLargeRequestAllView extends HttpRequestAllPanelTextView {

    public static final String NAME = "RequestLargeRequestAllView";

    public static final String CAPTION_NAME =
            Constant.messages.getString("http.panel.view.largerequest.name");

    public RequestLargeRequestAllView(LargeRequestStringHttpPanelViewModel model) {
        super(model);
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getCaptionName() {
        return CAPTION_NAME;
    }

    @Override
    public int getPosition() {
        return 1;
    }

    @Override
    public boolean isEnabled(Message message) {
        return LargeRequestUtil.isLargeRequest(message);
    }

    @Override
    public boolean hasChanged() {
        return false;
    }

    @Override
    public boolean isEditable() {
        return false;
    }

    @Override
    public void setEditable(boolean editable) {}
}
