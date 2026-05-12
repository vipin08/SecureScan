package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;

class VariantODataUnitTest {

    private static final Variant VARIANT_ODATA_ID_QUERY = new VariantODataIdQuery();
    private static final Variant VARIANT_ODATA_FILTER_QUERY = new VariantODataFilterQuery();

    @Test
    void shouldAbleToInjectValueInODataSimpleResourceID()
            throws URIException, NullPointerException, CloneNotSupportedException {
        doTestInjectParameter(
                VARIANT_ODATA_ID_QUERY,
                new URI(
                        "http",
                        null,
                        "localhost",
                        50050,
                        "/remoting/servlet.svc/Book('BOOK1')/Summary",
                        "%24format=json"),
                "__ID__Book",
                "'BOOK1'",
                "'hacked'",
                "http:
    }

    @Test
    void shouldAbleToInjectValueInODataCompositeResourceID()
            throws URIException, NullPointerException, CloneNotSupportedException {
        doTestInjectParameter(
                VARIANT_ODATA_ID_QUERY,
                new URI(
                        "http",
                        null,
                        "localhost",
                        50050,
                        "/remoting/servlet.svc/DisplayItem(seqno=576460752035250185L,table='B0A43AEFE9A9FA0441AFE5302EF534A707CF0834F87A6EA884FB425A1C996EB1CA699ADDD2B48F13')"),
                "seqno",
                "576460752035250185L",
                "hacked",
                "http:
    }

    @Test
    void shouldAbleToInjectValueInODataCompositeResourceID2()
            throws URIException, NullPointerException, CloneNotSupportedException {
        doTestInjectParameter(
                VARIANT_ODATA_ID_QUERY,
                new URI(
                        "http",
                        null,
                        "localhost",
                        50050,
                        "/remoting/servlet.svc/DisplayItem(seqno=576460752035250185L,table='B0A43AEFE9A9FA0441AFE5302EF534A707CF0834F87A6EA884FB425A1C996EB1CA699ADDD2B48F13')"),
                "table",
                "'B0A43AEFE9A9FA0441AFE5302EF534A707CF0834F87A6EA884FB425A1C996EB1CA699ADDD2B48F13'",
                "hacked",
                "http:
    }

    @Test
    void shouldBeAbleToInjectValueInODataFilterParameters()
            throws URIException, NullPointerException, CloneNotSupportedException {
        doTestInjectParameter(
                VARIANT_ODATA_FILTER_QUERY,
                new URI(
                        "http",
                        null,
                        "localhost",
                        15050,
                        "/remoting/servlet.svc/Book",
                        "$top=3&$select=name&$filter=(p1 eq 5) and (param2 gt 6) and startswith(code,'Once')$format=json"),
                "p1",
                "5",
                "hacked",
                "http:
    }

    @Test
    void shouldBeAbleToInjectValueInODataFilterParametersHavingBlanksNearEquals1()
            throws URIException, NullPointerException, CloneNotSupportedException {
        doTestInjectParameter(
                VARIANT_ODATA_FILTER_QUERY,
                new URI(
                        "http",
                        null,
                        "localhost",
                        15050,
                        "/remoting/servlet.svc/Book",
                        "$top=3&$select=name&$filter =(p1 eq 5) and (param2 gt 6) and startswith(code,'Once')$format=json"),
                "param2",
                "6",
                "hacked",
                "http:
    }

    @Test
    void shouldBeAbleToInjectValueInODataFilterParametersHavingBlanksNearEquals2()
            throws URIException, NullPointerException, CloneNotSupportedException {
        doTestInjectParameter(
                VARIANT_ODATA_FILTER_QUERY,
                new URI(
                        "http",
                        null,
                        "localhost",
                        15050,
                        "/remoting/servlet.svc/Book",
                        "$top=3&$select=name&$filter = (p1 eq 5) and (param2 gt 6) and startswith(code,'Once')$format=json"),
                "param2",
                "6",
                "hacked",
                "http:
    }

    @Test
    void shouldBeAbleToInjectValueInODataFilterParametersHavingBlanksNearEquals3()
            throws URIException, NullPointerException, CloneNotSupportedException {
        doTestInjectParameter(
                VARIANT_ODATA_FILTER_QUERY,
                new URI(
                        "http",
                        null,
                        "localhost",
                        15050,
                        "/remoting/servlet.svc/Book",
                        "$top=3&$select=name&$filter= (p1 eq 5) and (param2 gt 6) and startswith(code,'Once')$format=json"),
                "param2",
                "6",
                "hacked",
                "http:
    }

    @Test
    void shouldBeAbleToHandleURIwithoutQuery()
            throws URIException, NullPointerException, CloneNotSupportedException {
        URI sourceURI = new URI("http", null, "localhost", 15050, "/remoting/servlet.svc/Book");
        doTestInjectParameter(
                VARIANT_ODATA_FILTER_QUERY,
                sourceURI,
                "param2",
                "6",
                "hacked",
                "http:
    }

    @Test
    void shouldBeAbleToHandleURIwithoutPath()
            throws URIException, NullPointerException, CloneNotSupportedException {
        URI sourceURI = new URI("http", null, "localhost", 15050);
        doTestInjectParameter(
                VARIANT_ODATA_ID_QUERY,
                sourceURI,
                "param2",
                "6",
                "hacked",
                "http:
    }

    protected String setParameter(
            HttpMessage msg,
            String param,
            String value,
            Variant variant,
            NameValuePair
                    originalPair ) {
        return variant.setParameter(msg, originalPair, param, value);
    }

    private void doTestInjectParameter(
            Variant variant,
            URI sourceURI,
            String paramName,
            String originalValue,
            String hackValue,
            String expectedHackedURI)
            throws URIException, NullPointerException, CloneNotSupportedException {

        HttpMessage msg = new HttpMessage();
        msg.setRequestHeader(new HttpRequestHeader());

        NameValuePair originalPair =
                new NameValuePair(NameValuePair.TYPE_URL_PATH, paramName, originalValue, 1);
        msg.getRequestHeader().setURI((URI) sourceURI.clone());
        variant.setMessage(msg);

        String param = originalPair.getName(); 
        setParameter(msg, param, hackValue, variant, originalPair);

        URI hackedURI = msg.getRequestHeader().getURI();
        String hackedURIasStr = hackedURI.getURI();
        assertThat("RequestHeader.uri", hackedURIasStr, is(expectedHackedURI));
    }
}
