package org.zaproxy.zap.extension.ascan;

import java.util.Date;
import java.util.Locale;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.HostProcess;
import org.parosproxy.paros.core.scanner.Plugin;
import org.parosproxy.paros.core.scanner.PluginStats;

public class ScanProgressItem {

    public static final int STATUS_PENDING = 0x01;
    public static final int STATUS_RUNNING = 0x02;
    public static final int STATUS_COMPLETED = 0x03;

    private HostProcess hProcess;
    private Plugin plugin;
    private int status;
    private ScanProgressActionIcon progressAction;
    private final PluginStats pluginStats;

    public ScanProgressItem(HostProcess hProcess, Plugin plugin, int status) {
        this.hProcess = hProcess;
        this.plugin = plugin;
        this.pluginStats = hProcess.getPluginStats(plugin.getId());
        this.status = status;
        this.progressAction = new ScanProgressActionIcon(this);
    }

    public String getNameLabel() {
        return pluginStats.getPluginName();
    }

    @Deprecated
    public String getAttackStrenghtLabel() {
        return getAttackStrengthLabel();
    }

    public String getAttackStrengthLabel() {
        return Constant.messages.getString(
                "ascan.policy.level." + plugin.getAttackStrength().name().toLowerCase(Locale.ROOT));
    }

    public String getStatusLabel() {
        switch (status) {
            case STATUS_COMPLETED:
                return Constant.messages.getString("ascan.progress.label.completed");

            case STATUS_RUNNING:
                return Constant.messages.getString("ascan.progress.label.running");

            case STATUS_PENDING:
                return Constant.messages.getString("ascan.progress.label.pending");
        }

        return "";
    }

    public long getElapsedTime() {
        if ((status == STATUS_PENDING) || (plugin.getTimeStarted() == null)) {
            return -1;
        }

        Date end = (plugin.getTimeFinished() == null) ? new Date() : plugin.getTimeFinished();
        return (end.getTime() - plugin.getTimeStarted().getTime());
    }

    public int getProgressPercentage() {

        if (isRunning()) {
            int progress =
                    (hProcess.getTestCurrentCount(plugin) * 100) / hProcess.getTestTotalCount();

            return progress >= 100 ? 99 : progress;
        } else if (isCompleted() || isSkipped()) {
            return 100;

        } else {
            return 0;
        }
    }

    ScanProgressActionIcon getProgressAction() {
        return progressAction;
    }

    public boolean isRunning() {
        return (status == STATUS_RUNNING);
    }

    boolean isPending() {
        return (status == STATUS_PENDING);
    }

    public boolean isCompleted() {
        return (status == STATUS_COMPLETED);
    }

    public boolean isSkipped() {
        return pluginStats.isSkipped();
    }

    public String getSkippedReason() {
        return pluginStats.getSkippedReason();
    }

    public void skip() {
        if (!isCompleted() && !isStopped()) {
            hProcess.pluginSkipped(
                    plugin,
                    Constant.messages.getString("ascan.progress.label.skipped.reason.user"));
        }
    }

    protected Plugin getPlugin() {
        return plugin;
    }

    public int getReqCount() {
        return pluginStats.getMessageCount();
    }

    int getAlertCount() {
        return pluginStats.getAlertCount();
    }

    @Override
    public String toString() {
        return Integer.toString(getProgressPercentage());
    }

    void refresh() {
        if (isCompleted()) {
            return;
        }

        if (hProcess.getCompleted().contains(plugin)) {
            status = STATUS_COMPLETED;
        } else if (hProcess.getRunning().contains(plugin)) {
            status = STATUS_RUNNING;
        }
    }

    boolean isStopped() {
        return hProcess.isStop();
    }
}
