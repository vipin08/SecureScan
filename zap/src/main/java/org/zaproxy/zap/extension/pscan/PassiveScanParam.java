package org.zaproxy.zap.extension.pscan;

import java.util.ArrayList;
import java.util.List;
import org.apache.commons.configuration.ConversionException;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.common.AbstractParam;
import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.extension.api.ZapApiIgnore;

@SuppressWarnings("removal")
@Deprecated(forRemoval = true, since = "2.16.0")
public class PassiveScanParam extends AbstractParam {

    private static final Logger LOGGER = LogManager.getLogger(PassiveScanParam.class);

    static final String PASSIVE_SCANS_BASE_KEY = "pscans";
    private static final String ALL_AUTO_TAG_SCANNERS_KEY =
            PASSIVE_SCANS_BASE_KEY + ".autoTagScanners.scanner";

    private static final String AUTO_TAG_SCANNER_NAME_KEY = "name";
    private static final String AUTO_TAG_SCANNER_TYPE_KEY = "type";
    private static final String AUTO_TAG_SCANNER_CONFIG_KEY = "config";
    private static final String AUTO_TAG_SCANNER_REQ_URL_REGEX_KEY = "reqUrlRegex";
    private static final String AUTO_TAG_SCANNER_REQ_HEAD_REGEX_KEY = "reqHeadRegex";
    private static final String AUTO_TAG_SCANNER_RES_HEAD_REGEX_KEY = "resHeadRegex";
    private static final String AUTO_TAG_SCANNER_RES_BODY_REGEX_KEY = "resBodyRegex";
    private static final String AUTO_TAG_SCANNER_ENABLED_KEY = "enabled";

    private static final String CONFIRM_REMOVE_AUTO_TAG_SCANNER_KEY =
            PASSIVE_SCANS_BASE_KEY + ".confirmRemoveAutoTagScanner";

    private static final String SCAN_ONLY_IN_SCOPE_KEY =
            PASSIVE_SCANS_BASE_KEY + ".scanOnlyInScope";
    private static final String SCAN_FUZZER_MESSAGES_KEY =
            PASSIVE_SCANS_BASE_KEY + ".scanFuzzerMessages";
    private static final String PASSIVE_SCAN_THREADS = PASSIVE_SCANS_BASE_KEY + ".threads";
    private static final String MAX_ALERTS_PER_RULE = PASSIVE_SCANS_BASE_KEY + ".maxAlertsPerRule";
    private static final String MAX_BODY_SIZE_IN_BYTES =
            PASSIVE_SCANS_BASE_KEY + ".maxBodySizeInBytes";

    @Deprecated public static final int PASSIVE_SCAN_DEFAULT_THREADS = 4;

    private List<org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner> autoTagScanners =
            new ArrayList<>(0);

    private boolean confirmRemoveAutoTagScanner = true;

    private boolean scanOnlyInScope;

    private boolean scanFuzzerMessages;

    private int maxAlertsPerRule;

    private int maxBodySizeInBytesToScan;

    private int passiveScanThreads;

    public PassiveScanParam() {}

    @Override
    protected void parse() {
        try {
            List<HierarchicalConfiguration> fields =
                    ((HierarchicalConfiguration) getConfig())
                            .configurationsAt(ALL_AUTO_TAG_SCANNERS_KEY);
            this.autoTagScanners = new ArrayList<>(fields.size());
            List<String> tempListNames = new ArrayList<>(fields.size());
            for (HierarchicalConfiguration sub : fields) {
                String name = sub.getString(AUTO_TAG_SCANNER_NAME_KEY, "");
                if (!"".equals(name) && !tempListNames.contains(name)) {
                    tempListNames.add(name);

                    org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner app =
                            new org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner(
                                    sub.getString(AUTO_TAG_SCANNER_NAME_KEY),
                                    getEnum(
                                            AUTO_TAG_SCANNER_TYPE_KEY,
                                            org.zaproxy.zap.extension.pscan.scanner
                                                    .RegexAutoTagScanner.TYPE
                                                    .TAG),
                                    sub.getString(AUTO_TAG_SCANNER_CONFIG_KEY),
                                    sub.getString(AUTO_TAG_SCANNER_REQ_URL_REGEX_KEY),
                                    sub.getString(AUTO_TAG_SCANNER_REQ_HEAD_REGEX_KEY),
                                    sub.getString(AUTO_TAG_SCANNER_RES_HEAD_REGEX_KEY),
                                    sub.getString(AUTO_TAG_SCANNER_RES_BODY_REGEX_KEY),
                                    sub.getBoolean(AUTO_TAG_SCANNER_ENABLED_KEY, true));

                    autoTagScanners.add(app);
                }
            }
        } catch (ConversionException e) {
            LOGGER.error("Error while loading the auto tag scanners: {}", e.getMessage(), e);
        }

        this.confirmRemoveAutoTagScanner = getBoolean(CONFIRM_REMOVE_AUTO_TAG_SCANNER_KEY, true);
        this.scanOnlyInScope = getBoolean(SCAN_ONLY_IN_SCOPE_KEY, false);
        this.scanFuzzerMessages = getBoolean(SCAN_FUZZER_MESSAGES_KEY, false);
        setFuzzerOptin(this.scanFuzzerMessages);

        this.passiveScanThreads =
                this.getInt(PASSIVE_SCAN_THREADS, Constant.getDefaultThreadCount() / 2);
        if (this.passiveScanThreads <= 0) {

            this.passiveScanThreads = Constant.getDefaultThreadCount() / 2;
        }
        this.maxAlertsPerRule = this.getInt(MAX_ALERTS_PER_RULE, 0);
        this.maxBodySizeInBytesToScan = this.getInt(MAX_BODY_SIZE_IN_BYTES, 0);
    }

    public void setAutoTagScanners(
            List<org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner> scanners) {
        this.autoTagScanners = scanners;

        ((HierarchicalConfiguration) getConfig()).clearTree(ALL_AUTO_TAG_SCANNERS_KEY);

        for (int i = 0, size = scanners.size(); i < size; ++i) {
            String elementBaseKey = ALL_AUTO_TAG_SCANNERS_KEY + "(" + i + ").";
            org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner scanner = scanners.get(i);

            getConfig().setProperty(elementBaseKey + AUTO_TAG_SCANNER_NAME_KEY, scanner.getName());
            getConfig()
                    .setProperty(
                            elementBaseKey + AUTO_TAG_SCANNER_TYPE_KEY,
                            scanner.getType().toString());
            getConfig()
                    .setProperty(elementBaseKey + AUTO_TAG_SCANNER_CONFIG_KEY, scanner.getConf());
            getConfig()
                    .setProperty(
                            elementBaseKey + AUTO_TAG_SCANNER_REQ_URL_REGEX_KEY,
                            scanner.getRequestUrlRegex());
            getConfig()
                    .setProperty(
                            elementBaseKey + AUTO_TAG_SCANNER_REQ_HEAD_REGEX_KEY,
                            scanner.getRequestHeaderRegex());
            getConfig()
                    .setProperty(
                            elementBaseKey + AUTO_TAG_SCANNER_RES_HEAD_REGEX_KEY,
                            scanner.getResponseHeaderRegex());
            getConfig()
                    .setProperty(
                            elementBaseKey + AUTO_TAG_SCANNER_RES_BODY_REGEX_KEY,
                            scanner.getResponseBodyRegex());
            getConfig()
                    .setProperty(
                            elementBaseKey + AUTO_TAG_SCANNER_ENABLED_KEY, scanner.isEnabled());
        }
    }

    public List<org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner> getAutoTagScanners() {
        return autoTagScanners;
    }

    @ZapApiIgnore
    public boolean isConfirmRemoveAutoTagScanner() {
        return this.confirmRemoveAutoTagScanner;
    }

    @ZapApiIgnore
    public void setConfirmRemoveAutoTagScanner(boolean confirmRemove) {
        this.confirmRemoveAutoTagScanner = confirmRemove;
        getConfig().setProperty(CONFIRM_REMOVE_AUTO_TAG_SCANNER_KEY, confirmRemoveAutoTagScanner);
    }

    public void setScanOnlyInScope(boolean scanOnlyInScope) {
        this.scanOnlyInScope = scanOnlyInScope;
        getConfig().setProperty(SCAN_ONLY_IN_SCOPE_KEY, scanOnlyInScope);
    }

    public boolean isScanOnlyInScope() {
        return scanOnlyInScope;
    }

    public void setScanFuzzerMessages(boolean scanFuzzerMessages) {
        this.scanFuzzerMessages = scanFuzzerMessages;
        getConfig().setProperty(SCAN_FUZZER_MESSAGES_KEY, scanFuzzerMessages);
        setFuzzerOptin(scanFuzzerMessages);
    }

    private void setFuzzerOptin(boolean shouldOptin) {
        if (shouldOptin) {
            PassiveScanTaskHelper.addApplicableHistoryType(HistoryReference.TYPE_FUZZER);
            PassiveScanTaskHelper.addApplicableHistoryType(HistoryReference.TYPE_FUZZER_TEMPORARY);
        } else {
            PassiveScanTaskHelper.removeApplicableHistoryType(HistoryReference.TYPE_FUZZER);
            PassiveScanTaskHelper.removeApplicableHistoryType(
                    HistoryReference.TYPE_FUZZER_TEMPORARY);
        }
    }

    public boolean isScanFuzzerMessages() {
        return scanFuzzerMessages;
    }

    public int getMaxAlertsPerRule() {
        return maxAlertsPerRule;
    }

    public void setMaxAlertsPerRule(int maxAlertsPerRule) {
        this.maxAlertsPerRule = maxAlertsPerRule;
        getConfig().setProperty(MAX_ALERTS_PER_RULE, maxAlertsPerRule);
    }

    public int getMaxBodySizeInBytesToScan() {
        return maxBodySizeInBytesToScan;
    }

    public void setMaxBodySizeInBytesToScan(int maxBodySizeInBytesToScan) {
        this.maxBodySizeInBytesToScan = maxBodySizeInBytesToScan;
        getConfig().setProperty(MAX_BODY_SIZE_IN_BYTES, maxBodySizeInBytesToScan);
    }

    public int getPassiveScanThreads() {
        return passiveScanThreads;
    }

    public void setPassiveScanThreads(int passiveScanThreads) {
        if (passiveScanThreads > 0) {
            this.passiveScanThreads = passiveScanThreads;
            getConfig().setProperty(PASSIVE_SCAN_THREADS, passiveScanThreads);
        }
    }
}
