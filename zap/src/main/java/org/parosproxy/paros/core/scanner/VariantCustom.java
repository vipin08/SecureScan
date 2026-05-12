package org.parosproxy.paros.core.scanner;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.script.ExtensionScript;
import org.zaproxy.zap.extension.script.ScriptEngineWrapper;
import org.zaproxy.zap.extension.script.ScriptWrapper;
import org.zaproxy.zap.model.SessionStructure;

public class VariantCustom implements Variant {

    ExtensionScript extension = null;
    private ScriptWrapper wrapper = null;
    private boolean syncAccess;
    private VariantScript script = null;
    private final List<NameValuePair> params = new ArrayList<>();
    private NameValuePair currentParam;

    private static final Pattern BASE64_PATTERN = Pattern.compile("^[a-zA-Z0-9/+]+={0,2}$");
    private static final String SHORT_NAME = "script";

    @Override
    public String getShortName() {
        return SHORT_NAME;
    }

    public VariantCustom(ScriptWrapper wrapper, ExtensionScript extension) {
        this.wrapper = wrapper;
        this.extension = extension;
        if (wrapper != null && extension != null && wrapper.isEnabled()) {
            try {
                this.script = extension.getInterface(wrapper, VariantScript.class);

                if (script == null) {
                    extension.handleFailedScriptInterface(
                            wrapper,
                            Constant.messages.getString(
                                    "variant.scripts.interface.variant.error", wrapper.getName()));
                } else {
                    syncAccess = isSyncAccess(wrapper);
                }
            } catch (Exception ex) {

                this.extension.handleScriptException(wrapper, ex);
            }
        }
    }

    private static boolean isSyncAccess(ScriptWrapper wrapper) {
        ScriptEngineWrapper engine = wrapper.getEngine();
        return engine != null && engine.isSingleThreaded();
    }

    public VariantCustom(ScriptWrapper wrapper, VariantScript script, ExtensionScript extension) {
        this.wrapper = wrapper;
        this.script = script;
        this.extension = extension;
        this.syncAccess = isSyncAccess(wrapper);
    }

    @Override
    public void setMessage(HttpMessage msg) {
        execute(
                () -> {
                    script.parseParameters(this, msg);
                    return null;
                });
    }

    private <R> R execute(Callable<R> action) {
        if (script == null) {
            return null;
        }

        try {
            if (syncAccess) {
                synchronized (script) {
                    return action.call();
                }
            }
            return action.call();
        } catch (Exception e) {
            extension.handleScriptException(wrapper, e);
            return null;
        }
    }

    @Override
    public List<NameValuePair> getParamList() {
        return params;
    }

    public String getParamName(int index) {
        return (index < params.size()) ? params.get(index).getName() : null;
    }

    public String getParamValue(int index) {
        return (index < params.size()) ? params.get(index).getValue() : null;
    }

    public int getParamNumber() {
        return params.size();
    }

    public NameValuePair getCurrentParam() {
        return currentParam;
    }

    public void addParam(String name, String value, int type) {

        params.add(new NameValuePair(type, name, value, params.size()));
    }

    public void addParamQuery(String name, String value) {
        addParam(name, value, NameValuePair.TYPE_QUERY_STRING);
    }

    public void addParamPost(String name, String value) {
        addParam(name, value, NameValuePair.TYPE_POST_DATA);
    }

    public void addParamHeader(String name, String value) {
        addParam(name, value, NameValuePair.TYPE_HEADER);
    }

    public String encodeBase64(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes());
    }

    public String decodeBase64(String value) {
        return new String(Base64.getDecoder().decode(value));
    }

    public boolean isBase64(String value) {
        return (BASE64_PATTERN.matcher(value).matches() && ((value.length() % 4) == 0));
    }

    @Override
    public String setParameter(
            HttpMessage msg, NameValuePair originalPair, String param, String value) {
        return setParameter(msg, originalPair, param, value, false);
    }

    @Override
    public String setEscapedParameter(
            HttpMessage msg, NameValuePair originalPair, String param, String value) {
        return setParameter(msg, originalPair, param, value, true);
    }

    public String getStandardLeafName(
            String nodeName, HttpMessage msg, List<NameValuePair> params) {
        return SessionStructure.getLeafName(nodeName, msg, params);
    }

    private String setParameter(
            HttpMessage msg,
            NameValuePair originalPair,
            String paramName,
            String value,
            boolean escaped) {
        try {
            currentParam = originalPair;
            execute(
                    () -> {
                        script.setParameter(this, msg, paramName, value, escaped);
                        return null;
                    });
        } finally {
            currentParam = null;
        }

        return value;
    }

    @Override
    public String getLeafName(String nodeName, HttpMessage msg) {
        return execute(() -> script.getLeafName(this, nodeName, msg));
    }

    @Override
    public List<String> getTreePath(HttpMessage msg) {
        return execute(() -> script.getTreePath(this, msg));
    }
}
