package org.zaproxy.zap.view;

import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.HeadlessException;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JPanel;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.AbstractDialog;

public class AboutDialog extends AbstractDialog {

    private static final long serialVersionUID = 1L;

    public AboutDialog() {
        this(null, false);
    }

    public AboutDialog(Frame owner, boolean modal) {
        super(owner, modal);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbcPanel = new GridBagConstraints();
        GridBagConstraints gbcButtons = new GridBagConstraints();

        gbcPanel.gridx = 0;
        gbcPanel.gridy = 0;
        gbcPanel.insets = new Insets(0, 0, 0, 0);
        gbcPanel.fill = GridBagConstraints.BOTH;
        gbcPanel.anchor = GridBagConstraints.NORTHWEST;
        gbcPanel.weightx = 1.0D;
        gbcPanel.weighty = 1.0D;
        gbcPanel.ipady = 50;
        gbcPanel.gridwidth = 2;

        gbcButtons.gridx = 1;
        gbcButtons.gridy = 1;
        gbcButtons.insets = new Insets(2, 2, 2, 2);
        gbcButtons.anchor = GridBagConstraints.SOUTHEAST;

        mainPanel.add(new AboutPanel(), gbcPanel);

        JButton btnOk = new JButton();
        btnOk.setText(Constant.messages.getString("all.button.ok"));
        btnOk.addActionListener(e -> dispose());

        mainPanel.add(btnOk, gbcButtons);

        this.setTitle(Constant.PROGRAM_NAME_CX);
        this.setContentPane(mainPanel);
        this.pack();
    }
}
