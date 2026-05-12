package org.parosproxy.paros.extension.manualrequest;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.HeadlessException;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.net.ssl.SSLException;
import javax.swing.JButton;
import javax.swing.JPanel;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.extension.option.OptionsParamView;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.view.AbstractFrame;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.extension.httppanel.HttpPanelRequest;
import org.zaproxy.zap.extension.httppanel.InvalidMessageDataException;
import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.utils.DisplayUtils;
import org.zaproxy.zap.view.ZapMenuItem;

@Deprecated
public abstract class ManualRequestEditorDialog extends AbstractFrame {
    private static final long serialVersionUID = 1L;

    private static final Logger logger = LogManager.getLogger(ManualRequestEditorDialog.class);

    private boolean isSendEnabled = true;

    protected String configurationKey;

    private JPanel panelWindow = null;

    private JButton btnSend = null;

    private boolean sending = false;

    public ManualRequestEditorDialog(boolean isSendEnabled, String configurationKey)
            throws HeadlessException {
        super();

        this.isSendEnabled = isSendEnabled;
        this.configurationKey = OptionsParamView.BASE_VIEW_KEY + "." + configurationKey + ".";

        this.setPreferredSize(DisplayUtils.getScaledDimension(700, 800));
    }

    protected void initialize() {
        addWindowListener(
                new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        getMessageSender().cleanup();
                        saveConfig();
                    }
                });

        setContentPane(getWindowPanel());
    }

    public abstract Class<? extends Message> getMessageType();

    protected abstract MessageSender getMessageSender();

    public abstract ZapMenuItem getMenuItem();

    protected JPanel getWindowPanel() {
        if (panelWindow == null) {
            panelWindow = new JPanel();
            panelWindow.setLayout(new BorderLayout());

            panelWindow.add(getManualSendPanel());
        }

        return panelWindow;
    }

    protected abstract Component getManualSendPanel();

    @Override
    public void setVisible(boolean show) {
        if (!show && getMessageSender() != null) {
            getMessageSender().cleanup();
        }

        super.setVisible(show);
    }

    public abstract void setDefaultMessage();

    public abstract void setMessage(Message aMessage);

    public abstract Message getMessage();

    public void clear() {
        getRequestPanel().clearView();
    }

    protected void sendButtonTriggered() {
        if (sending) {

            return;
        }
        sending = true;
        try {
            btnSend.setEnabled(false);

            try {
                getRequestPanel().saveData();
            } catch (InvalidMessageDataException e1) {
                StringBuilder warnMessage = new StringBuilder(150);
                warnMessage.append(Constant.messages.getString("manReq.warn.datainvalid"));
                String exceptionMessage = e1.getLocalizedMessage();
                if (exceptionMessage != null && !exceptionMessage.isEmpty()) {
                    warnMessage.append('\n').append(exceptionMessage);
                }
                View.getSingleton().showWarningDialog(this, warnMessage.toString());
                btnSend.setEnabled(true);
                return;
            }

            Mode mode = Control.getSingleton().getMode();
            if (mode.equals(Mode.safe)) {

                View.getSingleton()
                        .showWarningDialog(
                                this, Constant.messages.getString("manReq.safe.warning"));
                btnSend.setEnabled(true);
                return;
            } else if (mode.equals(Mode.protect)) {
                if (!getMessage().isInScope()) {

                    View.getSingleton()
                            .showWarningDialog(
                                    this, Constant.messages.getString("manReq.outofscope.warning"));
                    btnSend.setEnabled(true);
                    return;
                }
            }

            btnSendAction();

        } finally {
            sending = false;
        }
    }

    protected JButton getBtnSend() {
        if (btnSend == null) {
            btnSend = new JButton();
            btnSend.setText(Constant.messages.getString("manReq.button.send"));
            btnSend.setEnabled(isSendEnabled);
            btnSend.setMnemonic(KeyEvent.VK_ENTER);
            btnSend.setToolTipText(getBtnSendTooltip());
            btnSend.addActionListener(e -> sendButtonTriggered());
        }
        return btnSend;
    }

    protected static String getBtnSendTooltip() {
        return !Constant.isMacOsX()
                ? Constant.messages.getString("manReq.button.send.tooltip")
                : Constant.messages.getString("manReq.button.send.tooltip.mac");
    }

    protected abstract void btnSendAction();

    protected void send(final Message aMessage) {
        final Thread t =
                new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    getMessageSender().handleSendMessage(aMessage);
                                    postSend();
                                } catch (SSLException sslEx) {
                                    StringBuilder strBuilder = new StringBuilder();

                                    strBuilder.append(
                                            Constant.messages.getString(
                                                    "network.ssl.error.connect"));
                                    strBuilder
                                            .append(
                                                    ((HttpMessage) aMessage)
                                                            .getRequestHeader()
                                                            .getURI()
                                                            .toString())
                                            .append('\n');
                                    strBuilder
                                            .append(
                                                    Constant.messages.getString(
                                                            "network.ssl.error.exception"))
                                            .append(sslEx.getMessage())
                                            .append('\n');
                                    strBuilder
                                            .append(
                                                    Constant.messages.getString(
                                                            "network.ssl.error.exception.rootcause"))
                                            .append(ExceptionUtils.getRootCauseMessage(sslEx))
                                            .append('\n');
                                    strBuilder.append(
                                            Constant.messages.getString(
                                                    "network.ssl.error.help",
                                                    Constant.messages.getString(
                                                            "network.ssl.error.help.url")));
                                    logger.debug(sslEx, sslEx);
                                    View.getSingleton()
                                            .showWarningDialog(
                                                    ManualRequestEditorDialog.this,
                                                    strBuilder.toString());
                                } catch (Exception e) {
                                    logger.debug(e.getMessage(), e);
                                    View.getSingleton()
                                            .showWarningDialog(
                                                    ManualRequestEditorDialog.this, e.getMessage());
                                } finally {
                                    btnSend.setEnabled(true);
                                }
                            }
                        });
        t.setPriority(Thread.NORM_PRIORITY);
        t.start();
    }

    protected void postSend() {
        EventQueue.invokeLater(
                new Runnable() {

                    @Override
                    public void run() {

                        getRequestPanel().updateContent();
                    }
                });
    }

    protected abstract void saveConfig();

    protected abstract HttpPanelRequest getRequestPanel();
}
