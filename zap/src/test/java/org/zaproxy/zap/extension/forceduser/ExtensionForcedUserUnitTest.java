package org.zaproxy.zap.extension.forceduser;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.apache.commons.configuration.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.WithConfigsTest;
import org.zaproxy.zap.extension.users.ExtensionUserManagement;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.utils.I18N;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class ExtensionForcedUserUnitTest extends WithConfigsTest {

    private ExtensionForcedUser extensionForcedUser;

    @BeforeEach
    void setup() {
        Constant.messages = mock(I18N.class);

        extensionForcedUser = new ExtensionForcedUser();
    }

    @Test
    void shouldImportContextWithNoForcedUser() {

        Context context = mock(Context.class);
        Configuration config = new ZapXmlConfiguration();

        extensionForcedUser.importContextData(context, config);

        verify(context, times(0)).getId();
    }

    @Test
    void shouldNotImportContextWithUnknownForcedUser() {

        given(extensionLoader.getExtension(ExtensionUserManagement.class))
                .willReturn(new ExtensionUserManagement());
        Context context = mock(Context.class);
        Configuration config = new ZapXmlConfiguration();
        config.setProperty("context.forceduser", Integer.MIN_VALUE);

        assertThrows(
                IllegalStateException.class,
                () -> extensionForcedUser.importContextData(context, config));
    }
}
