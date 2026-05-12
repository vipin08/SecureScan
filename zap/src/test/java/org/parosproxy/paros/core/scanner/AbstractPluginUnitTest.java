package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyArray;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.security.InvalidParameterException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.apache.commons.configuration.Configuration;
import org.apache.commons.httpclient.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Plugin.AlertThreshold;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.parosproxy.paros.network.HttpSender;
import org.zaproxy.zap.control.AddOn;
import org.zaproxy.zap.extension.custompages.CustomPage;
import org.zaproxy.zap.model.TechSet;
import org.zaproxy.zap.network.HttpRequestBody;
import org.zaproxy.zap.utils.I18N;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class AbstractPluginUnitTest extends PluginTestUtils {

    private static final List<String> METHODS_NO_ENCLOSED_CONTENT =
            Arrays.asList(
                    HttpRequestHeader.CONNECT,
                    "connect",
                    HttpRequestHeader.DELETE,
                    "delete",
                    HttpRequestHeader.GET,
                    "get",
                    HttpRequestHeader.HEAD,
                    "head",
                    HttpRequestHeader.TRACE,
                    "trace");

    HostProcess parent;
    HttpMessage message;
    Analyser analyser;
    AbstractPlugin plugin;

    @BeforeEach
    void setup() {
        Constant.messages = mock(I18N.class);
        parent = mock(HostProcess.class);
        message = mock(HttpMessage.class);
        analyser = mock(Analyser.class);
        plugin = spy(AbstractPlugin.class);
    }

    @Test
    void shouldFailToSetNullTechSet() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThrows(IllegalArgumentException.class, () -> plugin.setTechSet(null));
    }

    @Test
    void shouldHaveAllTechSetByDefault() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getTechSet(), is(equalTo(TechSet.getAllTech())));
    }

    @Test
    void shouldNotHaveConfigByDefault() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getConfig(), is(equalTo(null)));
    }

    @Test
    void shouldRetrieveConfigSet() {

        AbstractPlugin plugin = createAbstractPlugin();
        Configuration config = new ZapXmlConfiguration();

        plugin.setConfig(config);

        assertThat(plugin.getConfig(), is(equalTo(config)));
    }

    @Test
    void shouldRetrieveClassNameForCodeName() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getCodeName(), is(equalTo("PluginTestUtils$TestPlugin")));
    }

    @Test
    void shouldNotHaveDependenciesByDefault() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getDependency(), is(emptyArray()));
    }

    @Test
    void shouldRetrieveUndefinedWascId() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getWascId(), is(equalTo(0)));
    }

    @Test
    void shouldRetrieveUndefinedCweId() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getCweId(), is(equalTo(0)));
    }

    @Test
    void shouldRetrieveMediumRiskByDefault() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getRisk(), is(equalTo(Alert.RISK_MEDIUM)));
    }

    @Test
    @SuppressWarnings("removal")
    void shouldRetrieveZeroDelayInMsByDefault() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getDelayInMs(), is(equalTo(0)));
    }

    @Test
    @SuppressWarnings("removal")
    void shouldRetrieveDelaySet() {

        int aDelayInMs = 1234;
        AbstractPlugin plugin = createAbstractPlugin();

        plugin.setDelayInMs(aDelayInMs);

        assertThat(plugin.getDelayInMs(), is(equalTo(aDelayInMs)));
    }

    @Test
    void shouldRetrieveUnknownStatusByDefault() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getStatus(), is(equalTo(AddOn.Status.unknown)));
    }

    @Test
    void shouldRetrieveStatusSet() {

        AddOn.Status aStatus = AddOn.Status.example;
        AbstractPlugin plugin = createAbstractPlugin();

        plugin.setStatus(aStatus);

        assertThat(plugin.getStatus(), is(equalTo(aStatus)));
    }

    @Test
    void shouldBeEnabledByDefault() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.isEnabled(), is(equalTo(Boolean.TRUE)));
    }

    @Test
    void shouldBeDisabledWhenOffThresholdSet() {

        AbstractPlugin plugin = createAbstractPluginWithConfig();

        plugin.setAlertThreshold(AlertThreshold.OFF);

        assertThat(plugin.isEnabled(), is(equalTo(Boolean.FALSE)));
    }

    @Test
    void shouldBeDisabledWhenDefaultOffThresholdSet() {

        AbstractPlugin plugin = createAbstractPluginWithConfig();

        plugin.setDefaultAlertThreshold(AlertThreshold.OFF);

        assertThat(plugin.isEnabled(), is(equalTo(Boolean.FALSE)));
    }

    private static Stream<Arguments> alertThresholdsAndEnabledState() {
        return Stream.of(AlertThreshold.values())
                .flatMap(e -> Stream.of(arguments(e, true), arguments(e, false)));
    }

    @ParameterizedTest
    @MethodSource("alertThresholdsAndEnabledState")
    void shouldNotChangeEnabledStateIfNotUsingDefaultThresholdWhenDefaultSet(
            AlertThreshold defaultThreshold, boolean enabled) {

        AbstractPlugin plugin = createAbstractPluginWithConfig();
        plugin.setAlertThreshold(AlertThreshold.MEDIUM);
        plugin.setEnabled(enabled);

        plugin.setDefaultAlertThreshold(defaultThreshold);

        assertThat(plugin.isEnabled(), is(equalTo(enabled)));
    }

    @Test
    void shouldBeDisabledWhenOffAndDefaultOffThresholdSet() {

        AbstractPlugin plugin = createAbstractPluginWithConfig();

        plugin.setAlertThreshold(AlertThreshold.OFF);
        plugin.setDefaultAlertThreshold(AlertThreshold.OFF);

        assertThat(plugin.isEnabled(), is(equalTo(Boolean.FALSE)));
    }

    @ParameterizedTest
    @EnumSource(
            value = AlertThreshold.class,
            names = {"LOW", "MEDIUM", "HIGH"})
    void shouldBeEnabledWhenThresholdSetButDefaultOff(AlertThreshold threshold) {

        AbstractPlugin plugin = createAbstractPluginWithConfig();

        plugin.setDefaultAlertThreshold(AlertThreshold.OFF);
        plugin.setAlertThreshold(threshold);

        assertThat(plugin.isEnabled(), is(equalTo(Boolean.TRUE)));
    }

    @ParameterizedTest
    @EnumSource(
            value = AlertThreshold.class,
            names = {"LOW", "MEDIUM", "HIGH"})
    void shouldBeReEnabledWhenDefaultThresholdSetFromOff(AlertThreshold threshold) {

        AbstractPlugin plugin = createAbstractPluginWithConfig();
        plugin.setAlertThreshold(AlertThreshold.DEFAULT);
        plugin.setDefaultAlertThreshold(AlertThreshold.OFF);

        plugin.setDefaultAlertThreshold(threshold);

        assertThat(plugin.isEnabled(), is(equalTo(Boolean.TRUE)));
    }

    @Test
    void shouldFailWhenSettingEnabledStateWithoutConfig() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThrows(NullPointerException.class, () -> plugin.setEnabled(false));
    }

    @Test
    void shouldRetrieveEnabledStateSet() {

        boolean aState = false;
        AbstractPlugin plugin = createAbstractPluginWithConfig();

        plugin.setEnabled(aState);

        assertThat(plugin.isEnabled(), is(equalTo(aState)));
    }

    @Test
    void shouldRetrieveMediumAttackStrengthByDefault() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getAttackStrength(), is(equalTo(Plugin.AttackStrength.MEDIUM)));
    }

    @Test
    void shouldFailWhenSettingAttackStrengthWithoutConfig() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThrows(
                NullPointerException.class,
                () -> plugin.setAttackStrength(Plugin.AttackStrength.INSANE));
    }

    @Test
    void shouldRetrieveAttackStrengthSet() {

        Plugin.AttackStrength anAttackStrength = Plugin.AttackStrength.INSANE;
        AbstractPlugin plugin = createAbstractPluginWithConfig();

        plugin.setAttackStrength(anAttackStrength);

        assertThat(plugin.getAttackStrength(), is(equalTo(anAttackStrength)));
    }

    @Test
    void shouldRetrieveDefaultAttackStrengthByDefault() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getAttackStrength(true), is(equalTo(Plugin.AttackStrength.DEFAULT)));
    }

    @Test
    void shouldRetrieveDefaultAttackStrengthSet() {

        Plugin.AttackStrength anAttackStrength = Plugin.AttackStrength.LOW;
        AbstractPlugin plugin = createAbstractPluginWithConfig();
        plugin.setAttackStrength(Plugin.AttackStrength.DEFAULT);

        plugin.setDefaultAttackStrength(anAttackStrength);

        assertThat(plugin.getAttackStrength(false), is(equalTo(anAttackStrength)));
    }

    @Test
    void shouldRetrieveDefaultAttackStrengthSetAsDefault() {

        Plugin.AttackStrength anAttackStrength = Plugin.AttackStrength.DEFAULT;
        AbstractPlugin plugin = createAbstractPluginWithConfig();
        plugin.setAttackStrength(Plugin.AttackStrength.LOW);

        plugin.setAttackStrength(anAttackStrength);

        assertThat(plugin.getAttackStrength(true), is(equalTo(anAttackStrength)));
    }

    @Test
    void shouldRetrieveMediumAlertThresholdByDefault() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getAlertThreshold(), is(equalTo(Plugin.AlertThreshold.MEDIUM)));
    }

    @Test
    void shouldFailWhenSettingAlertThresholdWithoutConfig() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThrows(
                NullPointerException.class,
                () -> plugin.setAlertThreshold(Plugin.AlertThreshold.DEFAULT));
    }

    @Test
    void shouldRetrieveAlertThresholdSet() {

        Plugin.AlertThreshold anAlertThreshold = Plugin.AlertThreshold.HIGH;
        AbstractPlugin plugin = createAbstractPluginWithConfig();

        plugin.setAlertThreshold(anAlertThreshold);

        assertThat(plugin.getAlertThreshold(), is(equalTo(anAlertThreshold)));
    }

    @Test
    void shouldDisablePluginWhenAlertThresholdSetToOff() {

        AbstractPlugin plugin = createAbstractPluginWithConfig();
        plugin.setAlertThreshold(Plugin.AlertThreshold.HIGH);
        plugin.setEnabled(true);

        plugin.setAlertThreshold(Plugin.AlertThreshold.OFF);

        assertThat(plugin.isEnabled(), is(equalTo(Boolean.FALSE)));
    }

    @Test
    void shouldEnablePluginWhenAlertThresholdSetToNonOff() {

        AbstractPlugin plugin = createAbstractPluginWithConfig();
        plugin.setAlertThreshold(Plugin.AlertThreshold.OFF);
        plugin.setEnabled(false);

        plugin.setAlertThreshold(Plugin.AlertThreshold.HIGH);

        assertThat(plugin.isEnabled(), is(equalTo(Boolean.TRUE)));
    }

    @Test
    void shouldSetAlertThresholdToDefaultWhenEnablingPluginWithOffAlertThreshold() {

        AbstractPlugin plugin = createAbstractPluginWithConfig();
        plugin.setAlertThreshold(Plugin.AlertThreshold.OFF);

        plugin.setEnabled(true);

        assertThat(plugin.getAlertThreshold(true), is(equalTo(Plugin.AlertThreshold.DEFAULT)));
    }

    @Test
    void shouldRetrieveDefaultAlertThresholdByDefault() {

        AbstractPlugin plugin = createAbstractPlugin();

        assertThat(plugin.getAlertThreshold(true), is(equalTo(Plugin.AlertThreshold.DEFAULT)));
    }

    @Test
    void shouldRetrieveOffAlertThresholdByDefaultIfDisabled() {

        AbstractPlugin plugin = createAbstractPluginWithConfig();
        plugin.setEnabled(false);

        assertThat(plugin.getAlertThreshold(true), is(equalTo(Plugin.AlertThreshold.OFF)));
    }

    @Test
    void shouldRetrieveDefaultAlertThresholdSet() {

        Plugin.AlertThreshold anAlertThreshold = Plugin.AlertThreshold.LOW;
        AbstractPlugin plugin = createAbstractPluginWithConfig();
        plugin.setAlertThreshold(AlertThreshold.DEFAULT);

        plugin.setDefaultAlertThreshold(anAlertThreshold);

        assertThat(plugin.getAlertThreshold(false), is(equalTo(anAlertThreshold)));
    }

    @Test
    void shouldRetrieveDefaultAlertThresholdSetAsDefault() {

        Plugin.AlertThreshold anAlertThreshold = Plugin.AlertThreshold.DEFAULT;
        AbstractPlugin plugin = createAbstractPluginWithConfig();
        plugin.setAlertThreshold(Plugin.AlertThreshold.LOW);

        plugin.setAlertThreshold(anAlertThreshold);

        assertThat(plugin.getAlertThreshold(true), is(equalTo(anAlertThreshold)));
    }

    @Test
    void shouldFailToCloneIntoNonAbstractPlugin() {

        AbstractPlugin pluginA = createAbstractPluginWithConfig();
        Plugin pluginB = createNonAbstractPlugin();

        assertThrows(InvalidParameterException.class, () -> pluginA.cloneInto(pluginB));
    }

    @Test
    void shouldFailToCloneIntoPluginWithoutConfig() {

        AbstractPlugin pluginA = createAbstractPluginWithConfig();
        AbstractPlugin pluginB = createAbstractPlugin();

        assertThrows(NullPointerException.class, () -> pluginA.cloneInto(pluginB));
    }

    @Test
    void shouldCloneIntoPlugin() {

        AbstractPlugin pluginA = createAbstractPluginWithConfig();
        pluginA.setAlertThreshold(Plugin.AlertThreshold.HIGH);
        pluginA.setDefaultAlertThreshold(Plugin.AlertThreshold.MEDIUM);
        pluginA.setAttackStrength(Plugin.AttackStrength.INSANE);
        pluginA.setDefaultAttackStrength(Plugin.AttackStrength.LOW);
        pluginA.setTechSet(TechSet.getAllTech());
        pluginA.setStatus(AddOn.Status.beta);
        AbstractPlugin pluginB = createAbstractPluginWithConfig();

        pluginA.cloneInto(pluginB);

        assertThat(pluginA.isEnabled(), is(equalTo(pluginB.isEnabled())));
        assertThat(pluginA.getAlertThreshold(), is(equalTo(pluginB.getAlertThreshold())));
        assertThat(pluginA.getAlertThreshold(true), is(equalTo(pluginB.getAlertThreshold(true))));
        assertThat(pluginA.getAttackStrength(), is(equalTo(pluginB.getAttackStrength())));
        assertThat(pluginA.getAttackStrength(true), is(equalTo(pluginB.getAttackStrength(true))));
        assertThat(pluginA.getTechSet(), is(equalTo(pluginB.getTechSet())));
        assertThat(pluginA.getStatus(), is(equalTo(pluginB.getStatus())));
    }

    @Test
    void shouldNotBeEqualToNonAbstractPlugin() {

        AbstractPlugin pluginA = createAbstractPlugin();
        Plugin pluginB = createNonAbstractPlugin();

        boolean equals = pluginA.equals(pluginB);

        assertThat(equals, is(equalTo(false)));
    }

    @Test
    void shouldNotBeEqualToAbstractPluginWithDifferentId() {

        AbstractPlugin pluginA = createAbstractPlugin(1);
        AbstractPlugin pluginB = createAbstractPlugin(5);

        boolean equals = pluginA.equals(pluginB);

        assertThat(equals, is(equalTo(false)));
    }

    @Test
    void shouldBeEqualToAbstractPluginWithSameId() {

        AbstractPlugin pluginA = createAbstractPlugin(1);
        AbstractPlugin pluginB = createAbstractPlugin(1);

        boolean equals = pluginA.equals(pluginB);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldBeLesserThanAbstractPluginWithGreaterId() {

        AbstractPlugin pluginA = createAbstractPlugin(1);
        AbstractPlugin pluginB = createAbstractPlugin(10);

        int comparisonResult = pluginA.compareTo(pluginB);

        assertThat(comparisonResult, is(equalTo(-1)));
    }

    @Test
    void shouldBeSameAsAbstractPluginWithSameId() {

        AbstractPlugin pluginA = createAbstractPlugin(10);
        AbstractPlugin pluginB = createAbstractPlugin(10);

        int comparisonResult = pluginA.compareTo(pluginB);

        assertThat(comparisonResult, is(equalTo(0)));
    }

    @Test
    void shouldBeGreaterThanAbstractPluginWithLesserId() {

        AbstractPlugin pluginA = createAbstractPlugin(10);
        AbstractPlugin pluginB = createAbstractPlugin(1);

        int comparisonResult = pluginA.compareTo(pluginB);

        assertThat(comparisonResult, is(equalTo(1)));
    }

    @Test
    void shouldFailToLoadFromConfigIfConfigNotSet() {

        AbstractPlugin plugin = createAbstractPlugin();
        Configuration config = new ZapXmlConfiguration();

        assertThrows(NullPointerException.class, () -> plugin.loadFrom(config));
    }

    @Test
    void shouldNotLoadFromConfigIfPluginHasDifferentId() {

        AbstractPlugin pluginA = createAbstractPluginWithConfig(10);
        pluginA.setAlertThreshold(Plugin.AlertThreshold.HIGH);
        pluginA.setAttackStrength(Plugin.AttackStrength.INSANE);
        pluginA.setEnabled(false);
        AbstractPlugin pluginB = createAbstractPluginWithConfig(15);

        pluginB.loadFrom(pluginA.getConfig());

        assertThat(pluginB.isEnabled(), is(equalTo(Boolean.TRUE)));
        assertThat(pluginB.getAlertThreshold(), is(equalTo(Plugin.AlertThreshold.MEDIUM)));
        assertThat(pluginB.getAttackStrength(), is(equalTo(Plugin.AttackStrength.MEDIUM)));
    }

    @Test
    void shouldLoadFromConfigIfPluginsHaveSameId() {

        AbstractPlugin pluginA = createAbstractPluginWithConfig(10);
        pluginA.setAlertThreshold(Plugin.AlertThreshold.HIGH);
        pluginA.setAttackStrength(Plugin.AttackStrength.INSANE);
        pluginA.setEnabled(false);
        AbstractPlugin pluginB = createAbstractPluginWithConfig(10);

        pluginB.loadFrom(pluginA.getConfig());

        assertThat(pluginB.isEnabled(), is(equalTo(Boolean.FALSE)));
        assertThat(pluginB.getAlertThreshold(), is(equalTo(Plugin.AlertThreshold.HIGH)));
        assertThat(pluginB.getAttackStrength(), is(equalTo(Plugin.AttackStrength.INSANE)));
    }

    @Test
    void shouldJustSaveEnabledStateToOwnConfigWhenLoadFromEmptyConfig() {

        AbstractPlugin plugin = createAbstractPluginWithConfig(15);
        Configuration emptyConfig = new ZapXmlConfiguration();
        Configuration config = plugin.getConfig();
        String basePropertyKey = "plugins.p" + plugin.getId() + ".";

        plugin.loadFrom(emptyConfig);

        assertThat(config.getString(basePropertyKey + "enabled"), is(equalTo("true")));
        assertThat(config.getString(basePropertyKey + "level"), is(equalTo(null)));
        assertThat(config.getString(basePropertyKey + "strength"), is(equalTo(null)));
    }

    @Test
    void shouldSaveToOwnConfigWhenLoadFromOtherConfig() {

        AbstractPlugin pluginA = createAbstractPluginWithConfig(10);
        pluginA.setAlertThreshold(Plugin.AlertThreshold.LOW);
        pluginA.setAttackStrength(Plugin.AttackStrength.HIGH);
        pluginA.setEnabled(false);
        AbstractPlugin pluginB = createAbstractPluginWithConfig(10);
        Configuration config = pluginB.getConfig();
        String basePropertyKey = "plugins.p" + pluginB.getId() + ".";

        pluginB.loadFrom(pluginA.getConfig());

        assertThat(config.getString(basePropertyKey + "enabled"), is(equalTo("false")));
        assertThat(
                config.getString(basePropertyKey + "level"),
                is(equalTo(Plugin.AlertThreshold.LOW.name())));
        assertThat(
                config.getString(basePropertyKey + "strength"),
                is(equalTo(Plugin.AttackStrength.HIGH.name())));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith7ParamsBingo() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        int risk = Alert.RISK_LOW;
        int confidence = Alert.CONFIDENCE_HIGH;
        String uri = "uri";
        String param = "param";
        String attack = "attack";
        String otherInfo = "otherInfo";
        HttpMessage alertMessage = createAlertMessage();

        plugin.bingo(risk, confidence, uri, param, attack, otherInfo, alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getPluginId(), is(equalTo(plugin.getId())));
        assertThat(alert.getName(), is(equalTo(plugin.getName())));
        assertThat(alert.getRisk(), is(equalTo(risk)));
        assertThat(alert.getConfidence(), is(equalTo(confidence)));
        assertThat(alert.getDescription(), is(equalTo(plugin.getDescription())));
        assertThat(alert.getUri(), is(equalTo(uri)));
        assertThat(alert.getParam(), is(equalTo(param)));
        assertThat(alert.getAttack(), is(equalTo(attack)));
        assertThat(alert.getEvidence(), is(equalTo("")));
        assertThat(alert.getOtherInfo(), is(equalTo(otherInfo)));
        assertThat(alert.getSolution(), is(equalTo(plugin.getSolution())));
        assertThat(alert.getReference(), is(equalTo(plugin.getReference())));
        assertThat(alert.getCweId(), is(equalTo(plugin.getCweId())));
        assertThat(alert.getWascId(), is(equalTo(plugin.getWascId())));
        assertThat(alert.getMessage(), is(sameInstance(alertMessage)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith7ParamsBingoDefaultingToMessageUriWhenGivenUriIsNull() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = null;
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(Alert.RISK_LOW, Alert.CONFIDENCE_HIGH, uri, "", "", "", alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith7ParamsBingoDefaultingToMessageUriWhenGivenUriIsEmpty() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = "";
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(Alert.RISK_LOW, Alert.CONFIDENCE_HIGH, uri, "", "", "", alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith8ParamsBingo() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        int risk = Alert.RISK_LOW;
        int confidence = Alert.CONFIDENCE_HIGH;
        String uri = "uri";
        String param = "param";
        String attack = "attack";
        String otherInfo = "otherInfo";
        String evidence = "evidence";
        HttpMessage alertMessage = createAlertMessage();

        plugin.bingo(risk, confidence, uri, param, attack, otherInfo, evidence, alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getPluginId(), is(equalTo(plugin.getId())));
        assertThat(alert.getName(), is(equalTo(plugin.getName())));
        assertThat(alert.getRisk(), is(equalTo(risk)));
        assertThat(alert.getConfidence(), is(equalTo(confidence)));
        assertThat(alert.getDescription(), is(equalTo(plugin.getDescription())));
        assertThat(alert.getUri(), is(equalTo(uri)));
        assertThat(alert.getParam(), is(equalTo(param)));
        assertThat(alert.getAttack(), is(equalTo(attack)));
        assertThat(alert.getEvidence(), is(equalTo(evidence)));
        assertThat(alert.getOtherInfo(), is(equalTo(otherInfo)));
        assertThat(alert.getSolution(), is(equalTo(plugin.getSolution())));
        assertThat(alert.getReference(), is(equalTo(plugin.getReference())));
        assertThat(alert.getCweId(), is(equalTo(plugin.getCweId())));
        assertThat(alert.getWascId(), is(equalTo(plugin.getWascId())));
        assertThat(alert.getMessage(), is(sameInstance(alertMessage)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith8ParamsBingoDefaultingToMessageUriWhenGivenUriIsNull() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = null;
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(Alert.RISK_LOW, Alert.CONFIDENCE_HIGH, uri, "", "", "", "", alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith8ParamsBingoDefaultingToMessageUriWhenGivenUriIsEmpty() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = "";
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(Alert.RISK_LOW, Alert.CONFIDENCE_HIGH, uri, "", "", "", "", alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith10ParamsBingo() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        int risk = Alert.RISK_LOW;
        int confidence = Alert.CONFIDENCE_HIGH;
        String name = "name";
        String description = "description";
        String uri = "uri";
        String param = "param";
        String attack = "attack";
        String otherInfo = "otherInfo";
        String solution = "solution";
        HttpMessage alertMessage = createAlertMessage();

        plugin.bingo(
                risk,
                confidence,
                name,
                description,
                uri,
                param,
                attack,
                otherInfo,
                solution,
                alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getPluginId(), is(equalTo(plugin.getId())));
        assertThat(alert.getName(), is(equalTo(name)));
        assertThat(alert.getRisk(), is(equalTo(risk)));
        assertThat(alert.getConfidence(), is(equalTo(confidence)));
        assertThat(alert.getDescription(), is(equalTo(description)));
        assertThat(alert.getUri(), is(equalTo(uri)));
        assertThat(alert.getParam(), is(equalTo(param)));
        assertThat(alert.getAttack(), is(equalTo(attack)));
        assertThat(alert.getEvidence(), is(equalTo("")));
        assertThat(alert.getOtherInfo(), is(equalTo(otherInfo)));
        assertThat(alert.getSolution(), is(equalTo(solution)));
        assertThat(alert.getReference(), is(equalTo(plugin.getReference())));
        assertThat(alert.getCweId(), is(equalTo(plugin.getCweId())));
        assertThat(alert.getWascId(), is(equalTo(plugin.getWascId())));
        assertThat(alert.getMessage(), is(sameInstance(alertMessage)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith10ParamsBingoDefaultingToMessageUriWhenGivenUriIsNull() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = null;
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(
                Alert.RISK_LOW, Alert.CONFIDENCE_HIGH, "", "", uri, "", "", "", "", alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith10ParamsBingoDefaultingToMessageUriWhenGivenUriIsEmpty() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = "";
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(
                Alert.RISK_LOW, Alert.CONFIDENCE_HIGH, "", "", uri, "", "", "", "", alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith11ParamsBingo() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        int risk = Alert.RISK_LOW;
        int confidence = Alert.CONFIDENCE_HIGH;
        String name = "name";
        String description = "description";
        String uri = "uri";
        String param = "param";
        String attack = "attack";
        String evidence = "evidence";
        String otherInfo = "otherInfo";
        String solution = "solution";
        HttpMessage alertMessage = createAlertMessage();

        plugin.bingo(
                risk,
                confidence,
                name,
                description,
                uri,
                param,
                attack,
                otherInfo,
                solution,
                evidence,
                alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getPluginId(), is(equalTo(plugin.getId())));
        assertThat(alert.getName(), is(equalTo(name)));
        assertThat(alert.getRisk(), is(equalTo(risk)));
        assertThat(alert.getConfidence(), is(equalTo(confidence)));
        assertThat(alert.getDescription(), is(equalTo(description)));
        assertThat(alert.getUri(), is(equalTo(uri)));
        assertThat(alert.getParam(), is(equalTo(param)));
        assertThat(alert.getAttack(), is(equalTo(attack)));
        assertThat(alert.getEvidence(), is(equalTo(evidence)));
        assertThat(alert.getOtherInfo(), is(equalTo(otherInfo)));
        assertThat(alert.getSolution(), is(equalTo(solution)));
        assertThat(alert.getReference(), is(equalTo(plugin.getReference())));
        assertThat(alert.getCweId(), is(equalTo(plugin.getCweId())));
        assertThat(alert.getWascId(), is(equalTo(plugin.getWascId())));
        assertThat(alert.getMessage(), is(sameInstance(alertMessage)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith11ParamsBingoDefaultingToMessageUriWhenGivenUriIsNull() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = null;
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(
                Alert.RISK_LOW,
                Alert.CONFIDENCE_HIGH,
                "",
                "",
                uri,
                "",
                "",
                "",
                "",
                "",
                alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith11ParamsBingoDefaultingToMessageUriWhenGivenUriIsEmpty() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = "";
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(
                Alert.RISK_LOW,
                Alert.CONFIDENCE_HIGH,
                "",
                "",
                uri,
                "",
                "",
                "",
                "",
                "",
                alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith13ParamsBingo() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        int risk = Alert.RISK_LOW;
        int confidence = Alert.CONFIDENCE_HIGH;
        String name = "name";
        String description = "description";
        String uri = "uri";
        String param = "param";
        String attack = "attack";
        String evidence = "evidence";
        String otherInfo = "otherInfo";
        String solution = "solution";
        int cweId = 111;
        int wascId = 222;
        HttpMessage alertMessage = createAlertMessage();

        plugin.bingo(
                risk,
                confidence,
                name,
                description,
                uri,
                param,
                attack,
                otherInfo,
                solution,
                evidence,
                cweId,
                wascId,
                alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getPluginId(), is(equalTo(plugin.getId())));
        assertThat(alert.getName(), is(equalTo(name)));
        assertThat(alert.getRisk(), is(equalTo(risk)));
        assertThat(alert.getConfidence(), is(equalTo(confidence)));
        assertThat(alert.getDescription(), is(equalTo(description)));
        assertThat(alert.getUri(), is(equalTo(uri)));
        assertThat(alert.getParam(), is(equalTo(param)));
        assertThat(alert.getAttack(), is(equalTo(attack)));
        assertThat(alert.getEvidence(), is(equalTo(evidence)));
        assertThat(alert.getOtherInfo(), is(equalTo(otherInfo)));
        assertThat(alert.getSolution(), is(equalTo(solution)));
        assertThat(alert.getReference(), is(equalTo(plugin.getReference())));
        assertThat(alert.getCweId(), is(equalTo(cweId)));
        assertThat(alert.getWascId(), is(equalTo(wascId)));
        assertThat(alert.getMessage(), is(sameInstance(alertMessage)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith13ParamsBingoDefaultingToMessageUriWhenGivenUriIsNull() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = null;
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(
                Alert.RISK_LOW,
                Alert.CONFIDENCE_HIGH,
                "",
                "",
                uri,
                "",
                "",
                "",
                "",
                "",
                0,
                0,
                alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith13ParamsBingoDefaultingToMessageUriWhenGivenUriIsEmpty() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = "";
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(
                Alert.RISK_LOW,
                Alert.CONFIDENCE_HIGH,
                "",
                "",
                uri,
                "",
                "",
                "",
                "",
                "",
                0,
                0,
                alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith14ParamsBingo() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        int risk = Alert.RISK_LOW;
        int confidence = Alert.CONFIDENCE_HIGH;
        String name = "name";
        String description = "description";
        String uri = "uri";
        String param = "param";
        String attack = "attack";
        String evidence = "evidence";
        String otherInfo = "otherInfo";
        String solution = "solution";
        String reference = "reference";
        int cweId = 111;
        int wascId = 222;
        HttpMessage alertMessage = createAlertMessage();

        plugin.bingo(
                risk,
                confidence,
                name,
                description,
                uri,
                param,
                attack,
                otherInfo,
                solution,
                evidence,
                reference,
                cweId,
                wascId,
                alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getPluginId(), is(equalTo(plugin.getId())));
        assertThat(alert.getName(), is(equalTo(name)));
        assertThat(alert.getRisk(), is(equalTo(risk)));
        assertThat(alert.getConfidence(), is(equalTo(confidence)));
        assertThat(alert.getDescription(), is(equalTo(description)));
        assertThat(alert.getUri(), is(equalTo(uri)));
        assertThat(alert.getParam(), is(equalTo(param)));
        assertThat(alert.getAttack(), is(equalTo(attack)));
        assertThat(alert.getEvidence(), is(equalTo(evidence)));
        assertThat(alert.getOtherInfo(), is(equalTo(otherInfo)));
        assertThat(alert.getSolution(), is(equalTo(solution)));
        assertThat(alert.getReference(), is(equalTo(reference)));
        assertThat(alert.getCweId(), is(equalTo(cweId)));
        assertThat(alert.getWascId(), is(equalTo(wascId)));
        assertThat(alert.getMessage(), is(sameInstance(alertMessage)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith14ParamsBingoDefaultingToMessageUriWhenGivenUriIsNull() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = null;
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(
                Alert.RISK_LOW,
                Alert.CONFIDENCE_HIGH,
                "",
                "",
                uri,
                "",
                "",
                "",
                "",
                "",
                "",
                0,
                0,
                alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void shouldRaiseAlertWith14ParamsBingoDefaultingToMessageUriWhenGivenUriIsEmpty() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = "";
        String messageUri = "http:
        HttpMessage alertMessage = createAlertMessage(messageUri);

        plugin.bingo(
                Alert.RISK_LOW,
                Alert.CONFIDENCE_HIGH,
                "",
                "",
                uri,
                "",
                "",
                "",
                "",
                "",
                "",
                0,
                0,
                alertMessage);

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getUri(), is(equalTo(messageUri)));
    }

    @Test
    void shouldFailToRaiseAlertWithNewAlertIfNoMessageProvided() {

        AbstractPlugin plugin = createDefaultPlugin();

        assertThrows(IllegalStateException.class, () -> plugin.newAlert().raise());
    }

    @Test
    void shouldRaiseAlertWithNewAlertUsingPluginData() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        String uri = "http:
        HttpMessage alertMessage = createAlertMessage(uri);

        plugin.newAlert().setMessage(alertMessage).raise();

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getPluginId(), is(equalTo(plugin.getId())));
        assertThat(alert.getName(), is(equalTo(plugin.getName())));
        assertThat(alert.getRisk(), is(equalTo(plugin.getRisk())));
        assertThat(alert.getConfidence(), is(equalTo(Alert.CONFIDENCE_MEDIUM)));
        assertThat(alert.getDescription(), is(equalTo(plugin.getDescription())));
        assertThat(alert.getUri(), is(equalTo(uri)));
        assertThat(alert.getParam(), is(equalTo("")));
        assertThat(alert.getAttack(), is(equalTo("")));
        assertThat(alert.getEvidence(), is(equalTo("")));
        assertThat(alert.getOtherInfo(), is(equalTo("")));
        assertThat(alert.getSolution(), is(equalTo(plugin.getSolution())));
        assertThat(alert.getReference(), is(equalTo(plugin.getReference())));
        assertThat(alert.getCweId(), is(equalTo(plugin.getCweId())));
        assertThat(alert.getWascId(), is(equalTo(plugin.getWascId())));
        assertThat(alert.getMessage(), is(sameInstance(alertMessage)));
    }

    @Test
    void shouldRaiseAlertWithNewAlert() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        plugin.init(mock(HttpMessage.class), hostProcess);
        int risk = Alert.RISK_LOW;
        int confidence = Alert.CONFIDENCE_HIGH;
        String name = "name";
        String description = "description";
        String uri = "uri";
        String param = "param";
        String attack = "attack";
        String evidence = "evidence";
        String otherInfo = "otherInfo";
        String solution = "solution";
        String reference = "reference";
        int cweId = 111;
        int wascId = 222;
        HttpMessage alertMessage = createAlertMessage();

        plugin.newAlert()
                .setRisk(risk)
                .setConfidence(confidence)
                .setName(name)
                .setDescription(description)
                .setUri(uri)
                .setParam(param)
                .setAttack(attack)
                .setOtherInfo(otherInfo)
                .setSolution(solution)
                .setEvidence(evidence)
                .setReference(reference)
                .setCweId(cweId)
                .setWascId(wascId)
                .setMessage(alertMessage)
                .raise();

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getPluginId(), is(equalTo(plugin.getId())));
        assertThat(alert.getName(), is(equalTo(name)));
        assertThat(alert.getRisk(), is(equalTo(risk)));
        assertThat(alert.getConfidence(), is(equalTo(confidence)));
        assertThat(alert.getDescription(), is(equalTo(description)));
        assertThat(alert.getUri(), is(equalTo(uri)));
        assertThat(alert.getParam(), is(equalTo(param)));
        assertThat(alert.getAttack(), is(equalTo(attack)));
        assertThat(alert.getEvidence(), is(equalTo(evidence)));
        assertThat(alert.getOtherInfo(), is(equalTo(otherInfo)));
        assertThat(alert.getSolution(), is(equalTo(solution)));
        assertThat(alert.getReference(), is(equalTo(reference)));
        assertThat(alert.getCweId(), is(equalTo(cweId)));
        assertThat(alert.getWascId(), is(equalTo(wascId)));
        assertThat(alert.getMessage(), is(sameInstance(alertMessage)));
    }

    @Test
    void shouldRaiseAlertWithHistorySourceWithNewAlert() {

        AbstractPlugin plugin = createDefaultPlugin();
        HostProcess hostProcess = mock(HostProcess.class);
        HttpMessage message = createAlertMessage();
        HistoryReference href = mock(HistoryReference.class);
        given(message.getHistoryRef()).willReturn(href);
        int sourceHistoryId = 42;
        given(href.getHistoryId()).willReturn(sourceHistoryId);

        plugin.init(message, hostProcess);
        plugin.newAlert().setUri("uri").setMessage(message).raise();

        Alert alert = getRaisedAlert(hostProcess);
        assertThat(alert.getSourceHistoryId(), is(equalTo(sourceHistoryId)));
    }

    @Test
    void shouldFailToSaveToConfigIfConfigNotSet() {

        AbstractPlugin plugin = createAbstractPlugin();
        Configuration config = new ZapXmlConfiguration();

        assertThrows(NullPointerException.class, () -> plugin.saveTo(config));
    }

    @Test
    void shouldSaveToConfig() {

        AbstractPlugin plugin = createAbstractPluginWithConfig(10);
        plugin.setAlertThreshold(Plugin.AlertThreshold.HIGH);
        plugin.setAttackStrength(Plugin.AttackStrength.INSANE);
        Configuration config = new ZapXmlConfiguration();
        String basePropertyKey = "plugins.p" + plugin.getId() + ".";

        plugin.saveTo(config);

        assertThat(config.getString(basePropertyKey + "enabled"), is(equalTo("true")));
        assertThat(
                config.getString(basePropertyKey + "level"),
                is(equalTo(Plugin.AlertThreshold.HIGH.name())));
        assertThat(
                config.getString(basePropertyKey + "strength"),
                is(equalTo(Plugin.AttackStrength.INSANE.name())));
    }

    @Test
    void shouldCheckPage200WithParent() {

        CustomPage.Type type = CustomPage.Type.OK_200;
        given(parent.isCustomPage(message, type)).willReturn(true);
        given(parent.getAnalyser()).willReturn(analyser);
        plugin.init(message, parent);

        boolean result = plugin.isPage200(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, type);
        verifyNoInteractions(analyser);
    }

    @Test
    void isPage200ShouldReturnFalseIfCustomPage404Matches() {

        CustomPage.Type type = CustomPage.Type.OK_200;
        given(parent.isCustomPage(message, type)).willReturn(true);
        given(parent.isCustomPage(message, CustomPage.Type.NOTFOUND_404)).willReturn(true);
        given(parent.getAnalyser()).willReturn(analyser);
        plugin.init(message, parent);

        boolean result = plugin.isPage200(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verifyNoInteractions(analyser);
    }

    @Test
    void isPage200ShouldReturnFalseIfCustomPage500Matches() {

        CustomPage.Type type = CustomPage.Type.OK_200;
        given(parent.isCustomPage(message, type)).willReturn(true);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(true);
        given(parent.getAnalyser()).willReturn(analyser);
        plugin.init(message, parent);

        boolean result = plugin.isPage200(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
        verifyNoInteractions(analyser);
    }

    @Test
    void shouldCheckPage404WithParent() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        given(parent.isCustomPage(message, type)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPage404(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, type);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldCheckPage404WithParentAndFallbacktoAnalyser(boolean expectedResult) {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.getAnalyser()).willReturn(analyser);
        plugin.init(message, parent);

        given(analyser.isFileExist(message)).willReturn(!expectedResult);

        boolean result = plugin.isPage404(message);

        assertThat(result, is(equalTo(expectedResult)));
        verify(parent).isCustomPage(message, type);
        verify(analyser).isFileExist(message);
    }

    @Test
    void isPage404ShouldReturnTrueIfNoCustomPageMatchButStatusCode404() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(404);
        given(parent.isCustomPage(message, type)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPage404(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isPage404ShouldReturnTrueIfCustomPageMatches() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPage404(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isPage404ShouldReturnTrueIfCustomPageDoesNotMatchAndAnalyserIndicates404() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(404);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.OK_200)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(false);
        given(parent.getAnalyser()).willReturn(analyser);
        given(parent.getAnalyser().isFileExist(message)).willReturn(false);
        plugin.init(message, parent);

        boolean result = plugin.isPage404(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isPage404ShouldReturnFalseIfNoStatusCodeOrCustomPageMatchesAndAnalyserIndicates200() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(302);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.OK_200)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(false);
        given(parent.getAnalyser()).willReturn(analyser);
        given(parent.getAnalyser().isFileExist(message)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPage404(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isPage404ShouldReturnTrueIfNoStatusCodeOrCustomPageMatchesAndAnalyserIndicates404() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(302);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.OK_200)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(false);
        given(parent.getAnalyser()).willReturn(analyser);
        given(parent.getAnalyser().isFileExist(message)).willReturn(false);
        plugin.init(message, parent);

        boolean result = plugin.isPage404(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isPage404ShouldReturnFalseIfNoStatusCodeOrCustomPageMatchesButCustomPage200Does() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(302);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.OK_200)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPage404(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
    }

    @Test
    void isPage404ShouldReturnFalseIfNoStatusCodeOrCustomPageMatchesButCustomPage500Does() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(302);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPage404(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
    }

    @Test
    void shouldCheckPage500WithParent() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        given(parent.isCustomPage(message, type)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPage500(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isPage500ShouldReturnTrueIfNoCustomPageMatchButStatusCode500() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(500);
        given(parent.isCustomPage(message, type)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPage500(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isPage500ShouldReturnTrueIfCustomPageMatches() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPage500(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isPage500ShouldReturnTrueIfCustomPageDoesNotMatchesButStatusCodeDoes() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(500);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.OK_200)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.NOTFOUND_404)).willReturn(false);
        plugin.init(message, parent);

        boolean result = plugin.isPage500(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isPage500ShouldReturnFalseIfNoStatusCodeOrCustomPageMatches() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(false);
        plugin.init(message, parent);

        boolean result = plugin.isPage500(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isPage500ShouldReturnFalseIfNoStatusCodeOrCustomPageMatchesButCustomPage200Does() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(302);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.OK_200)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPage500(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
    }

    @Test
    void isPage500ShouldReturnFalseIfNoStatusCodeOrCustomPageMatchesButCustomPage404Does() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(302);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.NOTFOUND_404)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPage500(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldCheckPageOtherWithParent(boolean expectedResult) {

        CustomPage.Type type = CustomPage.Type.OTHER;
        given(parent.isCustomPage(message, type)).willReturn(expectedResult);
        plugin.init(message, parent);

        boolean result = plugin.isPageOther(message);

        assertThat(result, is(equalTo(expectedResult)));
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void shouldCheckAuthIssueWithParent() {

        CustomPage.Type type = CustomPage.Type.AUTH_4XX;
        given(parent.isCustomPage(message, type)).willReturn(true);
        given(parent.getAnalyser()).willReturn(analyser);
        plugin.init(message, parent);

        boolean result = plugin.isPageAuthIssue(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, type);
        verifyNoInteractions(analyser);
    }

    @Test
    void isPageAuthIssueShouldReturnTrueIfCustomPageMatches() {

        CustomPage.Type type = CustomPage.Type.AUTH_4XX;
        HttpMessage message = new HttpMessage();
        given(parent.isCustomPage(message, type)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isPageAuthIssue(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isPageAuthIssueShouldReturnFalseIfCustomPage200Matches() {

        CustomPage.Type type = CustomPage.Type.AUTH_4XX;
        given(parent.isCustomPage(message, type)).willReturn(true);
        given(parent.isCustomPage(message, CustomPage.Type.OK_200)).willReturn(true);
        given(parent.getAnalyser()).willReturn(analyser);
        plugin.init(message, parent);

        boolean result = plugin.isPageAuthIssue(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verifyNoInteractions(analyser);
    }

    @Test
    void isSuccessShouldReturnTrueIfCustomPage200Matches() {

        CustomPage.Type type = CustomPage.Type.OK_200;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(302);
        given(parent.isCustomPage(message, CustomPage.Type.NOTFOUND_404)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(false);
        given(parent.isCustomPage(message, type)).willReturn(true);
        given(analyser.isFileExist(message)).willReturn(false);
        plugin.init(message, parent);

        boolean result = plugin.isSuccess(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isSuccessShouldReturnTrueIfStatusCodeMatches() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(204);
        plugin.init(message, parent);
        given(parent.isCustomPage(message, CustomPage.Type.NOTFOUND_404)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(false);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.getAnalyser()).willReturn(analyser);
        given(parent.getAnalyser().isFileExist(message)).willReturn(false);

        boolean result = plugin.isSuccess(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isSuccessShouldReturnFalseIfNoStatusCodeNorCustomPageMatchesButAnalyserIndicates200() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(302);
        given(parent.isCustomPage(message, CustomPage.Type.NOTFOUND_404)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(false);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.getAnalyser()).willReturn(analyser);
        given(parent.getAnalyser().isFileExist(message)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isSuccess(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isSuccessShouldReturnFalseIfNoStatusCodeNorCustomPageMatchesAndAnalyserIndicates404() {

        CustomPage.Type type = CustomPage.Type.OK_200;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(302);
        given(parent.isCustomPage(message, CustomPage.Type.NOTFOUND_404)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(false);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.getAnalyser()).willReturn(analyser);
        given(parent.getAnalyser().isFileExist(message)).willReturn(false);
        plugin.init(message, parent);

        boolean result = plugin.isSuccess(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isSuccessShouldReturnFalseIfCustomPage404Matches() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(true);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(false);
        given(parent.getAnalyser()).willReturn(analyser);
        plugin.init(message, parent);

        boolean result = plugin.isSuccess(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
    }

    @Test
    void isSuccessShouldReturnFalseIfCustomPage500Matches() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(true);
        given(parent.getAnalyser()).willReturn(analyser);
        given(parent.getAnalyser().isFileExist(message)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isSuccess(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
    }

    @Test
    void isClientErrorShouldReturnTrueIfCustomPage404Matches() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(true);
        given(analyser.isFileExist(message)).willReturn(false);
        plugin.init(message, parent);

        boolean result = plugin.isClientError(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isClientErrorShouldReturnTrueIfStatusCodeMatches() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(403);
        plugin.init(message, parent);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.OK_200)).willReturn(false);
        given(parent.getAnalyser()).willReturn(analyser);
        given(parent.getAnalyser().isFileExist(message)).willReturn(false);

        boolean result = plugin.isClientError(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, type);
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
    }

    @Test
    void isClientErrorShouldReturnTrueIfNoStatusCodeOrCustomPageMatchesButAnalyserIndicates404() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.getAnalyser()).willReturn(analyser);
        given(parent.getAnalyser().isFileExist(message)).willReturn(false);
        plugin.init(message, parent);

        boolean result = plugin.isClientError(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isClientErrorShouldReturnFalseIfNoStatusCodeOrCustomPageMatchesButAnalyserIndicates200() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.getAnalyser()).willReturn(analyser);
        given(parent.getAnalyser().isFileExist(message)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isClientError(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isClientErrorShouldReturnFalseIfCustomPage200Matches() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.OK_200)).willReturn(true);
        given(parent.getAnalyser()).willReturn(analyser);
        plugin.init(message, parent);

        boolean result = plugin.isClientError(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
    }

    @Test
    void isClientErrorShouldReturnFalseIfCustomPage500Matches() {

        CustomPage.Type type = CustomPage.Type.NOTFOUND_404;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.ERROR_500)).willReturn(true);
        given(parent.getAnalyser()).willReturn(analyser);
        given(parent.getAnalyser().isFileExist(message)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isClientError(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.ERROR_500);
    }

    @Test
    void isServerErrorShouldReturnTrueIfCustomPage500Matches() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isServerError(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isServerErrorShouldReturnTrueIfStatusCodeMatches() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(503);
        plugin.init(message, parent);
        given(parent.isCustomPage(message, type)).willReturn(false);

        boolean result = plugin.isServerError(message);

        assertThat(result, is(equalTo(true)));
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isServerErrorShouldReturnFalseIfNoStatusCodeOrCustomPageMatches() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        HttpMessage message = new HttpMessage();
        message.getResponseHeader().setStatusCode(200);
        given(parent.isCustomPage(message, type)).willReturn(false);
        plugin.init(message, parent);

        boolean result = plugin.isServerError(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
        verify(parent).isCustomPage(message, type);
    }

    @Test
    void isServerErrorShouldReturnFalseIfCustomPage200Matches() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        HttpMessage message = new HttpMessage();
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.OK_200)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isServerError(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.OK_200);
    }

    @Test
    void isServerErrorShouldReturnFalseIfCustomPage404Matches() {

        CustomPage.Type type = CustomPage.Type.ERROR_500;
        HttpMessage message = new HttpMessage();
        given(parent.isCustomPage(message, type)).willReturn(false);
        given(parent.isCustomPage(message, CustomPage.Type.NOTFOUND_404)).willReturn(true);
        plugin.init(message, parent);

        boolean result = plugin.isServerError(message);

        assertThat(result, is(equalTo(false)));
        verify(parent).isCustomPage(message, CustomPage.Type.NOTFOUND_404);
    }

    @Test
    void shouldSendMessageWithScanRuleIdHeaderIfEnabled() throws IOException {

        AbstractPlugin plugin = createDefaultPlugin();
        ScannerParam scannerParam = mock(ScannerParam.class);
        given(scannerParam.isInjectPluginIdInHeader()).willReturn(true);
        given(parent.getScannerParam()).willReturn(scannerParam);
        HttpSender httpSender = mock(HttpSender.class);
        given(parent.getHttpSender()).willReturn(httpSender);
        plugin.init(message, parent);
        HttpMessage message = new HttpMessage(new URI("http:

        plugin.sendAndReceive(message, true, true);

        assertThat(
                message.getRequestHeader().getHeader(HttpHeader.X_ZAP_SCAN_ID),
                is(equalTo("123456789")));
    }

    @Test
    void shouldSendMessageWithoutScanRuleIdHeaderIfDisabled() throws IOException {

        AbstractPlugin plugin = createDefaultPlugin();
        ScannerParam scannerParam = mock(ScannerParam.class);
        given(scannerParam.isInjectPluginIdInHeader()).willReturn(false);
        given(parent.getScannerParam()).willReturn(scannerParam);
        HttpSender httpSender = mock(HttpSender.class);
        given(parent.getHttpSender()).willReturn(httpSender);
        plugin.init(message, parent);
        HttpMessage message = new HttpMessage(new URI("http:

        plugin.sendAndReceive(message, true, true);

        assertThat(message.getRequestHeader().getHeader(HttpHeader.X_ZAP_SCAN_ID), is(nullValue()));
    }

    @ParameterizedTest
    @MethodSource("methodsNoEnclosedContent")
    void shouldNotAddContentLenthHeaderWhenNotExpected(String method) {

        HttpMessage message = messageWithMethod(method);

        plugin.updateRequestContentLength(message);

        assertContentLength(message.getRequestHeader(), null);
    }

    @ParameterizedTest
    @MethodSource("methodsNoEnclosedContent")
    void shouldRemoveExistingContentLengthHeaderWhenNotExpectedNorNeeded(String method) {

        HttpMessage message = messageWithMethod(method);
        message.getRequestHeader().setContentLength(1234);

        plugin.updateRequestContentLength(message);

        assertContentLength(message.getRequestHeader(), null);
    }

    @ParameterizedTest
    @MethodSource("allMethods")
    void shouldAddContentLengthHeaderWhenNeeded(String method) {

        HttpMessage message = messageWithMethod(method);
        message.setRequestBody("1234");

        plugin.updateRequestContentLength(message);

        assertContentLength(message.getRequestHeader(), "4");
    }

    @ParameterizedTest
    @MethodSource("allMethodsExceptNoEnclosedContent")
    void shouldAddZeroContentLengthHeaderWhenNeeded(String method) {

        HttpMessage message = messageWithMethod(method);

        plugin.updateRequestContentLength(message);

        assertContentLength(message.getRequestHeader(), "0");
    }

    @ParameterizedTest
    @MethodSource("allMethods")
    void shouldUpdateExistingContentLengthHeaderWhenNeeded(String method) {

        HttpMessage message = messageWithMethod(method);
        message.setRequestBody("1234");
        message.getRequestHeader().setContentLength(42);

        plugin.updateRequestContentLength(message);

        assertContentLength(message.getRequestHeader(), "4");
    }

    private static void assertContentLength(HttpHeader header, String value) {
        assertThat(header.getHeader(HttpHeader.CONTENT_LENGTH), is(equalTo(value)));
    }

    private static HttpMessage messageWithMethod(String method) {
        try {
            String header =
                    method
                            + (HttpRequestHeader.CONNECT.equalsIgnoreCase(method)
                                    ? " example.com "
                                    : " / ")
                            + "HTTP/1.1";
            return new HttpMessage(new HttpRequestHeader(header));
        } catch (HttpMalformedHeaderException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<String> allMethods() {
        return Stream.of(HttpRequestHeader.METHODS);
    }

    private static Stream<String> methodsNoEnclosedContent() {
        return METHODS_NO_ENCLOSED_CONTENT.stream();
    }

    private static Stream<String> allMethodsExceptNoEnclosedContent() {
        return allMethods().filter(e -> !METHODS_NO_ENCLOSED_CONTENT.contains(e));
    }

    private static HttpMessage createAlertMessage() {
        return createAlertMessage(null);
    }

    private static HttpMessage createAlertMessage(String requestUri) {
        HttpMessage message = mock(HttpMessage.class);
        HttpRequestHeader requestHeader = mock(HttpRequestHeader.class);
        when(message.getRequestHeader()).thenReturn(requestHeader);
        if (requestUri != null) {
            URI uri = mock(URI.class);
            when(uri.toString()).thenReturn(requestUri);
            when(requestHeader.getURI()).thenReturn(uri);
        }
        when(message.getRequestBody()).thenReturn(mock(HttpRequestBody.class));
        return message;
    }

    private static Alert getRaisedAlert(HostProcess hostProcess) {
        ArgumentCaptor<Alert> arg = ArgumentCaptor.forClass(Alert.class);
        verify(hostProcess).alertFound(arg.capture());
        return arg.getValue();
    }
}
