package org.zaproxy.zap.extension.ascan;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.parosproxy.paros.core.scanner.Plugin;
import org.zaproxy.zap.WithConfigsTest;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class ScanPolicyUnitTest extends WithConfigsTest {

    private static final String DEFAULT_SCANNER_LEVEL_KEY = "scanner.level";
    private static final String DEFAULT_SCANNER_STRENGTH_KEY = "scanner.strength";

    @Test
    void shouldUseValidDefaultScannerLevelFromConfig() throws Exception {

        ZapXmlConfiguration conf = new ZapXmlConfiguration();
        conf.setProperty(DEFAULT_SCANNER_LEVEL_KEY, Plugin.AlertThreshold.HIGH.name());

        ScanPolicy scanPolicy = new ScanPolicy(conf);

        assertThat(scanPolicy.getDefaultThreshold(), is(equalTo(Plugin.AlertThreshold.HIGH)));
    }

    @Test
    void shouldUseMediumIfInvalidDefaultScannerLevelFromConfig() throws Exception {

        ZapXmlConfiguration conf = new ZapXmlConfiguration();
        conf.setProperty(DEFAULT_SCANNER_LEVEL_KEY, "NotValid");

        ScanPolicy scanPolicy = new ScanPolicy(conf);

        assertThat(scanPolicy.getDefaultThreshold(), is(equalTo(Plugin.AlertThreshold.MEDIUM)));
    }

    @Test
    void shouldUseValidDefaultScannerStrengthFromConfig() throws Exception {

        ZapXmlConfiguration conf = new ZapXmlConfiguration();
        conf.setProperty(DEFAULT_SCANNER_STRENGTH_KEY, Plugin.AttackStrength.LOW.name());

        ScanPolicy scanPolicy = new ScanPolicy(conf);

        assertThat(scanPolicy.getDefaultStrength(), is(equalTo(Plugin.AttackStrength.LOW)));
    }

    @Test
    void shouldUseMediumIfInvalidDefaultScannerStrengthFromConfig() throws Exception {

        ZapXmlConfiguration conf = new ZapXmlConfiguration();
        conf.setProperty(DEFAULT_SCANNER_STRENGTH_KEY, "NotValid");

        ScanPolicy scanPolicy = new ScanPolicy(conf);

        assertThat(scanPolicy.getDefaultStrength(), is(equalTo(Plugin.AttackStrength.MEDIUM)));
    }

    @Test
    void shouldThrowIfDefaultScannerLevelIsSetToDefault() throws Exception {

        ScanPolicy scanPolicy = new ScanPolicy();

        assertThrows(
                IllegalArgumentException.class,
                () -> scanPolicy.setDefaultThreshold(Plugin.AlertThreshold.DEFAULT));
    }

    @Test
    void shouldThrowIfDefaultScannerStrengthIsSetToDefault() throws Exception {

        ScanPolicy scanPolicy = new ScanPolicy();

        assertThrows(
                IllegalArgumentException.class,
                () -> scanPolicy.setDefaultStrength(Plugin.AttackStrength.DEFAULT));
    }

    @Test
    void shouldUseMediumIfDefaultScannerLevelFromConfigIsDefault() throws Exception {

        ZapXmlConfiguration conf = new ZapXmlConfiguration();
        conf.setProperty(DEFAULT_SCANNER_LEVEL_KEY, Plugin.AlertThreshold.DEFAULT.name());

        ScanPolicy scanPolicy = new ScanPolicy(conf);

        assertThat(scanPolicy.getDefaultThreshold(), is(equalTo(Plugin.AlertThreshold.MEDIUM)));
    }

    @Test
    void shouldUseMediumIfDefaultScannerStrengthFromConfigIsDefault() throws Exception {

        ZapXmlConfiguration conf = new ZapXmlConfiguration();
        conf.setProperty(DEFAULT_SCANNER_STRENGTH_KEY, Plugin.AttackStrength.DEFAULT.name());

        ScanPolicy scanPolicy = new ScanPolicy(conf);

        assertThat(scanPolicy.getDefaultStrength(), is(equalTo(Plugin.AttackStrength.MEDIUM)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldLoadLockedStateFromConfig(boolean locked) throws Exception {

        ZapXmlConfiguration conf = new ZapXmlConfiguration();
        conf.setProperty("locked", locked);

        ScanPolicy scanPolicy = new ScanPolicy(conf);

        assertThat(scanPolicy.isLocked(), is(equalTo(locked)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldSetPluginFactoryLockedStateFromConfig(boolean locked) throws Exception {

        ZapXmlConfiguration conf = new ZapXmlConfiguration();
        conf.setProperty("locked", locked);

        ScanPolicy scanPolicy = new ScanPolicy(conf);

        assertThat(scanPolicy.getPluginFactory().isLocked(), is(equalTo(locked)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldSetLockedState(boolean locked) {

        ScanPolicy scanPolicy = new ScanPolicy();

        scanPolicy.setLocked(locked);

        assertThat(scanPolicy.isLocked(), is(equalTo(locked)));
        assertThat(scanPolicy.getPluginFactory().isLocked(), is(equalTo(locked)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldSaveLockedState(boolean locked) throws Exception {

        ZapXmlConfiguration conf = new ZapXmlConfiguration();
        ScanPolicy scanPolicy = new ScanPolicy();
        scanPolicy.setLocked(locked);

        scanPolicy.saveTo(conf);

        assertThat(conf.getBoolean("locked"), is(equalTo(locked)));
    }
}
