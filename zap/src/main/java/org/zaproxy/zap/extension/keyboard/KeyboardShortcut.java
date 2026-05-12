package org.zaproxy.zap.extension.keyboard;

import javax.swing.KeyStroke;

public class KeyboardShortcut {

    private String name;
    private String identifier;
    private KeyStroke keyStroke;
    private boolean changed = false;

    public KeyboardShortcut() {}

    public KeyboardShortcut(String identifier, String name, KeyStroke keyStroke) {
        this.identifier = identifier;
        this.name = name;
        this.keyStroke = keyStroke;
    }

    public String getName() {
        return this.name;
    }

    public String getIdentifier() {
        return this.identifier;
    }

    public KeyStroke getKeyStroke() {
        return keyStroke;
    }

    public String getKeyStrokeKeyCodeString() {
        if (this.keyStroke == null) {
            return "";
        }
        return KeyboardMapping.keyString(this.keyStroke.getKeyCode());
    }

    public String getKeyStrokeModifiersString() {
        if (this.keyStroke == null) {
            return "";
        }
        return KeyboardMapping.modifiersString(this.keyStroke.getModifiers());
    }

    public String getKeyStrokeString() {
        if (this.keyStroke == null) {
            return "";
        }
        return getKeyStrokeModifiersString() + " " + getKeyStrokeKeyCodeString();
    }

    public void setKeyStroke(KeyStroke keyStroke) {
        this.keyStroke = keyStroke;
        this.changed = true;
    }

    public boolean isChanged() {
        return changed;
    }
}
