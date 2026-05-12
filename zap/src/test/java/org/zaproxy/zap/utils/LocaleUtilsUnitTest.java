package org.zaproxy.zap.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.view.ViewLocale;

class LocaleUtilsUnitTest {

    private static final ResourceBundle.Control HELPER_CONTROL =
            ResourceBundle.Control.getControl(ResourceBundle.Control.FORMAT_DEFAULT);

    private static final Locale LOCALE_SPAIN =
            new Locale.Builder().setLanguage("es").setRegion("ES").build();

    private static final String FILE_NAME = "FileName";
    private static final String FILE_EXTENSION = ".extension";

    @Test
    void shouldThrowExceptionWhenGettingResourceFilesRegexWithNullFileName() {

        String nullFileName = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> LocaleUtils.createResourceFilesRegex(nullFileName, FILE_EXTENSION));
    }

    @Test
    void shouldThrowExceptionWhenGettingResourceFilesRegexWithNullFileExtension() {

        String nullFileExtension = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> LocaleUtils.createResourceFilesRegex(FILE_NAME, nullFileExtension));
    }

    @Test
    void shouldReturnValidRegexWhenGettingResourceFilesRegexWithNonNullFileNameAndFileExtension() {

        String regex = LocaleUtils.createResourceFilesRegex(FILE_NAME, FILE_EXTENSION);

        assertDoesNotThrow(() -> Pattern.compile(regex));
    }

    @Test
    void shouldAcceptFileNameWithSpecialRegexCharsWhenGettingResourceFilesRegex() {

        String fileNameWithSpecialRegexChars = "?]|*-)(^[:.";

        assertDoesNotThrow(
                () ->
                        Pattern.compile(
                                LocaleUtils.createResourceFilesRegex(
                                        fileNameWithSpecialRegexChars, FILE_EXTENSION)));
    }

    @Test
    void shouldAcceptFileExtensionWithSpecialRegexCharsWhenGettingResourceFilesRegex() {

        String fileExtensionWithSpecialRegexChars = "?]|*-)(^[:.";

        assertDoesNotThrow(
                () ->
                        Pattern.compile(
                                LocaleUtils.createResourceFilesRegex(
                                        FILE_NAME, fileExtensionWithSpecialRegexChars)));
    }

    @Test
    void shouldProduceSameRegexForCreateResourceFilesRegexAsCreateResourceFilesPattern() {

        String regex = LocaleUtils.createResourceFilesRegex(FILE_NAME, FILE_EXTENSION);
        Pattern pattern = LocaleUtils.createResourceFilesPattern(FILE_NAME, FILE_EXTENSION);

        String patternRegex = pattern.toString();

        assertThat(regex, is(equalTo(patternRegex)));
    }

    @Test
    void shouldMatchValidResourceFilesWithCreatedResourceFilesPattern() {

        String[] resourceFiles = {
            "FileName.extension",
            "FileName_en.extension",
            "FileName_en_GB.extension",
            "FileName_ar_SA.extension",
            "FileName_fil_PH.extension",
            "FileName_zh_CN.extension"
        };

        Pattern pattern = LocaleUtils.createResourceFilesPattern(FILE_NAME, FILE_EXTENSION);

        for (String file : resourceFiles) {
            assertThat(file, pattern.matcher(file).matches(), is(equalTo(true)));
        }
    }

    @Test
    void shouldNotMatchInvalidResourceFilesWithCreatedResourceFilesPattern() {

        String[] resourceFiles = {
            "Vulnerabilities.xml",
            "Vulnerabilities_en.xml",
            "Vulnerabilities_en_GB.xml",
            "OtherFile_ar_SA.properties",
            "fileName.ext"
        };

        Pattern pattern = LocaleUtils.createResourceFilesPattern(FILE_NAME, FILE_EXTENSION);

        for (String file : resourceFiles) {
            assertThat(file, pattern.matcher(file).matches(), is(equalTo(false)));
        }
    }

    @Test
    void shouldMatchValidMessagesPropertiesFilesWithCreateMessagesPropertiesFilePattern() {

        String[] resourceFiles = {
            "Messages.properties",
            "Messages_en.properties",
            "Messages_en_GB.properties",
            "Messages_ar_SA.properties",
            "Messages_fil_PH.properties",
            "Messages_zh_CN.properties"
        };

        Pattern pattern = LocaleUtils.createMessagesPropertiesFilePattern();

        for (String file : resourceFiles) {
            assertThat(file, pattern.matcher(file).matches(), is(equalTo(true)));
        }
    }

    @Test
    void shouldNotMatchInvalidMessagesPropertiesFilesWithCreateMessagesPropertiesFilePattern() {

        String[] resourceFiles = {
            "Vulnerabilities.xml",
            "Vulnerabilities_en.xml",
            "Vulnerabilities_en_GB.xml",
            "OtherFile_ar_SA.properties",
            "messages.properties"
        };

        Pattern pattern = LocaleUtils.createMessagesPropertiesFilePattern();

        for (String file : resourceFiles) {
            assertThat(file, pattern.matcher(file).matches(), is(equalTo(false)));
        }
    }

    @Test
    void shouldAvailableLocalesBeNonEmpty() {

        List<String> locales = LocaleUtils.getAvailableLocales();

        assertThat(locales, is(not(empty())));
    }

    @Test
    void shouldHaveEnglishAsFirstAvailableLocale() {

        List<String> locales = LocaleUtils.getAvailableLocales();

        String firstAvailableLocale = locales.get(0);

        assertThat(firstAvailableLocale, is(equalTo("en_GB")));
    }

    @Test
    void shouldHaveDuplicatedLanguagesWithCountry(@TempDir Path tempDir) throws Exception {

        Path installDir = tempDir.resolve("zap");
        Constant.setZapInstall(installDir.toString());
        Path langDir = Files.createDirectories(installDir.resolve(Constant.LANG_DIR));
        Files.createFile(langDir.resolve("Messages_pt_BR.properties"));
        Files.createFile(langDir.resolve("Messages_pt_PT.properties"));

        List<ViewLocale> locales = LocaleUtils.getAvailableViewLocales();

        List<String> displayNames =
                locales.stream().map(ViewLocale::toString).collect(Collectors.toUnmodifiableList());
        assertThat(displayNames, contains("English", "português (Brasil)", "português (Portugal)"));
    }

    @Test
    void shouldFindResourcesWithDefaultControl() {
        Locale defaultLocale = Locale.getDefault();
        try {

            Locale.setDefault(Locale.FRANCE);
            List<String> resources = new ArrayList<>();

            LocaleUtils.findResource(
                    "org.example.file",
                    "ext",
                    LOCALE_SPAIN,
                    r -> {
                        resources.add(r);
                        return null;
                    });

            assertThat(
                    resources,
                    contains(
                            "org/example/file_es_ES.ext",
                            "org/example/file_es.ext",
                            "org/example/file.ext",
                            "org/example/file_fr_FR.ext",
                            "org/example/file_fr.ext"));
        } finally {
            Locale.setDefault(defaultLocale);
        }
    }

    @Test
    void shouldFindResourcesWithDefaultControlAndLocaleTokenReplaced() {
        Locale defaultLocale = Locale.getDefault();
        try {

            Locale.setDefault(Locale.FRANCE);
            List<String> resources = new ArrayList<>();

            LocaleUtils.findResource(
                    "org.example.dir%LC%.file",
                    "ext",
                    "%LC%",
                    LOCALE_SPAIN,
                    r -> {
                        resources.add(r);
                        return null;
                    });

            assertThat(
                    resources,
                    contains(
                            "org/example/dir_es_ES/file_es_ES.ext",
                            "org/example/dir_es/file_es.ext",
                            "org/example/dir/file.ext",
                            "org/example/dir_fr_FR/file_fr_FR.ext",
                            "org/example/dir_fr/file_fr.ext"));
        } finally {
            Locale.setDefault(defaultLocale);
        }
    }

    @Test
    void shouldFindResourcesWithGivenControlWithoutFallbackLocale() {

        ResourceBundle.Control control = mockResourceBundleControl();
        List<String> resources = new ArrayList<>();

        LocaleUtils.findResource(
                control,
                "org.example.file",
                "ext",
                LOCALE_SPAIN,
                r -> {
                    resources.add(r);
                    return null;
                });

        assertThat(
                resources,
                contains(
                        "org/example/file_es_ES.ext",
                        "org/example/file_es.ext",
                        "org/example/file.ext"));
    }

    @Test
    void shouldFindResourcesWithGivenControlAndFallbackLocale() {

        ResourceBundle.Control control = mockResourceBundleControl();
        given(control.getFallbackLocale(anyString(), any())).willReturn(Locale.FRANCE);
        List<String> resources = new ArrayList<>();

        LocaleUtils.findResource(
                control,
                "org.example.file",
                "ext",
                LOCALE_SPAIN,
                r -> {
                    resources.add(r);
                    return null;
                });

        assertThat(
                resources,
                contains(
                        "org/example/file_es_ES.ext",
                        "org/example/file_es.ext",
                        "org/example/file.ext",
                        "org/example/file_fr_FR.ext",
                        "org/example/file_fr.ext"));
    }

    @Test
    void shouldFindResourcesWithGivenControlAndLocaleTokenReplaced() {

        ResourceBundle.Control control = mockResourceBundleControl();
        List<String> resources = new ArrayList<>();

        LocaleUtils.findResource(
                control,
                "org.example.dir%LC%.file",
                "ext",
                "%LC%",
                LOCALE_SPAIN,
                r -> {
                    resources.add(r);
                    return null;
                });

        assertThat(
                resources,
                contains(
                        "org/example/dir_es_ES/file_es_ES.ext",
                        "org/example/dir_es/file_es.ext",
                        "org/example/dir/file.ext"));
    }

    private static ResourceBundle.Control mockResourceBundleControl() {
        ResourceBundle.Control control = mock(ResourceBundle.Control.class);
        when(control.getCandidateLocales(anyString(), any()))
                .thenAnswer(
                        invocation -> {
                            Object[] args = invocation.getArguments();
                            return HELPER_CONTROL.getCandidateLocales(
                                    (String) args[0], (Locale) args[1]);
                        });
        when(control.toBundleName(anyString(), any()))
                .thenAnswer(
                        invocation -> {
                            Object[] args = invocation.getArguments();
                            return HELPER_CONTROL.toBundleName((String) args[0], (Locale) args[1]);
                        });
        when(control.toResourceName(anyString(), anyString()))
                .thenAnswer(
                        invocation -> {
                            Object[] args = invocation.getArguments();
                            return HELPER_CONTROL.toResourceName(
                                    (String) args[0], (String) args[1]);
                        });
        return control;
    }
}
