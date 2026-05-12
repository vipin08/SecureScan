package org.parosproxy.paros.network;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.network.HttpSenderContext;
import org.zaproxy.zap.network.HttpSenderImpl;

class HttpSenderUnitTest {

    private HttpMessage msg;
    private HttpSenderImpl<HttpSenderContext> impl;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setup() {
        impl = mock(HttpSenderImpl.class);
        HttpSender.setImpl(impl);
    }

    @Test
    void shouldRestoreSavedStateAfterRemovingImplementation() {

        Object state = mock(Object.class);
        given(impl.saveState()).willReturn(state);
        HttpSenderImpl<?> otherImpl = mock(HttpSenderImpl.class);

        HttpSender.setImpl(null);
        HttpSender.setImpl(otherImpl);

        verify(otherImpl).restoreState(state);
    }

    @Test
    void shouldRestoreSavedStateReplacingImplementation() {

        Object state = mock(Object.class);
        given(impl.saveState()).willReturn(state);
        HttpSenderImpl<?> otherImpl = mock(HttpSenderImpl.class);

        HttpSender.setImpl(otherImpl);

        verify(otherImpl).restoreState(state);
    }

    @Test
    void shouldUseAndSendWithCreatedContext() throws IOException {

        HttpSenderContext createdCtx = mock(HttpSenderContext.class);
        given(impl.createContext(any(), anyInt())).willReturn(createdCtx);

        HttpSender httpSender = new HttpSender(1);
        httpSender.sendAndReceive(msg);

        verify(impl).createContext(httpSender, 1);
        verify(impl).getContext(httpSender);
        verify(impl).sendAndReceive(eq(createdCtx), any(), eq(msg), eq(null));
    }

    @Test
    void shouldUseAndSendWithGetContext() throws IOException {

        HttpSenderContext createdCtx = mock(HttpSenderContext.class);
        given(impl.createContext(any(), anyInt())).willReturn(createdCtx);
        HttpSenderContext getCtx = mock(HttpSenderContext.class);
        given(impl.getContext(any())).willReturn(getCtx);

        HttpSender httpSender = new HttpSender(1);
        httpSender.sendAndReceive(msg);

        verify(impl).createContext(httpSender, 1);
        verify(impl, times(3)).getContext(httpSender);
        verify(impl).sendAndReceive(eq(httpSender), any(), eq(msg), eq(null));
    }
}
