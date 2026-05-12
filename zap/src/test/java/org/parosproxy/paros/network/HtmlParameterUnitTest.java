package org.parosproxy.paros.network;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.zaproxy.zap.network.HttpBodyTestUtils;

class HtmlParameterUnitTest extends HttpBodyTestUtils {

    private static final HtmlParameter.Type NON_NULL_TYPE = HtmlParameter.Type.url;
    private static final String NON_NULL_NAME = "name";
    private static final String NON_NULL_VALUE = "value";

    @Test
    void shouldFailToCreateHtmlParameterWithNullCookieLine() {

        String cookieLine = null;

        assertThrows(IllegalArgumentException.class, () -> new HtmlParameter(cookieLine));
    }

    @Test
    void shouldFailToCreateHtmlParameterWithNullType() {

        HtmlParameter.Type type = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> new HtmlParameter(type, NON_NULL_NAME, NON_NULL_VALUE));
    }

    @Test
    void shouldFailToCreateHtmlParameterWithNullName() {

        String name = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> new HtmlParameter(NON_NULL_TYPE, name, NON_NULL_VALUE));
    }

    @Test
    void shouldFailToSetNullType() {

        HtmlParameter parameter = new HtmlParameter(NON_NULL_TYPE, NON_NULL_NAME, NON_NULL_VALUE);

        assertThrows(IllegalArgumentException.class, () -> parameter.setType(null));
    }

    @Test
    void shouldFailToSetNullName() {

        HtmlParameter parameter = new HtmlParameter(NON_NULL_TYPE, NON_NULL_NAME, NON_NULL_VALUE);

        assertThrows(IllegalArgumentException.class, () -> parameter.setName(null));
    }

    @Test
    void shouldSetNullValue() {

        HtmlParameter parameter = new HtmlParameter(NON_NULL_TYPE, NON_NULL_NAME, NON_NULL_VALUE);

        parameter.setValue(null);

        assertThat(parameter.getName(), is(equalTo(NON_NULL_NAME)));
        assertThat(parameter.getValue(), is(equalTo(null)));
    }

    @Test
    void shouldCreateHtmlParameterWithNullValue() {

        String value = null;

        HtmlParameter parameter = new HtmlParameter(NON_NULL_TYPE, NON_NULL_NAME, value);

        assertThat(parameter.getName(), is(equalTo(NON_NULL_NAME)));
        assertThat(parameter.getValue(), is(equalTo(value)));
    }

    @Test
    void shouldCreateEmptyCookieWithEmptyCookieLine() {

        String cookieLine = "";

        HtmlParameter parameter = new HtmlParameter(cookieLine);

        assertThat(parameter.getType(), is(equalTo(HtmlParameter.Type.cookie)));
        assertThat(parameter.getName(), is(equalTo("")));
        assertThat(parameter.getValue(), is(equalTo("")));
    }

    @Test
    void shouldCreateCookieWithEmptyNameIfCookieLineHasJustValue() {

        String cookieLine = "value";

        HtmlParameter parameter = new HtmlParameter(cookieLine);

        assertThat(parameter.getType(), is(equalTo(HtmlParameter.Type.cookie)));
        assertThat(parameter.getName(), is(equalTo("")));
        assertThat(parameter.getValue(), is(equalTo("value")));
    }

    @Test
    void shouldCreateCookieWithEmptyValueIfCookieLineHasJustName() {

        String cookieLine = "name=";

        HtmlParameter parameter = new HtmlParameter(cookieLine);

        assertThat(parameter.getType(), is(equalTo(HtmlParameter.Type.cookie)));
        assertThat(parameter.getName(), is(equalTo("name")));
        assertThat(parameter.getValue(), is(equalTo("")));
    }

    @Test
    void shouldCreateEmptyCookieIfIfCookieLineHasEmptyNameAndValue() {

        String cookieLine = "=";

        HtmlParameter parameter = new HtmlParameter(cookieLine);

        assertThat(parameter.getType(), is(equalTo(HtmlParameter.Type.cookie)));
        assertThat(parameter.getName(), is(equalTo("")));
        assertThat(parameter.getValue(), is(equalTo("")));
    }

    @Test
    void shouldCreateCookieWithNameAndValueFromCookieLine() {

        String cookieLine = "name=value";

        HtmlParameter parameter = new HtmlParameter(cookieLine);

        assertThat(parameter.getType(), is(equalTo(HtmlParameter.Type.cookie)));
        assertThat(parameter.getName(), is(equalTo("name")));
        assertThat(parameter.getValue(), is(equalTo("value")));
    }

    @Test
    void shouldCreateCookieWithFlagsFromAttributesInCookieLine() {

        String cookieLine = "name=value; attribute1; attribute2=value2";

        HtmlParameter parameter = new HtmlParameter(cookieLine);

        assertThat(parameter.getType(), is(equalTo(HtmlParameter.Type.cookie)));
        assertThat(parameter.getName(), is(equalTo("name")));
        assertThat(parameter.getValue(), is(equalTo("value")));
        assertThat(parameter.getFlags(), containsInAnyOrder("attribute1", "attribute2=value2"));
    }

    @Test
    void shouldOrderByTypeFirst() {

        HtmlParameter p1 =
                new HtmlParameter(HtmlParameter.Type.cookie, NON_NULL_NAME, NON_NULL_VALUE);
        HtmlParameter p2 = new HtmlParameter(HtmlParameter.Type.url, NON_NULL_NAME, NON_NULL_VALUE);

        assertThat(p1.compareTo(p2), is(equalTo(-2)));
        assertThat(p2.compareTo(p1), is(equalTo(2)));
    }

    @Test
    void shouldOrderByTypeThenName() {

        HtmlParameter pA = new HtmlParameter(HtmlParameter.Type.url, "A", NON_NULL_VALUE);
        HtmlParameter pB = new HtmlParameter(HtmlParameter.Type.url, "B", NON_NULL_VALUE);

        assertThat(pA.compareTo(pB), is(equalTo(-1)));
        assertThat(pB.compareTo(pA), is(equalTo(1)));
    }

    @Test
    void shouldOrderByTypeThenNameThenValue() {

        HtmlParameter pA = new HtmlParameter(HtmlParameter.Type.url, NON_NULL_NAME, "A");
        HtmlParameter pB = new HtmlParameter(HtmlParameter.Type.url, NON_NULL_NAME, "B");
        HtmlParameter pNull = new HtmlParameter(HtmlParameter.Type.url, NON_NULL_NAME, null);

        assertThat(pA.compareTo(pB), is(equalTo(-1)));
        assertThat(pB.compareTo(pA), is(equalTo(1)));
        assertThat(pA.compareTo(pNull), is(equalTo(1)));
        assertThat(pNull.compareTo(pA), is(equalTo(-1)));
    }
}
