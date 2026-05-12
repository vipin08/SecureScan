package org.zaproxy.zap.extension.httppanel.component.all.response;

import org.zaproxy.zap.extension.httppanel.component.all.request.RequestAllComponent;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.response.ResponseStringHttpPanelViewModel;

public class ResponseAllComponent extends RequestAllComponent {

    public static final String NAME = "ResponseAll";

    public ResponseAllComponent() {}

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    protected void initViews() {
        views.addView(new HttpResponseAllPanelTextView(new ResponseStringHttpPanelViewModel()));
    }
}
