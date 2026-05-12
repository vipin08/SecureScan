package org.zaproxy.zap.model;

import java.util.regex.Pattern;
import net.sf.json.JSONObject;
import org.zaproxy.zap.utils.Enableable;

public class StructuralNodeModifier extends Enableable implements Cloneable {
    public enum Type {
        DataDrivenNode,
        StructuralParameter
    }

    private static final String CONFIG_NAME = "name";
    private static final String CONFIG_TYPE = "type";
    private static final String CONFIG_PATTERN = "pattern";

    private Type type;
    private Pattern pattern;
    private String name;

    public StructuralNodeModifier(Type type, Pattern pattern, String name) {
        super();
        this.type = type;
        this.pattern = pattern;
        this.name = name;
    }

    public StructuralNodeModifier(String config) {
        super();
        JSONObject json = JSONObject.fromObject(config);
        this.name = json.getString(CONFIG_NAME);
        this.type = Type.valueOf(json.getString(CONFIG_TYPE));
        if (json.containsKey(CONFIG_PATTERN)) {
            pattern = Pattern.compile(json.getString(CONFIG_PATTERN));
        }
    }

    public Type getType() {
        return type;
    }

    public Pattern getPattern() {
        return pattern;
    }

    public void setPattern(Pattern pattern) {
        this.pattern = pattern;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public StructuralNodeModifier clone() {
        return new StructuralNodeModifier(type, Pattern.compile(pattern.toString()), name);
    }

    public String getConfig() {
        JSONObject json = new JSONObject();
        json.put(CONFIG_TYPE, this.getType().name());
        json.put(CONFIG_NAME, this.getName());
        if (getPattern() != null) {
            json.put(CONFIG_PATTERN, this.getPattern().pattern());
        }
        return json.toString();
    }
}
