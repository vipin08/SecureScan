package org.zaproxy.zap.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import net.sf.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.extension.api.ApiException;

class ApiUtilsUnitTest {

    private static final String HOST = "example.com";

    @Test
    void shouldThrowNullPointerExceptionWhenGettingIntFromNullParams() {

        JSONObject params = null;

        assertThrows(NullPointerException.class, () -> ApiUtils.getIntParam(params, "name"));
    }

    @Test
    void shouldThrowMissingParameterWhenGettingIntIfMissingParam() {

        String name = "ParamNotInObject";
        JSONObject params = new JSONObject();

        ApiException e = assertThrows(ApiException.class, () -> ApiUtils.getIntParam(params, name));
        assertThat(e.getType(), is(equalTo(ApiException.Type.MISSING_PARAMETER)));
    }

    @Test
    void shouldThrowIllegalParameterWhenGettingIntIfParamNotInt() {

        String name = "ParamNotInt";
        JSONObject params = new JSONObject();
        params.put(name, "String");

        ApiException e = assertThrows(ApiException.class, () -> ApiUtils.getIntParam(params, name));
        assertThat(e.getType(), is(equalTo(ApiException.Type.ILLEGAL_PARAMETER)));
    }

    @Test
    void shouldReturnIntValueWhenGettingInt() throws Exception {

        String name = "ParamInt";
        int value = 0;
        JSONObject params = new JSONObject();
        params.put(name, value);

        int obtainedValue = ApiUtils.getIntParam(params, name);

        assertThat(obtainedValue, is(equalTo(value)));
    }

    @Test
    void shouldThrowNullPointerExceptionWhenGettingBooleanFromNullParams() {

        JSONObject params = null;

        assertThrows(NullPointerException.class, () -> ApiUtils.getBooleanParam(params, "name"));
    }

    @Test
    void shouldThrowMissingParameterWhenGettingBooleanIfMissingParam() {

        String name = "ParamNotInObject";
        JSONObject params = new JSONObject();

        ApiException e =
                assertThrows(ApiException.class, () -> ApiUtils.getBooleanParam(params, name));
        assertThat(e.getType(), is(equalTo(ApiException.Type.MISSING_PARAMETER)));
    }

    @Test
    void shouldThrowIllegalParameterWhenGettingBooleanIfParamNotBoolean() {

        String name = "ParamNotBoolean";
        JSONObject params = new JSONObject();
        params.put(name, "String");

        ApiException e =
                assertThrows(ApiException.class, () -> ApiUtils.getBooleanParam(params, name));
        assertThat(e.getType(), is(equalTo(ApiException.Type.ILLEGAL_PARAMETER)));
    }

    @Test
    void shouldReturnBooleanValueWhenGettingBoolean() throws Exception {

        String name = "ParamBoolean";
        boolean value = true;
        JSONObject params = new JSONObject();
        params.put(name, value);

        boolean obtainedValue = ApiUtils.getBooleanParam(params, name);

        assertThat(obtainedValue, is(equalTo(value)));
    }

    @Test
    void shouldThrowExceptionWhenGettingAuthorityFromNullSite() {

        String nullSite = null;

        assertThrows(NullPointerException.class, () -> ApiUtils.getAuthority(nullSite));
    }

    @Test
    void shouldReturnEmptySiteWhenGettingAuthorityFromEmptySite() {

        String emptySite = "";

        String authority = ApiUtils.getAuthority(emptySite);

        assertThat(authority, is(equalTo(emptySite)));
    }

    @Test
    void shouldNotRemovePortWhenGettingAuthorityFromSite() {

        String siteWithPort = HOST + ":8080";

        String authority = ApiUtils.getAuthority(siteWithPort);

        assertThat(authority, is(equalTo(siteWithPort)));
    }

    @Test
    void shouldRemoveHttpSchemeAndAddDefaultPortWhenGettingAuthorityFromSite() {

        String site = "http:

        String authority = ApiUtils.getAuthority(site);

        assertThat(authority, is(equalTo(HOST + ":80")));
    }

    @Test
    void shouldRemoveSecureHttpSchemeAndKeepNonDefaultPortWhenGettingAuthorityFromSite() {

        String site = "https:

        String authority = ApiUtils.getAuthority(site);

        assertThat(authority, is(equalTo(HOST + ":8443")));
    }

    @Test
    void shouldRemoveSecureHttpSchemeAndAddDefaultPortWhenGettingAuthorityFromSite() {

        String site = "https:

        String authority = ApiUtils.getAuthority(site);

        assertThat(authority, is(equalTo(HOST + ":443")));
    }

    @Test
    void shouldIgnoreEmptyPathComponentWhenGettingAuthorityFromSite() {

        String site = HOST;

        String authority = ApiUtils.getAuthority(site);

        assertThat(authority, is(equalTo(HOST + ":80")));
    }

    @Test
    void shouldRemoveNonEmptyPathComponentWhenGettingAuthorityFromSite() {

        String site = HOST + "/path";

        String authority = ApiUtils.getAuthority(site);

        assertThat(authority, is(equalTo(HOST + ":80")));
    }
}
