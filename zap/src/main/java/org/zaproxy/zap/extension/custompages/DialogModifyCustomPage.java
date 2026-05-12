package org.zaproxy.zap.extension.custompages;

import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import org.parosproxy.paros.Constant;

class DialogModifyCustomPage extends DialogAddCustomPage {

    private static final long serialVersionUID = 7828871270310672334L;
    private static final String DIALOG_TITLE =
            Constant.messages.getString("custompages.dialog.modify.title");

    public DialogModifyCustomPage(Dialog owner) {
        super(owner, DIALOG_TITLE);
    }

    public void setCustomPage(CustomPage customPage) {
        this.customPage = customPage;
    }

    @Override
    protected String getConfirmButtonLabel() {
        return Constant.messages.getString("custompages.dialog.modify.button.confirm");
    }

    @Override
    protected void init() {
        if (this.workingContext == null) {
            throw new IllegalStateException(
                    "A working Context should be set before setting the 'Add Dialog' visible.");
        }
        LOGGER.debug("Initializing modify Custom Page dialog for: {}", customPage);

        KeyStroke escape = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        AbstractAction escapeAction =
                new AbstractAction() {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public void actionPerformed(ActionEvent e) {
                        DialogModifyCustomPage.this.setVisible(false);
                        DialogModifyCustomPage.this.dispose();
                    }
                };
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escape, "ESCAPE");
        getRootPane().getActionMap().put("ESCAPE", escapeAction);

        getEnabledCheckBox().setSelected(customPage.isEnabled());
        getPageMatcherTextField().setText(customPage.getPageMatcher());
        getCustomPagePageMatcherLocationsCombo()
                .setSelectedItem(customPage.getPageMatcherLocation());
        getRegexCheckBox().setSelected(customPage.isRegex());
        getCustomPageTypesCombo().setSelectedItem(customPage.getType());

        this.setConfirmButtonEnabled(true);
        this.pack();
    }
}
