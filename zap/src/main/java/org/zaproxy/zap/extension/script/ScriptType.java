package org.zaproxy.zap.extension.script;

import java.util.HashSet;
import java.util.Set;
import javax.swing.ImageIcon;

public class ScriptType {

    public static final String CAPABILITY_APPEND = "append";

    private final String name;
    private final String i18nKey;
    private final ImageIcon icon;
    private final boolean isEnableable;

    private final boolean enabledByDefault;

    private final Set<String> capabilitiesSet = new HashSet<>();

    public ScriptType(String name, String i18nKey, ImageIcon icon, boolean isEnableable) {
        this(name, i18nKey, icon, isEnableable, false);
    }

    public ScriptType(
            String name,
            String i18nKey,
            ImageIcon icon,
            boolean enableable,
            boolean enabledByDefault) {
        this(name, i18nKey, icon, enableable, enabledByDefault, null);
    }

    public ScriptType(
            String name,
            String i18nKey,
            ImageIcon icon,
            boolean isEnableable,
            String[] capabilities) {
        this(name, i18nKey, icon, isEnableable, false, capabilities);
    }

    public ScriptType(
            String name,
            String i18nKey,
            ImageIcon icon,
            boolean enableable,
            boolean enabledByDefault,
            String[] capabilities) {
        super();
        this.name = name;
        this.i18nKey = i18nKey;
        this.icon = icon;
        this.isEnableable = enableable;
        this.enabledByDefault = isEnableable ? enabledByDefault : false;
        if (capabilities != null) {
            for (String capability : capabilities) {
                this.capabilitiesSet.add(capability);
            }
        }
    }

    public String getName() {
        return name;
    }

    public String getI18nKey() {
        return i18nKey;
    }

    public ImageIcon getIcon() {
        return icon;
    }

    public boolean isEnableable() {
        return isEnableable;
    }

    public boolean isEnabledByDefault() {
        return enabledByDefault;
    }

    public void addCapability(String capability) {
        this.capabilitiesSet.add(capability);
    }

    public boolean hasCapability(String capability) {
        return this.capabilitiesSet.contains(capability);
    }
}
