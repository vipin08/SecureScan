package org.parosproxy.paros.core.scanner;

import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HtmlParameter.Type;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMessage;

public class VariantFormQuery extends VariantAbstractQuery {

    private static final String WWW_APP_URL_ENCODED = "application/x-www-form-urlencoded";

    private static final String SHORT_NAME = "form";

    @Override
    public String getShortName() {
        return SHORT_NAME;
    }

    public VariantFormQuery() {
        super();
    }

    @Override
    public void setMessage(HttpMessage msg) {
        String contentType = msg.getRequestHeader().getHeader(HttpHeader.CONTENT_TYPE);

        if (contentType != null && contentType.startsWith(WWW_APP_URL_ENCODED)) {
            this.setParameters(
                    NameValuePair.TYPE_POST_DATA,
                    Model.getSingleton().getSession().getParameters(msg, Type.form));
        }
    }

    @Override
    protected void buildMessage(HttpMessage msg, String query) {
        msg.getRequestBody().setBody(query);
    }

    @Override
    protected String getEscapedValue(HttpMessage msg, String value) {
        String encoded = "";

        if (value != null) {
            encoded = AbstractPlugin.getURLEncode(value);
        }

        return encoded;
    }

    @Override
    protected String getUnescapedValue(String value) {

        return (value != null) ? AbstractPlugin.getURLDecode(value) : "";
    }
}
