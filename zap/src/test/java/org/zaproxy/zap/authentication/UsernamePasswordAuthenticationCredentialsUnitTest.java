package org.zaproxy.zap.authentication;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.equalToIgnoringCase;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;
import net.sf.json.JSON;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.extension.api.ApiResponse;

class UsernamePasswordAuthenticationCredentialsUnitTest {

    private UsernamePasswordAuthenticationCredentials usernamePasswordAuthenticationCredentials;
    private UsernamePasswordAuthenticationCredentials notConfiguredInstance;
    private String username = "myUser";
    private String password = "myPass";

    @BeforeEach
    void setUp() {
        this.usernamePasswordAuthenticationCredentials =
                new UsernamePasswordAuthenticationCredentials(username, password);
        this.notConfiguredInstance = new UsernamePasswordAuthenticationCredentials();
    }

    @Test
    void shouldBeConfiguredIfUsernameAndPasswordAreNotNull() {

        boolean isConfigured = usernamePasswordAuthenticationCredentials.isConfigured();

        assertThat(isConfigured, is(true));
    }

    @Test
    void shouldNotBeConfiguredIfUsernameAndPasswordAreNull() {

        boolean isConfigured = notConfiguredInstance.isConfigured();

        assertThat(isConfigured, is(false));
    }

    @Test
    void shouldNotBeConfiguredIfPasswordIsNull() {

        UsernamePasswordAuthenticationCredentials credentials =
                new UsernamePasswordAuthenticationCredentials(username, null);

        boolean isConfigured = credentials.isConfigured();

        assertThat(isConfigured, is(false));
    }

    @Test
    void shouldThrowExceptionWhileEncodeWithFieldSeparator() {

        String fieldSeparator = "~";
        usernamePasswordAuthenticationCredentials =
                new UsernamePasswordAuthenticationCredentials(username, password);

        IllegalArgumentException e =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> usernamePasswordAuthenticationCredentials.encode(fieldSeparator));

        assertThat(e.getMessage(), containsString("separator"));
    }

    @Test
    void shouldEncodeMethodReturnNullPatternIfUsernameIsNull() {

        String nullPattern = "AA==";
        username = null;
        password = "something";
        String stringSeparator = "|";
        usernamePasswordAuthenticationCredentials =
                new UsernamePasswordAuthenticationCredentials(username, password);

        String encodedResult = usernamePasswordAuthenticationCredentials.encode(stringSeparator);

        assertThat(encodedResult, is(nullPattern));
    }

    @Test
    void shouldEncodeUsernameAndPasswordWithTheCorrectFieldSeparator() {

        List<String> someCorrectSeparators = Arrays.asList("-", "|", "/", "\\", "+");

        for (String correctSeparator : someCorrectSeparators) {
            String encodedUsernamePassword =
                    usernamePasswordAuthenticationCredentials.encode(correctSeparator);

            assertThat(
                    String.format("Failed to encode with '%s'", correctSeparator),
                    encodedUsernamePassword,
                    notNullValue());
            assertThat(
                    String.format("Failed to properly encode with '%s'", correctSeparator),
                    encodedUsernamePassword,
                    is("bXlVc2Vy~bXlQYXNz~"));
        }
    }

    @Test
    void shouldDecodeEmptyUsernameAndPassword() {

        String encodedCredentials = "~~";
        UsernamePasswordAuthenticationCredentials authCredentials =
                new UsernamePasswordAuthenticationCredentials();

        authCredentials.decode(encodedCredentials);

        assertThat(authCredentials.getUsername(), is(equalTo("")));
        assertThat(authCredentials.getPassword(), is(equalTo("")));
    }

    @Test
    void shouldApiResponseRepresentationReturnApiResponseWithValidNameAndJsonFormat() {

        ApiResponse apiResponse =
                usernamePasswordAuthenticationCredentials.getApiResponseRepresentation();
        JSON jsonRepresentation = apiResponse.toJSON();

        assertThat(apiResponse, notNullValue());
        assertThat(apiResponse.getName(), equalToIgnoringCase("credentials"));
        assertThat(
                jsonRepresentation.toString(),
                allOf(
                        containsString("username"),
                        containsString(username),
                        containsString("password"),
                        containsString(password),
                        containsString("type"),
                        containsString("UsernamePasswordAuthenticationCredentials")));
    }
}
