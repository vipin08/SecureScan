package org.zaproxy.zap.utils;

import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicHTML;

public class ZapHtmlLabel extends JLabel {

    private static final long serialVersionUID = 1L;

    public ZapHtmlLabel() {
        setDefaults();
    }

    public ZapHtmlLabel(String text) {
        super(text);
        setDefaults();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        setDefaults();
        BasicHTML.updateRenderer(this, getText());
    }

    private void setDefaults() {
        putClientProperty("html.disable", null);
    }
}
