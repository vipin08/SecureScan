package org.zaproxy.zap.extension.search;

import org.parosproxy.paros.common.AbstractParam;

public class SearchParam extends AbstractParam {

    private static final String PARAM_BASE_KEY = "search";

    private static final String PARAM_MAXIMUM_RESULTS_GUI = PARAM_BASE_KEY + ".maxResultsGUI";

    private static final int DEFAULT_MAXIMUM_RESULTS_GUI = 5000;

    private int maximumSearchResultsGUI = DEFAULT_MAXIMUM_RESULTS_GUI;

    @Override
    protected void parse() {
        maximumSearchResultsGUI = getInt(PARAM_MAXIMUM_RESULTS_GUI, DEFAULT_MAXIMUM_RESULTS_GUI);
    }

    public void setMaximumSearchResultsGUI(int maximumSearchResultsGUI) {
        if (this.maximumSearchResultsGUI != maximumSearchResultsGUI) {
            this.maximumSearchResultsGUI = maximumSearchResultsGUI;

            getConfig().setProperty(PARAM_MAXIMUM_RESULTS_GUI, maximumSearchResultsGUI);
        }
    }

    public int getMaximumSearchResultsGUI() {
        return maximumSearchResultsGUI;
    }
}
