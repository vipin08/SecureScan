package org.parosproxy.paros.extension.option;

import java.awt.Window;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.common.AbstractParam;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.extension.AbstractDialog;
import org.parosproxy.paros.view.View;
import org.parosproxy.paros.view.WorkbenchPanel;
import org.zaproxy.zap.utils.FontUtils;
import org.zaproxy.zap.utils.ZapHtmlLabel;

public class OptionsParamView extends AbstractParam {

    private static final Logger LOGGER = LogManager.getLogger(OptionsParamView.class);

    private static final String DEFAULT_TIME_STAMP_FORMAT =
            Constant.messages.getString("timestamp.format.datetime");

    public static final String BASE_VIEW_KEY = "view";

    private static final String SHOW_TEXT_ICONS = "view.showTabNames";
    private static final String PROCESS_IMAGES = "view.processImages";
    public static final String LOCALE = "view.locale";
    public static final String DISPLAY_OPTION = "view.displayOption";
    private static final String RESPONSE_PANEL_POS_KEY =
            BASE_VIEW_KEY + ".messagePanelsPosition.lastSelectedPosition";
    public static final String BRK_PANEL_VIEW_OPTION = "view.brkPanelView";
    public static final String SHOW_MAIN_TOOLBAR_OPTION = "view.showMainToolbar";
    public static final String DEFAULT_LOCALE = "en_GB";
    public static final String ADVANCEDUI_OPTION = "view.advancedview";
    public static final String WMUIHANDLING_OPTION = "view.uiWmHandling";
    public static final String ASKONEXIT_OPTION = "view.askOnExit";
    public static final String WARN_ON_TAB_DOUBLE_CLICK_OPTION = "view.warnOnTabDoubleClick";
    public static final String MODE_OPTION = "view.mode";
    public static final String TAB_PIN_OPTION = "view.tab.pin";
    public static final String OUTPUT_TAB_TIMESTAMPING_OPTION = "view.outputTabsTimeStampsOption";
    public static final String OUTPUT_TAB_TIMESTAMP_FORMAT = "view.outputTabsTimeStampsFormat";

    private static final String SHOW_LOCAL_CONNECT_REQUESTS = "view.showLocalConnectRequests";

    private static final String USE_SYSTEMS_LOCALE_FOR_FORMAT_KEY =
            BASE_VIEW_KEY + ".usesystemslocaleformat";

    public static final String SPLASHSCREEN_OPTION = "view.splashScreen";

    @Deprecated public static final String LARGE_REQUEST_SIZE = "view.largeRequest";

    @Deprecated public static final String LARGE_RESPONSE_SIZE = "view.largeResponse";

    public static final String FONT_NAME = "view.fontName";
    public static final String FONT_SIZE = "view.fontSize";
    public static final String ICON_SIZE = "view.iconSize";
    public static final String SCALE_IMAGES = "view.scaleImages";

    public static final String SHOW_DEV_WARNING = "view.showDevWarning";
    public static final String LOOK_AND_FEEL = "view.lookAndFeel";
    public static final String LOOK_AND_FEEL_CLASS = "view.lookAndFeelClass";
    public static final String ALLOW_APP_INTEGRATION_IN_CONTAINERS = "view.allowAppsInContainers";

    public static final String DEFAULT_LOOK_AND_FEEL_NAME = "Flat Light";

    public static final String DEFAULT_LOOK_AND_FEEL_CLASS = "com.formdev.flatlaf.FlatLightLaf";
    public static final LookAndFeelInfo DEFAULT_LOOK_AND_FEEL =
            new LookAndFeelInfo(DEFAULT_LOOK_AND_FEEL_NAME, DEFAULT_LOOK_AND_FEEL_CLASS);

    private static final String CONFIRM_REMOVE_PROXY_EXCLUDE_REGEX_KEY =
            "view.confirmRemoveProxyExcludeRegex";
    private static final String CONFIRM_REMOVE_SCANNER_EXCLUDE_REGEX_KEY =
            "view.confirmRemoveScannerExcludeRegex";
    private static final String CONFIRM_REMOVE_SPIDER_EXCLUDE_REGEX_KEY =
            "view.confirmRemoveSpiderExcludeRegex";
    private static final String FONT_NAME_POSTFIX = "Name";
    private static final String FONT_SIZE_POSTFIX = "Size";
    private static final String RECENT_SESSIONS_KEY = BASE_VIEW_KEY + ".recentsessions.path";

    private int advancedViewEnabled = 0;
    private int processImages = 0;
    private int showMainToolbar = 1;
    private String configLocale = "";
    private String locale = "";
    private int displayOption = 1;
    private String responsePanelPosition;
    private int brkPanelViewOption = 0;
    private int askOnExitEnabled = 1;
    private int wmUiHandlingEnabled = 0;
    private boolean warnOnTabDoubleClick = false;
    private boolean showTabNames = true;
    private String mode = Mode.standard.name();
    private boolean outputTabTimeStampingEnabled = false;
    private String outputTabTimeStampFormat = DEFAULT_TIME_STAMP_FORMAT;
    private Map<FontUtils.FontType, String> fontTypePrefixes =
            new EnumMap<>(FontUtils.FontType.class);
    private Map<FontUtils.FontType, Integer> fontSizes = new EnumMap<>(FontUtils.FontType.class);
    private Map<FontUtils.FontType, String> fontNames = new EnumMap<>(FontUtils.FontType.class);
    private int iconSize = 16;
    private List<String> recentSessions;

    private boolean showLocalConnectRequests;

    private boolean showSplashScreen = true;
    private boolean scaleImages = true;
    private boolean showDevWarning = true;
    private LookAndFeelInfo lookAndFeelInfo = DEFAULT_LOOK_AND_FEEL;
    private boolean allowAppIntegrationInContainers;

    private boolean confirmRemoveProxyExcludeRegex;
    private boolean confirmRemoveScannerExcludeRegex;
    private boolean confirmRemoveSpiderExcludeRegex;

    private boolean useSystemsLocaleForFormat;

    public OptionsParamView() {
        fontTypePrefixes.put(FontUtils.FontType.general, "font");
        fontTypePrefixes.put(FontUtils.FontType.workPanels, "workPanelsFont");

        for (FontUtils.FontType fontType : FontUtils.FontType.values()) {
            fontNames.put(fontType, "");
            fontSizes.put(fontType, -1);
        }
    }

    @Override
    protected void parse() {
        showTabNames = getBoolean(SHOW_TEXT_ICONS, true);
        processImages = getInt(PROCESS_IMAGES, 0);
        configLocale = getString(LOCALE, null); 
        locale = getString(LOCALE, DEFAULT_LOCALE);
        useSystemsLocaleForFormat = getBoolean(USE_SYSTEMS_LOCALE_FOR_FORMAT_KEY, true);
        displayOption = getInt(DISPLAY_OPTION, 1);
        responsePanelPosition =
                getString(
                        RESPONSE_PANEL_POS_KEY,
                        WorkbenchPanel.ResponsePanelPosition.TABS_SIDE_BY_SIDE.name());
        brkPanelViewOption = getInt(BRK_PANEL_VIEW_OPTION, 0);
        showMainToolbar = getInt(SHOW_MAIN_TOOLBAR_OPTION, 1);
        advancedViewEnabled = getInt(ADVANCEDUI_OPTION, 0);
        wmUiHandlingEnabled = getInt(WMUIHANDLING_OPTION, 0);
        askOnExitEnabled = getInt(ASKONEXIT_OPTION, 1);
        warnOnTabDoubleClick = getBoolean(WARN_ON_TAB_DOUBLE_CLICK_OPTION, true);
        mode = getString(MODE_OPTION, Mode.standard.name());
        outputTabTimeStampingEnabled = getBoolean(OUTPUT_TAB_TIMESTAMPING_OPTION, false);
        outputTabTimeStampFormat =
                getString(OUTPUT_TAB_TIMESTAMP_FORMAT, DEFAULT_TIME_STAMP_FORMAT);

        showLocalConnectRequests = getBoolean(SHOW_LOCAL_CONNECT_REQUESTS, false);

        showSplashScreen = getBoolean(SPLASHSCREEN_OPTION, true);

        for (FontUtils.FontType fontType : FontUtils.FontType.values()) {
            fontNames.put(fontType, getString(getFontNameConfKey(fontType), ""));
            fontSizes.put(fontType, getInt(getFontSizeConfKey(fontType), -1));
        }
        iconSize = getInt(ICON_SIZE, 16);

        scaleImages = getBoolean(SCALE_IMAGES, true);
        showDevWarning = getBoolean(SHOW_DEV_WARNING, true);
        lookAndFeelInfo =
                new LookAndFeelInfo(
                        getString(LOOK_AND_FEEL, DEFAULT_LOOK_AND_FEEL.getName()),
                        getString(LOOK_AND_FEEL_CLASS, DEFAULT_LOOK_AND_FEEL.getClassName()));

        allowAppIntegrationInContainers = getBoolean(ALLOW_APP_INTEGRATION_IN_CONTAINERS, false);

        this.confirmRemoveProxyExcludeRegex =
                getBoolean(CONFIRM_REMOVE_PROXY_EXCLUDE_REGEX_KEY, false);

        this.confirmRemoveScannerExcludeRegex =
                getBoolean(CONFIRM_REMOVE_SCANNER_EXCLUDE_REGEX_KEY, false);

        this.confirmRemoveSpiderExcludeRegex =
                getBoolean(CONFIRM_REMOVE_SPIDER_EXCLUDE_REGEX_KEY, false);

        recentSessions = new ArrayList<>();
        Stream.of(getConfig().getStringArray(RECENT_SESSIONS_KEY)).forEach(recentSessions::add);
    }

    public int getProcessImages() {
        return processImages;
    }

    public void setProcessImages(int processImages) {
        this.processImages = processImages;
        getConfig().setProperty(PROCESS_IMAGES, Integer.toString(processImages));
    }

    public boolean isProcessImages() {
        return !(processImages == 0);
    }

    public boolean isShowMainToolbar() {
        return showMainToolbar != 0;
    }

    public void setShowMainToolbar(boolean show) {
        this.showMainToolbar = show ? 1 : 0;
        getConfig().setProperty(SHOW_MAIN_TOOLBAR_OPTION, showMainToolbar);
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        if (locale != null) {
            this.locale = locale;
            getConfig().setProperty(LOCALE, locale);
        }
    }

    public void setLocale(Locale locale) {
        if (locale != null) {
            StringBuilder sb = new StringBuilder();
            sb.append(locale.getLanguage());
            if (locale.getCountry().length() > 0) sb.append("_").append(locale.getCountry());
            if (locale.getVariant().length() > 0) sb.append("_").append(locale.getVariant());
            setLocale(sb.toString());
        }
    }

    public String getConfigLocale() {
        return configLocale;
    }

    public boolean getShowTabNames() {
        return showTabNames;
    }

    public void setShowTabNames(boolean showTabNames) {
        this.showTabNames = showTabNames;
        getConfig().setProperty(SHOW_TEXT_ICONS, showTabNames);
    }

    public int getBrkPanelViewOption() {
        return brkPanelViewOption;
    }

    public void setBrkPanelViewOption(int brkPanelViewIdx) {
        brkPanelViewOption = brkPanelViewIdx;
        getConfig().setProperty(BRK_PANEL_VIEW_OPTION, Integer.toString(brkPanelViewOption));
    }

    public int getDisplayOption() {
        return displayOption;
    }

    public void setDisplayOption(int displayOption) {
        this.displayOption = displayOption;
        getConfig().setProperty(DISPLAY_OPTION, Integer.toString(displayOption));
    }

    public String getResponsePanelPosition() {
        return responsePanelPosition;
    }

    public void setResponsePanelPosition(String position) {
        this.responsePanelPosition = position;
        getConfig().setProperty(RESPONSE_PANEL_POS_KEY, position);
    }

    public int getAdvancedViewOption() {
        return advancedViewEnabled;
    }

    public void setAdvancedViewOption(int isEnabled) {
        advancedViewEnabled = isEnabled;
        getConfig().setProperty(ADVANCEDUI_OPTION, Integer.toString(isEnabled));
    }

    public void setAskOnExitOption(int isEnabled) {
        askOnExitEnabled = isEnabled;
        getConfig().setProperty(ASKONEXIT_OPTION, Integer.toString(isEnabled));
    }

    public int getAskOnExitOption() {
        return askOnExitEnabled;
    }

    public void setWmUiHandlingOption(int isEnabled) {
        wmUiHandlingEnabled = isEnabled;
        getConfig().setProperty(WMUIHANDLING_OPTION, Integer.toString(isEnabled));
    }

    public int getWmUiHandlingOption() {
        return wmUiHandlingEnabled;
    }

    public boolean getWarnOnTabDoubleClick() {
        return warnOnTabDoubleClick;
    }

    public void setWarnOnTabDoubleClick(boolean warnOnTabDoubleClick) {
        this.warnOnTabDoubleClick = warnOnTabDoubleClick;
        getConfig().setProperty(WARN_ON_TAB_DOUBLE_CLICK_OPTION, warnOnTabDoubleClick);
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
        getConfig().setProperty(MODE_OPTION, mode);
    }

    public void setOutputTabTimeStampingEnabled(boolean enabled) {
        outputTabTimeStampingEnabled = enabled;
        getConfig().setProperty(OUTPUT_TAB_TIMESTAMPING_OPTION, enabled);
    }

    public boolean isOutputTabTimeStampingEnabled() {
        return outputTabTimeStampingEnabled;
    }

    public void setOutputTabTimeStampsFormat(String format) {
        outputTabTimeStampFormat = format;
        getConfig().setProperty(OUTPUT_TAB_TIMESTAMP_FORMAT, format);
    }

    public String getOutputTabTimeStampsFormat() {
        return outputTabTimeStampFormat;
    }

    public void setShowLocalConnectRequests(boolean showConnectRequests) {
        if (showLocalConnectRequests != showConnectRequests) {
            showLocalConnectRequests = showConnectRequests;
            getConfig().setProperty(SHOW_LOCAL_CONNECT_REQUESTS, showConnectRequests);
        }
    }

    public boolean isShowLocalConnectRequests() {
        return showLocalConnectRequests;
    }

    public boolean isShowSplashScreen() {
        return showSplashScreen;
    }

    public void setShowSplashScreen(boolean showSplashScreen) {
        this.showSplashScreen = showSplashScreen;
        getConfig().setProperty(SPLASHSCREEN_OPTION, showSplashScreen);
    }

    @Deprecated
    public int getLargeRequestSize() {
        return 100000;
    }

    @Deprecated
    public void setLargeRequestSize(int largeRequestSize) {}

    @Deprecated
    public int getLargeResponseSize() {
        return 100000;
    }

    @Deprecated
    public void setLargeResponseSize(int largeResponseSize) {}

    public boolean isAllowAppIntegrationInContainers() {
        return allowAppIntegrationInContainers;
    }

    public void setAllowAppIntegrationInContainers(boolean allowAppIntegrationInContainers) {
        this.allowAppIntegrationInContainers = allowAppIntegrationInContainers;
        getConfig()
                .setProperty(ALLOW_APP_INTEGRATION_IN_CONTAINERS, allowAppIntegrationInContainers);
    }

    @Deprecated
    public int getFontSize() {
        return getFontSize(FontUtils.FontType.general);
    }

    public int getFontSize(FontUtils.FontType fontType) {
        return fontSizes.get(fontType);
    }

    @Deprecated
    public void setFontSize(int fontSize) {
        setFontSize(FontUtils.FontType.general, fontSize);
    }

    public void setFontSize(FontUtils.FontType fontType, int fontSize) {
        fontSizes.put(fontType, fontSize);
        getConfig().setProperty(getFontSizeConfKey(fontType), fontSize);
    }

    public int getIconSize() {
        return iconSize;
    }

    public void setIconSize(int iconSize) {
        this.iconSize = iconSize;
        getConfig().setProperty(ICON_SIZE, iconSize);
    }

    @Deprecated
    public String getFontName() {
        return getFontName(FontUtils.FontType.general);
    }

    public String getFontName(FontUtils.FontType fontType) {
        return fontNames.get(fontType);
    }

    @Deprecated
    public void setFontName(String fontName) {
        setFontName(FontUtils.FontType.general, fontName);
    }

    public void setFontName(FontUtils.FontType fontType, String fontName) {
        fontNames.put(fontType, fontName);
        getConfig().setProperty(getFontNameConfKey(fontType), fontName);
    }

    public String getLookAndFeel() {
        return this.lookAndFeelInfo.getName();
    }

    @Deprecated
    public void setLookAndFeel(String lookAndFeel) {
        setLookAndFeelInfo(new LookAndFeelInfo(lookAndFeel, ""));
    }

    public LookAndFeelInfo getLookAndFeelInfo() {
        return this.lookAndFeelInfo;
    }

    public void setLookAndFeelInfo(LookAndFeelInfo lookAndFeelInfo) {
        LookAndFeelInfo oldLookAndFeel = this.lookAndFeelInfo;
        this.lookAndFeelInfo = Objects.requireNonNull(lookAndFeelInfo);

        if (!oldLookAndFeel.getClassName().equals(this.getLookAndFeelInfo().getClassName())) {

            getConfig().setProperty(LOOK_AND_FEEL, lookAndFeelInfo.getName());
            getConfig().setProperty(LOOK_AND_FEEL_CLASS, lookAndFeelInfo.getClassName());

            if (View.isInitialised()) {
                final JDialog dialog = new SwitchingLookAndFeelDialog();
                dialog.setVisible(true);

                Timer timer =
                        new Timer(
                                500,
                                e -> {
                                    try {
                                        UIManager.setLookAndFeel(lookAndFeelInfo.getClassName());
                                        updateUiComponentTree();

                                        updateUiComponentTree();
                                    } catch (Exception e2) {
                                        LOGGER.warn(
                                                "Failed to set the look and feel: {}",
                                                e2.getMessage(),
                                                e2);
                                    } finally {
                                        dialog.setVisible(false);
                                        dialog.dispose();
                                    }
                                });
                timer.setRepeats(false);
                timer.start();
            }
        }
    }

    private static void updateUiComponentTree() {
        Arrays.stream(Window.getWindows()).forEach(SwingUtilities::updateComponentTreeUI);
        View.getSingleton().getPopupList().forEach(SwingUtilities::updateComponentTreeUI);
    }

    public boolean isScaleImages() {
        return scaleImages;
    }

    public void setScaleImages(boolean scaleImages) {
        this.scaleImages = scaleImages;
        getConfig().setProperty(SCALE_IMAGES, scaleImages);
    }

    public boolean isShowDevWarning() {
        return showDevWarning;
    }

    public void setShowDevWarning(boolean showDevWarning) {
        this.showDevWarning = showDevWarning;
        getConfig().setProperty(SHOW_DEV_WARNING, showDevWarning);
    }

    public boolean isConfirmRemoveProxyExcludeRegex() {
        return this.confirmRemoveProxyExcludeRegex;
    }

    public void setConfirmRemoveProxyExcludeRegex(boolean confirmRemove) {
        this.confirmRemoveProxyExcludeRegex = confirmRemove;
        getConfig().setProperty(CONFIRM_REMOVE_PROXY_EXCLUDE_REGEX_KEY, confirmRemove);
    }

    public boolean isConfirmRemoveScannerExcludeRegex() {
        return this.confirmRemoveScannerExcludeRegex;
    }

    public void setConfirmRemoveScannerExcludeRegex(boolean confirmRemove) {
        this.confirmRemoveScannerExcludeRegex = confirmRemove;
        getConfig().setProperty(CONFIRM_REMOVE_SCANNER_EXCLUDE_REGEX_KEY, confirmRemove);
    }

    public boolean isConfirmRemoveSpiderExcludeRegex() {
        return this.confirmRemoveSpiderExcludeRegex;
    }

    public void setConfirmRemoveSpiderExcludeRegex(boolean confirmRemove) {
        this.confirmRemoveSpiderExcludeRegex = confirmRemove;
        getConfig().setProperty(CONFIRM_REMOVE_SPIDER_EXCLUDE_REGEX_KEY, confirmRemove);
    }

    public void setUseSystemsLocaleForFormat(boolean useSystemsLocale) {
        if (useSystemsLocaleForFormat != useSystemsLocale) {
            useSystemsLocaleForFormat = useSystemsLocale;
            getConfig().setProperty(USE_SYSTEMS_LOCALE_FOR_FORMAT_KEY, useSystemsLocaleForFormat);
        }
    }

    public boolean isUseSystemsLocaleForFormat() {
        return useSystemsLocaleForFormat;
    }

    private String getFontConfKey(FontUtils.FontType fontType, String postfix) {
        StringBuilder result = new StringBuilder();
        result.append("view.");
        result.append(fontTypePrefixes.get(fontType));
        result.append(postfix);
        return result.toString();
    }

    private String getFontNameConfKey(FontUtils.FontType fontType) {
        return getFontConfKey(fontType, FONT_NAME_POSTFIX);
    }

    private String getFontSizeConfKey(FontUtils.FontType fontType) {
        return getFontConfKey(fontType, FONT_SIZE_POSTFIX);
    }

    private static class SwitchingLookAndFeelDialog extends AbstractDialog {
        private static final long serialVersionUID = 1L;
        private JPanel mainPanel;

        public SwitchingLookAndFeelDialog() {
            super(View.getSingleton().getMainFrame(), false);
            this.setContentPane(getMainPanel());
            this.pack();
        }

        private JPanel getMainPanel() {
            if (mainPanel == null) {
                mainPanel = new JPanel();
                mainPanel.add(
                        new ZapHtmlLabel(
                                Constant.messages.getString("view.options.warn.applylaf")));
            }
            return mainPanel;
        }
    }

    public List<String> getRecentSessions() {
        return recentSessions;
    }

    public void addLatestSession(String path) {
        int index = recentSessions.indexOf(path);
        if (index == 0) {
            return;
        }

        if (index > 0) {
            recentSessions.remove(index);
        }

        recentSessions.add(0, path);

        if (recentSessions.size() > 10) {
            recentSessions.subList(10, recentSessions.size()).clear();
        }

        getConfig().clearProperty(RECENT_SESSIONS_KEY);
        for (int i = 0; i < recentSessions.size(); ++i) {
            getConfig().setProperty(RECENT_SESSIONS_KEY + "(" + i + ")", recentSessions.get(i));
        }
    }
}
