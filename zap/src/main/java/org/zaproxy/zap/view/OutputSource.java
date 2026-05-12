package org.zaproxy.zap.view;

import java.util.Map;

public abstract class OutputSource {

    public abstract String getName();

    public Map<String, Object> getAttributes() {
        return Map.of();
    }
}
