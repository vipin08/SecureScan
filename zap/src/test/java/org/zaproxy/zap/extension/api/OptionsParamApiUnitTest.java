package org.zaproxy.zap.extension.api;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.FileConfiguration;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class OptionsParamApiUnitTest {

    @Test
    void shouldNotHaveConfigByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.getConfig(), is(equalTo(null)));
    }

    @Test
    void shouldHaveEnabledStateByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.isEnabled(), is(equalTo(true)));
    }

    @Test
    void shouldFailToSetEnabledStateWithoutConfig() {

        OptionsParamApi param = new OptionsParamApi();

        assertThrows(NullPointerException.class, () -> param.setEnabled(true));
    }

    @Test
    void shouldSetEnabledStateWithConfig() {

        OptionsParamApi param = createOptionsParamApiWithConfig();

        param.setEnabled(false);

        assertThat(param.isEnabled(), is(equalTo(false)));
        assertThat(param.getConfig().getBoolean(OptionsParamApi.ENABLED), is(equalTo(false)));
    }

    @Test
    void shouldHaveSecureOnlyDisabledByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.isSecureOnly(), is(equalTo(false)));
    }

    @Test
    void shouldFailToSetSecureOnlyWithoutConfig() {

        OptionsParamApi param = new OptionsParamApi();

        assertThrows(NullPointerException.class, () -> param.setSecureOnly(true));
    }

    @Test
    void shouldSetSecureOnlyWithConfig() {

        OptionsParamApi param = createOptionsParamApiWithConfig();

        param.setSecureOnly(true);

        assertThat(param.isSecureOnly(), is(equalTo(true)));
        assertThat(param.getConfig().getBoolean(OptionsParamApi.SECURE_ONLY), is(equalTo(true)));
    }

    @Test
    void shouldHaveKeyEnabledByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.isDisableKey(), is(equalTo(false)));
    }

    @Test
    void shouldFailToSetDisableKeyWithoutConfig() {

        OptionsParamApi param = new OptionsParamApi();

        assertThrows(NullPointerException.class, () -> param.setDisableKey(true));
    }

    @Test
    void shouldSetDisableKeyWithConfig() {

        OptionsParamApi param = createOptionsParamApiWithConfig();

        param.setDisableKey(true);

        assertThat(param.isEnabled(), is(equalTo(true)));
        assertThat(param.getConfig().getBoolean(OptionsParamApi.DISABLE_KEY), is(equalTo(true)));
    }

    @Test
    void shouldHaveIncErrorDetailsDisabledByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.isIncErrorDetails(), is(equalTo(false)));
    }

    @Test
    void shouldFailToSetIncErrorDetailsWithoutConfig() {

        OptionsParamApi param = new OptionsParamApi();

        assertThrows(NullPointerException.class, () -> param.setIncErrorDetails(true));
    }

    @Test
    void shouldSetIncErrorDetailsWithConfig() {

        OptionsParamApi param = createOptionsParamApiWithConfig();

        param.setIncErrorDetails(true);

        assertThat(param.isIncErrorDetails(), is(equalTo(true)));
        assertThat(
                param.getConfig().getBoolean(OptionsParamApi.INC_ERROR_DETAILS), is(equalTo(true)));
    }

    @Test
    void shouldHaveAutofillKeyDisabledByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.isAutofillKey(), is(equalTo(false)));
    }

    @Test
    void shouldFailToSetAutofillKeyWithoutConfig() {

        OptionsParamApi param = new OptionsParamApi();

        assertThrows(NullPointerException.class, () -> param.setAutofillKey(true));
    }

    @Test
    void shouldSetAutofillKeyWithConfig() {

        OptionsParamApi param = createOptionsParamApiWithConfig();

        param.setAutofillKey(true);

        assertThat(param.isAutofillKey(), is(equalTo(true)));
        assertThat(param.getConfig().getBoolean(OptionsParamApi.AUTOFILL_KEY), is(equalTo(true)));
    }

    @Test
    void shouldHaveEnableJSONPDisabledByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.isEnableJSONP(), is(equalTo(false)));
    }

    @Test
    void shouldFailToSetEnableJSONPWithoutConfig() {

        OptionsParamApi param = new OptionsParamApi();

        assertThrows(NullPointerException.class, () -> param.setEnableJSONP(true));
    }

    @Test
    void shouldSetEnableJSONPWithConfig() {

        OptionsParamApi param = createOptionsParamApiWithConfig();

        param.setEnableJSONP(true);

        assertThat(param.isEnableJSONP(), is(equalTo(true)));
        assertThat(param.getConfig().getBoolean(OptionsParamApi.ENABLE_JSONP), is(equalTo(true)));
    }

    @Test
    void shouldHaveReportPermErrorsDisabledByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.isReportPermErrors(), is(equalTo(false)));
    }

    @Test
    void shouldFailToSetReportPermErrorsWithoutConfig() {

        OptionsParamApi param = new OptionsParamApi();

        assertThrows(NullPointerException.class, () -> param.setReportPermErrors(true));
    }

    @Test
    void shouldSetReportPermErrorsWithConfig() {

        OptionsParamApi param = createOptionsParamApiWithConfig();

        param.setReportPermErrors(true);

        assertThat(param.isReportPermErrors(), is(equalTo(true)));
        assertThat(
                param.getConfig().getBoolean(OptionsParamApi.REPORT_PERM_ERRORS),
                is(equalTo(true)));
    }

    @Test
    void shouldHaveNonceTimeToLiveInSecsSetTo5MinsByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.getNonceTimeToLiveInSecs(), is(equalTo(5 * 60)));
    }

    @Test
    void shouldHaveNoKeyForViewsOrSafeOthersDisabledByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.isNoKeyForSafeOps(), is(equalTo(false)));
    }

    @Test
    void shouldFailToSetNoKeyForViewsOrSafeOthersWithoutConfig() {

        OptionsParamApi param = new OptionsParamApi();

        assertThrows(NullPointerException.class, () -> param.setNoKeyForSafeOps(true));
    }

    @Test
    void shouldSetNoKeyForViewsOrSafeOthersWithConfig() {

        OptionsParamApi param = createOptionsParamApiWithConfig();

        param.setNoKeyForSafeOps(true);

        assertThat(param.isNoKeyForSafeOps(), is(equalTo(true)));
        assertThat(
                param.getConfig().getBoolean(OptionsParamApi.NO_KEY_FOR_SAFE_OPS),
                is(equalTo(true)));
    }

    @Test
    void shouldHaveEmptyRealKeyByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.getRealKey(), is(emptyString()));
    }

    @Test
    void shouldHaveGeneratedKeyByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        assertThat(param.getKey(), is(not(equalTo(""))));
    }

    @Test
    void shouldFailToSetKeyWithoutConfig() {

        OptionsParamApi param = new OptionsParamApi();

        assertThrows(NullPointerException.class, () -> param.setKey(""));
    }

    @Test
    void shouldSetKeyWithConfig() {

        OptionsParamApi param = createOptionsParamApiWithConfig();
        String apiKey = "Key";

        param.setKey(apiKey);

        assertThat(param.getKey(), is(equalTo(apiKey)));
        assertThat(param.getConfig().getString(OptionsParamApi.API_KEY), is(equalTo(apiKey)));
    }

    @Test
    void shouldSaveGeneratedKeyWithConfig() {

        OptionsParamApi param = new OptionsParamApi();
        Configuration conf = new Configuration();
        param.load(conf);
        param.setKey(null);

        String key = param.getKey();

        assertThat(key, is(not(equalTo(""))));
        assertThat(conf.getString(OptionsParamApi.API_KEY), is(equalTo(key)));
        assertThat(conf.isSaved(), is(equalTo(true)));
    }

    @Test
    void shouldReturnEmptyKeyIfKeyDisabled() {

        OptionsParamApi param = createOptionsParamApiWithConfig();
        param.setDisableKey(true);
        param.setKey("Key");

        String key = param.getKey();

        assertThat(key, is(equalTo("")));
        assertThat(param.getRealKey(), is(equalTo("Key")));
    }

    @Test
    void shouldParseLoadedFileConfiguration() {

        OptionsParamApi param = new OptionsParamApi();
        FileConfiguration config = createTestConfig();

        param.load(config);

        assertThat(param.isEnabled(), is(equalTo(false)));
        assertThat(param.isSecureOnly(), is(equalTo(true)));
        assertThat(param.isDisableKey(), is(equalTo(true)));
        assertThat(param.isIncErrorDetails(), is(equalTo(true)));
        assertThat(param.isAutofillKey(), is(equalTo(true)));
        assertThat(param.isEnableJSONP(), is(equalTo(true)));
        assertThat(param.getRealKey(), is(equalTo("ApiKey")));
        assertThat(param.isFileTransferAllowed(), is(equalTo(false)));
        assertThat(param.getTransferDir(), is(equalTo("/tmp")));
    }

    @Test
    void shouldBeCloneableByDefault() {

        OptionsParamApi param = new OptionsParamApi();

        OptionsParamApi clone = param.clone();

        assertThat(clone, is(notNullValue()));
        assertThat(param.isEnabled(), is(equalTo(true)));
        assertThat(param.isSecureOnly(), is(equalTo(false)));
        assertThat(param.isDisableKey(), is(equalTo(false)));
        assertThat(param.isIncErrorDetails(), is(equalTo(false)));
        assertThat(param.isAutofillKey(), is(equalTo(false)));
        assertThat(param.isEnableJSONP(), is(equalTo(false)));
        assertThat(param.getRealKey(), is(equalTo("")));
        assertThat(param.isFileTransferAllowed(), is(equalTo(false)));
    }

    @Test
    void shouldHaveLoadedConfigsAfterCloning() {

        OptionsParamApi param = new OptionsParamApi();
        FileConfiguration config = createTestConfig();
        param.load(config);

        OptionsParamApi clone = param.clone();

        assertThat(clone, is(notNullValue()));
        assertThat(param.isEnabled(), is(equalTo(false)));
        assertThat(param.isSecureOnly(), is(equalTo(true)));
        assertThat(param.isDisableKey(), is(equalTo(true)));
        assertThat(param.isIncErrorDetails(), is(equalTo(true)));
        assertThat(param.isAutofillKey(), is(equalTo(true)));
        assertThat(param.isEnableJSONP(), is(equalTo(true)));
        assertThat(param.getRealKey(), is(equalTo("ApiKey")));
        assertThat(param.isFileTransferAllowed(), is(equalTo(false)));
        assertThat(param.getTransferDir(), is(equalTo("/tmp")));
    }

    @Test
    void shouldUseDefaultValuesWhenLoadingFileConfigurationWithInvalidValues() {

        OptionsParamApi param = new OptionsParamApi();
        FileConfiguration config = createTestConfigWithInvalidValues();

        param.load(config);

        assertThat(param.isEnabled(), is(equalTo(true)));
        assertThat(param.isSecureOnly(), is(equalTo(false)));
        assertThat(param.isDisableKey(), is(equalTo(false)));
        assertThat(param.isIncErrorDetails(), is(equalTo(false)));
        assertThat(param.isAutofillKey(), is(equalTo(false)));
        assertThat(param.isEnableJSONP(), is(equalTo(false)));
        assertThat(param.getRealKey(), is(equalTo("")));
        assertThat(param.isFileTransferAllowed(), is(equalTo(false)));
        assertThat(
                param.getTransferDir(),
                is(equalTo(new File(Constant.getZapHome(), "transfer").getAbsolutePath())));
    }

    @Test
    void shouldDefaultToNoPersistentCallbacks() {

        OptionsParamApi param = new OptionsParamApi();

        param.load(new ZapXmlConfiguration());

        assertThat(param.getPersistentCallBacks().size(), is(equalTo(0)));
    }

    @Test
    void shouldLoadPersistentCallbacks() {

        OptionsParamApi param = new OptionsParamApi();
        ZapXmlConfiguration config = new ZapXmlConfiguration();
        String url1 = "https:
        String url2 = "https:
        config.setProperty("api.callbacks.callback(0).url", url1);
        config.setProperty("api.callbacks.callback(0).prefix", "test1");
        config.setProperty("api.callbacks.callback(1).url", url2);
        config.setProperty("api.callbacks.callback(1).prefix", "test2");

        param.load(config);

        assertThat(param.getPersistentCallBacks().size(), is(equalTo(2)));
        Map<String, String> map = param.getPersistentCallBacks();
        assertThat(map.get(url1), is(equalTo("test1")));
        assertThat(map.get(url2), is(equalTo("test2")));
    }

    @Test
    void shouldSavePersistentCallbacks() {

        OptionsParamApi param = new OptionsParamApi();
        String url1 = "https:
        String url2 = "https:

        ZapXmlConfiguration config = new ZapXmlConfiguration();
        param.load(config);
        param.addPersistantCallBack(url1, "test1");
        param.addPersistantCallBack(url2, "test2");
        List<HierarchicalConfiguration> fields =
                ((HierarchicalConfiguration) config).configurationsAt(OptionsParamApi.CALLBACK_KEY);
        Map<String, String> confMap = new HashMap<>();
        for (HierarchicalConfiguration sub : fields) {
            confMap.put(sub.getString(".url", ""), sub.getString(".prefix", ""));
        }

        Map<String, String> cbMap = param.getPersistentCallBacks();
        assertThat(cbMap.size(), is(equalTo(2)));
        assertThat(cbMap.get(url1), is(equalTo("test1")));
        assertThat(cbMap.get(url2), is(equalTo("test2")));
        assertThat(fields.size(), is(equalTo(2)));
        assertThat(confMap.size(), is(equalTo(2)));
        assertThat(confMap.get(url1), is(equalTo("test1")));
        assertThat(confMap.get(url2), is(equalTo("test2")));
        assertThat(config.getProperty("api.callbacks.callback(0).url"), is(equalTo(url2)));
        assertThat(config.getProperty("api.callbacks.callback(0).prefix"), is(equalTo("test2")));
        assertThat(config.getProperty("api.callbacks.callback(1).url"), is(equalTo(url1)));
        assertThat(config.getProperty("api.callbacks.callback(1).prefix"), is(equalTo("test1")));
    }

    @Test
    void shouldRemovePersistentCallbacks() {

        OptionsParamApi param = new OptionsParamApi();
        ZapXmlConfiguration config = new ZapXmlConfiguration();
        String url = "https:
        config.setProperty(OptionsParamApi.CALLBACK_KEY + ".url", url);
        config.setProperty(OptionsParamApi.CALLBACK_KEY + ".prefix", "test");

        param.load(config);
        String val1 = param.removePersistantCallBack(url);

        String val2 = param.removePersistantCallBack(url);

        assertThat(param.getPersistentCallBacks().size(), is(equalTo(0)));
        assertThat(val1, is(equalTo("test")));
        assertThat(val2, is(equalTo(null)));
    }

    @Test
    void shouldNotSetFileTransferIfNoApiKey() {

        OptionsParamApi param = createOptionsParamApiWithConfig();

        param.setDisableKey(true);
        param.setFileTransferAllowed(true);

        assertThat(param.isDisableKey(), is(equalTo(true)));
        assertThat(param.isFileTransferAllowed(), is(equalTo(false)));
        assertThat(
                param.getConfig().containsKey(OptionsParamApi.FILE_TRANSFER), is(equalTo(false)));
    }

    @Test
    void shouldSetFileTransferIfApiKey() {

        OptionsParamApi param = createOptionsParamApiWithConfig();

        param.setDisableKey(false);
        param.setFileTransferAllowed(true);

        assertThat(param.isDisableKey(), is(equalTo(false)));
        assertThat(param.isFileTransferAllowed(), is(equalTo(true)));
        assertThat(param.getConfig().getBoolean(OptionsParamApi.FILE_TRANSFER), is(equalTo(true)));
    }

    @Test
    void shouldSetTransferDirectory() {

        OptionsParamApi param = createOptionsParamApiWithConfig();

        String dir = "/test/dir";
        param.setTransferDir(dir);

        assertThat(param.getTransferDir(), is(equalTo(dir)));
        assertThat(param.getConfig().getString(OptionsParamApi.TRANSFER_DIR), is(equalTo(dir)));
    }

    private static OptionsParamApi createOptionsParamApiWithConfig() {
        OptionsParamApi param = new OptionsParamApi();
        param.load(new ZapXmlConfiguration());
        return param;
    }

    private static FileConfiguration createTestConfig() {
        ZapXmlConfiguration config = new ZapXmlConfiguration();
        config.setProperty(OptionsParamApi.ENABLED, "false");
        config.setProperty(OptionsParamApi.SECURE_ONLY, "true");
        config.setProperty(OptionsParamApi.API_KEY, "ApiKey");
        config.setProperty(OptionsParamApi.DISABLE_KEY, "true");
        config.setProperty(OptionsParamApi.INC_ERROR_DETAILS, "true");
        config.setProperty(OptionsParamApi.AUTOFILL_KEY, "true");
        config.setProperty(OptionsParamApi.ENABLE_JSONP, "true");
        config.setProperty(OptionsParamApi.NO_KEY_FOR_SAFE_OPS, "true");
        config.setProperty(OptionsParamApi.REPORT_PERM_ERRORS, "true");
        config.setProperty(OptionsParamApi.FILE_TRANSFER, "false");
        config.setProperty(OptionsParamApi.TRANSFER_DIR, "/tmp");
        return config;
    }

    private static FileConfiguration createTestConfigWithInvalidValues() {
        ZapXmlConfiguration config = new ZapXmlConfiguration();
        config.setProperty(OptionsParamApi.ENABLED, "Not Boolean");
        config.setProperty(OptionsParamApi.SECURE_ONLY, "Not Boolean");
        config.setProperty(OptionsParamApi.DISABLE_KEY, "Not Boolean");
        config.setProperty(OptionsParamApi.INC_ERROR_DETAILS, "Not Boolean");
        config.setProperty(OptionsParamApi.AUTOFILL_KEY, "Not Boolean");
        config.setProperty(OptionsParamApi.ENABLE_JSONP, "Not Boolean");
        config.setProperty(OptionsParamApi.NO_KEY_FOR_SAFE_OPS, "Not Boolean");
        config.setProperty(OptionsParamApi.REPORT_PERM_ERRORS, "Not Boolean");
        config.setProperty(OptionsParamApi.FILE_TRANSFER, "Not Boolean");
        return config;
    }

    private static class Configuration extends ZapXmlConfiguration {

        private static final long serialVersionUID = 3822957830178644758L;

        private boolean saved;

        @Override
        public void save() throws ConfigurationException {
            saved = true;
        }

        boolean isSaved() {
            return saved;
        }
    }
}
