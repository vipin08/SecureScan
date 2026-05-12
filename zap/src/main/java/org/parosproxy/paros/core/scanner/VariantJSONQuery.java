package org.parosproxy.paros.core.scanner;

import org.apache.commons.text.StringEscapeUtils;

public class VariantJSONQuery extends VariantAbstractRPCQuery {

    public static final String JSON_RPC_CONTENT_TYPE = "application/json";

    public static final int NAME_SEPARATOR = ':';
    public static final int VALUE_SEPARATOR = ',';
    public static final int BEGIN_ARRAY = '[';
    public static final int QUOTATION_MARK = '"';
    public static final int BEGIN_OBJECT = '{';
    public static final int END_OBJECT = '}';
    public static final int END_ARRAY = ']';
    public static final int BACKSLASH = '\\';

    private boolean scanNullValues;

    private static final String SHORT_NAME = "json";

    @Override
    public String getShortName() {
        return SHORT_NAME;
    }

    public VariantJSONQuery() {
        super(NameValuePair.TYPE_JSON);
    }

    public void setScanNullValues(boolean scan) {
        scanNullValues = scan;
    }

    public boolean isScanNullValues() {
        return scanNullValues;
    }

    @Override
    public boolean isValidContentType(String contentType) {
        return contentType.startsWith(JSON_RPC_CONTENT_TYPE);
    }

    @Override
    public void parseContent(String content) {
        JsonParamParser jpp = new JsonParamParser(content, scanNullValues);
        jpp.getParameters().forEach(p -> addParameter(p));
    }

    @Override
    public String getEscapedValue(String value, boolean toQuote) {
        String result = StringEscapeUtils.escapeJava(value);
        return (toQuote) ? (char) QUOTATION_MARK + result + (char) QUOTATION_MARK : result;
    }

    @Override
    public String getUnescapedValue(String value) {
        return StringEscapeUtils.unescapeJava(value);
    }
}
