package org.parosproxy.paros.core.scanner;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.mutable.MutableInt;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.model.ParameterParser;
import org.zaproxy.zap.model.StandardParameterParser;

public abstract class VariantAbstractQuery implements Variant {

    private List<NameValuePair> listParam;
    private List<String> originalNames;
    private boolean addQueryParam;

    public VariantAbstractQuery() {
        listParam = Collections.emptyList();
        originalNames = Collections.emptyList();
    }

    protected abstract void buildMessage(HttpMessage msg, String query);

    protected abstract String getEscapedValue(HttpMessage msg, String value);

    protected String getEscapedName(HttpMessage msg, String name) {
        return name != null ? AbstractPlugin.getURLEncode(name) : "";
    }

    protected abstract String getUnescapedValue(String value);

    protected void setParameters(int type, List<org.zaproxy.zap.model.NameValuePair> parameters) {
        if (parameters == null) {
            throw new IllegalArgumentException("Parameter parameters must not be null.");
        }

        int size = parameters.isEmpty() ? 1 : parameters.size();
        listParam = new ArrayList<>(size);
        originalNames = new ArrayList<>(size);

        Map<String, MutableInt> arraysMap = new HashMap<>();
        int i = 0;
        for (org.zaproxy.zap.model.NameValuePair parameter : parameters) {
            String originalName = nonNullString(parameter.getName());
            originalNames.add(originalName);
            String name =
                    isParamArray(originalName)
                            ? getArrayName(originalName, arraysMap)
                            : originalName;
            listParam.add(new NameValuePair(type, name, nonNullString(parameter.getValue()), i));
            i++;
        }
        if (i == 0 && addQueryParam) {
            String param = "query";

            listParam.add(new NameValuePair(type, param, param, i));
            originalNames.add(param);
        }
    }

    private static String nonNullString(String string) {
        if (string == null) {
            return "";
        }
        return string;
    }

    private String getArrayName(String originalName, Map<String, MutableInt> arraysMap) {
        MutableInt count = arraysMap.get(originalName);
        if (count == null) {
            count = new MutableInt();
            arraysMap.put(originalName, count);
        }
        String arrayName = originalName.substring(0, originalName.length() - 2) + "[" + count + "]";
        count.increment();
        return arrayName;
    }

    private static boolean isParamArray(String name) {
        return name.endsWith("[]");
    }

    @Override
    public List<NameValuePair> getParamList() {
        return Collections.unmodifiableList(listParam);
    }

    @Override
    public String setParameter(
            HttpMessage msg, NameValuePair originalPair, String name, String value) {
        return this.setParameter(msg, originalPair, name, value, false);
    }

    @Override
    public String setEscapedParameter(
            HttpMessage msg, NameValuePair originalPair, String name, String value) {
        return this.setParameter(msg, originalPair, name, value, true);
    }

    private String setParameter(
            HttpMessage msg,
            NameValuePair originalPair,
            String name,
            String value,
            boolean escaped) {

        ParameterParser parser;
        if (originalPair.getType() == NameValuePair.TYPE_POST_DATA) {
            parser =
                    Model.getSingleton()
                            .getSession()
                            .getFormParamParser(msg.getRequestHeader().getURI().toString());

        } else if (originalPair.getType() == NameValuePair.TYPE_QUERY_STRING) {
            parser =
                    Model.getSingleton()
                            .getSession()
                            .getUrlParamParser(msg.getRequestHeader().getURI().toString());
        } else {
            parser = new StandardParameterParser();
        }

        StringBuilder sb = new StringBuilder();
        String encodedValue = (escaped) ? value : getEscapedValue(msg, value);
        NameValuePair pair;
        boolean isAppended;

        for (int i = 0; i < getParamList().size(); i++) {
            pair = getParamList().get(i);
            String origName = originalNames.get(i);
            if (i == originalPair.getPosition()) {
                isAppended =
                        paramAppend(
                                sb,
                                getEscapedName(msg, pair.getName() == name ? origName : name),
                                encodedValue,
                                parser);

            } else {
                isAppended =
                        paramAppend(
                                sb,
                                getEscapedName(msg, origName),
                                getEscapedValue(msg, pair.getValue()),
                                parser);
            }

            if (isAppended && i < getParamList().size() - 1) {
                sb.append(parser.getDefaultKeyValuePairSeparator());
            }
        }

        if (sb.length() == 0) {

            sb.append(encodedValue);
        }
        String query = sb.toString();
        buildMessage(msg, query);
        return query;
    }

    private boolean paramAppend(
            StringBuilder sb, String name, String value, ParameterParser parser) {
        boolean isEdited = false;

        if (name != null) {
            sb.append(name);
            isEdited = true;
        }

        if (value != null) {
            sb.append(parser.getDefaultKeyValueSeparator());
            sb.append(value);
            isEdited = true;
        }

        return isEdited;
    }

    public void setAddQueryParam(boolean addQueryParam) {
        this.addQueryParam = addQueryParam;
    }
}
