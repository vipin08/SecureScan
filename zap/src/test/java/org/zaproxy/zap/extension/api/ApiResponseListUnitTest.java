package org.zaproxy.zap.extension.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ApiResponseListUnitTest {

    @Test
    void shouldReturnCorrectJsonObjectWithStdStringValues() throws ApiException {

        List<ApiResponse> list = new ArrayList<>();
        list.add(new ApiResponseElement("key1", "val1"));
        list.add(new ApiResponseElement("key2", "val2"));
        ApiResponseList apiRespSet = new ApiResponseList("test", list);

        String jsonResponse = apiRespSet.toJSON().toString();

        assertEquals(jsonResponse, "{\"test\":[\"val1\",\"val2\"]}");
    }

    @Test
    void shouldReturnCorrectJsonObjectWithJSONStringValues() throws ApiException {

        List<ApiResponse> list = new ArrayList<>();
        list.add(new ApiResponseElement("key1", "{\"name1\":\"value1\"}"));
        list.add(new ApiResponseElement("key2", "{\"name2\":\"value2\"}"));
        ApiResponseList apiRespSet = new ApiResponseList("test", list);

        String jsonResponse = apiRespSet.toJSON().toString();

        assertEquals(
                jsonResponse,
                "{\"test\":[\"{\\\"name1\\\":\\\"value1\\\"}\",\"{\\\"name2\\\":\\\"value2\\\"}\"]}");
    }
}
