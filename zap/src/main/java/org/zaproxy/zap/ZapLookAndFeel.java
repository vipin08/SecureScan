package org.zaproxy.zap;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.LookAndFeel;
import javax.swing.UIDefaults;
import javax.swing.plaf.ComponentUI;

class ZapLookAndFeel extends LookAndFeel {

    private final ZapUiDefaults defaults = new ZapUiDefaults();

    @Override
    public String getName() {
        return "ZAP Look and Feel";
    }

    @Override
    public String getID() {
        return "ZAP";
    }

    @Override
    public String getDescription() {
        return "";
    }

    @Override
    public boolean isNativeLookAndFeel() {
        return false;
    }

    @Override
    public boolean isSupportedLookAndFeel() {
        return true;
    }

    @Override
    public UIDefaults getDefaults() {
        return defaults;
    }

    private static class ZapUiDefaults extends UIDefaults {

        private static final long serialVersionUID = 1L;

        @Override
        public ComponentUI getUI(JComponent target) {
            if (target instanceof JLabel) {
                target.putClientProperty("html.disable", Boolean.TRUE);
            }
            return null;
        }
    }
}
