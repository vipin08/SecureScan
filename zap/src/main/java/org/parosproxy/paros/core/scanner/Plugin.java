package org.parosproxy.paros.core.scanner;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.apache.commons.configuration.Configuration;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.control.AddOn;
import org.zaproxy.zap.extension.alert.ExampleAlertProvider;
import org.zaproxy.zap.model.Tech;
import org.zaproxy.zap.model.TechSet;

public interface Plugin extends Runnable, ExampleAlertProvider {

    public enum AlertThreshold {

        OFF,

        DEFAULT,
        LOW,
        MEDIUM,
        HIGH
    }

    public enum AttackStrength {

        DEFAULT,
        LOW,
        MEDIUM,
        HIGH,
        INSANE
    }

    int getId();

    String getName();

    String getCodeName();

    String getDescription();

    int getRisk();

    void init(HttpMessage msg, HostProcess parent);

    void scan();

    String[] getDependency();

    void setEnabled(boolean enabled);

    boolean isEnabled();

    int getCategory();

    String getSolution();

    String getReference();

    default Map<String, String> getAlertTags() {
        return Collections.emptyMap();
    }

    void notifyPluginCompleted(HostProcess parent);

    boolean isVisible();

    void setConfig(Configuration config);

    Configuration getConfig();

    void saveTo(Configuration conf);

    void loadFrom(Configuration conf);

    void cloneInto(Plugin plugin);

    void createParamIfNotExist();

    boolean isDepreciated();

    @Deprecated(since = "2.13.0", forRemoval = true)
    default int getDelayInMs() {
        return 0;
    }

    @Deprecated(since = "2.13.0", forRemoval = true)
    default void setDelayInMs(int delay) {}

    AlertThreshold getAlertThreshold(boolean incDefault);

    AlertThreshold getAlertThreshold();

    void setAlertThreshold(AlertThreshold level);

    void setDefaultAlertThreshold(AlertThreshold level);

    AlertThreshold[] getAlertThresholdsSupported();

    AttackStrength getAttackStrength(boolean incDefault);

    AttackStrength getAttackStrength();

    void setAttackStrength(AttackStrength level);

    void setDefaultAttackStrength(AttackStrength strength);

    AttackStrength[] getAttackStrengthsSupported();

    void setTechSet(TechSet ts);

    boolean inScope(Tech tech);

    boolean targets(TechSet technologies);

    void setTimeStarted();

    Date getTimeStarted();

    void setTimeFinished();

    Date getTimeFinished();

    int getCweId();

    int getWascId();

    AddOn.Status getStatus();

    @Override
    default List<Alert> getExampleAlerts() {
        return null;
    }

    String getDisplayName();
}
