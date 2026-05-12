package org.zaproxy.zap.extension.authentication;

import java.awt.Component;
import java.util.regex.Pattern;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.view.SessionDialog;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.extension.httppanel.HttpPanelResponse;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.view.popup.MenuWeights;

public class PopupFlagLoggedInIndicatorMenu extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 3236789106409466394L;
    private String selectedText = null;
    private int contextId;

    public PopupFlagLoggedInIndicatorMenu(Context ctx) {
        this.contextId = ctx.getId();

        this.setText(
                Constant.messages.getString(
                        "authentication.popup.indicator.loggedIn", ctx.getName()));
        this.addActionListener(
                new java.awt.event.ActionListener() {

                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        performAction();
                    }
                });
    }

    public void performAction() {

        SessionDialog sessionDialog = View.getSingleton().getSessionDialog();
        sessionDialog.recreateUISharedContexts(Model.getSingleton().getSession());
        Context uiSharedContext = sessionDialog.getUISharedContext(this.contextId);

        uiSharedContext
                .getAuthenticationMethod()
                .setLoggedInIndicatorPattern(Pattern.quote(getSelectedText()));

        View.getSingleton()
                .showSessionDialog(
                        Model.getSingleton().getSession(),
                        ContextAuthenticationPanel.buildName(this.contextId),
                        false);
    }

    @Override
    public boolean isSubMenu() {
        return true;
    }

    @Override
    public String getParentMenuName() {
        return Constant.messages.getString("context.flag.popup");
    }

    @Override
    public int getParentWeight() {
        return MenuWeights.MENU_FLAG_CONTEXT_WEIGHT;
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (invoker instanceof JTextComponent) {

            JTextComponent txtComponent = (JTextComponent) invoker;
            boolean responsePanel =
                    (SwingUtilities.getAncestorOfClass(HttpPanelResponse.class, txtComponent)
                            != null);

            if (!responsePanel) {
                selectedText = null;
                return false;
            }

            selectedText = txtComponent.getSelectedText();
            if (selectedText == null || selectedText.length() == 0) {
                this.setEnabled(false);
            } else {
                this.setEnabled(true);
            }

            return true;
        } else {
            selectedText = null;
            return false;
        }
    }

    public String getSelectedText() {
        return selectedText;
    }
}
