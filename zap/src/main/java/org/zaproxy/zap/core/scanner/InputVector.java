package org.zaproxy.zap.core.scanner;

public class InputVector {

    public enum PayloadFormat {
        REQUIRES_ESCAPING,
        ALREADY_ESCAPED
    }

    private final int position;
    private final String name;
    private final PayloadFormat namePayloadFormat;
    private final String value;
    private final PayloadFormat valuePayloadFormat;

    InputVector(
            int position,
            String name,
            PayloadFormat namePayloadFormat,
            String value,
            PayloadFormat valuePayloadFormat) {
        this.position = position;
        this.name = name;
        this.value = value;
        this.namePayloadFormat = namePayloadFormat;
        this.valuePayloadFormat = valuePayloadFormat;
    }

    public int getPosition() {
        return position;
    }

    public String getName() {
        return name;
    }

    public PayloadFormat getNamePayloadFormat() {
        return namePayloadFormat;
    }

    public String getValue() {
        return value;
    }

    public PayloadFormat getValuePayloadFormat() {
        return valuePayloadFormat;
    }
}
