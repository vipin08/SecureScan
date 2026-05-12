package org.zaproxy.zap.extension.sessions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.extension.ExtensionHook;
import org.zaproxy.zap.WithConfigsTest;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.session.CookieBasedSessionManagementMethodType.CookieBasedSessionManagementMethod;
import org.zaproxy.zap.session.HttpAuthSessionManagementMethodType.HttpAuthSessionManagementMethod;
import org.zaproxy.zap.session.ScriptBasedSessionManagementMethodType;
import org.zaproxy.zap.session.ScriptBasedSessionManagementMethodType.ScriptBasedSessionManagementMethod;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class ExtensionSessionManagementUnitTest extends WithConfigsTest {

    private ExtensionSessionManagement extSessMgmt;

    @BeforeEach
    void setUp() throws Exception {
        ScriptBasedSessionManagementMethodType.setExtensionScript(null);
        extSessMgmt = new ExtensionSessionManagement();
        extSessMgmt.hook(mock(ExtensionHook.class));
    }

    @Test
    void shouldImportContextWithNoSessionMgmtType() throws ConfigurationException {

        Context context = mock(Context.class);
        Configuration config = new ZapXmlConfiguration();

        extSessMgmt.importContextData(context, config);

        verify(context, times(0)).setSessionManagementMethod(any());
    }

    @Test
    void shouldImportContextWithCookieSessionMgmtType() throws ConfigurationException {

        Context context = mock(Context.class);
        Configuration config = new ZapXmlConfiguration();
        int sessMgmtTypeId = 0;
        config.addProperty(ExtensionSessionManagement.CONTEXT_CONFIG_SESSION_TYPE, sessMgmtTypeId);

        extSessMgmt.importContextData(context, config);

        verify(context).setSessionManagementMethod(any(CookieBasedSessionManagementMethod.class));
    }

    @Test
    void shouldImportContextWithHttpSessionMgmtType() throws ConfigurationException {

        Context context = mock(Context.class);
        Configuration config = new ZapXmlConfiguration();
        int sessMgmtTypeId = 1;
        config.addProperty(ExtensionSessionManagement.CONTEXT_CONFIG_SESSION_TYPE, sessMgmtTypeId);

        extSessMgmt.importContextData(context, config);

        verify(context).setSessionManagementMethod(any(HttpAuthSessionManagementMethod.class));
    }

    @Test
    void shouldImportContextWithScriptSessionMgmtType() throws ConfigurationException {

        Context context = mock(Context.class);
        Configuration config = new ZapXmlConfiguration();
        int sessMgmtTypeId = 2;
        config.addProperty(ExtensionSessionManagement.CONTEXT_CONFIG_SESSION_TYPE, sessMgmtTypeId);

        extSessMgmt.importContextData(context, config);

        verify(context).setSessionManagementMethod(any(ScriptBasedSessionManagementMethod.class));
    }

    @Test
    void shouldImportContextWithUnknownSessionMgmtType() throws ConfigurationException {

        Context context = mock(Context.class);
        Configuration config = new ZapXmlConfiguration();
        int sessMgmtTypeId = 100;
        config.addProperty(ExtensionSessionManagement.CONTEXT_CONFIG_SESSION_TYPE, sessMgmtTypeId);

        extSessMgmt.importContextData(context, config);

        verify(context, times(0)).setSessionManagementMethod(any());
    }
}
