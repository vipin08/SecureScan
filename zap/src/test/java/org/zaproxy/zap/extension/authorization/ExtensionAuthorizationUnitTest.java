package org.zaproxy.zap.extension.authorization;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class ExtensionAuthorizationUnitTest {

    private ExtensionAuthorization extensionAuthorization;

    @BeforeEach
    void setup() {
        extensionAuthorization = new ExtensionAuthorization();
    }

    @Test
    void shouldImportContextWithNoAuthorizationDetectionMethod() throws ConfigurationException {

        Context context = mock(Context.class);
        Configuration config = new ZapXmlConfiguration();

        extensionAuthorization.importContextData(context, config);

        verify(context, times(0)).setAuthorizationDetectionMethod(any());
    }

    @Test
    void shouldImportContextWithUnknownAuthorizationDetectionMethod()
            throws ConfigurationException {

        Context context = mock(Context.class);
        Configuration config = new ZapXmlConfiguration();
        config.setProperty("context.authorization.type", Integer.MIN_VALUE);

        extensionAuthorization.importContextData(context, config);

        verify(context, times(0)).setAuthorizationDetectionMethod(any());
    }
}
