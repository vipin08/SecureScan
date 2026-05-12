package org.zaproxy.zap.utils;

import java.awt.Color;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.text.DefaultCaret;

public class ZapLabel extends JTextArea {

    private static final long serialVersionUID = 1L;

    public ZapLabel() {
        setDefaults();
    }

    public ZapLabel(String text) {
        super(text);
        setDefaults();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        setDefaults();
    }

    private void setDefaults() {
        this.setEditable(false);
        this.setCursor(null);
        this.setBorder(null);
        this.setBackground(
                new Color(
                        UIManager.getLookAndFeel()
                                .getDefaults()
                                .getColor("Label.background")
                                .getRGB()));
        this.setForeground(
                new Color(
                        UIManager.getLookAndFeel()
                                .getDefaults()
                                .getColor("Label.foreground")
                                .getRGB()));

        ((DefaultCaret) getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
    }
}
