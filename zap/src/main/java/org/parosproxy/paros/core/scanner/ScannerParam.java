package org.parosproxy.paros.core.scanner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.configuration.ConversionException;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.common.AbstractParam;
import org.zaproxy.zap.ZAP;
import org.zaproxy.zap.extension.api.ZapApiIgnore;

public class ScannerParam extends AbstractParam {

    private static final String ACTIVE_SCAN_BASE_KEY = "scanner";

    private static final String HOST_PER_SCAN = ACTIVE_SCAN_BASE_KEY + ".hostPerScan";
    private static final String THREAD_PER_HOST = ACTIVE_SCAN_BASE_KEY + ".threadPerHost";

    private static final String DELAY_IN_MS = ACTIVE_SCAN_BASE_KEY + ".delayInMs";
    private static final String INJECT_PLUGIN_ID_IN_HEADER = ACTIVE_SCAN_BASE_KEY + ".pluginHeader";
    private static final String HANDLE_ANTI_CSRF_TOKENS = ACTIVE_SCAN_BASE_KEY + ".antiCSRF";
    static final String EXCLUDE_ANTI_CSRF_TOKENS = ACTIVE_SCAN_BASE_KEY + ".excludeAntiCsrfTokens";
    private static final String PROMPT_IN_ATTACK_MODE = ACTIVE_SCAN_BASE_KEY + ".attackPrompt";
    private static final String RESCAN_IN_ATTACK_MODE = ACTIVE_SCAN_BASE_KEY + ".attackRescan";
    private static final String PROMPT_TO_CLEAR_FINISHED = ACTIVE_SCAN_BASE_KEY + ".clearFinished";
    private static final String MAX_RESULTS_LIST = ACTIVE_SCAN_BASE_KEY + ".maxResults";
    private static final String MAX_SCANS_IN_UI = ACTIVE_SCAN_BASE_KEY + ".maxScansInUI";
    private static final String SHOW_ADV_DIALOG = ACTIVE_SCAN_BASE_KEY + ".advDialog";
    private static final String DEFAULT_POLICY = ACTIVE_SCAN_BASE_KEY + ".defaultPolicy";
    private static final String ATTACK_POLICY = ACTIVE_SCAN_BASE_KEY + ".attackPolicy";
    private static final String ALLOW_ATTACK_ON_START = ACTIVE_SCAN_BASE_KEY + ".attackOnStart";
    private static final String MAX_CHART_TIME_IN_MINS = ACTIVE_SCAN_BASE_KEY + ".chartTimeInMins";

    private static final String MAX_RULE_DURATION_IN_MINS =
            ACTIVE_SCAN_BASE_KEY + ".maxRuleDurationInMins";
    private static final String MAX_SCAN_DURATION_IN_MINS =
            ACTIVE_SCAN_BASE_KEY + ".maxScanDurationInMins";

    private static final String EXCLUDED_PARAMS_KEY = ACTIVE_SCAN_BASE_KEY + ".excludedParameters";
    private static final String EXCLUDED_PARAM_NAME = "name";
    private static final String EXCLUDED_PARAM_TYPE = "type";
    private static final String EXCLUDED_PARAM_URL = "url";

    private static final String TARGET_INJECTABLE = ACTIVE_SCAN_BASE_KEY + ".injectable";
    private static final String TARGET_ENABLED_RPC = ACTIVE_SCAN_BASE_KEY + ".enabledRPC";

    private static final String SCAN_HEADERS_ALL_REQUESTS =
            ACTIVE_SCAN_BASE_KEY + ".scanHeadersAllRequests";

    private static final String SCAN_ADD_QUERY_PARAM = ACTIVE_SCAN_BASE_KEY + ".addQueryParam";

    static final String SCAN_NULL_JSON_VALUES = ACTIVE_SCAN_BASE_KEY + ".scanNullJsonValues";

    static final String ENCODE_COOKIE_VALUES = ACTIVE_SCAN_BASE_KEY + ".encodeCookieValues";

    private static final String MAX_ALERTS_PER_RULE = ACTIVE_SCAN_BASE_KEY + ".maxAlertsPerRule";

    private static final String PERSIST_TEMPORARY_MESSAGES =
            ACTIVE_SCAN_BASE_KEY + ".persistTemporaryMessages";

    public static final int TARGET_QUERYSTRING = 1;
    public static final int TARGET_POSTDATA = 1 << 1;
    public static final int TARGET_COOKIE = 1 << 2;
    public static final int TARGET_HTTPHEADERS = 1 << 3;
    public static final int TARGET_URLPATH = 1 << 4;
    public static final int TARGET_PLAINBODY = 1 << 5;

    public static final int RPC_MULTIPART = 1;
    public static final int RPC_XML = 1 << 1;
    public static final int RPC_JSON = 1 << 2;
    public static final int RPC_GWT = 1 << 3;
    public static final int RPC_ODATA = 1 << 4;
    public static final int RPC_DWR = 1 << 5;
    public static final int RPC_CUSTOM = 1 << 7;
    public static final int RPC_USERDEF = 1 << 8;

    public static final int TARGET_INJECTABLE_DEFAULT =
            TARGET_QUERYSTRING | TARGET_POSTDATA | TARGET_PLAINBODY;
    public static final int TARGET_ENABLED_RPC_DEFAULT =
            RPC_MULTIPART | RPC_XML | RPC_JSON | RPC_GWT | RPC_ODATA | RPC_DWR | RPC_CUSTOM;
    private static final int DEFAULT_MAX_CHART_TIME_IN_MINS = 10;

    private int hostPerScan = 2;
    private int threadPerHost;
    private int delayInMs = 0;
    private int maxResultsToList = 1000;
    private int maxScansInUI = 5;
    private boolean injectPluginIdInHeader = false;
    private boolean handleAntiCSRFTokens = true;
    private boolean excludeAntiCsrfTokens = true;
    private boolean promptInAttackMode = true;
    private boolean rescanInAttackMode = true;
    private boolean promptToClearFinishedScans = true;
    private boolean showAdvancedDialog = false;
    private boolean allowAttackOnStart = false;
    private String defaultPolicy;
    private String attackPolicy;
    private int maxChartTimeInMins = DEFAULT_MAX_CHART_TIME_IN_MINS;
    private int maxRuleDurationInMins = 0;
    private int maxScanDurationInMins = 0;

    private int targetParamsInjectable = TARGET_INJECTABLE_DEFAULT;
    private int targetParamsEnabledRPC = TARGET_ENABLED_RPC_DEFAULT;

    private boolean scanHeadersAllRequests;

    private boolean addQueryParam;

    private boolean scanNullJsonValues;

    private boolean encodeCookieValues;

    private int maxAlertsPerRule;

    private final List<ScannerParamFilter> excludedParams = new ArrayList<>();
    private final Map<Integer, List<ScannerParamFilter>> excludedParamsMap = new HashMap<>();

    private static final Logger LOGGER = LogManager.getLogger(ScannerParam.class);

    private boolean persistTemporaryMessages;

    public ScannerParam() {}

    @Override
    protected void parse() {
        migrateOldOptions();

        this.threadPerHost = Math.max(1, getInt(THREAD_PER_HOST, Constant.getDefaultThreadCount()));

        this.hostPerScan = Math.max(1, getInt(HOST_PER_SCAN, 2));

        this.delayInMs = getInt(DELAY_IN_MS, 0);

        this.maxResultsToList = getInt(MAX_RESULTS_LIST, 1000);

        this.maxRuleDurationInMins = getInt(MAX_RULE_DURATION_IN_MINS, 0);

        this.maxScanDurationInMins = getInt(MAX_SCAN_DURATION_IN_MINS, 0);

        this.maxScansInUI = getInt(MAX_SCANS_IN_UI, 5);

        this.injectPluginIdInHeader = getBoolean(INJECT_PLUGIN_ID_IN_HEADER, false);

        this.handleAntiCSRFTokens = getBoolean(HANDLE_ANTI_CSRF_TOKENS, true);
        excludeAntiCsrfTokens = getBoolean(EXCLUDE_ANTI_CSRF_TOKENS, true);

        this.promptInAttackMode = getBoolean(PROMPT_IN_ATTACK_MODE, true);

        this.rescanInAttackMode = getBoolean(RESCAN_IN_ATTACK_MODE, true);

        this.promptToClearFinishedScans = getBoolean(PROMPT_TO_CLEAR_FINISHED, true);

        this.showAdvancedDialog = getBoolean(SHOW_ADV_DIALOG, false);

        this.defaultPolicy = getString(DEFAULT_POLICY, null);

        this.attackPolicy = getString(ATTACK_POLICY, null);

        this.targetParamsInjectable = getInt(TARGET_INJECTABLE, TARGET_INJECTABLE_DEFAULT);

        this.targetParamsEnabledRPC = getInt(TARGET_ENABLED_RPC, TARGET_ENABLED_RPC_DEFAULT);

        this.allowAttackOnStart = getBoolean(ALLOW_ATTACK_ON_START, false);

        this.maxChartTimeInMins = getInt(MAX_CHART_TIME_IN_MINS, DEFAULT_MAX_CHART_TIME_IN_MINS);

        this.scanHeadersAllRequests = getBoolean(SCAN_HEADERS_ALL_REQUESTS, false);

        this.addQueryParam = getBoolean(SCAN_ADD_QUERY_PARAM, false);

        this.scanNullJsonValues = getBoolean(SCAN_NULL_JSON_VALUES, false);

        this.encodeCookieValues = getBoolean(ENCODE_COOKIE_VALUES, false);

        try {
            List<HierarchicalConfiguration> fields =
                    ((HierarchicalConfiguration) getConfig()).configurationsAt(EXCLUDED_PARAMS_KEY);

            this.excludedParams.clear();
            this.excludedParamsMap.clear();
            List<String> tempParamNames = new ArrayList<>(fields.size());

            for (HierarchicalConfiguration sub : fields) {
                String name = sub.getString(EXCLUDED_PARAM_NAME, "");
                if (!name.isEmpty() && !tempParamNames.contains(name)) {
                    tempParamNames.add(name);

                    addScannerParamFilter(
                            name,
                            sub.getInt(EXCLUDED_PARAM_TYPE, NameValuePair.TYPE_UNDEFINED),
                            sub.getString(EXCLUDED_PARAM_URL));
                }
            }

        } catch (ConversionException e) {
            LOGGER.error("Error while loading the excluded parameter list: {}", e.getMessage(), e);
        }

        if (this.excludedParams.isEmpty()) {

            addScannerParamFilter("(?i)ASP.NET_SessionId", NameValuePair.TYPE_UNDEFINED, "*");
            addScannerParamFilter("(?i)ASPSESSIONID.*", NameValuePair.TYPE_UNDEFINED, "*");
            addScannerParamFilter("(?i)PHPSESSID", NameValuePair.TYPE_UNDEFINED, "*");
            addScannerParamFilter("(?i)SITESERVER", NameValuePair.TYPE_UNDEFINED, "*");
            addScannerParamFilter("(?i)sessid", NameValuePair.TYPE_UNDEFINED, "*");
            addScannerParamFilter("__VIEWSTATE", NameValuePair.TYPE_POST_DATA, "*");
            addScannerParamFilter("__EVENTVALIDATION", NameValuePair.TYPE_POST_DATA, "*");
            addScannerParamFilter("__EVENTTARGET", NameValuePair.TYPE_POST_DATA, "*");
            addScannerParamFilter("__EVENTARGUMENT", NameValuePair.TYPE_POST_DATA, "*");
            addScannerParamFilter("javax.faces.ViewState", NameValuePair.TYPE_POST_DATA, "*");
            addScannerParamFilter("(?i)jsessionid", NameValuePair.TYPE_UNDEFINED, "*");
            addScannerParamFilter("cfid", NameValuePair.TYPE_COOKIE, "*");
            addScannerParamFilter("cftoken", NameValuePair.TYPE_COOKIE, "*");
        }

        maxAlertsPerRule = Math.max(0, getInt(MAX_ALERTS_PER_RULE, 0));

        persistTemporaryMessages =
                getBoolean(
                        PERSIST_TEMPORARY_MESSAGES,
                        ZAP.getProcessType() == ZAP.ProcessType.desktop);
    }

    private void migrateOldOptions() {
        String oldKey = "scanner.antiCSFR";
        if (getConfig().containsKey(oldKey)) {
            getConfig().setProperty(HANDLE_ANTI_CSRF_TOKENS, getConfig().getProperty(oldKey));
            getConfig().clearProperty(oldKey);
        }

        oldKey = "scanner.deleteOnShutdown";
        if (getConfig().containsKey(oldKey)) {
            getConfig().clearProperty(oldKey);
        }
    }

    private void addScannerParamFilter(String paramName, int paramType, String url) {
        ScannerParamFilter filter = new ScannerParamFilter();
        filter.setParamName(paramName);
        filter.setType(paramType);
        filter.setWildcardedUrl(url);

        List<ScannerParamFilter> subList = excludedParamsMap.get(filter.getType());
        if (subList == null) {
            subList = new ArrayList<>();
            excludedParamsMap.put(filter.getType(), subList);
        }

        excludedParams.add(filter);
        subList.add(filter);
    }

    @ZapApiIgnore
    public List<ScannerParamFilter> getExcludedParamList() {
        return excludedParams;
    }

    public List<ScannerParamFilter> getExcludedParamList(int paramType) {
        return excludedParamsMap.get(paramType);
    }

    public void setExcludedParamList(List<ScannerParamFilter> filters) {

        ((HierarchicalConfiguration) getConfig()).clearTree(EXCLUDED_PARAMS_KEY);
        this.excludedParams.clear();
        this.excludedParamsMap.clear();

        for (int i = 0, size = filters.size(); i < size; ++i) {
            String elementBaseKey = EXCLUDED_PARAMS_KEY + "(" + i + ").";
            ScannerParamFilter filter = filters.get(i);

            getConfig().setProperty(elementBaseKey + EXCLUDED_PARAM_NAME, filter.getParamName());
            getConfig().setProperty(elementBaseKey + EXCLUDED_PARAM_TYPE, filter.getType());
            getConfig().setProperty(elementBaseKey + EXCLUDED_PARAM_URL, filter.getWildcardedUrl());

            addScannerParamFilter(
                    filter.getParamName(), filter.getType(), filter.getWildcardedUrl());
        }
    }

    public int getThreadPerHost() {
        return threadPerHost;
    }

    public void setThreadPerHost(int threadPerHost) {
        this.threadPerHost = Math.max(1, threadPerHost);
        getConfig().setProperty(THREAD_PER_HOST, Integer.toString(this.threadPerHost));
    }

    public int getHostPerScan() {
        return hostPerScan;
    }

    public void setHostPerScan(int hostPerScan) {
        this.hostPerScan = Math.max(1, hostPerScan);
        getConfig().setProperty(HOST_PER_SCAN, Integer.toString(this.hostPerScan));
    }

    public int getMaxResultsToList() {
        return maxResultsToList;
    }

    public void setMaxResultsToList(int maxResultsToList) {
        this.maxResultsToList = maxResultsToList;
        getConfig().setProperty(MAX_RESULTS_LIST, Integer.toString(this.maxResultsToList));
    }

    public int getMaxRuleDurationInMins() {
        return maxRuleDurationInMins;
    }

    public void setMaxRuleDurationInMins(int maxRuleDurationInMins) {
        this.maxRuleDurationInMins = maxRuleDurationInMins;
        getConfig()
                .setProperty(
                        MAX_RULE_DURATION_IN_MINS, Integer.toString(this.maxRuleDurationInMins));
    }

    public int getMaxScanDurationInMins() {
        return maxScanDurationInMins;
    }

    public void setMaxScanDurationInMins(int maxScanDurationInMins) {
        this.maxScanDurationInMins = maxScanDurationInMins;
        getConfig()
                .setProperty(
                        MAX_SCAN_DURATION_IN_MINS, Integer.toString(this.maxScanDurationInMins));
    }

    public int getMaxAlertsPerRule() {
        return maxAlertsPerRule;
    }

    public void setMaxAlertsPerRule(int maxAlertsPerRule) {
        this.maxAlertsPerRule = Math.max(0, maxAlertsPerRule);

        getConfig().setProperty(MAX_ALERTS_PER_RULE, this.maxAlertsPerRule);
    }

    @Deprecated(since = "2.13.0", forRemoval = true)
    public void setDelayInMs(int delayInMs) {
        this.delayInMs = delayInMs;
        getConfig().setProperty(DELAY_IN_MS, Integer.toString(this.delayInMs));
    }

    @Deprecated(since = "2.13.0", forRemoval = true)
    public int getDelayInMs() {
        return delayInMs;
    }

    public boolean isInjectPluginIdInHeader() {
        return injectPluginIdInHeader;
    }

    public void setInjectPluginIdInHeader(boolean injectPluginIdInHeader) {
        this.injectPluginIdInHeader = injectPluginIdInHeader;
        getConfig().setProperty(INJECT_PLUGIN_ID_IN_HEADER, injectPluginIdInHeader);
    }

    public boolean getHandleAntiCSRFTokens() {
        return handleAntiCSRFTokens;
    }

    public void setHandleAntiCSRFTokens(boolean handleAntiCSRFTokens) {
        this.handleAntiCSRFTokens = handleAntiCSRFTokens;
        getConfig().setProperty(HANDLE_ANTI_CSRF_TOKENS, handleAntiCSRFTokens);
    }

    public boolean isExcludeAntiCsrfTokens() {
        return excludeAntiCsrfTokens;
    }

    public void setExcludeAntiCsrfTokens(boolean excludeAntiCsrfTokens) {
        this.excludeAntiCsrfTokens = excludeAntiCsrfTokens;
        getConfig().setProperty(EXCLUDE_ANTI_CSRF_TOKENS, excludeAntiCsrfTokens);
    }

    public boolean isRescanInAttackMode() {
        return rescanInAttackMode;
    }

    public void setRescanInAttackMode(boolean rescanInAttackMode) {
        this.rescanInAttackMode = rescanInAttackMode;
        getConfig().setProperty(RESCAN_IN_ATTACK_MODE, rescanInAttackMode);
    }

    public boolean isPromptInAttackMode() {
        return promptInAttackMode;
    }

    public void setPromptInAttackMode(boolean promptInAttackMode) {
        this.promptInAttackMode = promptInAttackMode;
        getConfig().setProperty(PROMPT_IN_ATTACK_MODE, promptInAttackMode);
    }

    public int getTargetParamsInjectable() {
        return targetParamsInjectable;
    }

    public void setTargetParamsInjectable(int targetParamsInjectable) {
        this.targetParamsInjectable = targetParamsInjectable;
        getConfig().setProperty(TARGET_INJECTABLE, this.targetParamsInjectable);
    }

    public int getTargetParamsEnabledRPC() {
        return targetParamsEnabledRPC;
    }

    public void setTargetParamsEnabledRPC(int targetParamsEnabledRPC) {
        this.targetParamsEnabledRPC = targetParamsEnabledRPC;
        getConfig().setProperty(TARGET_ENABLED_RPC, this.targetParamsEnabledRPC);
    }

    public boolean isPromptToClearFinishedScans() {
        return promptToClearFinishedScans;
    }

    public void setPromptToClearFinishedScans(boolean promptToClearFinishedScans) {
        this.promptToClearFinishedScans = promptToClearFinishedScans;
        getConfig().setProperty(PROMPT_TO_CLEAR_FINISHED, this.promptToClearFinishedScans);
    }

    public int getMaxScansInUI() {
        return maxScansInUI;
    }

    public void setMaxScansInUI(int maxScansInUI) {
        this.maxScansInUI = maxScansInUI;
        getConfig().setProperty(MAX_SCANS_IN_UI, this.maxScansInUI);
    }

    public boolean isShowAdvancedDialog() {
        return showAdvancedDialog;
    }

    public void setShowAdvancedDialog(boolean showAdvancedDialog) {
        this.showAdvancedDialog = showAdvancedDialog;
        getConfig().setProperty(SHOW_ADV_DIALOG, this.showAdvancedDialog);
    }

    public String getDefaultPolicy() {
        return defaultPolicy;
    }

    public String getAttackPolicy() {
        return attackPolicy;
    }

    public void setDefaultPolicy(String defaultPolicy) {
        this.defaultPolicy = defaultPolicy;
        getConfig().setProperty(DEFAULT_POLICY, this.defaultPolicy);
    }

    public void setAttackPolicy(String attackPolicy) {
        this.attackPolicy = attackPolicy;
        getConfig().setProperty(ATTACK_POLICY, this.attackPolicy);
    }

    public boolean isAllowAttackOnStart() {
        return allowAttackOnStart;
    }

    public void setAllowAttackOnStart(boolean allowAttackOnStart) {
        this.allowAttackOnStart = allowAttackOnStart;
        getConfig().setProperty(ALLOW_ATTACK_ON_START, this.allowAttackOnStart);
    }

    public int getMaxChartTimeInMins() {
        return maxChartTimeInMins;
    }

    public void setMaxChartTimeInMins(int maxChartTimeInMins) {
        this.maxChartTimeInMins = maxChartTimeInMins;
        getConfig().setProperty(MAX_CHART_TIME_IN_MINS, this.maxChartTimeInMins);
    }

    public boolean isScanHeadersAllRequests() {
        return scanHeadersAllRequests;
    }

    public void setScanHeadersAllRequests(boolean scanAllRequests) {
        if (scanAllRequests == scanHeadersAllRequests) {
            return;
        }

        this.scanHeadersAllRequests = scanAllRequests;
        getConfig().setProperty(SCAN_HEADERS_ALL_REQUESTS, this.scanHeadersAllRequests);
    }

    public boolean isAddQueryParam() {
        return addQueryParam;
    }

    public void setAddQueryParam(boolean addQueryParam) {
        this.addQueryParam = addQueryParam;
        getConfig().setProperty(SCAN_ADD_QUERY_PARAM, this.addQueryParam);
    }

    public boolean isScanNullJsonValues() {
        return scanNullJsonValues;
    }

    public void setScanNullJsonValues(boolean scan) {
        this.scanNullJsonValues = scan;
        getConfig().setProperty(SCAN_NULL_JSON_VALUES, this.scanNullJsonValues);
    }

    public boolean isEncodeCookieValues() {
        return encodeCookieValues;
    }

    public void setEncodeCookieValues(boolean encodeCookieValues) {
        this.encodeCookieValues = encodeCookieValues;
    }

    public boolean isPersistTemporaryMessages() {
        return persistTemporaryMessages;
    }

    public void setPersistTemporaryMessages(boolean value) {
        if (persistTemporaryMessages == value) {
            return;
        }

        this.persistTemporaryMessages = value;
        getConfig().setProperty(PERSIST_TEMPORARY_MESSAGES, this.persistTemporaryMessages);
    }
}
