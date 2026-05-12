package org.zaproxy.zap.utils;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;

public class I18N {

    private ResourceBundle stdMessages = null;

    private ResourceBundle fallbackStdMessages;

    private Locale locale = null;
    private Map<String, ResourceBundle> addonMessages = new HashMap<>();

    private Set<String> missingKeys = Collections.synchronizedSet(new HashSet<>());

    private URLClassLoader langClassLoader;

    private static final Logger LOGGER = LogManager.getLogger(I18N.class);

    public I18N(Locale locale) {
        langClassLoader = createLangClassLoader();
        setLocale(locale);
    }

    private static URLClassLoader createLangClassLoader() {
        Path langDir = Paths.get(Constant.getZapInstall(), Constant.LANG_DIR);
        if (Files.exists(langDir)) {
            try {
                return new URLClassLoader(new URL[] {langDir.toUri().toURL()});
            } catch (MalformedURLException e) {
                LOGGER.warn("Failed to convert path {}", langDir, e);
            }
        }
        return null;
    }

    public ResourceBundle getCoreResourceBundle() {
        return this.stdMessages;
    }

    public void addMessageBundle(String prefix, ResourceBundle bundle) {
        LOGGER.debug("Adding message bundle with prefix: {}", prefix);
        if (addonMessages.containsKey(prefix)) {
            LOGGER.error("Adding message bundle with duplicate prefix: {}", prefix);
        }
        addonMessages.put(prefix, bundle);
    }

    public void removeMessageBundle(String prefix) {
        missingKeys.removeIf(k -> k.startsWith(prefix));

        LOGGER.debug("Removing message bundle with prefix: {}", prefix);
        if (addonMessages.containsKey(prefix)) {
            addonMessages.remove(prefix);
        } else {
            LOGGER.debug("Message bundle not found, prefix: {}", prefix);
        }
    }

    public ResourceBundle getMessageBundle(String prefix) {
        return this.addonMessages.get(prefix);
    }

    public String getString(String key) {
        try {
            return this.getStringImpl(key);
        } catch (MissingResourceException e) {
            return handleMissingResourceException(e);
        }
    }

    private String handleMissingResourceException(MissingResourceException e) {
        LOGGER.error("Failed to load a message:", e);
        String key = e.getKey();
        missingKeys.add(key);
        return missingKeyReplacement(key);
    }

    private static String missingKeyReplacement(String key) {
        return '!' + key + '!';
    }

    private String getStringImpl(String key) {
        if (missingKeys.contains(key)) {
            if (!containsKey(key)) {
                return missingKeyReplacement(key);
            }
            missingKeys.remove(key);
        }

        if (key.indexOf(".") > 0) {
            String prefix = key.substring(0, key.indexOf("."));
            ResourceBundle bundle = this.addonMessages.get(prefix);
            if (bundle != null && bundle.containsKey(key)) {
                return bundle.getString(key);
            }
        }
        try {
            return this.stdMessages.getString(key);
        } catch (MissingResourceException e) {
            if (fallbackStdMessages != null) {
                return fallbackStdMessages.getString(key);
            }
            throw e;
        }
    }

    @Deprecated
    public String getHtmlWrappedString(String key) {
        String values = getStringImpl(key);
        if (values == null) return null;
        return "<html><p>" + values + "</p></html>";
    }

    public char getChar(String key) {
        try {
            String str = this.getStringImpl(key);
            if (str.length() > 0) {
                return str.charAt(0);
            }
        } catch (Exception e) {

        }
        return '\u0000';
    }

    public void setLocale(Locale locale) {
        if (locale.equals(this.locale)) {
            return;
        }
        this.locale = locale;
        ZapResourceBundleControl rbc = new ZapResourceBundleControl();
        ResourceBundle fsRb = loadFsResourceBundle(rbc);
        if (fsRb != null) {
            this.stdMessages = fsRb;
            LOGGER.debug("Using file system Messages resource bundle.");
            try {
                this.fallbackStdMessages = loadBundledResourceBundle(rbc);
            } catch (MissingResourceException e) {
                LOGGER.warn("Failed to find bundled Messages resource bundle.");
            }
        } else {
            this.stdMessages = loadBundledResourceBundle(rbc);
            LOGGER.debug("Using bundled Messages resource bundle.");
        }
    }

    private ResourceBundle loadFsResourceBundle(ZapResourceBundleControl rbc) {
        if (langClassLoader == null) {
            return null;
        }

        ResourceBundle.clearCache(langClassLoader);
        try {
            return loadResourceBundle(Constant.MESSAGES_PREFIX, langClassLoader, rbc);
        } catch (MissingResourceException e) {
            LOGGER.debug("Failed to load file system Messages resource bundle.", e);
        }
        return null;
    }

    private ResourceBundle loadBundledResourceBundle(ZapResourceBundleControl rbc) {
        return loadResourceBundle("org.zaproxy.zap.resources." + Constant.MESSAGES_PREFIX, rbc);
    }

    private ResourceBundle loadResourceBundle(String path, ZapResourceBundleControl rbc) {
        return loadResourceBundle(path, getClass().getClassLoader(), rbc);
    }

    private ResourceBundle loadResourceBundle(
            String path, ClassLoader classLoader, ZapResourceBundleControl rbc) {
        return ResourceBundle.getBundle(path, locale, classLoader, rbc);
    }

    public Locale getLocal() {
        return this.locale;
    }

    public boolean containsKey(String key) {
        if (key.indexOf(".") > 0) {
            String prefix = key.substring(0, key.indexOf("."));
            ResourceBundle bundle = this.addonMessages.get(prefix);
            if (bundle != null && bundle.containsKey(key)) {
                return true;
            }
        }
        return this.stdMessages.containsKey(key);
    }

    public String getString(String key, Object... params) {
        try {
            return MessageFormat.format(this.getStringImpl(key), params);
        } catch (MissingResourceException e) {
            return handleMissingResourceException(e);
        }
    }
}
