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

@Deprecated
@SuppressWarnings("serial")
public class ProxyDialog extends AbstractDialog {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(ProxyDialog.class);

    private JPanel jPanel = null;
    private OptionsConnectionPanel connPanel = null;
    private OptionsParam options = null;
    private JButton btnOK = null;

    public ProxyDialog() {
        super();
        initialize();
    }

    public ProxyDialog(Frame owner, boolean modal) {
        super(owner, modal);
        initialize();
    }

    private void initialize() {
        this.setContentPane(getJPanel());
        this.pack();
        if (Model.getSingleton().getOptionsParam().getViewParam().getWmUiHandlingOption() == 0) {
            this.setSize(406, 193);
        }

        getConnPanel().passwordFocus();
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

            jPanel.add(getConnPanel(), gridBagConstraints5);

            jPanel.add(getBtnOK(), gridBagConstraints6);
        }
        return jPanel;
    }

    private OptionsConnectionPanel getConnPanel() {
        if (connPanel == null) {
            connPanel = new OptionsConnectionPanel(true);
            connPanel.setProxyDialog(this);
        }
        return connPanel;
    }

    public void init(OptionsParam options) {
        this.options = options;
        this.getConnPanel().initParam(options);
    }

    public void saveAndClose() {
        try {
            connPanel.saveParam(options);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        ProxyDialog.this.dispose();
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
