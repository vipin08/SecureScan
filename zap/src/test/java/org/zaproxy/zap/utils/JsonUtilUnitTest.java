package org.zaproxy.zap.utils;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collections;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.model.SessionStructure;

class JsonUtilUnitTest {

    @Test
    void shouldQuoteValueThatLooksLikeAnArray() {

        String value = "[ 1, 2, 3, 4]";

        String processedValue = JsonUtil.getJsonFriendlyString(value);

        assertThat(processedValue, is(equalTo(quoted(value))));
        assertValueAfterJsonObject(processedValue, value);
    }

    @Test
    void shouldQuoteValueThatLooksLikeAnObject() {

        String value = "{ \"1\" : \"2\", \"3\" : \"4\" }";

        String processedValue = JsonUtil.getJsonFriendlyString(value);

        assertThat(processedValue, is(equalTo(quoted(value))));
        assertValueAfterJsonObject(processedValue, value);
    }

    @Test
    void shouldQuoteValueThatLooksLikeAFunction() {

        String value = "function() { }";

        String processedValue = JsonUtil.getJsonFriendlyString(value);

        assertThat(processedValue, is(equalTo(quoted(value))));
        assertDoubleQuotedValueAfterJsonObject(processedValue, value);
    }

    @Test
    void shouldQuoteValueThatLooksLikeAFunctionWithWhitespaceEtc() {

        String value = "function ( param ) { misc stuff in here with \\\"quotes\\\"}";

        String processedValue = JsonUtil.getJsonFriendlyString(value);

        assertThat(processedValue, is(equalTo(quoted(value))));
        assertDoubleQuotedValueAfterJsonObject(processedValue, value);
    }

    @Test
    void shouldNotQuoteValueThatLooksLikeAnArrayButStartsWithSpace() {

        String value = " [ 1, 2, 3, 4]";

        String processedValue = JsonUtil.getJsonFriendlyString(value);

        assertThat(processedValue, is(equalTo(value)));
        assertValueAfterJsonObject(processedValue, value);
    }

    @Test
    void shouldNotQuoteValueThatLooksLikeAnObjectButStartsWithSpace() {

        String value = " { \"1\" : \"2\", \"3\" : \"4\" }";

        String processedValue = JsonUtil.getJsonFriendlyString(value);

        assertThat(processedValue, is(equalTo(value)));
        assertValueAfterJsonObject(processedValue, value);
    }

    @Test
    void shouldNotQuoteSingleQuotedValue() {

        String value = "'value'";

        String processedValue = JsonUtil.getJsonFriendlyString(value);

        assertThat(processedValue, is(equalTo(value)));
        assertValueAfterJsonObject(processedValue, value);
    }

    @Test
    void shouldNotQuoteDoubleQuotedValue() {

        String value = "\"value\"";

        String processedValue = JsonUtil.getJsonFriendlyString(value);

        assertThat(processedValue, is(equalTo(value)));
        assertValueAfterJsonObject(processedValue, value);
    }

    @Test
    void shouldNotQuoteNullLiteralValue() {

        String value = "null";

        String processedValue = JsonUtil.getJsonFriendlyString(value);

        assertThat(processedValue, is(equalTo(value)));
        assertValueAfterJsonObject(processedValue, value);
    }

    @Test
    void shouldNotQuoteFunctionHeader() {

        String value = "function()";

        String processedValue = JsonUtil.getJsonFriendlyString(value);

        assertThat(processedValue, is(equalTo(value)));
        assertValueAfterJsonObject(processedValue, value);
    }

    @Test
    void shouldReturnKeyStrForJsonObject() {

        String json =
                """
                {"aaa":"bbb", "ccc":"ddd", "eee":"fff"}
                """;

        String res = JsonUtil.getJsonKeyString(json);

        assertThat(res, is(equalTo("{aaa,ccc,eee}")));
    }

    @Test
    void shouldReturnKeyStrForJsonArray() {

        String json = """
                ["aaa", "bbb", "ccc"]
                """;

        String res = JsonUtil.getJsonKeyString(json);

        assertThat(res, is(equalTo("[]")));
    }

    @Test
    void shouldReturnKeyStrForDeepJsonObject() {

        String json =
                """
                {"aaa":{"bbb": "ccc", "ddd": "eee"}, fff: ["kkk", {"ggg":"hhh"}, {"iii":"jjj"}]}
                """;

        String res = JsonUtil.getJsonKeyString(json);

        assertThat(res, is(equalTo("{aaa:{bbb,ddd},fff:[{ggg},{iii}]}")));
    }

    @Test
    void shouldReturnStrForMultipleMatchingChildNodesInJson() {

        String substr = "{\"aaa\":{\"bbb\": \"ccc\", \"ddd\": \"eee\"}}";
        String json = "[" + String.join(",", Collections.nCopies(5, substr)) + "]";

        String res = JsonUtil.getJsonKeyString(json);

        assertThat(res, is(equalTo("[{aaa:{bbb,ddd}}..]")));
    }

    @Test
    void shouldReturnTrimmedStrForVeryLongJson() {

        String aa = "{\"aaaaaaaaaa\": \"a\"}";
        String bb = "{\"bbbbbbbbbb\": \"b\"}";
        String aabbbbaa = "[" + aa + "," + bb + "],[" + bb + "," + aa + "]";
        String json = "{\"cccc\": [" + String.join(",", Collections.nCopies(10, aabbbbaa)) + "]}";
        String expectedStr = "[{aaaaaaaaaa},{bbbbbbbbbb}],[{bbbbbbbbbb},{aaaaaaaaaa}]";
        String expectedName = "{cccc:[" + String.join(",", Collections.nCopies(10, expectedStr));

        String res = JsonUtil.getJsonKeyString(json);

        assertThat(
                res,
                is(expectedName.substring(0, SessionStructure.MAX_NODE_NAME_SIZE - 3) + "..."));
    }

    @Test
    void shouldThrowExceptionForInvalidJson() throws Exception {

        assertThrows(JSONException.class, () -> JsonUtil.getJsonKeyString("{"));
    }

    private static void assertValueAfterJsonObject(String processedValue, String value) {

        String key = "key";
        JSONObject jsonObject = new JSONObject();

        jsonObject.put(key, processedValue);

        assertThat(jsonObject.getString(key), is(equalTo(value)));
    }

    private static void assertDoubleQuotedValueAfterJsonObject(
            String processedValue, String value) {

        String key = "key";
        JSONObject jsonObject = new JSONObject();

        jsonObject.put(key, processedValue);

        assertThat(jsonObject.getString(key), is(equalTo(doubleQuoted(value))));
    }

    private static String quoted(String value) {
        return "'" + value + "'";
    }

    private static String doubleQuoted(String value) {
        return "\"" + value + "\"";
    }
}
