package org.zaproxy.zap.extension.log4j;

import java.awt.EventQueue;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.StringLayout;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.filter.LevelMatchFilter;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.extension.SessionChangedListener;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.view.ScanStatus;
import org.zaproxy.zap.view.ZapMenuItem;

@Deprecated(forRemoval = true, since = "2.16.0")
public class ExtensionLog4j extends ExtensionAdaptor {

    private static final String NAME = "ExtensionLog4j";

    private ZapMenuItem menuGarbageCollect = null;

    private ScanStatus scanStatus;

    public ExtensionLog4j() {
        super(NAME);
        this.setOrder(56);

        if (Constant.isDevMode() && View.isInitialised()) {

            scanStatus =
                    new ScanStatus(
                            new ImageIcon(
                                    ExtensionLog4j.class.getResource(
                                            "/resource/icon/fugue/bug.png")),
                            Constant.messages.getString("log4j.icon.title"));

            LoggerContext.getContext()
                    .getConfiguration()
                    .getRootLogger()
                    .addAppender(new ErrorAppender(this::handleError), null, null);

            View.getSingleton()
                    .getMainFrame()
                    .getMainFooterPanel()
                    .addFooterToolbarRightLabel(scanStatus.getCountLabel());
        }
    }

    private void handleError(String message) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> handleError(message));
            return;
        }

        scanStatus.incScanCount();
        View.getSingleton().getOutputPanel().append(message);
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("log4j.name");
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);

        if (getView() != null) {
            extensionHook.getHookMenu().addToolsMenuItem(getMenuGarbageCollect());

            if (scanStatus != null) {
                extensionHook.addSessionListener(new ResetCounterOnSessionChange(scanStatus));
            }
        }
    }

    private ZapMenuItem getMenuGarbageCollect() {
        if (menuGarbageCollect == null) {
            menuGarbageCollect = new ZapMenuItem("log4j.tools.menu.gc");

            menuGarbageCollect.addActionListener(
                    new java.awt.event.ActionListener() {
                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            Runtime.getRuntime().gc();
                        }
                    });
        }
        return menuGarbageCollect;
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public String getDescription() {
        return Constant.messages.getString("log4j.desc");
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }

    static class ErrorAppender extends AbstractAppender {

        private static final Property[] NO_PROPERTIES = {};

        private final Consumer<String> logConsumer;

        ErrorAppender(Consumer<String> logConsumer) {
            super(
                    "ZAP-ErrorAppender",
                    LevelMatchFilter.newBuilder().setLevel(Level.ERROR).build(),
                    PatternLayout.newBuilder()
                            .withDisableAnsi(true)
                            .withCharset(StandardCharsets.UTF_8)
                            .withPattern("%m%n")
                            .build(),
                    true,
                    NO_PROPERTIES);
            this.logConsumer = logConsumer;
            start();
        }

        @Override
        public void append(LogEvent event) {
            logConsumer.accept(((StringLayout) getLayout()).toSerializable(event));
        }
    }

    private static class ResetCounterOnSessionChange implements SessionChangedListener {

        private int previousCount;

        private boolean starting;

        private ScanStatus scanStatus;

        public ResetCounterOnSessionChange(ScanStatus scanStatus) {
            this.scanStatus = scanStatus;
            this.starting = true;
        }

        @Override
        public void sessionAboutToChange(Session session) {
            EventQueue.invokeLater(
                    () -> {
                        previousCount = scanStatus.getScanCount();
                    });
        }

        @Override
        public void sessionChanged(Session session) {
            if (starting) {
                starting = false;
                return;
            }

            EventQueue.invokeLater(
                    () -> {
                        scanStatus.setScanCount(scanStatus.getScanCount() - previousCount);
                        previousCount = 0;
                    });
        }

        @Override
        public void sessionScopeChanged(Session session) {

        }

        @Override
        public void sessionModeChanged(Mode mode) {

        }
    }
}
