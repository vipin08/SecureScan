package org.parosproxy.paros.core.scanner;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.model.SessionStructure;

public class VariantDdnPath implements Variant {

    private static final Logger LOGGER = LogManager.getLogger(VariantDdnPath.class);
    private final List<NameValuePair> stringParam = new ArrayList<>();

    private static final String SHORT_NAME = "datadrivennode";

    @Override
    public String getShortName() {
        return SHORT_NAME;
    }

    @Override
    public void setMessage(HttpMessage msg) {
        try {
            List<String> treePath = SessionStructure.getTreePath(Model.getSingleton(), msg);
            String actualPath = msg.getRequestHeader().getURI().getPath();
            addParamsFromTreePath(treePath, actualPath);
        } catch (URIException e) {

        }
    }

    void addParamsFromTreePath(List<String> treePath, String actualPath) {
        int position = 0;
        boolean useActualValue = false;
        String[] actualPathParts = null;
        for (String nodeName : treePath) {
            if (nodeName.startsWith(SessionStructure.DATA_DRIVEN_NODE_PREFIX)) {
                if (actualPathParts == null && actualPath != null) {
                    actualPathParts = actualPath.split("/");
                    useActualValue = treePath.size() == actualPathParts.length;
                }
                String value = useActualValue ? actualPathParts[position] : nodeName;
                stringParam.add(
                        new NameValuePair(NameValuePair.TYPE_URL_PATH, nodeName, value, position));
            }
            position++;
        }
    }

    @Override
    public List<NameValuePair> getParamList() {
        return stringParam;
    }

    @Override
    public String setParameter(
            HttpMessage msg, NameValuePair originalPair, String name, String value) {
        return setParameter(msg, originalPair, name, value, false);
    }

    @Override
    public String setEscapedParameter(
            HttpMessage msg, NameValuePair originalPair, String name, String value) {
        return setParameter(msg, originalPair, name, value, true);
    }

    private String getEscapedValue(String value) {
        if (value != null) {
            try {
                return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
            } catch (UnsupportedEncodingException ex) {
            }
        }
        return "";
    }

    private String setParameter(
            HttpMessage msg,
            NameValuePair originalPair,
            String name,
            String value,
            boolean escaped) {
        URI uri = msg.getRequestHeader().getURI();
        String[] paths = uri.getEscapedPath().split("/");
        if (originalPair.getPosition() < paths.length) {
            String encodedValue = (escaped) ? value : getEscapedValue(value);
            paths[originalPair.getPosition()] = encodedValue;
            String path = String.join("/", paths);
            try {
                uri.setEscapedPath(path);
            } catch (URIException e) {

                try {
                    uri.setPath(path);
                } catch (URIException e1) {
                    LOGGER.debug(e1.getMessage(), e1);
                }
                LOGGER.warn(e.getMessage(), e);
            }
        }
        return value;
    }
}
