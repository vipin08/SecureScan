package org.zaproxy.zap.extension.httppanel.view.impl.models.http;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpBody;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.httppanel.InvalidMessageDataException;
import org.zaproxy.zap.utils.I18N;

public abstract class StringHttpPanelViewModelTest<T1 extends HttpHeader, T2 extends HttpBody> {

    private static final String HEADER = "Start Line\r\nHeader1: A\r\nHeader2: B";
    private static final String HEADER_WITH_SEPARATOR = HEADER + "\r\n\r\n";
    private static final String HEADER_LINEFEEDS = HEADER.replace(HttpHeader.CRLF, HttpHeader.LF);

    private static final String BODY = "Body\r\n 123\n ABC";

    protected AbstractHttpStringHttpPanelViewModel model;

    protected HttpMessage message;
    protected T1 header;
    protected T2 body;

    @BeforeEach
    void setup() {
        Constant.messages = mock(I18N.class);
        model = createModel();

        message = mock(HttpMessage.class);
        header = mock(getHeaderClass());
        body = mock(getBodyClass());

        prepareHeader();
        given(body.toString()).willReturn(BODY);

        prepareMessage();
    }

    protected abstract AbstractHttpStringHttpPanelViewModel createModel();

    protected abstract Class<T1> getHeaderClass();

    protected void prepareHeader() {
        given(header.toString()).willReturn(HEADER_WITH_SEPARATOR);
    }

    protected abstract void verifyHeader(String header) throws HttpMalformedHeaderException;

    protected abstract void headerThrowsHttpMalformedHeaderException()
            throws HttpMalformedHeaderException;

    protected abstract Class<T2> getBodyClass();

    protected abstract void prepareMessage();

    protected abstract void verifyBodySet(HttpMessage message, String body);

    protected abstract void verifyBodyNotSet(HttpMessage message);

    @Test
    void shouldGetEmptyDataFromNullMessage() {

        model.setMessage(null);

        String data = model.getData();

        assertThat(data, is(emptyString()));
    }

    @Test
    void shouldGetDataFromHeaderAndBody() {

        model.setMessage(message);

        String data = model.getData();

        assertThat(data, is(equalTo(HEADER_LINEFEEDS + "\n\n" + BODY)));
    }

    @Test
    void shouldNotSetDataWithNullMessage() {

        model.setMessage(null);

        assertDoesNotThrow(() -> model.setData(BODY));
    }

    @Test
    void shouldSetDataIntoHeaderAndBody() throws HttpMalformedHeaderException {

        model.setMessage(message);
        String otherHeaderContent = "Other Start Line\\r\\nHeader1: A\\r\\nHeader2: B";
        String otherBodyContent = "Other Body\r\n 123\n ABC";
        String data = otherHeaderContent + "\n\n" + otherBodyContent;
        given(body.length()).willReturn(otherBodyContent.length());

        model.setData(data);

        verifyHeader(otherHeaderContent);
        verify(header, times(0)).setContentLength(anyInt());
        verifyBodySet(message, otherBodyContent);
    }

    @Test
    void shouldThrowExceptionWhenSettingMalformedHeader() throws HttpMalformedHeaderException {

        model.setMessage(message);
        String otherHeaderContent = "Malformed Header";
        headerThrowsHttpMalformedHeaderException();
        String otherBodyContent = "Other Body\r\n 123\n ABC";
        String data = otherHeaderContent + "\n\n" + otherBodyContent;
        given(body.length()).willReturn(otherBodyContent.length());

        assertThrows(InvalidMessageDataException.class, () -> model.setData(data));
        verify(header, times(0)).setContentLength(anyInt());
        verifyBodyNotSet(message);
    }

    @Test
    void shouldSetDataOnlyIntoHeaderIfBodyEmpty() throws HttpMalformedHeaderException {

        model.setMessage(message);
        String data = HEADER_LINEFEEDS;
        given(body.length()).willReturn(0);

        model.setData(data);

        verifyHeader(HEADER);
        verify(header, times(0)).setContentLength(anyInt());
        verifyBodySet(message, "");
    }
}
