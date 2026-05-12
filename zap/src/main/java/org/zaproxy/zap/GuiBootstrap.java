package org.zaproxy.zap;

import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.io.FileNotFoundException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jdesktop.swingx.JXErrorPane;
import org.jdesktop.swingx.error.ErrorInfo;
import org.parosproxy.paros.CommandLine;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.extension.option.OptionsParamView;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.OptionsParam;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.control.AddOn;
import org.zaproxy.zap.control.AddOnLoader;
import org.zaproxy.zap.control.AddOnRunIssuesUtils;
import org.zaproxy.zap.control.ExtensionFactory;
import org.zaproxy.zap.model.SessionUtils;
import org.zaproxy.zap.utils.FontUtils;
import org.zaproxy.zap.utils.LocaleUtils;
import org.zaproxy.zap.view.LocaleDialog;

public class GuiBootstrap extends ZapBootstrap {

    private static final Logger LOGGER = LogManager.getLogger(GuiBootstrap.class);

    private boolean lookAndFeelSet;

    public GuiBootstrap(CommandLine cmdLineArgs) {
        super(cmdLineArgs);
    }

    @Override
    public int start() {
        int rc = super.start();
        if (rc != 0) {
            return rc;
        }

        LOGGER.info(getStartingMessage());

        if (GraphicsEnvironment.isHeadless()) {
            String headlessMessage =
                    Constant.messages.getString("start.gui.headless", CommandLine.HELP);
            LOGGER.fatal(headlessMessage);
            System.err.println(headlessMessage);
            return 1;
        }

        EventQueue.invokeLater(
                new Runnable() {

                    @Override
                    public void run() {
                        startImpl();
                    }
                });
        return 0;
    }

    private void startImpl() {
        setX11AwtAppClassName();
        setDefaultViewLocale(Constant.getLocale());

        init();
    }

    private void setX11AwtAppClassName() {
        Toolkit defaultToolkit = Toolkit.getDefaultToolkit();

        Class<?> toolkitClass = defaultToolkit.getClass();
        if ("sun.awt.X11.XToolkit".equals(toolkitClass.getName())) {
            try {
                Field awtAppClassName = toolkitClass.getDeclaredField("awtAppClassName");
                awtAppClassName.setAccessible(true);
                awtAppClassName.set(null, Constant.PROGRAM_NAME);
            } catch (Exception e) {
                LOGGER.warn("Failed to set awt app class name: {}", e.getMessage());
            }
        }
    }

    private void init() {
        try {
            initModel();
            setupLookAndFeel();
        } catch (Exception e) {
            setupLookAndFeel();
            if (e instanceof FileNotFoundException) {
                JOptionPane.showMessageDialog(
                        null,
                        Constant.messages.getString("start.db.error"),
                        Constant.messages.getString("start.title.error"),
                        JOptionPane.ERROR_MESSAGE);
            }
            LOGGER.fatal("Failed to initialise: {}", e.getMessage(), e);
            System.err.println(e.getMessage());
            System.exit(1);
        }

        UIManager.put("PasswordField.showRevealButton", true);

        OptionsParam options = Model.getSingleton().getOptionsParam();
        OptionsParamView viewParam = options.getViewParam();

        for (FontUtils.FontType fontType : FontUtils.FontType.values()) {
            FontUtils.setDefaultFont(
                    fontType, viewParam.getFontName(fontType), viewParam.getFontSize(fontType));
        }

        setupLocale(options);

        if (viewParam.isUseSystemsLocaleForFormat()) {
            Locale.setDefault(Locale.Category.FORMAT, Constant.getSystemsLocale());
        }

        View.getSingleton().showSplashScreen();

        Thread bootstrap =
                new Thread(
                        new Runnable() {

                            @Override
                            public void run() {
                                try {
                                    initControlAndPostViewInit();

                                } catch (IllegalStateException e) {
                                    JOptionPane.showMessageDialog(
                                            View.getSingleton().getSplashScreen(),
                                            Constant.messages.getString(
                                                    "start.gui.dialog.fatal.error.init"),
                                            Constant.PROGRAM_NAME,
                                            JOptionPane.ERROR_MESSAGE);
                                    System.exit(1);
                                } catch (Throwable e) {
                                    if (!Constant.isDevMode()) {
                                        ErrorInfo errorInfo =
                                                new ErrorInfo(
                                                        Constant.messages.getString(
                                                                "start.gui.dialog.fatal.error.title"),
                                                        Constant.messages.getString(
                                                                "start.gui.dialog.fatal.error.message"),
                                                        null,
                                                        null,
                                                        e,
                                                        null,
                                                        null);
                                        JXErrorPane errorPane = new JXErrorPane();
                                        errorPane.setErrorInfo(errorInfo);
                                        JXErrorPane.showDialog(
                                                View.getSingleton().getSplashScreen(), errorPane);
                                    }
                                    View.getSingleton().hideSplashScreen();

                                    LOGGER.fatal("Failed to initialise GUI: ", e);

                                    System.exit(1);
                                }

                                warnAddOnsAndExtensionsNoLongerRunnable();

                                HeadlessBootstrap.checkForUpdates();
                                recordStartStats();
                            }
                        });
        bootstrap.setName("ZAP-BootstrapGUI");
        bootstrap.setDaemon(false);
        bootstrap.start();
    }

    private void initControlAndPostViewInit() throws Exception {
        Control.initSingletonWithView(getControlOverrides());

        final Control control = Control.getSingleton();
        final View view = View.getSingleton();

        EventQueue.invokeAndWait(
                new Runnable() {

                    @Override
                    public void run() {
                        view.postInit();
                        view.getMainFrame().setVisible(true);

                        boolean createNewSession = true;
                        if (getArgs().isEnabled(CommandLine.SESSION)
                                && getArgs().isEnabled(CommandLine.NEW_SESSION)) {
                            view.showWarningDialog(
                                    Constant.messages.getString(
                                            "start.gui.cmdline.invalid.session.options",
                                            CommandLine.SESSION,
                                            CommandLine.NEW_SESSION,
                                            Constant.getZapHome()));

                        } else if (getArgs().isEnabled(CommandLine.SESSION)) {
                            String path = getArgs().getArgument(CommandLine.SESSION);
                            Path sessionPath = null;
                            try {
                                sessionPath = SessionUtils.getSessionPath(path);
                            } catch (IllegalArgumentException e) {
                                LOGGER.warn(
                                        "An error occurred while resolving the session path:", e);
                            }

                            if (sessionPath == null) {
                                view.showWarningDialog(
                                        Constant.messages.getString(
                                                "start.gui.cmdline.session.path.invalid", path));
                            } else if (!Files.exists(sessionPath)) {
                                view.showWarningDialog(
                                        Constant.messages.getString(
                                                "start.gui.cmdline.session.does.not.exist",
                                                Constant.getZapHome()));

                            } else {
                                createNewSession =
                                        !control.getMenuFileControl()
                                                .openSession(
                                                        sessionPath.toAbsolutePath().toString());
                            }

                        } else if (getArgs().isEnabled(CommandLine.NEW_SESSION)) {
                            String path = getArgs().getArgument(CommandLine.NEW_SESSION);
                            Path sessionPath = null;
                            try {
                                sessionPath = SessionUtils.getSessionPath(path);
                            } catch (IllegalArgumentException e) {
                                LOGGER.warn(
                                        "An error occurred while resolving the session path:", e);
                            }

                            if (sessionPath == null) {
                                view.showWarningDialog(
                                        Constant.messages.getString(
                                                "start.gui.cmdline.session.path.invalid", path));
                            } else if (Files.exists(sessionPath)) {
                                view.showWarningDialog(
                                        Constant.messages.getString(
                                                "start.gui.cmdline.newsession.already.exist",
                                                Constant.getZapHome()));

                            } else {
                                createNewSession =
                                        !control.getMenuFileControl()
                                                .newSession(
                                                        sessionPath.toAbsolutePath().toString());
                            }
                        }
                        view.hideSplashScreen();

                        if (createNewSession) {
                            try {
                                control.getMenuFileControl().newSession(false);
                            } catch (Exception e) {
                                LOGGER.error(e.getMessage(), e);
                                View.getSingleton()
                                        .showWarningDialog(
                                                Constant.messages.getString(
                                                        "menu.file.newSession.error"));
                            }
                        }
                    }
                });

        try {

            control.getExtensionLoader().hookCommandLineListener(getArgs());
            control.runCommandLine();

        } catch (final Exception e) {
            LOGGER.error(e.getMessage(), e);
            EventQueue.invokeLater(
                    new Runnable() {

                        @Override
                        public void run() {
                            view.showWarningDialog(e.getMessage());
                        }
                    });
        }
    }

    private static void setDefaultViewLocale(Locale locale) {
        JComponent.setDefaultLocale(locale);
    }

    private void setupLookAndFeel() {
        if (lookAndFeelSet) {
            return;
        }
        lookAndFeelSet = true;

        UIManager.addAuxiliaryLookAndFeel(new ZapLookAndFeel());

        if (Constant.isMacOsX()) {
            OsXGui.setup();
        }

        if (setLookAndFeel(System.getProperty("swing.defaultlaf"))) {
            return;
        }

        OptionsParam options = Model.getSingleton().getOptionsParam();

        if (setLookAndFeel(getLookAndFeelClassname(options.getViewParam().getLookAndFeel()))
                || setLookAndFeel(options.getViewParam().getLookAndFeelInfo().getClassName())) {
            return;
        }

        if (!Constant.isMacOsX() && setLookAndFeel(getLookAndFeelClassname("Nimbus"))) {
            return;
        }

        setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    }

    private static String getLookAndFeelClassname(String lookAndFeelName) {
        UIManager.LookAndFeelInfo[] looks = UIManager.getInstalledLookAndFeels();
        String lookAndFeelClassname = "";
        for (UIManager.LookAndFeelInfo look : looks) {
            if (look.getName().equals(lookAndFeelName)) {
                lookAndFeelClassname = look.getClassName();
                break;
            }
        }
        return lookAndFeelClassname;
    }

    private static boolean setLookAndFeel(String lookAndFeelClassname) {
        if (StringUtils.isNotEmpty(lookAndFeelClassname)) {
            try {
                UIManager.setLookAndFeel(lookAndFeelClassname);
                return true;
            } catch (final UnsupportedLookAndFeelException
                    | ClassNotFoundException
                    | InstantiationException
                    | IllegalAccessException e) {
                LOGGER.warn("Failed to set the look and feel: {}", e.getMessage());
            }
        }
        return false;
    }

    private void setupLocale(OptionsParam options) {

        String locale = options.getViewParam().getConfigLocale();
        if (locale == null || locale.length() == 0) {

            final Locale userloc = determineUsersSystemLocale();
            if (userloc == null) {

                setDefaultViewLocale(Constant.getSystemsLocale());
                final LocaleDialog dialog = new LocaleDialog(null, true);
                dialog.init(options);
                dialog.setVisible(true);

            } else {
                options.getViewParam().setLocale(userloc);
            }

            setDefaultViewLocale(createLocale(options.getViewParam().getLocale().split("_")));

            Constant.setLocale(Model.getSingleton().getOptionsParam().getViewParam().getLocale());
            try {
                options.getViewParam().getConfig().save();
            } catch (ConfigurationException e) {
                LOGGER.warn("Failed to save locale: ", e);
            }
        }
    }

    private static Locale determineUsersSystemLocale() {
        Locale userloc = null;
        final Locale systloc = Constant.getSystemsLocale();

        for (String ls : LocaleUtils.getAvailableLocales()) {
            String[] langArray = ls.split("_");
            if (langArray.length == 1) {
                if (systloc.getLanguage().equals(langArray[0])) {
                    userloc = systloc;
                    break;
                }
            }

            if (langArray.length == 2) {
                if (systloc.getLanguage().equals(langArray[0])
                        && systloc.getCountry().equals(langArray[1])) {
                    userloc = systloc;
                    break;
                }
            }

            if (langArray.length == 3) {
                if (systloc.getLanguage().equals(langArray[0])
                        && systloc.getCountry().equals(langArray[1])
                        && systloc.getVariant().equals(langArray[2])) {
                    userloc = systloc;
                    break;
                }
            }
        }

        if (userloc == null) {

            for (String ls : LocaleUtils.getAvailableLocales()) {
                String[] langArray = ls.split("_");
                if (systloc.getLanguage().equals(langArray[0])) {
                    userloc = createLocale(langArray);
                    break;
                }
            }
        }

        return userloc;
    }

    private static Locale createLocale(String[] localeFields) {
        if (localeFields == null || localeFields.length == 0) {
            return null;
        }

        Locale.Builder localeBuilder = new Locale.Builder();
        localeBuilder.setLanguage(localeFields[0]);

        if (localeFields.length >= 2) {
            localeBuilder.setRegion(localeFields[1]);
        }

        if (localeFields.length >= 3) {
            localeBuilder.setVariant(localeFields[2]);
        }

        return localeBuilder.build();
    }

    private static void warnAddOnsAndExtensionsNoLongerRunnable() {
        final AddOnLoader addOnLoader = ExtensionFactory.getAddOnLoader();
        List<String> idsAddOnsNoLongerRunning =
                addOnLoader.getIdsAddOnsWithRunningIssuesSinceLastRun();
        if (idsAddOnsNoLongerRunning.isEmpty()) {
            return;
        }

        List<AddOn> addOnsNoLongerRunning = new ArrayList<>(idsAddOnsNoLongerRunning.size());
        for (String id : idsAddOnsNoLongerRunning) {
            addOnsNoLongerRunning.add(addOnLoader.getAddOnCollection().getAddOn(id));
        }

        AddOnRunIssuesUtils.showWarningMessageAddOnsNotRunnable(
                Constant.messages.getString("start.gui.warn.addOnsOrExtensionsNoLongerRunning"),
                addOnLoader.getAddOnCollection(),
                addOnsNoLongerRunning);
    }
}
