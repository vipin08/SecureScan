package org.parosproxy.paros.network;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HttpHeaderUnitTest {

    @ParameterizedTest
    @ValueSource(
            strings = {
                "application/taxii+json",
                "application/vnd.api+json",
                "text/json",
                "application/yaml",
                "application/x-yaml",
                "text/yaml",
                "application/xml",
                "application/problem+xml",
                "text/xml"
            })
    void shouldIdentifyContentTypes(String type) {

        HttpResponseHeader header = new HttpResponseHeader();
        header.setHeader(HttpHeader.CONTENT_TYPE, type);
        String[] acceptedTypes = {"json", "xml", "yaml"};

        boolean hasType = header.hasContentType(acceptedTypes);

        assertThat(hasType, is(equalTo(true)));
    }
}
