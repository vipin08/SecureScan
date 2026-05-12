package org.parosproxy.paros.core.scanner;

import org.apache.commons.httpclient.URIException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HtmlParameter.Type;
import org.parosproxy.paros.network.HttpMessage;

public class VariantURLQuery extends VariantAbstractQuery {

    private static final Logger LOGGER = LogManager.getLogger(VariantURLQuery.class);

    private static final String SHORT_NAME = "querystring";

    @Override
    public String getShortName() {
        return SHORT_NAME;
    }

    public VariantURLQuery() {
        super();
    }

    @Override
    protected String getEscapedValue(HttpMessage msg, String value) {

        return (value != null) ? AbstractPlugin.getURLEncode(value) : "";
    }

    @Override
    protected String getUnescapedValue(String value) {

        return (value != null) ? AbstractPlugin.getURLDecode(value) : "";
    }

    @Override
    public void setMessage(HttpMessage msg) {
        this.setParameters(
                NameValuePair.TYPE_QUERY_STRING,
                Model.getSingleton().getSession().getParameters(msg, Type.url));
    }

    @Override
    protected void buildMessage(HttpMessage msg, String query) {
        try {

            msg.getRequestHeader().getURI().setEscapedQuery(query);

        } catch (URIException e) {
            LOGGER.error("{} {}", e.getMessage(), query, e);
        }
    }
}
