package org.zaproxy.zap.view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import org.zaproxy.zap.utils.ZapSupportUtils;

public class ZapSupportPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private JTextArea supportDetailsTextArea = new JTextArea(20, 0);

    public ZapSupportPanel() {
        super(new GridBagLayout(), true);

        GridBagConstraints gbcSupportDetails = new GridBagConstraints();

        supportDetailsTextArea.setEditable(false);

        supportDetailsTextArea.setText(ZapSupportUtils.getAll(true));
        supportDetailsTextArea.setCaretPosition(0);

        gbcSupportDetails.gridx = 3;
        gbcSupportDetails.gridy = 0;
        gbcSupportDetails.ipadx = 0;
        gbcSupportDetails.ipady = 0;
        gbcSupportDetails.weightx = 1.0D;
        gbcSupportDetails.weighty = 1.0D;
        gbcSupportDetails.fill = GridBagConstraints.BOTH;
        gbcSupportDetails.anchor = GridBagConstraints.NORTHWEST;
        gbcSupportDetails.insets = new Insets(2, 2, 2, 2);

        this.add(new JScrollPane(supportDetailsTextArea), gbcSupportDetails);
    }

    public String getSupportInfo() {
        return supportDetailsTextArea.getText();
    }
}
