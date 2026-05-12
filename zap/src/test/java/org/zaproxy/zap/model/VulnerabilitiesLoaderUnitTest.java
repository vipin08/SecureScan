package org.zaproxy.zap.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.testutils.TestUtils;

@SuppressWarnings("removal")
class VulnerabilitiesLoaderUnitTest extends TestUtils {

    private static final Path DIRECTORY =
            getResourcePath("/vulnerabilities/", VulnerabilitiesLoaderUnitTest.class);
    private static final Path DIRECTORY_INVALID =
            getResourcePath("/vulnerabilities/invalid", VulnerabilitiesLoaderUnitTest.class);
    private static final String FILE_NAME = "vulnerabilities-test";
    private static final String FILE_EXTENSION = ".xml";

    VulnerabilitiesLoader loader;

    @Test
    void shouldThrownExceptionIfDirectoryIsNull() {

        Path directory = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> new VulnerabilitiesLoader(directory, FILE_NAME, FILE_EXTENSION));
    }

    @Test
    void shouldThrownExceptionIfFileNameIsNull() {

        String fileName = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> new VulnerabilitiesLoader(DIRECTORY, fileName, FILE_EXTENSION));
    }

    @Test
    void shouldThrownExceptionIfFileNameIsEmpty() {

        String fileName = "";

        assertThrows(
                IllegalArgumentException.class,
                () -> new VulnerabilitiesLoader(DIRECTORY, fileName, FILE_EXTENSION));
    }

    @Test
    void shouldThrownExceptionIfFileExtensionIsNull() {

        String fileExtension = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> new VulnerabilitiesLoader(DIRECTORY, FILE_NAME, fileExtension));
    }

    @Test
    void shouldThrownExceptionIfFileExtensionIsEmpty() {

        String fileExtension = "";

        assertThrows(
                IllegalArgumentException.class,
                () -> new VulnerabilitiesLoader(DIRECTORY, FILE_NAME, fileExtension));
    }

    @Test
    void shouldReturnEmptyListIfVulnerabilitiesFileNotFound() {

        loader = new VulnerabilitiesLoader(DIRECTORY, "FileNotFound", ".NoExtension");

        List<Vulnerability> vulnerabilities = loader.load(Locale.ROOT);

        assertThat(vulnerabilities, is(empty()));
    }

    @Test
    void shouldReturnListWithVulnerabilitiesForDefaultLocale() {

        loader = new VulnerabilitiesLoader(DIRECTORY, FILE_NAME, FILE_EXTENSION);

        List<Vulnerability> vulnerabilities = loader.load(Locale.ROOT);

        assertThat(vulnerabilities.size(), is(equalTo(2)));

        Vulnerability wasc1 = vulnerabilities.get(0);
        assertThat(wasc1.getId(), is(equalTo("wasc_1")));
        assertThat(wasc1.getAlert(), is(equalTo("Locale default")));
        assertThat(wasc1.getDescription(), is(equalTo("Description default")));
        assertThat(wasc1.getSolution(), is(equalTo("Solution default")));
        assertThat(wasc1.getReferences().size(), is(equalTo(2)));
        assertThat(wasc1.getReferences().get(0), is(equalTo("Reference default 1")));
        assertThat(wasc1.getReferences().get(1), is(equalTo("Reference default 2")));

        Vulnerability wasc2 = vulnerabilities.get(1);
        assertThat(wasc2.getId(), is(equalTo("wasc_2")));
        assertThat(wasc2.getAlert(), is(equalTo("Alert 2")));
        assertThat(wasc2.getDescription(), is(equalTo("Description 2")));
        assertThat(wasc2.getSolution(), is(equalTo("Solution 2")));
        assertThat(wasc2.getReferences().size(), is(equalTo(1)));
        assertThat(wasc2.getReferences().get(0), is(equalTo("Reference 2")));
    }

    @Test
    void shouldLoadFileWithSameLanguageCountryWhenAvailable() {

        Locale locale = new Locale.Builder().setLanguage("nl").setRegion("NL").build();
        loader = new VulnerabilitiesLoader(DIRECTORY, FILE_NAME, FILE_EXTENSION);

        List<Vulnerability> vulnerabilities = loader.load(locale);

        assertThat(vulnerabilities, is(not(empty())));
        assertThat(vulnerabilities.get(0).getAlert(), is(equalTo("Locale nl_NL")));
    }

    @Test
    void shouldLoadDefaultFileEvenIfFileWithSameLanguageButDifferentCountryIsAvailable() {

        Locale.setDefault(new Locale.Builder().setLanguage("nl").setRegion("XX").build());
        Locale locale = new Locale.Builder().setLanguage("nl").setRegion("XX").build();
        loader = new VulnerabilitiesLoader(DIRECTORY, FILE_NAME, FILE_EXTENSION);

        List<Vulnerability> vulnerabilities = loader.load(locale);

        assertThat(vulnerabilities, is(not(empty())));
        assertThat(vulnerabilities.get(0).getAlert(), is(equalTo("Locale default")));
    }

    @Test
    void shouldLoadFileWithOnlyLanguageMatchWhenLanguageCountryNotAvailable() {

        Locale locale = new Locale.Builder().setLanguage("es").setRegion("AR").build();
        loader = new VulnerabilitiesLoader(DIRECTORY, FILE_NAME, FILE_EXTENSION);

        List<Vulnerability> vulnerabilities = loader.load(locale);

        assertThat(vulnerabilities, is(not(empty())));
        assertThat(vulnerabilities.get(0).getAlert(), is(equalTo("Locale es")));
    }

    @Test
    void shouldReturnEmptyListIfFoundFileIsEmpty() {

        loader = new VulnerabilitiesLoader(DIRECTORY_INVALID, FILE_NAME + "-empty", FILE_EXTENSION);

        List<Vulnerability> vulnerabilities = loader.load(Locale.ROOT);

        assertThat(vulnerabilities, is(empty()));
    }

    @Test
    void shouldReturnEmptyListIfFoundFileIsNotValidXml() {

        loader =
                new VulnerabilitiesLoader(
                        DIRECTORY_INVALID, FILE_NAME + "-invalid-xml", FILE_EXTENSION);

        List<Vulnerability> vulnerabilities = loader.load(Locale.ROOT);

        assertThat(vulnerabilities, is(empty()));
    }
}
