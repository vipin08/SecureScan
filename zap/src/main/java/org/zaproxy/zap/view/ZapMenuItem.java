package org.zaproxy.zap.view;

import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import org.parosproxy.paros.Constant;

public class ZapMenuItem extends JMenuItem {

    private static final long serialVersionUID = 1L;

    private String identifier;
    private KeyStroke defaultAccelerator;

    public ZapMenuItem(String i18nKey, KeyStroke defaultAccelerator) {
        this(i18nKey, Constant.messages.getString(i18nKey), defaultAccelerator);

        this.setMnemonic(Constant.messages.getChar(i18nKey + ".mnemonic"));
    }

    public ZapMenuItem(String identifier, String text, KeyStroke defaultAccelerator) {
        super(text);
        this.identifier = identifier;
        this.defaultAccelerator = defaultAccelerator;

        if (defaultAccelerator != null) {

            this.setAccelerator(defaultAccelerator);
        }
    }

    public ZapMenuItem(String i18nKey) {
        this(i18nKey, null);
    }

    public String getIdentifier() {
        return this.identifier;
    }

    @Deprecated
    public String getIdenfifier() {
        return this.identifier;
    }

    public void resetAccelerator() {
        this.setAccelerator(this.defaultAccelerator);
    }

    public KeyStroke getDefaultAccelerator() {
        return defaultAccelerator;
    }
}
