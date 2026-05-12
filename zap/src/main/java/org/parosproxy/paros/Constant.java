package org.parosproxy.paros;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.InvalidParameterException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Properties;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.Manifest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.ConversionException;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.apache.commons.configuration.XMLConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;
import org.parosproxy.paros.extension.option.OptionsParamView;
import org.parosproxy.paros.model.FileCopier;
import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.ZAP;
import org.zaproxy.zap.control.AddOnLoader;
import org.zaproxy.zap.control.ControlOverrides;
import org.zaproxy.zap.extension.autoupdate.OptionsParamCheckForUpdates;
import org.zaproxy.zap.utils.I18N;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

public final class Constant {

    public static final String PROGRAM_NAME = "ZAP";
    public static final String PROGRAM_NAME_SHORT = "ZAP";
    public static final String PROGRAM_NAME_CX = "ZAP by Checkmarx";
    public static final String CX_BRAND_SUBHEAD = "by Checkmarx";

    @Deprecated public static final String ZAP_HOMEPAGE = "http:

    @Deprecated
    public static final String ZAP_EXTENSIONS_PAGE = "https:

    public static final String ZAP_TEAM = "ZAP Dev Team";
    public static final String PAROS_TEAM = "Chinotec Technologies";

    private static final String DEV_VERSION = "Dev Build";
    public static final String ALPHA_VERSION = "alpha";
    public static final String BETA_VERSION = "beta";

    private static final String VERSION_ELEMENT = "version";

    static final long VERSION_TAG = 20017000;

    private static final long V_2_14_0_TAG = 20014000;
    private static final long V_2_12_0_TAG = 20012000;
    private static final long V_2_11_1_TAG = 20011001;
    private static final long V_2_9_0_TAG = 2009000;
    private static final long V_2_8_0_TAG = 2008000;
    private static final long V_2_7_0_TAG = 2007000;
    private static final long V_2_5_0_TAG = 2005000;
    private static final long V_2_4_3_TAG = 2004003;
    private static final long V_2_3_1_TAG = 2003001;
    private static final long V_2_2_2_TAG = 2002002;
    private static final long V_2_2_0_TAG = 2002000;
    private static final long V_2_1_0_TAG = 2001000;
    private static final long V_2_0_0_TAG = 2000000;
    private static final long V_1_4_1_TAG = 1004001;
    private static final long V_1_3_1_TAG = 1003001;
    private static final long V_1_3_0_TAG = 1003000;
    private static final long V_1_2_1_TAG = 1002001;
    private static final long V_1_2_0_TAG = 1002000;
    private static final long V_1_1_0_TAG = 1001000;
    private static final long V_1_0_0_TAG = 1000000;
    private static final long V_PAROS_TAG = 30020013;

    public static String PROGRAM_VERSION = DEV_VERSION;
    public static String PROGRAM_TITLE = PROGRAM_NAME + " " + PROGRAM_VERSION;

    public static final String SYSTEM_PAROS_USER_LOG = "zap.user.log";

    public static final String FILE_SEPARATOR = System.getProperty("file.separator");
    public static final String FILE_CONFIG_NAME = "config.xml";
    public static final String FOLDER_PLUGIN = "plugin";

    @Deprecated public static final String FOLDER_FILTER = "filter";

    public static final String FOLDER_SESSION_DEFAULT = "session";

    public static final String DBNAME_TEMPLATE =
            "db" + System.getProperty("file.separator") + "zapdb";

    public static final String MESSAGES_PREFIX = "Messages";

    public static final String MESSAGES_EXTENSION = ".properties";

    public static final String DBNAME_UNTITLED_DEFAULT =
            FOLDER_SESSION_DEFAULT + System.getProperty("file.separator") + "untitled";

    public String FILE_CONFIG = FILE_CONFIG_NAME;
    public String FOLDER_SESSION = FOLDER_SESSION_DEFAULT;
    public String DBNAME_UNTITLED =
            FOLDER_SESSION + System.getProperty("file.separator") + "untitled";

    public static final String FILE_PROGRAM_SPLASH = "resource/zap128x128.png";

    public static String ACCELERATOR_UNDO = "control Z";
    public static String ACCELERATOR_REDO = "control Y";
    public static String ACCELERATOR_TRIGGER_KEY = "Control";

    private static Constant instance = null;

    public static final int MAX_HOST_CONNECTION = 15;
    @Deprecated 
    public static final int MAX_THREADS_PER_SCAN = 50;

    public static final String USER_AGENT = "";

    private static String staticEyeCatcher = "0W45pz4p";

    private static final String USER_CONTEXTS_DIR = "contexts";
    private static final String USER_POLICIES_DIR = "policies";

    private static final String ZAP_CONTAINER_FILE = "/zap/container";
    private static final String FLATPAK_FILE = "/.flatpak-info";
    public static final String FLATPAK_NAME = "flatpak";
    private static final String SNAP_FILE = "meta/snap.yaml";
    public static final String SNAP_NAME = "snapcraft";
    private static final String HOME_ENVVAR = "HOME";
    public static final String WEBSWING_NAME = "webswing";

    private static String zapHome = null;

    private static String zapStd = null;

    private static String zapInstall = null;

    private static Boolean onKali = null;
    private static Boolean onBackBox = null;
    private static Boolean inContainer = null;
    private static String containerName;
    private static Boolean lowMemoryOption = null;

    public static I18N messages = null;

    private static final Locale SYSTEMS_LOCALE = Locale.getDefault();

    private static final String PATH_BUNDLED_CONFIG_XML =
            "/org/zaproxy/zap/resources/" + FILE_CONFIG_NAME;

    public static final String LANG_DIR = "lang";

    @Deprecated(since = "2.14.0", forRemoval = true)
    public static final String VULNERABILITIES_PREFIX = "vulnerabilities";

    @Deprecated(since = "2.14.0", forRemoval = true)
    public static final String VULNERABILITIES_EXTENSION = ".xml";

    private static boolean devMode;

    private static boolean silent;

    public String DIRBUSTER_DIR = "dirbuster";
    public String DIRBUSTER_CUSTOM_DIR = DIRBUSTER_DIR;

    public String FUZZER_DIR = "fuzzers";

    public static String FOLDER_LOCAL_PLUGIN = FOLDER_PLUGIN;

    public static final URL OK_FLAG_IMAGE_URL =
            Constant.class.getResource("/resource/icon/10/072.png"); 
    public static final URL INFO_FLAG_IMAGE_URL =
            Constant.class.getResource("/resource/icon/10/073.png"); 
    public static final URL LOW_FLAG_IMAGE_URL =
            Constant.class.getResource("/resource/icon/10/074.png"); 
    public static final URL MED_FLAG_IMAGE_URL =
            Constant.class.getResource("/resource/icon/10/076.png"); 
    public static final URL HIGH_FLAG_IMAGE_URL =
            Constant.class.getResource("/resource/icon/10/071.png"); 
    public static final URL BLANK_IMAGE_URL =
            Constant.class.getResource("/resource/icon/10/blank.png");
    public static final URL SPIDER_IMAGE_URL =
            Constant.class.getResource("/resource/icon/10/spider.png");

    private static final Logger LOGGER = LogManager.getLogger(Constant.class);

    private FileChannel homeLockFileChannel;
    private FileLock homeLock;

    public static String getEyeCatcher() {
        return staticEyeCatcher;
    }

    public static void setEyeCatcher(String eyeCatcher) {
        staticEyeCatcher = eyeCatcher;
    }

    public Constant() {
        this(null);
    }

    private Constant(ControlOverrides overrides) {
        initializeFilesAndDirectories(overrides);
        setAcceleratorKeys();
    }

    public static String getDefaultHomeDirectory(boolean incDevOption) {
        if (zapStd == null) {
            zapStd = getUserHome();

            if (isLinux()) {

                zapStd += FILE_SEPARATOR + "." + PROGRAM_NAME_SHORT;
            } else if (isMacOsX()) {

                zapStd +=
                        FILE_SEPARATOR
                                + "Library"
                                + FILE_SEPARATOR
                                + "Application Support"
                                + FILE_SEPARATOR
                                + PROGRAM_NAME_SHORT;
            } else {

                zapStd += FILE_SEPARATOR + PROGRAM_NAME_SHORT;
            }
        }

        if (incDevOption) {
            if (isDevMode() || isDailyBuild()) {

                return zapStd + "_D";
            }
        }
        return zapStd;
    }

    private static String getUserHome() {
        String home = System.getProperty("user.home");
        if (home == null) {
            return ".";
        }
        return home;
    }

    public void copyDefaultConfigs(File f, boolean forceReset)
            throws IOException, ConfigurationException {
        FileCopier copier = new FileCopier();
        File oldf;
        if (isDevMode() || isDailyBuild()) {

            oldf = new File(getDefaultHomeDirectory(false) + FILE_SEPARATOR + FILE_CONFIG_NAME);
        } else {

            oldf = new File(zapHome + FILE_SEPARATOR + "zap" + FILE_SEPARATOR + FILE_CONFIG_NAME);
        }

        if (!forceReset
                && oldf.exists()
                && Paths.get(zapHome).equals(Paths.get(getDefaultHomeDirectory(true)))) {

            LOGGER.info("Copying defaults from {} to {}", oldf.getAbsolutePath(), FILE_CONFIG);
            copier.copy(oldf, f);

            if (isDevMode() || isDailyBuild()) {
                ZapXmlConfiguration newConfig = new ZapXmlConfiguration(f);
                newConfig.setProperty(
                        OptionsParamCheckForUpdates.DOWNLOAD_DIR, Constant.FOLDER_LOCAL_PLUGIN);
                newConfig.save();
            }
        } else {
            LOGGER.info("Copying default configuration to {}", FILE_CONFIG);
            copyDefaultConfigFile();
        }
    }

    private void copyDefaultConfigFile() throws IOException {
        Path configFile = Paths.get(FILE_CONFIG);
        copyFileToHome(configFile, "xml/" + FILE_CONFIG_NAME, PATH_BUNDLED_CONFIG_XML);
        try {
            setLatestVersion(new ZapXmlConfiguration(configFile.toFile()));
        } catch (ConfigurationException e) {
            throw new IOException("Failed to set the latest version:", e);
        }
    }

    private static void setLatestVersion(XMLConfiguration config) throws ConfigurationException {
        config.setProperty(VERSION_ELEMENT, VERSION_TAG);
        config.save();
    }

    private static void copyFileToHome(
            Path targetFile, String sourceFilePath, String fallbackResource) throws IOException {
        Path defaultConfig = Paths.get(getZapInstall(), sourceFilePath);
        if (Files.exists(defaultConfig)) {
            Files.copy(defaultConfig, targetFile, StandardCopyOption.REPLACE_EXISTING);
        } else {
            try (InputStream is = Constant.class.getResourceAsStream(fallbackResource)) {
                if (is == null) {
                    throw new IOException("Bundled resource not found: " + fallbackResource);
                }
                Files.copy(is, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private static URL getUrlDefaultConfigFile() {
        Path path = getPathDefaultConfigFile();
        if (Files.exists(path)) {
            try {
                return path.toUri().toURL();
            } catch (MalformedURLException e) {
                LOGGER.debug("Failed to convert file system path:", e);
            }
        }
        return Constant.class.getResource(PATH_BUNDLED_CONFIG_XML);
    }

    public void initializeFilesAndDirectories() {
        initializeFilesAndDirectories(null);
    }

    private void initializeFilesAndDirectories(ControlOverrides overrides) {

        FileCopier copier = new FileCopier();
        File f = null;

        PROGRAM_VERSION = getVersionFromManifest();
        PROGRAM_TITLE = PROGRAM_NAME + " " + PROGRAM_VERSION;

        if (zapHome == null) {
            renameOldWindowsHome();
            zapHome = getDefaultHomeDirectory(true);
        }

        zapHome = getAbsolutePath(zapHome);
        f = new File(zapHome);

        FILE_CONFIG = zapHome + FILE_CONFIG;
        FOLDER_SESSION = zapHome + FOLDER_SESSION;
        DBNAME_UNTITLED = zapHome + DBNAME_UNTITLED;
        DIRBUSTER_CUSTOM_DIR = zapHome + DIRBUSTER_DIR;
        FUZZER_DIR = zapHome + FUZZER_DIR;
        FOLDER_LOCAL_PLUGIN = zapHome + FOLDER_PLUGIN;

        try {
            System.setProperty(SYSTEM_PAROS_USER_LOG, zapHome);

            if (!f.isDirectory()) {
                if (f.exists()) {
                    System.err.println("The home path is not a directory: " + zapHome);
                    System.exit(1);
                }
                if (!f.mkdir()) {
                    System.err.println("Unable to create home directory: " + zapHome);
                    System.err.println("Is the path correct and there's write permission?");
                    System.exit(1);
                }
            } else if (!f.canWrite()) {
                System.err.println("The home path is not writable: " + zapHome);
                System.exit(1);
            } else {
                Path installDir = Paths.get(getZapInstall()).toRealPath();
                if (installDir.equals(Paths.get(zapHome).toRealPath())) {
                    System.err.println(
                            "The install dir should not be used as home dir: " + installDir);
                    System.exit(1);
                }
            }

            if (!acquireHomeLock()) {
                System.exit(1);
            }

            setUpLogging();

            f = new File(FILE_CONFIG);
            if (!f.isFile()) {
                this.copyDefaultConfigs(f, false);
            }

            f = new File(FOLDER_SESSION);
            if (!f.isDirectory()) {
                LOGGER.info("Creating directory {}", FOLDER_SESSION);
                if (!f.mkdir()) {

                    System.out.println("Failed to create directory " + f.getAbsolutePath());
                }
            }
            f = new File(DIRBUSTER_CUSTOM_DIR);
            if (!f.isDirectory()) {
                LOGGER.info("Creating directory {}", DIRBUSTER_CUSTOM_DIR);
                if (!f.mkdir()) {

                    System.out.println("Failed to create directory " + f.getAbsolutePath());
                }
            }
            f = new File(FUZZER_DIR);
            if (!f.isDirectory()) {
                LOGGER.info("Creating directory {}", FUZZER_DIR);
                if (!f.mkdir()) {

                    System.out.println("Failed to create directory " + f.getAbsolutePath());
                }
            }
            f = new File(FOLDER_LOCAL_PLUGIN);
            if (!f.isDirectory()) {
                LOGGER.info("Creating directory {}", FOLDER_LOCAL_PLUGIN);
                if (!f.mkdir()) {

                    System.out.println("Failed to create directory " + f.getAbsolutePath());
                }
            }

        } catch (Exception e) {
            System.err.println("Unable to initialize home directory! " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }

        try {
            try {

                XMLConfiguration config = new ZapXmlConfiguration(FILE_CONFIG);
                config.setAutoSave(false);

                long ver = config.getLong(VERSION_ELEMENT);

                if (ver == VERSION_TAG) {

                } else if (isDevMode() || isDailyBuild()) {

                } else {

                    LOGGER.info("Backing up config file to {}.bak", FILE_CONFIG);
                    f = new File(FILE_CONFIG);
                    try {
                        copier.copy(f, new File(FILE_CONFIG + ".bak"));
                    } catch (IOException e) {
                        String msg =
                                "Failed to backup config file "
                                        + FILE_CONFIG
                                        + " to "
                                        + FILE_CONFIG
                                        + ".bak "
                                        + e.getMessage();
                        System.err.println(msg);
                        LOGGER.error(msg, e);
                    }

                    if (ver == V_PAROS_TAG) {
                        upgradeFrom1_1_0(config);
                        upgradeFrom1_2_0(config);
                    }
                    if (ver <= V_1_0_0_TAG) {

                    }
                    if (ver <= V_1_1_0_TAG) {
                        upgradeFrom1_1_0(config);
                    }
                    if (ver <= V_1_2_0_TAG) {
                        upgradeFrom1_2_0(config);
                    }
                    if (ver <= V_1_2_1_TAG) {

                    }
                    if (ver <= V_1_3_0_TAG) {

                    }
                    if (ver <= V_1_3_1_TAG) {

                    }
                    if (ver <= V_1_4_1_TAG) {
                        upgradeFrom1_4_1(config);
                    }
                    if (ver <= V_2_0_0_TAG) {
                        upgradeFrom2_0_0(config);
                    }
                    if (ver <= V_2_1_0_TAG) {

                    }
                    if (ver <= V_2_2_0_TAG) {
                        upgradeFrom2_2_0(config);
                    }
                    if (ver <= V_2_2_2_TAG) {
                        upgradeFrom2_2_2(config);
                    }
                    if (ver <= V_2_3_1_TAG) {
                        upgradeFrom2_3_1(config);
                    }
                    if (ver <= V_2_4_3_TAG) {
                        upgradeFrom2_4_3(config);
                    }
                    if (ver <= V_2_5_0_TAG) {
                        upgradeFrom2_5_0(config);
                    }
                    if (ver <= V_2_7_0_TAG) {
                        upgradeFrom2_7_0(config);
                    }
                    if (ver <= V_2_8_0_TAG) {
                        upgradeFrom2_8_0(config);
                    }
                    if (ver <= V_2_9_0_TAG) {
                        upgradeFrom2_9_0(config);
                    }
                    if (ver <= V_2_11_1_TAG) {
                        upgradeFrom2_11_1(config);
                    }
                    if (ver <= V_2_12_0_TAG) {
                        upgradeFrom2_12(config);
                    }
                    if (ver <= V_2_14_0_TAG) {
                        upgradeFrom2_14_0(config);
                    }

                    updateCfuFromDefaultConfig(config);

                    LOGGER.info("Upgraded from {}", ver);

                    setLatestVersion(config);
                }

            } catch (ConfigurationException | ConversionException | NoSuchElementException e) {
                handleMalformedConfigFile(e);
            }
        } catch (Exception e) {
            System.err.println(
                    "Unable to upgrade config file " + FILE_CONFIG + " " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }

        Locale locale = loadLocale(overrides);

        Locale.setDefault(locale);

        messages = new I18N(locale);
    }

    boolean acquireHomeLock() {
        try {
            Path lockFile = Paths.get(zapHome, ".homelock");
            if (Files.notExists(lockFile)) {
                Files.createFile(lockFile);
            }
            homeLockFileChannel = FileChannel.open(lockFile, StandardOpenOption.WRITE);
            homeLock = homeLockFileChannel.tryLock();
            if (homeLock == null) {
                System.err.println(
                        "The home directory is already in use. Ensure no other ZAP instances are running with the same home directory: "
                                + zapHome);
                return false;
            }
            return true;
        } catch (Exception e) {
            System.err.println("Failed to acquire home directory lock.");
            e.printStackTrace();
            return false;
        }
    }

    private void renameOldWindowsHome() {
        if (!isWindows()) {
            return;
        }

        String home = getUserHome() + FILE_SEPARATOR + "OWASP ZAP";
        if (isDevMode() || isDailyBuild()) {
            home += "_D";
        }

        Path oldHome = Paths.get(getAbsolutePath(home));
        if (Files.notExists(oldHome)) {
            return;
        }

        Path newHome = Paths.get(getAbsolutePath(getDefaultHomeDirectory(true)));
        if (Files.exists(newHome)) {
            logAndPrintInfo("Not renaming old ZAP home, the new home already exists.");
            return;
        }

        try {
            Files.move(oldHome, newHome, StandardCopyOption.ATOMIC_MOVE);
            logAndPrintInfo("Old ZAP home renamed to: " + newHome);
            Path configFile = newHome.resolve(FILE_CONFIG_NAME);
            if (Files.exists(configFile)) {
                updatePathsInConfig(oldHome, newHome, new ZapXmlConfiguration(configFile.toFile()));
            }
        } catch (IOException e) {
            logAndPrintError("Failed to rename the old home, will use a new home instead.", e);
        } catch (ConfigurationException e) {
            logAndPrintError("Failed to update home paths in configuration file:", e);
        }
    }

    private static void updatePathsInConfig(Path oldHome, Path newHome, ZapXmlConfiguration config)
            throws ConfigurationException {
        config.getKeys()
                .forEachRemaining(
                        key -> {
                            Path path = getPath(config.getString(key));
                            if (path == null || !path.startsWith(oldHome)) {
                                return;
                            }
                            Path newPath = newHome.resolve(oldHome.relativize(path));
                            config.setProperty(key, newPath.toString());
                        });
        config.save();
    }

    private static Path getPath(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Paths.get(value);
        } catch (Exception ignore) {

        }
        return null;
    }

    private Locale loadLocale(ControlOverrides overrides) {
        try {
            String lang = null;
            if (overrides != null) {
                lang = overrides.getOrderedConfigs().get(OptionsParamView.LOCALE);
            }
            if (lang == null || lang.isEmpty()) {
                XMLConfiguration config = new ZapXmlConfiguration(FILE_CONFIG);
                config.setAutoSave(false);

                lang = config.getString(OptionsParamView.LOCALE, OptionsParamView.DEFAULT_LOCALE);
                if (lang.length() == 0) {
                    lang = OptionsParamView.DEFAULT_LOCALE;
                }
            }

            String[] langArray = lang.split("_");
            return new Locale.Builder().setLanguage(langArray[0]).setRegion(langArray[1]).build();

        } catch (Exception e) {
            System.out.println("Failed to load locale " + e);
        }
        return Locale.ENGLISH;
    }

    private void setUpLogging() throws IOException {
        backupLegacyLog4jConfig();

        String fileName = "log4j2.properties";
        File logFile = new File(zapHome, fileName);
        if (!logFile.exists()) {
            String defaultConfig = "/org/zaproxy/zap/resources/log4j2-home.properties";
            copyFileToHome(logFile.toPath(), "xml/" + fileName, defaultConfig);
        }

        Configurator.reconfigure(logFile.toURI());
    }

    private static void backupLegacyLog4jConfig() {
        String fileName = "log4j.properties";
        Path backupLegacyConfig = Paths.get(zapHome, fileName + ".bak");
        if (Files.exists(backupLegacyConfig)) {
            logAndPrintInfo("Ignoring legacy log4j.properties file, backup already exists.");
            return;
        }

        Path legacyConfig = Paths.get(zapHome, fileName);
        if (Files.exists(legacyConfig)) {
            logAndPrintInfo("Creating backup of legacy log4j.properties file...");
            try {
                Files.move(legacyConfig, backupLegacyConfig);
            } catch (IOException e) {
                logAndPrintError("Failed to backup legacy Log4j configuration file:", e);
            }
        }
    }

    private void handleMalformedConfigFile(Exception e) throws IOException {
        logAndPrintError("Failed to load/upgrade config file:", e);
        try {
            Path backupPath = Paths.get(zapHome, "config-" + Math.random() + ".xml.bak");
            logAndPrintInfo("Creating back up for user inspection: " + backupPath);
            Files.copy(Paths.get(FILE_CONFIG), backupPath);
            logAndPrintInfo("Back up successfully created.");
        } catch (IOException ioe) {
            logAndPrintError("Failed to backup file:", ioe);
        }
        logAndPrintInfo("Using default config file...");
        copyDefaultConfigFile();
    }

    private static void logAndPrintError(String message, Exception e) {
        LOGGER.error(message, e);
        System.err.println(message);
        e.printStackTrace();
    }

    private static void logAndPrintInfo(String message) {
        LOGGER.info(message);
        System.out.println(message);
    }

    private void copyProperty(XMLConfiguration fromConfig, XMLConfiguration toConfig, String key) {
        toConfig.setProperty(key, fromConfig.getProperty(key));
    }

    private void copyAllProperties(
            XMLConfiguration fromConfig, XMLConfiguration toConfig, String prefix) {
        Iterator<String> iter = fromConfig.getKeys(prefix);
        while (iter.hasNext()) {
            String key = iter.next();
            copyProperty(fromConfig, toConfig, key);
        }
    }

    private void upgradeFrom1_1_0(XMLConfiguration config) throws ConfigurationException {

        XMLConfiguration newConfig = new ZapXmlConfiguration(getUrlDefaultConfigFile());
        newConfig.setAutoSave(false);

        copyAllProperties(newConfig, config, "pscans");
    }

    private void upgradeFrom1_2_0(XMLConfiguration config) throws ConfigurationException {

        XMLConfiguration newConfig = new ZapXmlConfiguration(getUrlDefaultConfigFile());
        newConfig.setAutoSave(false);

        copyProperty(newConfig, config, "view.brkPanelView");
        copyProperty(newConfig, config, "view.showMainToolbar");
    }

    private void upgradeFrom1_4_1(XMLConfiguration config) {

        Object postForm = config.getProperty("spider.postform");
        if (postForm != null) {
            boolean enabled = !"0".equals(postForm.toString());
            config.setProperty("spider.postform", enabled);
            config.setProperty("spider.processform", enabled);
        }

        String[] tokens = config.getStringArray("session.tokens");
        for (int i = 0; i < tokens.length; ++i) {
            String elementBaseKey = "httpsessions.tokens.token(" + i + ").";

            config.setProperty(elementBaseKey + "name", tokens[i]);
            config.setProperty(elementBaseKey + "enabled", Boolean.TRUE);
        }
        config.clearTree("session");

        tokens = config.getStringArray("anticsrf.tokens");
        config.clearTree("anticsrf.tokens");
        for (int i = 0; i < tokens.length; ++i) {
            String elementBaseKey = "anticsrf.tokens.token(" + i + ").";

            config.setProperty(elementBaseKey + "name", tokens[i]);
            config.setProperty(elementBaseKey + "enabled", Boolean.TRUE);
        }

        List<Object[]> oldData = new ArrayList<>();
        for (int i = 0; ; i++) {
            String baseKey = "invoke.A" + i + ".";
            String host = config.getString(baseKey + "name");
            if (host == null || "".equals(host)) {
                break;
            }

            Object[] data = new Object[6];
            data[0] = host;
            data[1] = config.getString(baseKey + "directory", "");
            data[2] = config.getString(baseKey + "command");
            data[3] = config.getString(baseKey + "parameters");
            data[4] = config.getBoolean(baseKey + "output", true);
            data[5] = config.getBoolean(baseKey + "note", false);
            oldData.add(data);
        }
        config.clearTree("invoke.A");
        for (int i = 0, size = oldData.size(); i < size; ++i) {
            String elementBaseKey = "invoke.apps.app(" + i + ").";
            Object[] data = oldData.get(i);

            config.setProperty(elementBaseKey + "name", data[0]);
            config.setProperty(elementBaseKey + "directory", data[1]);
            config.setProperty(elementBaseKey + "command", data[2]);
            config.setProperty(elementBaseKey + "parameters", data[3]);
            config.setProperty(elementBaseKey + "output", data[4]);
            config.setProperty(elementBaseKey + "note", data[5]);
            config.setProperty(elementBaseKey + "enabled", Boolean.TRUE);
        }

        oldData = new ArrayList<>();
        for (int i = 0; ; i++) {
            String baseKey = "connection.auth.A" + i + ".";
            String host = config.getString(baseKey + "hostName");
            if (host == null || "".equals(host)) {
                break;
            }

            Object[] data = new Object[5];
            data[0] = host;
            data[1] = Integer.valueOf(config.getString(baseKey + "port", "80"));
            data[2] = config.getString(baseKey + "userName");
            data[3] = config.getString(baseKey + "password");
            data[4] = config.getString(baseKey + "realm");
            oldData.add(data);
        }
        config.clearTree("connection.auth.A");
        for (int i = 0, size = oldData.size(); i < size; ++i) {
            String elementBaseKey = "connection.auths.auth(" + i + ").";
            Object[] data = oldData.get(i);

            config.setProperty(elementBaseKey + "name", "Auth " + i);
            config.setProperty(elementBaseKey + "hostName", data[0]);
            config.setProperty(elementBaseKey + "port", data[1]);
            config.setProperty(elementBaseKey + "userName", data[2]);
            config.setProperty(elementBaseKey + "password", data[3]);
            config.setProperty(elementBaseKey + "realm", data[4]);
            config.setProperty(elementBaseKey + "enabled", Boolean.TRUE);
        }

        String[] names = config.getStringArray("pscans.names");
        oldData = new ArrayList<>();
        for (String pscanName : names) {
            String baseKey = "pscans." + pscanName + ".";

            Object[] data = new Object[8];
            data[0] = pscanName;
            data[1] = config.getString(baseKey + "type");
            data[2] = config.getString(baseKey + "config");
            data[3] = config.getString(baseKey + "reqUrlRegex");
            data[4] = config.getString(baseKey + "reqHeadRegex");
            data[5] = config.getString(baseKey + "resHeadRegex");
            data[6] = config.getString(baseKey + "resBodyRegex");
            data[7] = config.getBoolean(baseKey + "enabled");
            oldData.add(data);
        }
        config.clearTree("pscans.names");
        for (String pscanName : names) {
            config.clearTree("pscans." + pscanName);
        }
        for (int i = 0, size = oldData.size(); i < size; ++i) {
            String elementBaseKey = "pscans.autoTagScanners.scanner(" + i + ").";
            Object[] data = oldData.get(i);

            config.setProperty(elementBaseKey + "name", data[0]);
            config.setProperty(elementBaseKey + "type", data[1]);
            config.setProperty(elementBaseKey + "config", data[2]);
            config.setProperty(elementBaseKey + "reqUrlRegex", data[3]);
            config.setProperty(elementBaseKey + "reqHeadRegex", data[4]);
            config.setProperty(elementBaseKey + "resHeadRegex", data[5]);
            config.setProperty(elementBaseKey + "resBodyRegex", data[6]);
            config.setProperty(elementBaseKey + "enabled", data[7]);
        }
    }

    private void upgradeFrom2_0_0(XMLConfiguration config) {
        String forcedBrowseFile = config.getString("bruteforce.defaultFile", "");
        if (!"".equals(forcedBrowseFile)) {
            String absolutePath = "";

            File f = new File(DIRBUSTER_CUSTOM_DIR + File.separator + forcedBrowseFile);
            if (!f.exists()) {
                f = new File(DIRBUSTER_DIR + File.separator + forcedBrowseFile);
            }
            if (f.exists()) {
                absolutePath = f.getAbsolutePath();
            }
            config.setProperty("bruteforce.defaultFile", absolutePath);
        }

        config.clearTree("nullrequest");
        config.clearTree("nullresponse");
    }

    private void upgradeFrom2_2_0(XMLConfiguration config) {
        try {
            if (config.getInt(OptionsParamCheckForUpdates.CHECK_ON_START, 0) == 0) {

                config.setProperty(OptionsParamCheckForUpdates.DAY_LAST_CHECKED, "");
            }
        } catch (ConversionException e) {
            LOGGER.debug(
                    "The option {} is not an int.", OptionsParamCheckForUpdates.CHECK_ON_START, e);
        }

        config.setProperty(AddOnLoader.ADDONS_BLOCK_LIST, "");
    }

    private void upgradeFrom2_2_2(XMLConfiguration config) {
        try {

            int oldValue = config.getInt(OptionsParamCheckForUpdates.CHECK_ON_START, 1);
            config.setProperty(OptionsParamCheckForUpdates.CHECK_ON_START, oldValue != 0);
        } catch (ConversionException e) {
            LOGGER.debug(
                    "The option {} is no longer an int.",
                    OptionsParamCheckForUpdates.CHECK_ON_START,
                    e);
        }
    }

    private void upgradeFrom2_3_1(XMLConfiguration config) {

        config.clearProperty("connection.confirmRemoveAuth");
        config.clearTree("options.auth");
    }

    private void upgradeFrom2_4_3(XMLConfiguration config) {
        List<Object[]> oldData = new ArrayList<>();

        for (Iterator<String> it = config.getKeys("ext"); it.hasNext(); ) {
            String key = it.next();

            Object[] data = new Object[2];
            data[0] = key.substring(4);
            data[1] = config.getBoolean(key);
            oldData.add(data);
        }
        config.clearTree("ext");

        for (int i = 0, size = oldData.size(); i < size; ++i) {
            String elementBaseKey = "extensions.extension(" + i + ").";
            Object[] data = oldData.get(i);

            config.setProperty(elementBaseKey + "name", data[0]);
            config.setProperty(elementBaseKey + "enabled", data[1]);
        }
    }

    private static void upgradeFrom2_5_0(XMLConfiguration config) {
        String oldConfigKey = "proxy.modifyAcceptEncoding";
        config.setProperty(
                "proxy.removeUnsupportedEncodings", config.getBoolean(oldConfigKey, true));
        config.clearProperty(oldConfigKey);

        Set<String> classnames = new HashSet<>();
        for (Iterator<String> it = config.getKeys(); it.hasNext(); ) {
            String key = it.next();
            if (!key.startsWith("pscans.org")) {
                continue;
            }
            classnames.add(key.substring(7, key.lastIndexOf('.')));
        }

        List<Object[]> oldData = new ArrayList<>();
        for (String classname : classnames) {
            Object[] data = new Object[3];
            data[0] = classname;
            data[1] = config.getBoolean("pscans." + classname + ".enabled", true);
            data[2] = config.getString("pscans." + classname + ".level", "");
            oldData.add(data);
        }

        config.clearTree("pscans.org");

        for (int i = 0, size = oldData.size(); i < size; ++i) {
            String elementBaseKey = "pscans.pscanner(" + i + ").";
            Object[] data = oldData.get(i);

            config.setProperty(elementBaseKey + "classname", data[0]);
            config.setProperty(elementBaseKey + "enabled", data[1]);
            config.setProperty(elementBaseKey + "level", data[2]);
        }
    }

    private static void upgradeFrom2_7_0(XMLConfiguration config) {

        config.clearTree("sniterm");

        String certUseKey = "certificate.use";
        try {

            int oldValue = config.getInt(certUseKey, 0);
            config.setProperty(certUseKey, oldValue != 0);
        } catch (ConversionException e) {
            LOGGER.debug("The option {} is no longer an int.", certUseKey, e);
        }
    }

    private static void upgradeFrom2_8_0(XMLConfiguration config) {
        updatePscanTagMailtoPattern(config);
    }

    static void upgradeFrom2_9_0(XMLConfiguration config) {
        String oldKeyName = ".markocurrences"; 
        String newKeyName = ".markoccurrences";
        config.getKeys()
                .forEachRemaining(
                        key -> {
                            if (key.endsWith(oldKeyName)) {
                                config.setProperty(
                                        key.replace(oldKeyName, newKeyName),
                                        config.getProperty(key));
                                config.clearProperty(key);
                            }
                        });

        config.setProperty(
                OptionsParamView.LOOK_AND_FEEL, OptionsParamView.DEFAULT_LOOK_AND_FEEL_NAME);
        config.setProperty(
                OptionsParamView.LOOK_AND_FEEL_CLASS, OptionsParamView.DEFAULT_LOOK_AND_FEEL_CLASS);
    }

    private static void upgradeFrom2_11_1(XMLConfiguration config) {
        config.setProperty("view.largeRequest", null);
        config.setProperty("view.largeResponse", null);
        config.setProperty("hud.enableTelemetry", null);
    }

    static void upgradeFrom2_14_0(XMLConfiguration config) throws ConfigurationException {
        List<HierarchicalConfiguration> existingTagScanners =
                config.configurationsAt("pscans.autoTagScanners.scanner");
        List<Object> existingNames = config.getList("pscans.autoTagScanners.scanner.name");

        String leadingAutoTagScannersKey = "pscans.autoTagScanners.scanner(";
        String trailingNameKey = ").name";
        String trailingTypeKey = ").type";
        String trailingConfigKey = ").config";
        String trailingResHeadRegex = ").resHeadRegex";
        String trailingEnableKey = ").enabled";

        int index = existingTagScanners.size(); 

        if (!existingNames.contains("json_extended")) {
            config.addProperty(
                    leadingAutoTagScannersKey + index + trailingNameKey, "json_extended");
            config.addProperty(leadingAutoTagScannersKey + index + trailingTypeKey, "TAG");
            config.addProperty(leadingAutoTagScannersKey + index + trailingConfigKey, "JSON");
            config.addProperty(
                    leadingAutoTagScannersKey + index + trailingResHeadRegex,
                    "content-type:\\s{0,10}.{1,20}\\/.{0,100}json");
            config.addProperty(leadingAutoTagScannersKey + index + trailingEnableKey, false);
            ++index;
        }

        if (!existingNames.contains("response_yaml")) {
            config.addProperty(
                    leadingAutoTagScannersKey + index + trailingNameKey, "response_yaml");
            config.addProperty(leadingAutoTagScannersKey + index + trailingTypeKey, "TAG");
            config.addProperty(leadingAutoTagScannersKey + index + trailingConfigKey, "YAML");
            config.addProperty(
                    leadingAutoTagScannersKey + index + trailingResHeadRegex,
                    "content-type:\\s{0,10}.{1,20}\\/.{0,100}yaml");
            config.addProperty(leadingAutoTagScannersKey + index + trailingEnableKey, false);
            ++index;
        }

        if (!existingNames.contains("response_xml")) {
            config.addProperty(leadingAutoTagScannersKey + index + trailingNameKey, "response_xml");
            config.addProperty(leadingAutoTagScannersKey + index + trailingTypeKey, "TAG");
            config.addProperty(leadingAutoTagScannersKey + index + trailingConfigKey, "XML");
            config.addProperty(
                    leadingAutoTagScannersKey + index + trailingResHeadRegex,
                    "content-type:\\s{0,10}.{1,20}\\/.{0,100}xml");
            config.addProperty(leadingAutoTagScannersKey + index + trailingEnableKey, false);
        }
    }

    private static void updateDefaultInt(
            XMLConfiguration config, String key, int oldDefault, int newDefault) {
        try {
            if (config.getInteger(key, oldDefault) == oldDefault) {
                config.setProperty(key, newDefault);
            }
        } catch (Exception e) {

            config.setProperty(key, newDefault);
        }
    }

    static void upgradeFrom2_12(XMLConfiguration config) {
        updateDefaultInt(config, "scanner.threadPerHost", 2, getDefaultThreadCount());
        updateDefaultInt(config, "pscans.threads", 4, getDefaultThreadCount() / 2);
    }

    private static void updatePscanTagMailtoPattern(XMLConfiguration config) {
        String autoTagScannersKey = "pscans.autoTagScanners.scanner";
        List<HierarchicalConfiguration> tagScanners = config.configurationsAt(autoTagScannersKey);
        String badPattern = "<.*href\\s*['\"]?mailto:";
        String goodPattern = "<.*href\\s*=\\s*['\"]?mailto:";

        for (int i = 0, size = tagScanners.size(); i < size; ++i) {
            String currentKeyResBodyRegex = autoTagScannersKey + "(" + i + ").resBodyRegex";
            if (config.getProperty(currentKeyResBodyRegex).equals(badPattern)) {
                config.setProperty(currentKeyResBodyRegex, goodPattern);
                break;
            }
        }
    }

    private static void updateCfuFromDefaultConfig(XMLConfiguration config) {
        Path path = getPathDefaultConfigFile();
        if (!Files.exists(path)) {
            return;
        }

        ZapXmlConfiguration defaultConfig;
        try {
            defaultConfig = new ZapXmlConfiguration(path.toFile());
        } catch (ConfigurationException e) {
            logAndPrintError("Failed to read default configuration file " + path, e);
            return;
        }

        copyPropertyIfSet(defaultConfig, config, "start.checkForUpdates");
        copyPropertyIfSet(defaultConfig, config, "start.downloadNewRelease");
        copyPropertyIfSet(defaultConfig, config, "start.checkAddonUpdates");
        copyPropertyIfSet(defaultConfig, config, "start.installAddonUpdates");
        copyPropertyIfSet(defaultConfig, config, "start.installScannerRules");
        copyPropertyIfSet(defaultConfig, config, "start.reportReleaseAddons");
        copyPropertyIfSet(defaultConfig, config, "start.reportBetaAddons");
        copyPropertyIfSet(defaultConfig, config, "start.reportAlphaAddons");
    }

    private static void copyPropertyIfSet(XMLConfiguration from, XMLConfiguration to, String key) {
        Object value = from.getProperty(key);
        if (value != null) {
            to.setProperty(key, value);
        }
    }

    public static void setLocale(String loc) {
        String[] langArray = loc.split("_");
        Locale locale =
                new Locale.Builder().setLanguage(langArray[0]).setRegion(langArray[1]).build();

        Locale.setDefault(locale);
        if (messages == null) {
            messages = new I18N(locale);
        } else {
            messages.setLocale(locale);
        }
    }

    public static Locale getLocale() {
        return messages.getLocal();
    }

    public static Locale getSystemsLocale() {
        return SYSTEMS_LOCALE;
    }

    public static Constant getInstance() {
        if (instance == null) {

            createInstance(null);
        }
        return instance;
    }

    public static synchronized void createInstance(ControlOverrides overrides) {
        if (instance == null) {
            instance = new Constant(overrides);
        }
    }

    private void setAcceleratorKeys() {

        if (Constant.isMacOsX()) {
            ACCELERATOR_UNDO = "meta Z";
            ACCELERATOR_REDO = "meta shift Z";
            ACCELERATOR_TRIGGER_KEY = "Meta";
        } else {
            ACCELERATOR_UNDO = "control Z";
            ACCELERATOR_REDO = "control Y";
            ACCELERATOR_TRIGGER_KEY = "Control";
        }
    }

    private static final Pattern patternWindows =
            Pattern.compile("window", Pattern.CASE_INSENSITIVE);

    public static boolean isWindows() {
        String os_name = System.getProperty("os.name");

        Matcher matcher = patternWindows.matcher(os_name);
        return matcher.find();
    }

    private static final Pattern patternLinux =
            Pattern.compile("linux|freebsd", Pattern.CASE_INSENSITIVE);

    public static boolean isLinux() {
        String os_name = System.getProperty("os.name");
        Matcher matcher = patternLinux.matcher(os_name);
        return matcher.find();
    }

    private static final Pattern patternMacOsX = Pattern.compile("mac", Pattern.CASE_INSENSITIVE);

    public static boolean isMacOsX() {
        String os_name = System.getProperty("os.name");
        Matcher matcher = patternMacOsX.matcher(os_name);
        return matcher.find();
    }

    public static void setZapHome(String dir) {
        zapHome = getAbsolutePath(dir);
    }

    private static String getAbsolutePath(String directory) {
        String realPath = Paths.get(directory).toAbsolutePath().toString();
        String separator = FileSystems.getDefault().getSeparator();
        if (!realPath.endsWith(separator)) {
            realPath += separator;
        }
        return realPath;
    }

    public static String getZapHome() {
        return zapHome;
    }

    public static Path getPathDefaultConfigFile() {
        return Paths.get(getZapInstall(), "xml", FILE_CONFIG_NAME);
    }

    public static File getContextsDir() {
        return getFromHomeDir(USER_CONTEXTS_DIR);
    }

    public static File getPoliciesDir() {
        return getFromHomeDir(USER_POLICIES_DIR);
    }

    private static File getFromHomeDir(String subDir) {
        Path path = Paths.get(Constant.getZapHome(), subDir);

        try {
            if (Files.notExists(path)) {
                Files.createDirectory(path);
            }
        } catch (IOException e) {
        }

        if (Files.isDirectory(path) && Files.isWritable(path)) {
            return path.toFile();
        }
        return Model.getSingleton().getOptionsParam().getUserDirectory();
    }

    public static void setZapInstall(String dir) {
        zapInstall = getAbsolutePath(dir);
    }

    public static String getZapInstall() {
        if (zapInstall == null) {
            String path = ".";
            Path localDir = Paths.get(path);
            if (!Files.isDirectory(localDir.resolve("db"))
                    || !Files.isDirectory(localDir.resolve("lang"))) {
                try {
                    Path sourceLocation =
                            Paths.get(
                                    ZAP.class
                                            .getProtectionDomain()
                                            .getCodeSource()
                                            .getLocation()
                                            .toURI());
                    if (!Files.isDirectory(sourceLocation)) {
                        sourceLocation = sourceLocation.getParent();
                    }
                    path = sourceLocation.toString();
                } catch (URISyntaxException e) {
                    System.err.println(
                            "Failed to determine the ZAP installation dir: " + e.getMessage());
                    path = localDir.toAbsolutePath().toString();
                }

                System.out.println("Defaulting ZAP install dir to " + path);
            }

            zapInstall = getAbsolutePath(path);
        }
        return zapInstall;
    }

    private static Manifest getManifest() {
        String className = Constant.class.getSimpleName() + ".class";
        String classPath = Constant.class.getResource(className).toString();
        if (!classPath.startsWith("jar")) {

            return null;
        }
        String manifestPath =
                classPath.substring(0, classPath.lastIndexOf("!") + 1) + "/META-INF/MANIFEST.MF";
        try {
            return new Manifest(new URI(manifestPath).toURL().openStream());
        } catch (Exception e) {

            return null;
        }
    }

    private static String getVersionFromManifest() {
        Manifest manifest = getManifest();
        if (manifest != null) {
            Attributes attr = manifest.getMainAttributes();
            return attr.getValue("Implementation-Version");
        } else {
            return DEV_VERSION;
        }
    }

    public static Date getReleaseCreateDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Manifest manifest = getManifest();
        if (manifest != null) {
            Attributes attr = manifest.getMainAttributes();
            try {
                return sdf.parse(attr.getValue("Create-Date"));
            } catch (ParseException e) {

            }
        }
        return null;
    }

    public static Date getInstallDate() {
        String className = Constant.class.getSimpleName() + ".class";
        String classPath = Constant.class.getResource(className).toString();
        if (!classPath.startsWith("jar:file:")) {

            return null;
        }
        classPath = classPath.substring(9);
        int ind = classPath.indexOf("!");
        if (ind > 0) {
            classPath = classPath.substring(0, ind);
        }
        File f = new File(classPath);
        if (f.exists()) {

            return new Date(f.getParentFile().lastModified());
        }
        return null;
    }

    public static boolean isDevMode() {
        return devMode || isDevBuild();
    }

    public static void setDevMode(boolean devMode) {
        Constant.devMode = devMode;
    }

    public static void setSilent(boolean silent) {
        Constant.silent = silent;
    }

    public static boolean isDevBuild() {
        return isDevBuild(PROGRAM_VERSION);
    }

    public static boolean isDevBuild(String version) {

        return DEV_VERSION.equals(version);
    }

    public static boolean isDailyBuild(String version) {

        return version.startsWith("D-");
    }

    public static boolean isDailyBuild() {
        return isDailyBuild(PROGRAM_VERSION);
    }

    public static boolean isSilent() {
        return silent;
    }

    public static void setLowMemoryOption(boolean lowMem) {
        if (lowMemoryOption != null) {
            throw new InvalidParameterException(
                    "Low memory option already set to " + lowMemoryOption);
        }
        lowMemoryOption = lowMem;
    }

    public static boolean isLowMemoryOptionSet() {
        return lowMemoryOption != null && lowMemoryOption;
    }

    public static boolean isKali() {
        if (onKali == null) {
            onKali = Boolean.FALSE;
            File osReleaseFile = new File("/etc/os-release");
            if (isLinux() && !isDailyBuild() && osReleaseFile.exists()) {

                try (InputStream in = Files.newInputStream(osReleaseFile.toPath())) {
                    Properties osProps = new Properties();
                    osProps.load(in);
                    String osLikeValue = osProps.getProperty("ID");
                    if (osLikeValue != null) {
                        String[] oSLikes = osLikeValue.split(" ");
                        for (String osLike : oSLikes) {
                            if (osLike.equalsIgnoreCase("kali")) {
                                onKali = Boolean.TRUE;
                                break;
                            }
                        }
                    }
                } catch (Exception e) {

                }
            }
        }
        return onKali;
    }

    public static boolean isBackBox() {
        if (onBackBox == null) {
            onBackBox = Boolean.FALSE;
            File issueFile = new File("/etc/issue");
            if (isLinux() && !isDailyBuild() && issueFile.exists()) {

                try {
                    String content = new String(Files.readAllBytes(issueFile.toPath()));
                    if (content.startsWith("BackBox")) {
                        onBackBox = Boolean.TRUE;
                    }
                } catch (Exception e) {

                }
            }
        }
        return onBackBox;
    }

    public static boolean isInContainer() {
        if (inContainer == null) {

            File containerFile = new File(ZAP_CONTAINER_FILE);
            File flatpakFile = new File(FLATPAK_FILE);
            File snapFile = new File(SNAP_FILE);
            if (isLinux() && containerFile.exists()) {
                inContainer = true;
                String home = System.getenv(HOME_ENVVAR);
                boolean inWebSwing = home != null && home.contains(WEBSWING_NAME);
                try {
                    containerName =
                            new String(
                                            Files.readAllBytes(containerFile.toPath()),
                                            StandardCharsets.UTF_8)
                                    .trim();
                    if (inWebSwing) {

                        containerName += "." + WEBSWING_NAME;
                    }
                } catch (IOException e) {

                }
            } else if (flatpakFile.exists()) {
                inContainer = true;
                containerName = FLATPAK_NAME;
            } else if (snapFile.exists()) {
                inContainer = true;
                containerName = SNAP_NAME;
            } else {
                inContainer = false;
            }
        }
        return inContainer;
    }

    public static String getContainerName() {
        isInContainer();
        return containerName;
    }

    public static int getDefaultThreadCount() {
        return Runtime.getRuntime().availableProcessors() * 2;
    }
}
