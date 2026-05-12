package org.zaproxy.zap.extension.httppanel.component.split.response;

import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.extension.httppanel.component.split.request.RequestSplitComponent;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.response.ResponseBodyStringHttpPanelViewModel;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.response.ResponseHeaderStringHttpPanelViewModel;
import org.zaproxy.zap.extension.httppanel.view.text.HttpPanelTextView;

public class ResponseSplitComponent<T extends Message> extends RequestSplitComponent<T> {

    public static final String NAME = "ResponseSplit";

    public ResponseSplitComponent() {}

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    protected HttpPanelTextView createHttpPanelHeaderTextView() {
        return new HttpResponseHeaderPanelTextView(new ResponseHeaderStringHttpPanelViewModel());
    }

    @Override
    protected void initViews() {
        bodyViews.addView(
                new HttpResponseBodyPanelTextView(new ResponseBodyStringHttpPanelViewModel()));
    }
}
