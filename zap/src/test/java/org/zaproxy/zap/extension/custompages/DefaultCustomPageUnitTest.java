package org.zaproxy.zap.extension.custompages;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.I18N;

class DefaultCustomPageUnitTest {

    private static final String TEST_MATCH_PATTERN = ".*Something went wrong.*";
    private static final String BASE64_TEST_PATTERN =
            new String(
                    Base64.getEncoder().encode(TEST_MATCH_PATTERN.getBytes(StandardCharsets.UTF_8)),
                    StandardCharsets.US_ASCII);

    @BeforeEach
    void setup() {
        Constant.messages = mock(I18N.class);
    }

    @Test
    void shouldEncodeCustomPage() {

        DefaultCustomPage customPage =
                new DefaultCustomPage(
                        0,
                        TEST_MATCH_PATTERN,
                        CustomPageMatcherLocation.RESPONSE_CONTENT,
                        true,
                        CustomPage.Type.ERROR_500,
                        true);

        String encodedCustomPage = DefaultCustomPage.encode(customPage);

        assertTrue(encodedCustomPage.equals(BASE64_TEST_PATTERN + ";1;true;1;true;"));
    }

    @Test
    void shouldDecodeCustomPage() {

        String encodedCustomPage = BASE64_TEST_PATTERN + ";1;true;1;true;";
        DefaultCustomPage expectedCustomPage =
                new DefaultCustomPage(
                        0,
                        TEST_MATCH_PATTERN,
                        CustomPageMatcherLocation.RESPONSE_CONTENT,
                        true,
                        CustomPage.Type.ERROR_500,
                        true);

        DefaultCustomPage customPage = DefaultCustomPage.decode(0, encodedCustomPage);

        assertCustomPagesMatch(expectedCustomPage, customPage);
    }

    @Test
    void shouldDecodeCustomPageWithDefaultTypeIfTypeIdInvalid() {

        DefaultCustomPage actual =
                DefaultCustomPage.decode(0, BASE64_TEST_PATTERN + ";1;true;15;true;");
        DefaultCustomPage expected =
                new DefaultCustomPage(
                        0,
                        TEST_MATCH_PATTERN,
                        CustomPageMatcherLocation.getCustomPagePageMatcherLocationWithId(1),
                        true,
                        CustomPage.Type.getDefaultType(),
                        true);

        assertCustomPagesMatch(expected, actual);
    }

    @Test
    void shouldDecodeCustomPageWithDefaultMatcherLocationIfMatcherLocationIdInvalid() {

        DefaultCustomPage actual =
                DefaultCustomPage.decode(0, BASE64_TEST_PATTERN + ";5;true;1;true;");
        DefaultCustomPage expected =
                new DefaultCustomPage(
                        0,
                        TEST_MATCH_PATTERN,
                        CustomPageMatcherLocation.getDefaultLocation(),
                        true,
                        CustomPage.Type.getCustomPageTypeWithId(1),
                        true);

        assertCustomPagesMatch(expected, actual);
    }

    @Test
    void shouldDecodeCustomPageWithIsRegexFalseWhenIsRegexComponentInvalid() {

        DefaultCustomPage actual =
                DefaultCustomPage.decode(0, BASE64_TEST_PATTERN + ";1;foo;1;true;");
        DefaultCustomPage expected =
                new DefaultCustomPage(
                        0,
                        TEST_MATCH_PATTERN,
                        CustomPageMatcherLocation.getCustomPagePageMatcherLocationWithId(1),
                        false,
                        CustomPage.Type.getCustomPageTypeWithId(1),
                        true);

        assertCustomPagesMatch(expected, actual);
    }

    @Test
    void shouldDecodeCustomPageWithEnabledFalseWhenEnabledComponentInvalid() {

        DefaultCustomPage actual =
                DefaultCustomPage.decode(0, BASE64_TEST_PATTERN + ";1;true;1;foo;");
        DefaultCustomPage expected =
                new DefaultCustomPage(
                        0,
                        TEST_MATCH_PATTERN,
                        CustomPageMatcherLocation.getCustomPagePageMatcherLocationWithId(1),
                        true,
                        CustomPage.Type.getCustomPageTypeWithId(1),
                        false);

        assertCustomPagesMatch(expected, actual);
    }

    private void assertCustomPagesMatch(CustomPage expected, CustomPage actual) {
        assertTrue(actual.getPageMatcher().equals(expected.getPageMatcher()));
        assertTrue(actual.getPageMatcherLocation().equals(expected.getPageMatcherLocation()));
        assertTrue(actual.isRegex() == expected.isRegex());
        assertTrue(actual.getType().equals(expected.getType()));
        assertTrue(actual.isEnabled() == expected.isEnabled());
    }
}
