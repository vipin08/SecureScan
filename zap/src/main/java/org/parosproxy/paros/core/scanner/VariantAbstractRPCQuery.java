package org.parosproxy.paros.core.scanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMessage;

public abstract class VariantAbstractRPCQuery implements Variant {

    private final Logger logger = LogManager.getLogger(this.getClass());

    private final List<RPCParameter> listParam = new ArrayList<>();
    private final List<NameValuePair> params = new ArrayList<>();
    private String requestContent;

    private final int variantType;

    public VariantAbstractRPCQuery() {
        this(NameValuePair.TYPE_POST_DATA);
    }

    public VariantAbstractRPCQuery(int vt) {
        variantType = vt;
    }

    @Override
    public void setMessage(HttpMessage msg) {

        String contentType = msg.getRequestHeader().getHeader(HttpHeader.CONTENT_TYPE);
        if (contentType != null && isValidContentType(contentType)) {
            try {
                setRequestContent(msg.getRequestBody().toString());
            } catch (Exception e) {
                logger.warn(
                        "Failed to parse the request body for url {} : {}",
                        msg.getRequestHeader().getURI(),
                        e.getMessage(),
                        e);
            }
        }
    }

    public void addParameter(RPCParameter param) {
        listParam.add(param);
    }

    public void addParameter(
            String name, int beginOffset, int endOffset, boolean toQuote, boolean escaped) {
        RPCParameter param = new RPCParameter();
        String value = requestContent.substring(beginOffset, endOffset);
        param.setName(name);
        param.setValue((escaped) ? getUnescapedValue(value) : value);
        param.setBeginOffset(beginOffset);
        param.setEndOffset(endOffset);
        param.setToQuote(toQuote);
        listParam.add(param);
    }

    public void addParameter(
            String name, int beginOffset, int endOffset, boolean toQuote, String value) {
        RPCParameter param = new RPCParameter();
        param.setName(name);
        param.setValue(value);
        param.setBeginOffset(beginOffset);
        param.setEndOffset(endOffset);
        param.setToQuote(toQuote);
        listParam.add(param);
    }

    public String getToken(int beginOffset, int endOffset) {
        return requestContent.substring(beginOffset, endOffset);
    }

    @Override
    public List<NameValuePair> getParamList() {
        return params;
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
        RPCParameter param = listParam.get(originalPair.getPosition());
        StringBuilder sb = new StringBuilder();
        sb.append(requestContent.substring(0, param.getBeginOffset()));
        sb.append(escaped ? value : getEscapedValue(value, param.isToQuote()));
        sb.append(requestContent.substring(param.getEndOffset()));

        String query = sb.toString();
        msg.getRequestBody().setBody(query);
        return query;
    }

    protected void setRequestContent(String requestContent) {
        this.requestContent = requestContent;
        parseContent(requestContent);

        Collections.sort(listParam);

        for (int i = 0; i < listParam.size(); i++) {
            RPCParameter param = listParam.get(i);
            params.add(new NameValuePair(variantType, param.getName(), param.getValue(), i));
        }
    }

    @Deprecated
    public String getReadableParametrizedQuery() {
        return getReadableParameterizedQuery();
    }

    public String getReadableParameterizedQuery() {
        StringBuilder result = new StringBuilder();
        int begin = 0;
        int end;

        for (RPCParameter param : listParam) {
            end = param.getBeginOffset();
            result.append(requestContent.substring(begin, end));
            result.append("__INJECTABLE_PARAM__");
            begin = param.getEndOffset();
        }

        result.append(requestContent.substring(begin));

        return result.toString();
    }

    public abstract boolean isValidContentType(String contentType);

    public abstract void parseContent(String content);

    public abstract String getEscapedValue(String value, boolean toQuote);

    public abstract String getUnescapedValue(String value);
}
