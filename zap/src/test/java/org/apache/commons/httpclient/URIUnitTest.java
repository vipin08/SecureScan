package org.apache.commons.httpclient;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import org.junit.jupiter.api.Test;

class URIUnitTest {

    @Test
    void shouldReturnPortFromUri() throws Exception {

        URI uri = new URI("https:

        int port = uri.getPort();

        assertThat(port, is(equalTo(8080)));
    }

    @Test
    void shouldReturnPortFromUriWithUnderscoresInHostname() throws Exception {

        URI uri = new URI("http:

        int port = uri.getPort();

        assertThat(port, is(equalTo(3001)));
    }

    @Test
    void shouldCreateUriFromAuthority() throws Exception {

        URI uri = URI.fromAuthority("www.example.com:8080");

        assertThat(uri.getScheme(), is(nullValue()));
        assertThat(uri.getAuthority(), is(equalTo("www.example.com:8080")));
        assertThat(uri.getHost(), is(equalTo("www.example.com")));
        assertThat(uri.getPort(), is(equalTo(8080)));
        assertThat(uri.getPath(), is(nullValue()));
        assertThat(uri.toString(), is(equalTo("www.example.com:8080")));
    }

    @Test
    void shouldCreateUriFromAuthorityWithUnderscoresInHostname() throws Exception {

        URI uri = URI.fromAuthority("hive_test_00.example.com:443");

        assertThat(uri.getScheme(), is(nullValue()));
        assertThat(uri.getAuthority(), is(equalTo("hive_test_00.example.com:443")));
        assertThat(uri.getHost(), is(equalTo("hive_test_00.example.com")));
        assertThat(uri.getPort(), is(equalTo(443)));
        assertThat(uri.getPath(), is(nullValue()));
        assertThat(uri.toString(), is(equalTo("hive_test_00.example.com:443")));
    }
}
