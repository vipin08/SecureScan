package org.zaproxy.zap.extension.httpsessions;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.SortOrder;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.OptionsParam;
import org.parosproxy.paros.view.AbstractParamPanel;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.utils.ZapHtmlLabel;
import org.zaproxy.zap.view.AbstractMultipleOptionsTablePanel;

public class OptionsHttpSessionsPanel extends AbstractParamPanel {

    private static final long serialVersionUID = 1L;

    private JCheckBox proxyOnlyCheckbox = null;

    private HttpSessionTokensMultipleOptionsPanel tokensOptionsPanel;

    private OptionsHttpSessionsTableModel defaultTokensModel = null;

    public OptionsHttpSessionsPanel() {
        super();
        initialize();
    }

    private void initialize() {
        this.setName(Constant.messages.getString("httpsessions.options.title"));
        this.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.fill = GridBagConstraints.BOTH;

        this.add(
                new ZapHtmlLabel(Constant.messages.getString("httpsessions.options.label.tokens")),
                gbc);

        tokensOptionsPanel = new HttpSessionTokensMultipleOptionsPanel(getDefaultTokensModel());

        gbc.weighty = 1.0;
        this.add(tokensOptionsPanel, gbc);

        gbc.weighty = 0.0;
        gbc.insets = new Insets(10, 2, 2, 2);
        this.add(getChkProxyOnly(), gbc);
    }

    @Override
    public void initParam(Object obj) {

        OptionsParam optionsParam = (OptionsParam) obj;
        HttpSessionsParam param = optionsParam.getParamSet(HttpSessionsParam.class);
        getDefaultTokensModel().setTokens(param.getDefaultTokens());
        getChkProxyOnly().setSelected(param.isEnabledProxyOnly());
        tokensOptionsPanel.setRemoveWithoutConfirmation(!param.isConfirmRemoveDefaultToken());
    }

    @Override
    public void saveParam(Object obj) throws Exception {
        OptionsParam optionsParam = (OptionsParam) obj;
        HttpSessionsParam sessionParam = optionsParam.getParamSet(HttpSessionsParam.class);
        sessionParam.setDefaultTokens(getDefaultTokensModel().getTokens());
        sessionParam.setEnabledProxyOnly(getChkProxyOnly().isSelected());
        sessionParam.setConfirmRemoveDefaultToken(
                !tokensOptionsPanel.isRemoveWithoutConfirmation());
    }

    private OptionsHttpSessionsTableModel getDefaultTokensModel() {
        if (defaultTokensModel == null) {
            defaultTokensModel = new OptionsHttpSessionsTableModel();
        }
        return defaultTokensModel;
    }

    private JCheckBox getChkProxyOnly() {
        if (proxyOnlyCheckbox == null) {
            proxyOnlyCheckbox = new JCheckBox();
            proxyOnlyCheckbox.setText(
                    Constant.messages.getString("httpsessions.options.label.proxyOnly"));
        }
        return proxyOnlyCheckbox;
    }

    @Override
    public String getHelpIndex() {
        return "ui.dialogs.options.httpsessions";
    }

    private static class HttpSessionTokensMultipleOptionsPanel
            extends AbstractMultipleOptionsTablePanel<HttpSessionToken> {

        private static final long serialVersionUID = -512878859657091461L;

        private static final String REMOVE_DIALOG_TITLE =
                Constant.messages.getString("httpsessions.options.dialog.token.remove.title");
        private static final String REMOVE_DIALOG_TEXT =
                Constant.messages.getString("httpsessions.options.dialog.token.remove.text");

        private static final String REMOVE_DIALOG_CONFIRM_BUTTON_LABEL =
                Constant.messages.getString(
                        "httpsessions.options.dialog.token.remove.button.confirm");
        private static final String REMOVE_DIALOG_CANCEL_BUTTON_LABEL =
                Constant.messages.getString(
                        "httpsessions.options.dialog.token.remove.button.cancel");

        private static final String REMOVE_DIALOG_CHECKBOX_LABEL =
                Constant.messages.getString(
                        "httpsessions.options.dialog.token.remove.checkbox.label");

        private DialogAddToken addDialog = null;
        private DialogModifyToken modifyDialog = null;

        private OptionsHttpSessionsTableModel model;

        public HttpSessionTokensMultipleOptionsPanel(OptionsHttpSessionsTableModel model) {
            super(model);

            this.model = model;

            getTable().getColumnExt(0).setPreferredWidth(20);
            getTable().setSortOrder(1, SortOrder.ASCENDING);
        }

        @Override
        public HttpSessionToken showAddDialogue() {
            if (addDialog == null) {
                addDialog = new DialogAddToken(View.getSingleton().getOptionsDialog(null));
                addDialog.pack();
            }
            addDialog.setTokens(model.getElements());
            addDialog.setVisible(true);

            HttpSessionToken token = addDialog.getToken();
            addDialog.clear();

            return token;
        }

        @Override
        public HttpSessionToken showModifyDialogue(HttpSessionToken e) {
            if (modifyDialog == null) {
                modifyDialog = new DialogModifyToken(View.getSingleton().getOptionsDialog(null));
                modifyDialog.pack();
            }
            modifyDialog.setTokens(model.getElements());
            modifyDialog.setToken(e);
            modifyDialog.setVisible(true);

            HttpSessionToken token = modifyDialog.getToken();
            modifyDialog.clear();

            if (!token.equals(e)) {
                return token;
            }

            return null;
        }

        @Override
        public boolean showRemoveDialogue(HttpSessionToken e) {
            JCheckBox removeWithoutConfirmationCheckBox =
                    new JCheckBox(REMOVE_DIALOG_CHECKBOX_LABEL);
            Object[] messages = {REMOVE_DIALOG_TEXT, " ", removeWithoutConfirmationCheckBox};
            int option =
                    JOptionPane.showOptionDialog(
                            View.getSingleton().getMainFrame(),
                            messages,
                            REMOVE_DIALOG_TITLE,
                            JOptionPane.OK_CANCEL_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            new String[] {
                                REMOVE_DIALOG_CONFIRM_BUTTON_LABEL,
                                REMOVE_DIALOG_CANCEL_BUTTON_LABEL
                            },
                            null);

            if (option == JOptionPane.OK_OPTION) {
                setRemoveWithoutConfirmation(removeWithoutConfirmationCheckBox.isSelected());

                return true;
            }

            return false;
        }
    }
}
