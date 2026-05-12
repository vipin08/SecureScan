package org.zaproxy.zap.utils;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.view.ViewLocale;

public final class LocaleUtils {

    private static final Logger LOGGER = LogManager.getLogger(LocaleUtils.class);

    private static final String MESSAGES_BASE_FILENAME = Constant.MESSAGES_PREFIX + "_";

    private static final String DEFAULT_LOCALE = "en_GB";

    private LocaleUtils() {}

    public static final String LANGUAGE_LOCALE_REGEX = "[a-zA-Z]{2,8}";

    public static final String COUNTRY_LOCALE_REGEX = "[a-zA-Z]{2}|[0-9]{3}";

    public static <R> R findResource(
            String fileName, String fileExtension, Locale locale, Function<String, R> function) {
        return findResource(fileName, fileExtension, "", locale, function);
    }

    public static <R> R findResource(
            ResourceBundle.Control control,
            String fileName,
            String fileExtension,
            Locale locale,
            Function<String, R> function) {
        return findResource(control, fileName, fileExtension, "", locale, function);
    }

    public static <R> R findResource(
            String fileName,
            String fileExtension,
            String localeToken,
            Locale locale,
            Function<String, R> function) {
        return findResource(
                new ZapResourceBundleControl(),
                fileName,
                fileExtension,
                localeToken,
                locale,
                function);
    }

    public static <R> R findResource(
            ResourceBundle.Control control,
            String fileName,
            String fileExtension,
            String localeToken,
            Locale locale,
            Function<String, R> function) {
        Set<Locale> candidateLocales = new LinkedHashSet<>();
        candidateLocales.addAll(control.getCandidateLocales("", locale));
        Locale fallbackLocale = control.getFallbackLocale("", locale);
        if (fallbackLocale != null) {
            candidateLocales.addAll(control.getCandidateLocales("", fallbackLocale));
        }
        for (Locale candidateLocale : candidateLocales) {
            String strLocale = control.toBundleName("", candidateLocale);
            String prefix = fileName;
            if (localeToken != null && !localeToken.isEmpty()) {
                prefix =
                        prefix.replaceAll(
                                Pattern.quote(localeToken), Matcher.quoteReplacement(strLocale));
            }
            R result = function.apply(control.toResourceName(prefix + strLocale, fileExtension));
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    public static Pattern createMessagesPropertiesFilePattern() {
        return createResourceFilesPattern(Constant.MESSAGES_PREFIX, Constant.MESSAGES_EXTENSION);
    }

    public static String createResourceFilesRegex(String fileName, String fileExtension) {
        if (fileName == null) {
            throw new IllegalArgumentException("Parameter fileName must not be null.");
        }
        if (fileExtension == null) {
            throw new IllegalArgumentException("Parameter fileExtension must not be null.");
        }

        StringBuilder strBuilder =
                new StringBuilder(
                        fileName.length()
                                + LANGUAGE_LOCALE_REGEX.length()
                                + COUNTRY_LOCALE_REGEX.length()
                                + fileExtension.length()
                                + 13);
        strBuilder.append(Pattern.quote(fileName));
        strBuilder.append("(?:_").append(LANGUAGE_LOCALE_REGEX);
        strBuilder.append("(?:_").append(COUNTRY_LOCALE_REGEX).append(")?").append(")?");
        strBuilder.append(Pattern.quote(fileExtension));
        strBuilder.append('$');
        return strBuilder.toString();
    }

    public static Pattern createResourceFilesPattern(String fileName, String fileExtension) {
        return Pattern.compile(createResourceFilesRegex(fileName, fileExtension));
    }

    public static List<String> getAvailableLocales() {
        List<String> locales = readAvailableLocales();
        Collections.sort(locales);

        locales.add(0, DEFAULT_LOCALE);

        return locales;
    }

    private static List<String> readAvailableLocales() {
        File dir = new File(Constant.getZapInstall(), Constant.LANG_DIR);
        if (!dir.exists()) {
            LOGGER.debug(
                    "Skipping read of available locales, the directory does not exist: {}",
                    dir.getAbsolutePath());
            return new ArrayList<>(0);
        }

        FilenameFilter filter = new MessagesPropertiesFilenameFilter();
        String[] files = dir.list(filter);

        if (files == null || files.length == 0) {
            LOGGER.warn("No Messages files in directory {}", dir.getAbsolutePath());
            return new ArrayList<>(0);
        }

        List<String> locales = new ArrayList<>(files.length);

        final int baseFilenameLength = MESSAGES_BASE_FILENAME.length();
        for (String file : Arrays.asList(files)) {
            if (file.startsWith(MESSAGES_BASE_FILENAME)) {
                locales.add(file.substring(baseFilenameLength, file.indexOf(".")));
            }
        }
        return locales;
    }

    public static ViewLocale getViewLocale(String locale) {
        return new ViewLocale(locale, getLocalDisplayName(locale));
    }

    public static List<ViewLocale> getAvailableViewLocales() {
        List<String> locales = readAvailableLocales();

        List<ViewLocale> localesUI = new ArrayList<>();
        if (!locales.isEmpty()) {
            Map<String, Long> languageCount =
                    locales.stream()
                            .map(LocaleUtils::getLanguage)
                            .collect(
                                    Collectors.groupingBy(
                                            Function.identity(), Collectors.counting()));
            for (String locale : locales) {
                boolean duplicatedLanguage = languageCount.get(getLanguage(locale)) != 1;
                localesUI.add(
                        new ViewLocale(locale, getLocalDisplayName(locale, duplicatedLanguage)));
            }

            Collections.sort(
                    localesUI,
                    new Comparator<ViewLocale>() {

                        @Override
                        public int compare(ViewLocale o1, ViewLocale o2) {
                            return o1.toString().compareTo(o2.toString());
                        }
                    });
        }

        localesUI.add(0, new ViewLocale(DEFAULT_LOCALE, getLocalDisplayName(DEFAULT_LOCALE)));

        return localesUI;
    }

    private static String getLanguage(String locale) {
        return locale.split("_", 2)[0];
    }

    public static String getLocalDisplayName(String locale) {
        return getLocalDisplayName(locale, false);
    }

    private static String getLocalDisplayName(String locale, boolean useDisplayName) {
        String desc = "" + locale;
        if (locale != null) {
            String[] langArray = locale.split("_");
            if (langArray.length > 3) {
                return desc;
            }

            Locale.Builder builder = new Locale.Builder().setLanguage(langArray[0]);
            if (langArray.length >= 2) {
                builder.setRegion(langArray[1]);
            }
            if (langArray.length == 3) {
                builder.setVariant(langArray[2]);
            }
            Locale loc = builder.build();
            if (useDisplayName) {
                return loc.getDisplayName(loc);
            }
            desc = loc.getDisplayLanguage(loc);
        }
        return desc;
    }

    private static final class MessagesPropertiesFilenameFilter implements FilenameFilter {
        private final Pattern messagesPropertiesPattern = createMessagesPropertiesFilePattern();

        @Override
        public boolean accept(File dir, String name) {
            return messagesPropertiesPattern.matcher(name).matches();
        }
    }
}
