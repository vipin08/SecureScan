package org.zaproxy.zap.extension.ruleconfig;

public class RuleConfig implements Cloneable {

    private String key;
    private String value;
    private String defaultValue;

    private boolean changed;

    public RuleConfig() {}

    public RuleConfig(String key, String defaultValue, String value) {
        super();
        this.key = key;
        this.defaultValue = defaultValue;
        this.value = value;
    }

    public RuleConfig(String key, String defaultValue) {
        super();
        this.key = key;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    @Override
    protected RuleConfig clone() {
        return new RuleConfig(key, defaultValue, value);
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
        this.changed = true;
    }

    public String getKey() {
        return key;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public boolean isChanged() {
        return changed;
    }

    public void reset() {
        this.setValue(this.defaultValue);
    }
}
