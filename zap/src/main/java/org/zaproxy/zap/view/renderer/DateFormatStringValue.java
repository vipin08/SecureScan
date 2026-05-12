package org.zaproxy.zap.view.renderer;

import java.text.DateFormat;
import java.util.Date;
import org.jdesktop.swingx.renderer.StringValue;
import org.jdesktop.swingx.renderer.StringValues;

public class DateFormatStringValue implements StringValue {

    private static final long serialVersionUID = 1143489366351658047L;

    private static final DateFormat DATE_TIME_FORMAT =
            DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM);

    public DateFormatStringValue() {}

    @Override
    public String getString(Object value) {
        try {
            return DATE_TIME_FORMAT.format(value);
        } catch (IllegalArgumentException ignore) {

        }
        return StringValues.TO_STRING.getString(value);
    }

    public static boolean isTargetClass(Class<?> clazz) {
        if (clazz == Date.class || Number.class.isAssignableFrom(clazz)) {
            return true;
        }
        return false;
    }
}
