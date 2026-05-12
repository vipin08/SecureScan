package org.zaproxy.zap.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import net.htmlparser.jericho.FormControlType;
import org.apache.commons.httpclient.URI;

@SuppressWarnings("removal")
@Deprecated(since = "2.16.0", forRemoval = true)
public class DefaultValueGenerator implements ValueGenerator {

    private static final String ATTR_TYPE = "type";
    private static final String DEFAULT_NUMBER_VALUE = "1";
    private static final String DEFAULT_TEXT_VALUE =
            org.parosproxy.paros.Constant.PROGRAM_NAME_SHORT;
    private static final String DEFAULT_PASS_VALUE = DEFAULT_TEXT_VALUE;
    private static final String DEFAULT_FILE_VALUE = "test_file.txt";
    private static final String DEFAULT_EMPTY_VALUE = "";

    private Date defaultDate;

    public Date getDefaultDate() {
        if (defaultDate == null) {
            return new Date();
        }
        return defaultDate;
    }

    public void setDefaultDate(Date date) {
        this.defaultDate = date;
    }

    @Override
    public String getValue(
            URI uri,
            String url,
            String fieldId,
            String defaultValue,
            List<String> definedValues,
            Map<String, String> envAttributes,
            Map<String, String> fieldAttributes) {

        if (!defaultValue.isEmpty()) {
            return defaultValue;
        }

        if (fieldAttributes.get("Control Type").equalsIgnoreCase(FormControlType.TEXT.toString())) {

            String type = fieldAttributes.get(ATTR_TYPE);
            if (type == null || type.equalsIgnoreCase("text")) {
                return DEFAULT_TEXT_VALUE;
            }
            if (type.equalsIgnoreCase("number") || type.equalsIgnoreCase("range")) {
                String min = fieldAttributes.get("min");
                if (min != null) {
                    return min;
                }
                String max = fieldAttributes.get("max");
                if (max != null) {
                    return max;
                }
                return DEFAULT_NUMBER_VALUE;
            }
            if (type.equalsIgnoreCase("url")) {
                return "http:
            }
            if (type.equalsIgnoreCase("email")) {
                return "foo-bar@example.com";
            }
            if (type.equalsIgnoreCase("color")) {
                return "#ffffff";
            }
            if (type.equalsIgnoreCase("tel")) {
                return "9999999999";
            }
            if (type.equalsIgnoreCase("datetime")) {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
                return format.format(getDefaultDate());
            }
            if (type.equalsIgnoreCase("datetime-local")) {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
                return format.format(getDefaultDate());
            }
            if (type.equalsIgnoreCase("date")) {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                return format.format(getDefaultDate());
            }
            if (type.equalsIgnoreCase("time")) {
                SimpleDateFormat format = new SimpleDateFormat("HH:mm:ss");
                return format.format(getDefaultDate());
            }
            if (type.equalsIgnoreCase("month")) {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM");
                return format.format(getDefaultDate());
            }
            if (type.equalsIgnoreCase("week")) {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-'W'ww");
                return format.format(getDefaultDate());
            }
        } else if (fieldAttributes
                .get("Control Type")
                .equalsIgnoreCase(FormControlType.PASSWORD.toString())) {
            return DEFAULT_PASS_VALUE;
        } else if (fieldAttributes
                .get("Control Type")
                .equalsIgnoreCase(FormControlType.FILE.toString())) {
            return DEFAULT_FILE_VALUE;
        }
        return DEFAULT_EMPTY_VALUE;
    }
}
