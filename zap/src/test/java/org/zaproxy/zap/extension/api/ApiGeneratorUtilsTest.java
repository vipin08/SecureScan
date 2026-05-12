package org.zaproxy.zap.extension.api;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.extension.ExtensionLoader;
import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.WithConfigsTest;
import org.zaproxy.zap.control.CoreFunctionality;

class ApiGeneratorUtilsTest extends WithConfigsTest {

    private Map<String, ApiImplementor> coreApis = new HashMap<>();

    @BeforeEach
    void loadCoreApis() throws Exception {
        Control.initSingletonForTesting(Model.getSingleton());
        ExtensionHook hook =
                new ExtensionHook(Model.getSingleton(), null) {
                    @Override
                    public void addApiImplementor(ApiImplementor apiImplementor) {
                        coreApis.put(apiImplementor.getPrefix(), apiImplementor);
                    }
                };
        ExtensionLoader extLoader = Control.getSingleton().getExtensionLoader();
        CoreFunctionality.getBuiltInExtensions()
                .forEach(
                        ext -> {
                            extLoader.addExtension(ext);
                            ext.init();
                            ext.initModel(Model.getSingleton());
                            ext.hook(hook);
                        });
    }

    @Test
    void shouldHaveAllCoreApisInApiGeneratorUtils() {

        Map<String, ApiImplementor> generatorApis =
                ApiGeneratorUtils.getAllImplementors().stream()
                        .collect(Collectors.toMap(ApiImplementor::getPrefix, Function.identity()));

        for (Entry<String, ApiImplementor> entry : coreApis.entrySet()) {
            ApiImplementor api = generatorApis.remove(entry.getKey());
            assertThat(
                    String.format("The API %s was not added to ApiGeneratorUtils.", entry.getKey()),
                    api,
                    is(notNullValue()));
            assertThat(
                    String.format("The API %s has no options in generator.", entry.getKey()),
                    api.hasApiOptions(),
                    is(entry.getValue().hasApiOptions()));
        }
        assertThat(
                "API(s) found in generator not present in ZAP.",
                generatorApis.keySet(),
                is(empty()));
    }
}
