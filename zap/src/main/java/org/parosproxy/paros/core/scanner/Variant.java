package org.parosproxy.paros.core.scanner;

import java.util.List;
import org.apache.commons.httpclient.URIException;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.core.scanner.InputVector;

public interface Variant {

    public void setMessage(HttpMessage msg);

    public List<NameValuePair> getParamList();

    public String setParameter(
            HttpMessage msg, NameValuePair originalPair, String param, String value);

    public String setEscapedParameter(
            HttpMessage msg, NameValuePair originalPair, String param, String value);

    default void setParameters(HttpMessage message, List<InputVector> inputVectors) {}

    default String getShortName() {
        return "";
    }

    default String getLeafName(String nodeName, HttpMessage msg) {
        return null;
    }

    default List<String> getTreePath(HttpMessage msg) throws URIException {
        return null;
    }

    default void decodeResponseBody(HttpMessage msg) {}
}
