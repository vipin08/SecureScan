package org.zaproxy.zap.extension.ascan;

import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.FileConfiguration;
import org.apache.commons.lang3.EnumUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Plugin;
import org.parosproxy.paros.core.scanner.Plugin.AlertThreshold;
import org.parosproxy.paros.core.scanner.Plugin.AttackStrength;
import org.parosproxy.paros.core.scanner.PluginFactory;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

public class ScanPolicy {

    private static final Logger LOGGER = LogManager.getLogger(ScanPolicy.class);

    private String name;
    private String statsId;
    private boolean readOnly;
    private boolean locked;
    private PluginFactory pluginFactory = new PluginFactory();
    private AlertThreshold defaultThreshold;
    private AttackStrength defaultStrength;
    private ZapXmlConfiguration conf;

    public ScanPolicy() {
        conf = new ZapXmlConfiguration();
        name = conf.getString("policy", "");
        pluginFactory.loadAllPlugin(conf);
        setDefaultThreshold(AlertThreshold.MEDIUM);
        setDefaultStrength(AttackStrength.MEDIUM);
    }

    public ScanPolicy(ZapXmlConfiguration conf) throws ConfigurationException {
        this.conf = conf;
        name = conf.getString("policy", "");
        statsId = conf.getString("statsId", null);
        readOnly = conf.getBoolean("readonly", false);
        locked = conf.getBoolean("locked", false);
        if (statsId == null
                && name.equals(Constant.messages.getString("ascan.policymgr.default.name"))) {
            statsId = "default";
        }
        pluginFactory.setLocked(locked);
        pluginFactory.loadAllPlugin(conf);

        setDefaultThreshold(getAlertThresholdFromConfig());
        setDefaultStrength(getAttackStrengthFromConfig());
    }

    public ScanPolicy(FileConfiguration conf) throws ConfigurationException {
        pluginFactory.loadAllPlugin(conf);
        this.conf = new ZapXmlConfiguration();
        name = "";
        setDefaultThreshold(AlertThreshold.MEDIUM);
        setDefaultStrength(AttackStrength.MEDIUM);
    }

    public ScanPolicy clonePolicy() throws ConfigurationException {
        return new ScanPolicy((ZapXmlConfiguration) this.conf.clone());
    }

    public void cloneInto(ScanPolicy policy) {
        policy.pluginFactory.loadFrom(this.pluginFactory);
        policy.defaultStrength = this.getDefaultStrength();
        policy.defaultThreshold = this.getDefaultThreshold();
        policy.statsId = this.statsId;
        policy.readOnly = this.readOnly;
        policy.locked = this.locked;
    }

    public void saveTo(Configuration conf) throws ConfigurationException {
        conf.setProperty("policy", getName());
        conf.setProperty("locked", isLocked());
        conf.setProperty("scanner.level", getDefaultThreshold().name());
        conf.setProperty("scanner.strength", getDefaultStrength().name());
        getPluginFactory().saveTo(conf);
    }

    public String getName() {
        return name;
    }

    public PluginFactory getPluginFactory() {
        return pluginFactory;
    }

    public AlertThreshold getDefaultThreshold() {
        return defaultThreshold;
    }

    public AttackStrength getDefaultStrength() {
        return defaultStrength;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDefaultThreshold(AlertThreshold defaultThreshold) {
        if (defaultThreshold == AlertThreshold.DEFAULT) {
            throw new IllegalArgumentException(
                    "Default threshold must be one of OFF, LOW, MEDIUM, or HIGH.");
        }
        this.defaultThreshold = defaultThreshold;
        for (Plugin plugin : pluginFactory.getAllPlugin()) {
            plugin.setDefaultAlertThreshold(defaultThreshold);
        }
    }

    public void setDefaultStrength(AttackStrength defaultStrength) {
        if (defaultStrength == AttackStrength.DEFAULT) {
            throw new IllegalArgumentException(
                    "Default strength must be one of LOW, MEDIUM, HIGH, or INSANE.");
        }
        this.defaultStrength = defaultStrength;
        for (Plugin plugin : pluginFactory.getAllPlugin()) {
            plugin.setDefaultAttackStrength(defaultStrength);
        }
    }

    public void save() throws ConfigurationException {
        this.conf.save();
    }

    private AlertThreshold getAlertThresholdFromConfig() {
        String alertThreshold = conf.getString("scanner.level", "");
        if (alertThreshold.isEmpty()
                || !EnumUtils.isValidEnum(AlertThreshold.class, alertThreshold)
                || AlertThreshold.DEFAULT.name().equals(alertThreshold)) {
            LOGGER.warn(
                    "Found illegal value {} for alert threshold, using MEDIUM instead.",
                    alertThreshold);
            return AlertThreshold.MEDIUM;
        }
        return AlertThreshold.valueOf(alertThreshold);
    }

    private AttackStrength getAttackStrengthFromConfig() {
        String attackStrength = conf.getString("scanner.strength", "");
        if (attackStrength.isEmpty()
                || !EnumUtils.isValidEnum(AttackStrength.class, attackStrength)
                || AttackStrength.DEFAULT.name().equals(attackStrength)) {
            LOGGER.warn(
                    "Found illegal value {} for attack strength, using MEDIUM instead.",
                    attackStrength);
            return AttackStrength.MEDIUM;
        }
        return AttackStrength.valueOf(attackStrength);
    }

    public String getStatsId() {
        return statsId;
    }

    public boolean isReadOnly() {
        return readOnly;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
        pluginFactory.setLocked(locked);
    }
}
