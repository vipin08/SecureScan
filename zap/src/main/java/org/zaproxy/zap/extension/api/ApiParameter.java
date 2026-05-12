package org.zaproxy.zap.extension.api;

import java.util.Objects;

public class ApiParameter {

    private final String name;
    private String descriptionKey;
    private final boolean required;

    ApiParameter(String name, String descriptionKey, boolean required) {
        Objects.requireNonNull(name);
        if (name.isEmpty()) {
            throw new IllegalArgumentException("The name must not be empty.");
        }
        this.name = name;
        this.descriptionKey = Objects.requireNonNull(descriptionKey);
        this.required = required;
    }

    public String getName() {
        return name;
    }

    public String getDescriptionKey() {
        return descriptionKey;
    }

    void setDescriptionKey(String key) {
        this.descriptionKey = Objects.requireNonNull(key);
    }

    public boolean isRequired() {
        return required;
    }
}
