package org.parosproxy.paros.core.proxy;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.zaproxy.zap.utils.ZapPortNumberSpinner;

@Deprecated
class ProxyPortRetryPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private final ZapPortNumberSpinner spinnerProxyPort;

    public ProxyPortRetryPanel(String message, int newPort) {
        super(new GridBagLayout(), true);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.ipadx = 0;
        gbc.ipady = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(2, 2, 2, 2);

        JLabel prompt = new JLabel(message);
        this.add(prompt, gbc);
        spinnerProxyPort = new ZapPortNumberSpinner(newPort);
        gbc.gridx = 1;
        this.add(spinnerProxyPort, gbc);
    }

    public int getProxyPort() {
        return spinnerProxyPort.getValue();
    }
}
