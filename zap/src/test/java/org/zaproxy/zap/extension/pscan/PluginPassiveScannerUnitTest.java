package org.zaproxy.zap.extension.pscan;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.commons.configuration.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.core.scanner.Plugin.AlertThreshold;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.control.AddOn;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class PluginPassiveScannerUnitTest {

    private PluginPassiveScanner scanner;

    @BeforeEach
    void setUp() throws Exception {
        scanner = new TestPluginPassiveScanner();
    }

    @Test
    void shouldHaveUndefinedPluginIdByDefault() {
        assertThat(scanner.getPluginId(), is(equalTo(-1)));
    }

    @Test
    void shouldHaveUnknownStatusByDefault() {
        assertThat(scanner.getStatus(), is(equalTo(AddOn.Status.unknown)));
    }

    @Test
    void shouldFailToSetNullStatus() {

        AddOn.Status status = null;

        assertThrows(IllegalArgumentException.class, () -> scanner.setStatus(status));
    }

    @Test
    void shouldSetValidStatus() {

        AddOn.Status status = AddOn.Status.beta;

        scanner.setStatus(status);

        assertThat(scanner.getStatus(), is(equalTo(status)));
    }

    @Test
    void shouldBeEnabledByDefault() {
        assertThat(scanner.isEnabled(), is(equalTo(true)));
    }

    @Test
    void shouldChangeEnabledState() {

        boolean enabled = true;

        scanner.setEnabled(enabled);

        assertThat(scanner.isEnabled(), is(equalTo(enabled)));
    }

    @Test
    void shouldHaveMediumAsDefaultAlertThreshold() {
        assertThat(scanner.getAlertThreshold(), is(equalTo(AlertThreshold.MEDIUM)));
    }

    @Test
    void shouldFailToSetNullAlertThreshold() {

        AlertThreshold alertThreshold = null;

        assertThrows(
                IllegalArgumentException.class, () -> scanner.setAlertThreshold(alertThreshold));
    }

    @Test
    void shouldSetValidAlertThreshold() {

        AlertThreshold alertThreshold = AlertThreshold.HIGH;

        scanner.setAlertThreshold(alertThreshold);

        assertThat(scanner.getAlertThreshold(), is(equalTo(alertThreshold)));
    }

    @Test
    void shouldFailToSetNullDefaultAlertThreshold() {

        AlertThreshold alertThreshold = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> scanner.setDefaultAlertThreshold(alertThreshold));
    }

    @Test
    void shouldFailToSetDefaultToDefaultAlertThreshold() {

        AlertThreshold alertThreshold = AlertThreshold.DEFAULT;

        assertThrows(
                IllegalArgumentException.class,
                () -> scanner.setDefaultAlertThreshold(alertThreshold));
    }

    @Test
    void shouldSetValidDefaultAlertThreshold() {

        scanner.setAlertThreshold(AlertThreshold.DEFAULT);
        AlertThreshold alertThreshold = AlertThreshold.HIGH;

        scanner.setDefaultAlertThreshold(alertThreshold);

        assertThat(scanner.getAlertThreshold(), is(equalTo(alertThreshold)));
    }

    @Test
    void shouldHaveNoConfigurationByDefault() {
        assertThat(scanner.getConfig(), is(nullValue()));
    }

    @Test
    void shouldFailToSetNullConfiguration() {

        Configuration configuration = null;

        assertThrows(IllegalArgumentException.class, () -> scanner.setConfig(configuration));
    }

    @Test
    void shouldNotChangeEnabledStateOrAlertThresholdIfConfigurationSetIsEmpty() {
        Configuration configuration = createEmptyConfiguration();

        scanner.setEnabled(false);
        scanner.setAlertThreshold(AlertThreshold.HIGH);

        scanner.setConfig(configuration);

        assertThat(scanner.isEnabled(), is(false));
        assertThat(scanner.getAlertThreshold(), is(equalTo(AlertThreshold.HIGH)));
    }

    @Test
    void
            shouldNotChangeEnabledStateOrAlertThresholdIfNoApplicableDataIsPresentInConfigurationSet() {
        Configuration configuration =
                createConfiguration(Integer.MIN_VALUE, Boolean.TRUE, AlertThreshold.LOW);

        scanner.setEnabled(false);
        scanner.setAlertThreshold(AlertThreshold.HIGH);

        scanner.setConfig(configuration);

        assertThat(scanner.isEnabled(), is(false));
        assertThat(scanner.getAlertThreshold(), is(equalTo(AlertThreshold.HIGH)));
    }

    @Test
    void shouldEnableByDefaultIfNotSpecifiedInConfigurationSet() {

        Configuration configuration =
                createConfiguration(TestPluginPassiveScanner.PLUGIN_ID, null, null);
        scanner.setEnabled(false);

        scanner.setConfig(configuration);

        assertThat(scanner.isEnabled(), is(true));
    }

    @Test
    void shouldDisableIfSpecifiedInConfigurationSet() {

        Configuration configuration =
                createConfiguration(TestPluginPassiveScanner.PLUGIN_ID, Boolean.FALSE, null);
        scanner.setEnabled(true);

        scanner.setConfig(configuration);

        assertThat(scanner.isEnabled(), is(false));
    }

    @Test
    void shouldUseDefaultAlertThresholdIfNotSpecifiedInConfigurationSet() {

        Configuration configuration =
                createConfiguration(TestPluginPassiveScanner.PLUGIN_ID, Boolean.TRUE, null);
        scanner.setDefaultAlertThreshold(AlertThreshold.HIGH);
        scanner.setAlertThreshold(AlertThreshold.LOW);

        scanner.setConfig(configuration);

        assertThat(scanner.getAlertThreshold(), is(equalTo(AlertThreshold.HIGH)));
    }

    @Test
    void shouldUseAlertThresholdSpecifiedInConfigurationSet() {

        Configuration configuration =
                createConfiguration(TestPluginPassiveScanner.PLUGIN_ID, null, AlertThreshold.HIGH);
        scanner.setAlertThreshold(AlertThreshold.LOW);

        scanner.setConfig(configuration);

        assertThat(scanner.getAlertThreshold(), is(equalTo(AlertThreshold.HIGH)));
    }

    @Test
    void shouldUseClassnameToReadConfigurationSet() {

        Configuration configuration =
                createConfiguration(
                        TestPluginPassiveScanner.class.getCanonicalName(),
                        Boolean.FALSE,
                        AlertThreshold.HIGH);
        scanner.setEnabled(true);
        scanner.setAlertThreshold(AlertThreshold.LOW);

        scanner.setConfig(configuration);

        assertThat(scanner.isEnabled(), is(false));
        assertThat(scanner.getAlertThreshold(), is(equalTo(AlertThreshold.HIGH)));
    }

    @Test
    void shouldReadConfigurationSetEvenIfThereAreMultipleUnrelatedEntries() {

        Configuration configuration = createEmptyConfiguration();
        addConfiguration(configuration, 0, 10, null, null);
        addConfiguration(configuration, 1, "TestClassName", Boolean.TRUE, AlertThreshold.HIGH);
        addConfiguration(
                configuration,
                2,
                TestPluginPassiveScanner.PLUGIN_ID,
                Boolean.FALSE,
                AlertThreshold.MEDIUM);
        addConfiguration(configuration, 3, 1011, null, AlertThreshold.LOW);
        addConfiguration(configuration, 4, "OtherTestClassName", Boolean.FALSE, AlertThreshold.OFF);
        scanner.setEnabled(true);
        scanner.setAlertThreshold(AlertThreshold.LOW);

        scanner.setConfig(configuration);

        assertThat(scanner.isEnabled(), is(false));
        assertThat(scanner.getAlertThreshold(), is(equalTo(AlertThreshold.MEDIUM)));
    }

    @Test
    void shouldFailToSaveByDefault() {

        assertThrows(IllegalStateException.class, () -> scanner.save());
    }

    @Test
    void shouldNotPersistEnabledStateOnSaveIfEnabled() {

        Configuration configuration = createEmptyConfiguration();
        scanner.setConfig(configuration);
        scanner.setEnabled(true);

        scanner.save();

        assertThat(configuration.containsKey("pscans.pscanner(0).enabled"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(0).id"), is(false));
    }

    @Test
    void shouldPersistEnabledStateOnSaveIfDisabled() {

        Configuration configuration = createEmptyConfiguration();
        scanner.setConfig(configuration);
        scanner.setEnabled(false);

        scanner.save();

        assertThat(configuration.containsKey("pscans.pscanner(0).enabled"), is(true));
        assertThat(configuration.getBoolean("pscans.pscanner(0).enabled"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(0).id"), is(true));
        assertThat(
                configuration.getInt("pscans.pscanner(0).id"),
                is(equalTo(TestPluginPassiveScanner.PLUGIN_ID)));
    }

    @Test
    void shouldNotPersistAlertThresholdOnSaveIfDefaultValue() {

        Configuration configuration = createEmptyConfiguration();
        scanner.setConfig(configuration);
        scanner.setAlertThreshold(AlertThreshold.MEDIUM);
        scanner.setEnabled(true);

        scanner.save();

        assertThat(configuration.containsKey("pscans.pscanner(0).alertthreshold"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(0).id"), is(false));
    }

    @Test
    void shouldPersistAlertThresholdOnSaveIfNotDefaultValue() {

        Configuration configuration = createEmptyConfiguration();
        scanner.setConfig(configuration);
        scanner.setAlertThreshold(AlertThreshold.HIGH);
        scanner.setEnabled(true);

        scanner.save();

        assertThat(configuration.containsKey("pscans.pscanner(0).alertthreshold"), is(true));
        assertThat(
                configuration.getString("pscans.pscanner(0).alertthreshold"),
                is(equalTo(AlertThreshold.HIGH.name())));
        assertThat(configuration.containsKey("pscans.pscanner(0).id"), is(true));
        assertThat(
                configuration.getInt("pscans.pscanner(0).id"),
                is(equalTo(TestPluginPassiveScanner.PLUGIN_ID)));
    }

    @Test
    void shouldRemoveExistingConfigDataOnSaveIfDefaultValues() {

        Configuration configuration =
                createConfiguration(
                        TestPluginPassiveScanner.PLUGIN_ID, Boolean.FALSE, AlertThreshold.HIGH);
        scanner.setConfig(configuration);
        scanner.setEnabled(true);
        scanner.setAlertThreshold(AlertThreshold.MEDIUM);

        scanner.save();

        assertThat(configuration.containsKey("pscans.pscanner(0).enabled"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(0).alertthreshold"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(0).id"), is(false));
    }

    @Test
    void shouldRemoveClassnameConfigEntryOnSave() {

        Configuration configuration =
                createConfiguration(
                        TestPluginPassiveScanner.class.getCanonicalName(),
                        Boolean.FALSE,
                        AlertThreshold.HIGH);
        scanner.setConfig(configuration);
        scanner.setEnabled(true);
        scanner.setAlertThreshold(AlertThreshold.MEDIUM);

        scanner.save();

        assertThat(configuration.containsKey("pscans.pscanner(0).classname"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(0).enabled"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(0).alertthreshold"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(0).id"), is(false));
    }

    @Test
    void shouldPersistConfigsOnSaveEvenIfThereAreMultipleUnrelatedEntries() {

        Configuration configuration = createEmptyConfiguration();
        addConfiguration(configuration, 0, 10, null, null);
        addConfiguration(configuration, 1, "TestClassName", Boolean.TRUE, AlertThreshold.HIGH);
        addConfiguration(
                configuration,
                2,
                TestPluginPassiveScanner.PLUGIN_ID,
                Boolean.FALSE,
                AlertThreshold.MEDIUM);
        addConfiguration(configuration, 3, 1011, null, AlertThreshold.LOW);
        scanner.setConfig(configuration);
        scanner.setEnabled(false);
        scanner.setAlertThreshold(AlertThreshold.LOW);

        scanner.save();

        assertThat(configuration.containsKey("pscans.pscanner(0).id"), is(true));
        assertThat(configuration.getInt("pscans.pscanner(0).id"), is(equalTo(10)));
        assertThat(configuration.containsKey("pscans.pscanner(0).enabled"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(0).alertthreshold"), is(false));

        assertThat(configuration.containsKey("pscans.pscanner(1).id"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(1).classname"), is(true));
        assertThat(
                configuration.getString("pscans.pscanner(1).classname"),
                is(equalTo("TestClassName")));
        assertThat(configuration.containsKey("pscans.pscanner(1).enabled"), is(true));
        assertThat(configuration.getBoolean("pscans.pscanner(1).enabled"), is(true));
        assertThat(configuration.containsKey("pscans.pscanner(1).alertthreshold"), is(true));
        assertThat(
                configuration.getString("pscans.pscanner(1).alertthreshold"),
                is(equalTo(AlertThreshold.HIGH.name())));

        assertThat(configuration.containsKey("pscans.pscanner(2).id"), is(true));
        assertThat(configuration.getInt("pscans.pscanner(2).id"), is(equalTo(1011)));
        assertThat(configuration.containsKey("pscans.pscanner(2).enabled"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(2).alertthreshold"), is(true));
        assertThat(
                configuration.getString("pscans.pscanner(2).alertthreshold"),
                is(equalTo(AlertThreshold.LOW.name())));

        assertThat(configuration.containsKey("pscans.pscanner(3).id"), is(true));
        assertThat(
                configuration.getInt("pscans.pscanner(3).id"),
                is(equalTo(TestPluginPassiveScanner.PLUGIN_ID)));
        assertThat(configuration.containsKey("pscans.pscanner(3).enabled"), is(true));
        assertThat(configuration.getBoolean("pscans.pscanner(3).enabled"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(3).alertthreshold"), is(true));
        assertThat(
                configuration.getString("pscans.pscanner(3).alertthreshold"),
                is(equalTo(AlertThreshold.LOW.name())));

        assertThat(configuration.containsKey("pscans.pscanner(4).enabled"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(4).alertthreshold"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(5).id"), is(false));
    }

    @Test
    void
            shouldRemoveExistingConfigDataOnSaveIfDefaultValuesEvenIfThereAreMultipleUnrelatedEntries() {

        Configuration configuration = createEmptyConfiguration();
        addConfiguration(configuration, 0, 10, null, null);
        addConfiguration(configuration, 1, "TestClassName", Boolean.TRUE, AlertThreshold.HIGH);
        addConfiguration(
                configuration,
                2,
                TestPluginPassiveScanner.PLUGIN_ID,
                Boolean.FALSE,
                AlertThreshold.MEDIUM);
        addConfiguration(configuration, 3, 1011, null, AlertThreshold.LOW);
        scanner.setConfig(configuration);
        scanner.setEnabled(true);
        scanner.setAlertThreshold(AlertThreshold.MEDIUM);

        scanner.save();

        assertThat(configuration.containsKey("pscans.pscanner(0).id"), is(true));
        assertThat(configuration.getInt("pscans.pscanner(0).id"), is(equalTo(10)));
        assertThat(configuration.containsKey("pscans.pscanner(0).enabled"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(0).alertthreshold"), is(false));

        assertThat(configuration.containsKey("pscans.pscanner(1).id"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(1).classname"), is(true));
        assertThat(
                configuration.getString("pscans.pscanner(1).classname"),
                is(equalTo("TestClassName")));
        assertThat(configuration.containsKey("pscans.pscanner(1).enabled"), is(true));
        assertThat(configuration.getBoolean("pscans.pscanner(1).enabled"), is(true));
        assertThat(configuration.containsKey("pscans.pscanner(1).alertthreshold"), is(true));
        assertThat(
                configuration.getString("pscans.pscanner(1).alertthreshold"),
                is(equalTo(AlertThreshold.HIGH.name())));

        assertThat(configuration.containsKey("pscans.pscanner(2).id"), is(true));
        assertThat(configuration.getInt("pscans.pscanner(2).id"), is(equalTo(1011)));
        assertThat(configuration.containsKey("pscans.pscanner(2).enabled"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(2).alertthreshold"), is(true));
        assertThat(
                configuration.getString("pscans.pscanner(2).alertthreshold"),
                is(equalTo(AlertThreshold.LOW.name())));

        assertThat(configuration.containsKey("pscans.pscanner(3).enabled"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(3).alertthreshold"), is(false));
        assertThat(configuration.containsKey("pscans.pscanner(3).id"), is(false));
    }

    @Test
    void shouldCallActionsWithTagAdded() {

        String tag = "tag";
        PassiveScanActions actions = mock(PassiveScanActions.class);
        TestPluginPassiveScanner scanner = new TestPluginPassiveScanner();
        HttpMessage msg = mock(HttpMessage.class);
        HistoryReference href = mock(HistoryReference.class);
        when(msg.getHistoryRef()).thenReturn(href);
        PassiveScanData passiveScanData = mock(PassiveScanData.class);
        when(passiveScanData.getMessage()).thenReturn(msg);
        scanner.setHelper(passiveScanData);
        scanner.setPassiveScanActions(actions);

        scanner.addHistoryTag(tag);

        verify(actions).addHistoryTag(href, tag);
    }

    private static class TestPluginPassiveScanner extends PluginPassiveScanner {

        private static final int PLUGIN_ID = -1;

        @Override
        public String getName() {
            return null;
        }
    }

    private static Configuration createEmptyConfiguration() {
        return new ZapXmlConfiguration();
    }

    private static Configuration createConfiguration(
            String classname, Boolean enabled, AlertThreshold alertThreshold) {
        ZapXmlConfiguration configuration = new ZapXmlConfiguration();
        setClassname(configuration, 0, classname);
        setProperties(configuration, 0, enabled, alertThreshold);
        return configuration;
    }

    private static void setClassname(Configuration configuration, int index, String classname) {
        configuration.setProperty("pscans.pscanner(" + index + ").classname", classname);
    }

    private static Configuration createConfiguration(
            int pluginId, Boolean enabled, AlertThreshold alertThreshold) {
        ZapXmlConfiguration configuration = new ZapXmlConfiguration();
        addConfiguration(configuration, 0, pluginId, enabled, alertThreshold);
        return configuration;
    }

    private static void addConfiguration(
            Configuration configuration,
            int index,
            String classname,
            Boolean enabled,
            AlertThreshold alertThreshold) {
        setClassname(configuration, index, classname);
        setProperties(configuration, index, enabled, alertThreshold);
    }

    private static void addConfiguration(
            Configuration configuration,
            int index,
            int pluginId,
            Boolean enabled,
            AlertThreshold alertThreshold) {
        configuration.setProperty("pscans.pscanner(" + index + ").id", pluginId);
        setProperties(configuration, index, enabled, alertThreshold);
    }

    private static void setProperties(
            Configuration configuration,
            int index,
            Boolean enabled,
            AlertThreshold alertThreshold) {
        if (enabled != null) {
            configuration.setProperty("pscans.pscanner(" + index + ").enabled", enabled);
        }
        if (alertThreshold != null) {
            configuration.setProperty(
                    "pscans.pscanner(" + index + ").alertthreshold", alertThreshold.name());
        }
    }
}
