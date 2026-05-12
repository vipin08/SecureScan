package org.zaproxy.zap.model;

import java.util.List;
import java.util.Map;
import org.apache.commons.httpclient.URI;

@Deprecated(since = "2.16.0", forRemoval = true)
public interface ValueGenerator {

    String getValue(
            URI uri,
            String url,
            String fieldId,
            String defaultValue,
            List<String> definedValues,
            Map<String, String> envAttributes,
            Map<String, String> fieldAttributes);
}
