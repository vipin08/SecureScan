package org.zaproxy.zap.extension.httppanel.view.impl.models.http;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.nio.charset.Charset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.network.HttpBody;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMessage;

public abstract class BodyByteHttpPanelViewModelTest<T1 extends HttpHeader, T2 extends HttpBody> {

    private static final Charset DEFAULT_CHARSET = Charset.forName(HttpBody.DEFAULT_CHARSET);

    private static final byte[] BODY = "Body 123 ABC".getBytes(DEFAULT_CHARSET);
    private static final byte[] EMPTY_ARRAY = {};

    private AbstractHttpByteHttpPanelViewModel model;

    protected HttpMessage message;
    protected T1 header;
    protected T2 body;

    @BeforeEach
    void setup() {
        model = createModel();

        message = mock(HttpMessage.class);
        header = mock(getHeaderClass());
        body = mock(getBodyClass());

        given(body.getBytes()).willReturn(BODY);

        prepareMessage();
    }

    protected abstract AbstractHttpByteHttpPanelViewModel createModel();

    protected abstract Class<T1> getHeaderClass();

    protected abstract Class<T2> getBodyClass();

    protected abstract void prepareMessage();

    @Test
    void shouldGetEmptyDataFromNullMessage() {

        model.setMessage(null);

        byte[] data = model.getData();

        assertThat(data, is(EMPTY_ARRAY));
    }

    @Test
    void shouldGetDataFromBodyAsContent() {

        given(body.getContent()).willReturn(BODY);
        model.setMessage(message);

        byte[] data = model.getData();

        assertThat(data, is(equalTo(BODY)));
    }

    @Test
    void shouldNotSetDataWithNullMessage() {

        model.setMessage(null);

        assertDoesNotThrow(() -> model.setData(BODY));
    }

    @Test
    void shouldSetDataIntoBodyAsContent() {

        model.setMessage(message);
        byte[] otherBodyContent = "Other Body".getBytes(DEFAULT_CHARSET);

        model.setData(otherBodyContent);

        verify(body).setContent(otherBodyContent);
        verify(header, times(0)).setContentLength(anyInt());
    }
}
