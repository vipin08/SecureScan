package org.zaproxy.zap.extension.alert;

import org.parosproxy.paros.common.AbstractParam;

public class AlertParam extends AbstractParam {

    private static final String PARAM_BASE_KEY = "alert";

    private static final String PARAM_MERGE_RELATED_ISSUES = PARAM_BASE_KEY + ".mergeissues";

    private static final String PARAM_MAXIMUM_INSTANCES = PARAM_BASE_KEY + ".maxInstances";

    private static final String PARAM_OVERRIDES_FILENAME = PARAM_BASE_KEY + ".overridesFilename";

    private static final String PARAM_SYSTEMIC_LIMIT = PARAM_BASE_KEY + ".systemicLimit";

    private static final int DEFAULT_MAXIMUM_INSTANCES = 20;

    private static final int DEFAULT_SYSTEMIC_LIMIT = 5;

    private int maximumInstances = DEFAULT_MAXIMUM_INSTANCES;

    private int systemicLimit = DEFAULT_SYSTEMIC_LIMIT;

    private boolean mergeRelatedIssues = true;

    private String overridesFilename;

    @Override
    protected void parse() {
        maximumInstances = getInt(PARAM_MAXIMUM_INSTANCES, DEFAULT_MAXIMUM_INSTANCES);
        systemicLimit = getInt(PARAM_SYSTEMIC_LIMIT, DEFAULT_SYSTEMIC_LIMIT);
        mergeRelatedIssues = getBoolean(PARAM_MERGE_RELATED_ISSUES, true);
        overridesFilename = getString(PARAM_OVERRIDES_FILENAME, "");
    }

    public void setMaximumInstances(int maximumInstances) {
        int newValue = maximumInstances < 0 ? 0 : maximumInstances;

        if (this.maximumInstances != newValue) {
            this.maximumInstances = newValue;

            getConfig().setProperty(PARAM_MAXIMUM_INSTANCES, this.maximumInstances);
        }
    }

    public int getMaximumInstances() {
        return maximumInstances;
    }

    public int getSystemicLimit() {
        return systemicLimit;
    }

    public void setSystemicLimit(int systemicLimit) {
        int newValue = Math.max(0, systemicLimit);

        if (this.systemicLimit != newValue) {
            this.systemicLimit = newValue;

            getConfig().setProperty(PARAM_SYSTEMIC_LIMIT, this.systemicLimit);
        }
    }

    public boolean isMergeRelatedIssues() {
        return mergeRelatedIssues;
    }

    public void setMergeRelatedIssues(boolean mergeRelatedIssues) {
        if (this.mergeRelatedIssues != mergeRelatedIssues) {
            this.mergeRelatedIssues = mergeRelatedIssues;
            getConfig().setProperty(PARAM_MERGE_RELATED_ISSUES, mergeRelatedIssues);
        }
    }

    public String getOverridesFilename() {
        return overridesFilename;
    }

    public void setOverridesFilename(String overridesFilename) {
        this.overridesFilename = overridesFilename;
        getConfig().setProperty(PARAM_OVERRIDES_FILENAME, overridesFilename);
    }
}
