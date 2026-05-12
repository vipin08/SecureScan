package org.zaproxy.zap.utils;

import java.awt.event.KeyEvent;

public class FilteredZapTextField extends ZapTextField {

    private static final long serialVersionUID = 1L;

    private String validChars;

    public FilteredZapTextField(String validChars) {
        super();
        this.validChars = validChars;
    }

    @Override
    public void processKeyEvent(KeyEvent ev) {

        char c = ev.getKeyChar();

        if (Character.isISOControl(c)) {

        } else if (validChars.indexOf(c) < 0) {
            ev.consume();
            return;
        }
        super.processKeyEvent(ev);
    }
}
