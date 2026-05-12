package org.zaproxy.zap.extension.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ApiResponseSetUnitTest {

    @Test
    void shouldReturnCorrectJsonObjectWithStdStringValues() throws ApiException {

        String name = "name";
        String value = "value";
        Map<String, String> map = new HashMap<>();
        map.put(name, value);
        ApiResponseSet<String> apiRespSet = new ApiResponseSet<>("test", map);

        String jsonResponse = apiRespSet.toJSON().toString();

        assertEquals(jsonResponse, "{\"" + name + "\":\"" + value + "\"}");
    }

    @Test
    void shouldReturnCorrectJsonObjectWithSingleQuotedStringValues() throws ApiException {

        String name = "name";
        String value = "'value'";
        Map<String, String> map = new HashMap<>();
        map.put(name, value);
        ApiResponseSet<String> apiRespSet = new ApiResponseSet<>("test", map);

        String jsonResponse = apiRespSet.toJSON().toString();

        assertEquals(jsonResponse, "{\"" + name + "\":\"" + value + "\"}");
    }

    @Test
    void shouldReturnCorrectJsonObjectWithDoubleQuotedStringValues() throws ApiException {

        String name = "name";
        String value = "\"value\"";
        Map<String, String> map = new HashMap<>();
        map.put(name, value);
        ApiResponseSet<String> apiRespSet = new ApiResponseSet<>("test", map);

        String jsonResponse = apiRespSet.toJSON().toString();

        assertEquals(jsonResponse, "{\"" + name + "\":\"" + value.replace("\"", "\\\"") + "\"}");
    }

    @Test
    void shouldReturnCorrectJsonObjectWithJsonStringValues() throws ApiException {

        String name = "name";
        String value = "{\"key\":\"value\"}";
        Map<String, String> map = new HashMap<>();
        map.put(name, value);
        ApiResponseSet<String> apiRespSet = new ApiResponseSet<>("test", map);

        String jsonResponse = apiRespSet.toJSON().toString();

        assertEquals(jsonResponse, "{\"" + name + "\":\"" + value.replace("\"", "\\\"") + "\"}");
    }
}
