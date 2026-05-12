package org.parosproxy.paros.extension;

import java.awt.Toolkit;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.KeyStroke;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.view.MainFrame;
import org.parosproxy.paros.view.MainPopupMenu;
import org.parosproxy.paros.view.OptionsDialog;
import org.parosproxy.paros.view.OutputPanel;
import org.parosproxy.paros.view.SessionDialog;
import org.parosproxy.paros.view.SiteMapPanel;
import org.parosproxy.paros.view.WaitMessageDialog;
import org.zaproxy.zap.extension.help.ExtensionHelp;
import org.zaproxy.zap.extension.httppanel.HttpPanelRequest;
import org.zaproxy.zap.extension.httppanel.HttpPanelResponse;
import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.utils.DisplayUtils;
import org.zaproxy.zap.view.ContextPanelFactory;

public interface ViewDelegate {

    MainFrame getMainFrame();

    SiteMapPanel getSiteTreePanel();

    OutputPanel getOutputPanel();

    void setOutputPanel(OutputPanel outputPanel);

    OptionsDialog getOptionsDialog();

    SessionDialog getSessionDialog();

    int showConfirmDialog(String msg);

    int showYesNoCancelDialog(String msg);

    void showWarningDialog(String msg);

    void showMessageDialog(String msg);

    WaitMessageDialog getWaitMessageDialog(String msg);

    MainPopupMenu getPopupMenu();

    HttpPanelRequest getRequestPanel();

    HttpPanelResponse getResponsePanel();

    void addContextPanelFactory(ContextPanelFactory contextPanelFactory);

    void removeContextPanelFactory(ContextPanelFactory contextPanelFactory);

    void displayMessage(Message message);

    KeyStroke getDefaultDeleteKeyStroke();

    default KeyStroke getMenuShortcutKeyStroke(int keyCode, int modifiers, boolean onKeyRelease) {
        return KeyStroke.getKeyStroke(
                keyCode,
                Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx() | modifiers,
                onKeyRelease);
    }

    default JButton getOptionsButton(String tooltip, String optionsPanelName) {
        JButton optionsButton = new JButton();
        optionsButton.setToolTipText(tooltip);
        optionsButton.setIcon(
                DisplayUtils.getScaledIcon(
                        new ImageIcon(
                                ViewDelegate.class.getResource("/resource/icon/16/041.png"))));

        optionsButton.addActionListener(
                e -> Control.getSingleton().getMenuToolsControl().options(optionsPanelName));
        return optionsButton;
    }

    default JButton getHelpButton(String focus) {
        JButton helpButton = new JButton();
        helpButton.setIcon(ExtensionHelp.getHelpIcon());
        helpButton.setToolTipText(Constant.messages.getString("help.dialog.button.tooltip"));
        helpButton.addActionListener(e -> ExtensionHelp.showHelp(focus));
        return helpButton;
    }
}
