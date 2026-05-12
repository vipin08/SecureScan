package org.zaproxy.zap.view;

import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.HeadlessException;
import javax.swing.JButton;
import javax.swing.JPanel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.AbstractDialog;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.OptionsParam;
import org.zaproxy.zap.extension.option.OptionsLocalePanel;

@SuppressWarnings("serial")
public class LocaleDialog extends AbstractDialog {

    private static final long serialVersionUID = 1L;
    private JPanel jPanel = null;
    private OptionsLocalePanel localePanel = null;
    private OptionsParam options = null;
    private JButton btnOK = null;
    private static final Logger LOGGER = LogManager.getLogger(LocaleDialog.class);

    public LocaleDialog() {
        super();
        initialize();
    }

    public LocaleDialog(Frame owner, boolean modal) throws HeadlessException {
        super(owner, modal);
        initialize();
    }

    private void initialize() {
        this.setContentPane(getJPanel());
        this.pack();
        if (Model.getSingleton().getOptionsParam().getViewParam().getWmUiHandlingOption() == 0) {
            this.setSize(406, 133);
        }
    }

    private JPanel getJPanel() {
        if (jPanel == null) {
            java.awt.GridBagConstraints gridBagConstraints6 = new GridBagConstraints();
            java.awt.GridBagConstraints gridBagConstraints5 = new GridBagConstraints();

            jPanel = new JPanel();
            jPanel.setLayout(new GridBagLayout());
            gridBagConstraints5.gridx = 0;
            gridBagConstraints5.gridy = 0;
            gridBagConstraints5.insets = new java.awt.Insets(0, 0, 0, 0);
            gridBagConstraints5.fill = java.awt.GridBagConstraints.BOTH;
            gridBagConstraints5.anchor = java.awt.GridBagConstraints.NORTHWEST;
            gridBagConstraints5.weightx = 1.0D;
            gridBagConstraints5.weighty = 1.0D;
            gridBagConstraints5.ipady = 2;
            gridBagConstraints5.gridwidth = 2;
            gridBagConstraints6.gridx = 1;
            gridBagConstraints6.gridy = 1;
            gridBagConstraints6.insets = new java.awt.Insets(2, 2, 2, 2);
            gridBagConstraints6.anchor = java.awt.GridBagConstraints.SOUTHEAST;
            jPanel.add(getViewPanel(), gridBagConstraints5);
            jPanel.add(getBtnOK(), gridBagConstraints6);
        }
        return jPanel;
    }

    private OptionsLocalePanel getViewPanel() {
        if (localePanel == null) {
            localePanel = new OptionsLocalePanel();
        }
        return localePanel;
    }

    public void init(OptionsParam options) {
        this.options = options;
        this.getViewPanel().initParam(options);
    }

    public void saveAndClose() {
        try {
            localePanel.saveParam(options);
        } catch (Exception e1) {
            LOGGER.error(e1.getMessage(), e1);
        }

        LocaleDialog.this.dispose();
    }

    private JButton getBtnOK() {
        if (btnOK == null) {
            btnOK = new JButton();
            btnOK.setText(Constant.messages.getString("all.button.ok"));
            btnOK.addActionListener(
                    new java.awt.event.ActionListener() {

                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            saveAndClose();
                        }
                    });
        }
        return btnOK;
    }
}
