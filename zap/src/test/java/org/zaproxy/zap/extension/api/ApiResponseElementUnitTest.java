package org.zaproxy.zap.extension.api;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

class ApiResponseElementUnitTest {

    @Test
    void shouldReturnNullJsonObjectWithANullValue() throws ApiException {

        String name = "response";
        String value = null;
        ApiResponseElement apiResponse = new ApiResponseElement(name, value);

        String jsonResponse = apiResponse.toJSON().toString();

        assertThat(jsonResponse, is(equalTo("{\"" + name + "\":" + value + "}")));
    }

    @Test
    void shouldReturnStringJsonObjectWithNonNullValue() throws ApiException {

        String name = "response";
        String value = "value";
        ApiResponseElement apiResponse = new ApiResponseElement(name, value);

        String jsonResponse = apiResponse.toJSON().toString();

        assertThat(jsonResponse, is(equalTo("{\"" + name + "\":\"" + value + "\"}")));
    }

    @Test
    void shouldReturnEmptyXmlElementWithANullValue() throws ApiException {

        String name = null;
        String value = null;
        ApiResponseElement apiResponse = new ApiResponseElement(name, value);
        Document document = createDocument();
        Element element = createElement(document, "response");

        apiResponse.toXML(document, element);

        assertThat(element.getChildNodes().getLength(), is(equalTo(1)));
        assertThat(element.getFirstChild().getNodeValue(), is(equalTo("")));
    }

    @Test
    void shouldReturnXmlElementWithTextNodeForNonNullValue() throws ApiException {

        String name = null;
        String value = "value";
        ApiResponseElement apiResponse = new ApiResponseElement(name, value);
        Document document = createDocument();
        Element element = createElement(document, "response");

        apiResponse.toXML(document, element);

        assertThat(element.getChildNodes().getLength(), is(equalTo(1)));
        assertThat(element.getFirstChild().getNodeValue(), is(equalTo(value)));
    }

    @Test
    void shouldReturnCorrectJsonObjectWithJsonStringValues() throws ApiException {

        String name = "name";
        String value = "{\"key\":\"value\"}";
        ApiResponseElement apiResponse = new ApiResponseElement(name, value);

        String jsonResponse = apiResponse.toJSON().toString();

        assertEquals(jsonResponse, "{\"name\":\"{\\\"key\\\":\\\"value\\\"}\"}");
    }

    @Test
    void shouldReturnCorrectJsonObjectWithMapJsonStringValues() throws ApiException {

        String name = "name";
        String value = "{\"key\":\"value\"}";
        Map<String, String> map = new HashMap<>();
        map.put(name, value);
        ApiResponseSet<String> apiRespSet = new ApiResponseSet<>("test", map);
        ApiResponseElement apiResponse = new ApiResponseElement(apiRespSet);

        String jsonResponse = apiResponse.toJSON().toString();

        assertEquals(jsonResponse, "{\"test\":{\"name\":\"{\\\"key\\\":\\\"value\\\"}\"}}");
    }

    private static Document createDocument() {
        try {
            return DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Element createElement(Document document, String elementName) {
        Element element = document.createElement(elementName);
        document.appendChild(element);
        return element;
    }
}
