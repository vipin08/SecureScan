package org.zaproxy.zap.extension.uiutils;

import java.awt.EventQueue;
import java.util.Arrays;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.extension.SessionChangedListener;
import org.parosproxy.paros.extension.ViewDelegate;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.view.MainFrame;

public class ExtensionUiUtils extends ExtensionAdaptor implements SessionChangedListener {

    public static final String NAME = "ExtensionUiUtils";

    private static final Logger LOGGER = LogManager.getLogger(ExtensionUiUtils.class);

    public ExtensionUiUtils() {
        super(NAME);
        this.setOrder(200);
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("uiutils.name");
    }

    @Override
    public void initView(ViewDelegate view) {
        Arrays.asList(
                        new LookAndFeelInfo("Flat Light", "com.formdev.flatlaf.FlatLightLaf"),
                        new LookAndFeelInfo("Flat Dark", "com.formdev.flatlaf.FlatDarkLaf"),
                        new LookAndFeelInfo("Flat IntelliJ", "com.formdev.flatlaf.FlatIntelliJLaf"),
                        new LookAndFeelInfo("Flat Darcula", "com.formdev.flatlaf.FlatDarculaLaf"))
                .forEach(UIManager::installLookAndFeel);
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);

        if (hasView()) {
            extensionHook.addSessionListener(this);
        }
    }

    @Override
    public void sessionChanged(final Session session) {
        if (EventQueue.isDispatchThread()) {
            sessionChangedEventHandler(session);

        } else {
            try {
                EventQueue.invokeAndWait(
                        new Runnable() {
                            @Override
                            public void run() {
                                sessionChangedEventHandler(session);
                            }
                        });
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private void sessionChangedEventHandler(Session session) {
        if (session != null && !session.isNewState()) {
            getModel().getOptionsParam().getViewParam().addLatestSession(session.getFileName());
        }

        MainFrame mainFrame = getView().getMainFrame();
        mainFrame.getMainMenuBar().sessionChanged(session);
        mainFrame.getMainToolbarPanel().sessionChanged(session);
        mainFrame.setTitle(session);
    }

    @Override
    public void sessionAboutToChange(Session session) {}

    @Override
    public void sessionScopeChanged(Session session) {}

    @Override
    public void sessionPropertiesChanged(Session session) {
        if (EventQueue.isDispatchThread()) {
            getView().getMainFrame().setTitle(session);
            return;
        }

        EventQueue.invokeLater(() -> sessionPropertiesChanged(session));
    }

    @Override
    public boolean isCore() {
        return true;
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public String getDescription() {
        return Constant.messages.getString("uiutils.desc");
    }

    @Override
    public void sessionModeChanged(Mode mode) {

    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }
}
