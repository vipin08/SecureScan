package org.zaproxy.zap.extension.users;

import java.awt.Dialog;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.authentication.AbstractCredentialsOptionsPanel;
import org.zaproxy.zap.authentication.AuthenticationCredentials;
import org.zaproxy.zap.authentication.AuthenticationMethodType;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.utils.ZapTextField;
import org.zaproxy.zap.view.AbstractFormDialog;
import org.zaproxy.zap.view.LayoutHelper;

@SuppressWarnings("serial")
public class DialogAddUser extends AbstractFormDialog {

    private static final long serialVersionUID = -7210879426146833234L;

    protected final Logger log = LogManager.getLogger(getClass());

    private static final String DIALOG_TITLE =
            Constant.messages.getString("users.dialog.add.title");
    private static final String CONFIRM_BUTTON_LABEL =
            Constant.messages.getString("users.dialog.add.button.confirm");

    private JPanel fieldsPanel;
    private AbstractCredentialsOptionsPanel<?> credentialsPanel;
    private ZapTextField nameTextField;
    protected AuthenticationCredentials configuredCredentials;
    private JCheckBox enabledCheckBox;
    protected Context workingContext;
    protected User user;

    public DialogAddUser(Dialog owner, ExtensionUserManagement extension) {
        super(owner, DIALOG_TITLE);
    }

    public DialogAddUser(Dialog owner, ExtensionUserManagement extension, String title) {
        super(owner, title);
    }

    public void setWorkingContext(Context context) {
        this.workingContext = context;
    }

    @Override
    protected void init() {
        if (this.workingContext == null)
            throw new IllegalStateException(
                    "A working Context should be set before setting the 'Add Dialog' visible.");

        getEnabledCheckBox().setSelected(true);

        configuredCredentials =
                workingContext.getAuthenticationMethod().createAuthenticationCredentials();
        initializeCredentialsConfigPanel();
    }

    protected void initializeCredentialsConfigPanel() {

        AuthenticationMethodType type = workingContext.getAuthenticationMethod().getType();
        if (type.hasCredentialsOptionsPanel()) {
            credentialsPanel =
                    type.buildCredentialsOptionsPanel(configuredCredentials, workingContext);
            fieldsPanel.add(
                    credentialsPanel, LayoutHelper.getGBC(0, 3, 2, 1, new Insets(4, 8, 2, 4)));
            fieldsPanel.revalidate();
            this.pack();
        }
    }

    public void clear() {
        this.user = null;
        this.workingContext = null;

        if (credentialsPanel != null) getFieldsPanel().remove(credentialsPanel);
    }

    @Override
    protected boolean validateFields() {
        if (credentialsPanel == null) {
            return true;
        }
        return credentialsPanel.validateFields();
    }

    @Override
    protected void performAction() {
        if (this.user != null)
            this.user =
                    new User(
                            workingContext.getId(),
                            getNameTextField().getText(),
                            this.user.getId());
        else this.user = new User(workingContext.getId(), getNameTextField().getText());
        this.user.setEnabled(getEnabledCheckBox().isSelected());
        if (credentialsPanel != null) {
            credentialsPanel.saveCredentials();
            this.user.setAuthenticationCredentials(credentialsPanel.getCredentials());
        }
    }

    @Override
    protected void clearFields() {
        this.nameTextField.setText("");
        this.enabledCheckBox.setSelected(true);
        this.setConfirmButtonEnabled(false);
    }

    public User getUser() {
        return user;
    }

    @Override
    protected JPanel getFieldsPanel() {
        if (fieldsPanel == null) {
            fieldsPanel = new JPanel();

            fieldsPanel.setLayout(new GridBagLayout());
            fieldsPanel.setName("DialogAddUser");
            Insets insets = new Insets(4, 8, 2, 4);

            JLabel nameLabel =
                    new JLabel(Constant.messages.getString("users.dialog.add.field.label.name"));
            JLabel enabledLabel =
                    new JLabel(Constant.messages.getString("users.dialog.add.field.label.enabled"));

            fieldsPanel.add(nameLabel, LayoutHelper.getGBC(0, 0, 1, 0.5D, insets));
            fieldsPanel.add(getNameTextField(), LayoutHelper.getGBC(1, 0, 1, 0.5D, insets));

            fieldsPanel.add(enabledLabel, LayoutHelper.getGBC(0, 1, 1, 0.5D, insets));
            fieldsPanel.add(getEnabledCheckBox(), LayoutHelper.getGBC(1, 1, 1, 0.5D, insets));

            fieldsPanel.add(new JSeparator(), LayoutHelper.getGBC(0, 2, 2, 0.5D, insets));
        }
        return fieldsPanel;
    }

    protected ZapTextField getNameTextField() {
        if (nameTextField == null) {
            nameTextField = new ZapTextField(25);
            nameTextField
                    .getDocument()
                    .addDocumentListener(
                            new DocumentListener() {

                                @Override
                                public void removeUpdate(DocumentEvent e) {
                                    checkValidAndEnableConfirmButton();
                                }

                                @Override
                                public void insertUpdate(DocumentEvent e) {
                                    checkValidAndEnableConfirmButton();
                                }

                                @Override
                                public void changedUpdate(DocumentEvent e) {
                                    checkValidAndEnableConfirmButton();
                                }
                            });
        }

        return nameTextField;
    }

    protected JCheckBox getEnabledCheckBox() {
        if (enabledCheckBox == null) {
            enabledCheckBox = new JCheckBox();
        }

        return enabledCheckBox;
    }

    private void checkValidAndEnableConfirmButton() {
        setConfirmButtonEnabled(getNameTextField().getDocument().getLength() > 0);
    }

    @Override
    protected String getConfirmButtonLabel() {
        return CONFIRM_BUTTON_LABEL;
    }
}
