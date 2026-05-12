package org.zaproxy.zap.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.parosproxy.paros.network.HtmlParameter;
import org.parosproxy.paros.network.HttpMessage;

public interface ParameterParser {

    void init(String config);

    @Deprecated
    Map<String, String> getParams(HttpMessage msg, HtmlParameter.Type type);

    List<NameValuePair> getParameters(HttpMessage msg, HtmlParameter.Type type);

    @Deprecated
    Map<String, String> parse(String paramStr);

    List<NameValuePair> parseParameters(String parameters);

    default List<NameValuePair> parseRawParameters(String parameters) {
        return Collections.emptyList();
    }

    List<String> getTreePath(URI uri) throws URIException;

    List<String> getTreePath(HttpMessage msg) throws URIException;

    String getAncestorPath(URI uri, int depth) throws URIException;

    String getDefaultKeyValuePairSeparator();

    String getDefaultKeyValueSeparator();

    String getConfig();

    ParameterParser clone();

    void setContext(Context context);

    Context getContext();
}
