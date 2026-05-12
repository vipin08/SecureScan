package org.parosproxy.paros.core.scanner;

import org.zaproxy.zap.utils.Stats;

public class PluginStats {

    private final String pluginName;
    private final int pluginId;
    private long startTime;
    private long totalTime;
    private int messageCount;
    private int alertCount;
    private int progress;
    private boolean skipped;
    private String skippedReason;

    PluginStats(Plugin plugin) {
        this.pluginName = plugin.getDisplayName();
        this.pluginId = plugin.getId();
    }

    public String getPluginName() {
        return pluginName;
    }

    public boolean isSkipped() {
        return skipped;
    }

    void skip() {
        this.skipped = true;
        Stats.incCounter(Scanner.ASCAN_RULE_PREFIX + this.pluginId + Scanner.SKIPPED_POSTFIX);
    }

    void setSkippedReason(String reason) {
        this.skippedReason = reason;
    }

    public String getSkippedReason() {
        return skippedReason;
    }

    void start() {
        startTime = System.currentTimeMillis();
        Stats.incCounter(Scanner.ASCAN_RULE_PREFIX + this.pluginId + Scanner.STARTED_POSTFIX);
    }

    void stopped() {
        totalTime = System.currentTimeMillis() - startTime;
        Stats.incCounter(
                Scanner.ASCAN_RULE_PREFIX + this.pluginId + Scanner.TIME_POSTFIX, totalTime);
    }

    public long getStartTime() {
        return startTime;
    }

    public long getTotalTime() {
        if (totalTime == 0 && startTime > 0) {
            return System.currentTimeMillis() - startTime;
        }
        return totalTime;
    }

    public int getMessageCount() {
        return messageCount;
    }

    void incMessageCount() {
        messageCount++;
        Stats.incCounter(Scanner.ASCAN_URLS_STATS);
        Stats.incCounter(Scanner.ASCAN_RULE_PREFIX + this.pluginId + Scanner.URLS_POSTFIX);
    }

    public int getAlertCount() {
        return alertCount;
    }

    void incAlertCount() {
        alertCount++;
        Stats.incCounter(Scanner.ASCAN_RULE_PREFIX + this.pluginId + Scanner.ALERTS_POSTFIX);
    }

    public int getProgress() {
        return progress;
    }

    void incProgress() {
        this.progress++;
    }

    void setProgress(int progress) {
        this.progress = progress;
    }
}
