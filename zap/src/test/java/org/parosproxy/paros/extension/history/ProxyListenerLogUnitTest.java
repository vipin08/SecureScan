package org.parosproxy.paros.extension.history;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ViewDelegate;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.utils.I18N;

class ProxyListenerLogUnitTest {

    private Model model;
    private ViewDelegate view;
    private ExtensionHistory extension;

    private ProxyListenerLog listener;

    @BeforeEach
    void setUp() {
        Constant.messages = mock(I18N.class);

        model = mock(Model.class);
        view = mock(ViewDelegate.class);
        extension = mock(ExtensionHistory.class);

        listener = new ProxyListenerLog(model, view, extension);
    }

    @AfterEach
    void cleanUp() {
        Constant.messages = null;
    }

    @Test
    void shouldNotModifyProxiedRequest() {

        HttpMessage msg = mock(HttpMessage.class);

        listener.onHttpRequestSend(msg);

        verifyNoInteractions(msg);
    }
}
