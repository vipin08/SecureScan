package org.parosproxy.paros.core.scanner;

import java.util.List;
import javax.script.ScriptException;
import org.parosproxy.paros.network.HttpMessage;

public interface VariantScript {

    public void parseParameters(VariantCustom variant, HttpMessage msg) throws ScriptException;

    public void setParameter(
            VariantCustom variant, HttpMessage msg, String param, String value, boolean escaped)
            throws ScriptException;

    default String getLeafName(VariantCustom variant, String nodeName, HttpMessage msg) {
        return null;
    }

    default List<String> getTreePath(VariantCustom variant, HttpMessage msg) {
        return null;
    }
}
