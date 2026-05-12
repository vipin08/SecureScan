package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.I18N;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class ScannerParamUnitTest {

    private ScannerParam param;
    private ZapXmlConfiguration configuration;

    @BeforeAll
    static void beforeAll() {
        Constant.messages = mock(I18N.class);
    }

    @AfterAll
    static void afterAll() {
        Constant.messages = null;
    }

    @BeforeEach
    void setUp() {
        param = new ScannerParam();
        configuration = new ZapXmlConfiguration();
        param.load(configuration);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10})
    void shouldLoadThreadPerHostFromConfig(int threadPerHost) {

        configuration.setProperty("scanner.threadPerHost", threadPerHost);

        param.load(configuration);

        assertThat(param.getThreadPerHost(), is(equalTo(threadPerHost)));
    }

    @Test
    void shouldDefaultThreadPerHost() {

        param.load(configuration);

        assertThat(param.getThreadPerHost(), is(equalTo(Constant.getDefaultThreadCount())));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void shouldUseOneIfLoadingInvalidThreadPerHostFromConfig(int threadPerHost) {

        configuration.setProperty("scanner.threadPerHost", threadPerHost);

        param.load(configuration);

        assertThat(param.getThreadPerHost(), is(equalTo(1)));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10})
    void shouldSetThreadPerHost(int threadPerHost) {

        param.setThreadPerHost(threadPerHost);

        assertThat(param.getThreadPerHost(), is(equalTo(threadPerHost)));
        assertThat(
                configuration.getProperty("scanner.threadPerHost"),
                is(equalTo(String.valueOf(threadPerHost))));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void shouldUseOneIfSettingInvalidNumberOfThreadPerHost(int threadPerHost) {

        param.setThreadPerHost(threadPerHost);

        assertThat(param.getThreadPerHost(), is(equalTo(1)));
        assertThat(configuration.getProperty("scanner.threadPerHost"), is(equalTo("1")));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10})
    void shouldLoadHostPerScanFromConfig(int hostPerScan) {

        configuration.setProperty("scanner.hostPerScan", hostPerScan);

        param.load(configuration);

        assertThat(param.getHostPerScan(), is(equalTo(hostPerScan)));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void shouldUseOneIfLoadingInvalidHostPerScanFromConfig(int hostPerScan) {

        configuration.setProperty("scanner.hostPerScan", hostPerScan);

        param.load(configuration);

        assertThat(param.getHostPerScan(), is(equalTo(1)));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10})
    void shouldSetHostPerScan(int hostPerScan) {

        param.setHostPerScan(hostPerScan);

        assertThat(param.getHostPerScan(), is(equalTo(hostPerScan)));
        assertThat(
                configuration.getProperty("scanner.hostPerScan"),
                is(equalTo(String.valueOf(hostPerScan))));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void shouldUseOneIfSettingInvalidNumberOfHostPerScan(int hostPerScan) {

        param.setHostPerScan(hostPerScan);

        assertThat(param.getHostPerScan(), is(equalTo(1)));
        assertThat(configuration.getProperty("scanner.hostPerScan"), is(equalTo("1")));
    }

    @Test
    void shouldHaveScanJsonNullValuesDisabledByDefault() {

        boolean scanNullJsonValues = param.isScanNullJsonValues();

        assertThat(scanNullJsonValues, is(equalTo(false)));
    }

    @Test
    void shouldHaveScanJsonNullValuesDisabledIfConfigurationNotBoolean() {

        configuration.setProperty(ScannerParam.SCAN_NULL_JSON_VALUES, "NotBoolean");
        param.load(configuration);

        boolean scanNullJsonValues = param.isScanNullJsonValues();

        assertThat(scanNullJsonValues, is(equalTo(false)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldHaveScanJsonNullValuesAsSetInConfiguration(boolean value) {

        configuration.setProperty(ScannerParam.SCAN_NULL_JSON_VALUES, value);
        param.load(configuration);

        boolean scanNullJsonValues = param.isScanNullJsonValues();

        assertThat(scanNullJsonValues, is(equalTo(value)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldSetScanJsonNullValuesToConfiguration(boolean value) {

        param.setScanNullJsonValues(value);

        assertThat(
                configuration.getBoolean(ScannerParam.SCAN_NULL_JSON_VALUES), is(equalTo(value)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 10})
    void shouldLoadMaxAlertsPerRuleFromConfig(int maxAlertsPerRule) {

        configuration.setProperty("scanner.maxAlertsPerRule", maxAlertsPerRule);

        param.load(configuration);

        assertThat(param.getMaxAlertsPerRule(), is(equalTo(maxAlertsPerRule)));
    }

    @ParameterizedTest
    @ValueSource(ints = {-2, -1})
    void shouldUseZeroIfLoadingInvalidMaxAlertsPerRuleFromConfig(int maxAlertsPerRule) {

        configuration.setProperty("scanner.maxAlertsPerRule", maxAlertsPerRule);

        param.load(configuration);

        assertThat(param.getMaxAlertsPerRule(), is(equalTo(0)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 10})
    void shouldSetMaxAlertsPerRule(int maxAlertsPerRule) {

        param.setMaxAlertsPerRule(maxAlertsPerRule);

        assertThat(param.getMaxAlertsPerRule(), is(equalTo(maxAlertsPerRule)));
        assertThat(
                configuration.getProperty("scanner.maxAlertsPerRule"),
                is(equalTo(maxAlertsPerRule)));
    }

    @ParameterizedTest
    @ValueSource(ints = {-2, -1})
    void shouldUseZeroIfSettingInvalidNumberOfMaxAlertsPerRule(int maxAlertsPerRule) {

        param.setMaxAlertsPerRule(maxAlertsPerRule);

        assertThat(param.getMaxAlertsPerRule(), is(equalTo(0)));
        assertThat(configuration.getProperty("scanner.maxAlertsPerRule"), is(equalTo(0)));
    }

    @Test
    void shouldMigrateOldOptions() {

        configuration.setProperty("scanner.deleteOnShutdown", true);
        configuration.setProperty("scanner.antiCSRF", true);

        param.load(configuration);

        assertThat(configuration.getProperty("scanner.antiCSRF"), is(equalTo(true)));
        assertThat(param.getHandleAntiCSRFTokens(), is(equalTo(true)));
        assertNull(configuration.getProperty("scanner.antiCSFR"));
        assertNull(configuration.getProperty("scanner.deleteOnShutdown"));
    }

    @Test
    void shouldHaveExcludeAntiCsrfTokensEnabledByDefault() {

        boolean exclude = param.isExcludeAntiCsrfTokens();

        assertThat(exclude, is(equalTo(true)));
    }

    @Test
    void shouldHaveExcludeAntiCsrfTokensEnabledIfConfigurationNotBoolean() {

        configuration.setProperty(ScannerParam.EXCLUDE_ANTI_CSRF_TOKENS, "NotBoolean");
        param.load(configuration);

        boolean exclude = param.isExcludeAntiCsrfTokens();

        assertThat(exclude, is(equalTo(true)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldHaveExcludeAntiCsrfTokensAsSetInConfiguration(boolean value) {

        configuration.setProperty(ScannerParam.EXCLUDE_ANTI_CSRF_TOKENS, value);
        param.load(configuration);

        boolean exclude = param.isExcludeAntiCsrfTokens();

        assertThat(exclude, is(equalTo(value)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldSetExcludeAntiCsrfTokensToConfiguration(boolean value) {

        param.setExcludeAntiCsrfTokens(value);

        assertThat(
                configuration.getBoolean(ScannerParam.EXCLUDE_ANTI_CSRF_TOKENS),
                is(equalTo(value)));
    }
}
