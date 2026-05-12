package org.zaproxy.zap.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;

public class ErrorUtilsUnitTest {

    @BeforeAll
    static void beforeAll() {
        Constant.messages = mock(I18N.class);
    }

    @AfterAll
    static void afterAll() {
        Constant.messages = null;
    }

    @BeforeEach
    void setup() throws Exception {
        ErrorUtils.setOutOfDiskSpaceHandler(null);
        ErrorUtils.getOutOfDiskSpaceHandler().setExitOnOutOfSpace(false);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "Data File size limit is reached",
                "No space left on device, bad luck",
                "There is not enough space on the disk",
                "There was a file input/output error"
            })
    void shouldHandleDiskSpaceException(String message) {

        Exception e = new Exception("Test", new Exception(message));

        assertThat(ErrorUtils.handleDiskSpaceException(e), is(equalTo(true)));
        assertThat(ErrorUtils.getOutOfDiskSpaceHandler().isOutOfSpace(), is(equalTo(true)));
    }

    @Test
    void shouldExitWhenExitOnOutOfSpaceEnabled() {

        Control control = mock();
        Control.setSingletonForTesting(control);
        Exception e = new Exception("Test", new Exception("Data File size limit is reached"));
        ErrorUtils.getOutOfDiskSpaceHandler().setExitOnOutOfSpace(true);

        ErrorUtils.handleDiskSpaceException(e);

        verify(control).setExitStatus(2, null);
        verify(control).exit(true, null);
    }

    @Test
    void shouldIgnoreNonDiskSpaceException() {

        Exception e = new Exception("Test", new Exception("Not a disk space exception"));

        assertThat(ErrorUtils.handleDiskSpaceException(e), is(equalTo(false)));
        assertThat(ErrorUtils.getOutOfDiskSpaceHandler().isOutOfSpace(), is(equalTo(false)));
    }

    @Test
    void shouldSetOutOfDiskSpaceHandler() {

        OutOfDiskSpaceHandler handler = mock(OutOfDiskSpaceHandler.class);
        ErrorUtils.setOutOfDiskSpaceHandler(handler);
        Exception e = new Exception("Test", new Exception("Data File size limit is reached"));

        assertThat(ErrorUtils.handleDiskSpaceException(e), is(equalTo(false)));
        verify(handler, times(1)).handleDiskSpaceException(e);
    }

    @Test
    void shouldReturnTrueIfCause() {

        Exception e = new Exception("Test", new Exception("This exception has a cause"));

        assertThat(ErrorUtils.hasCause(e, "has a"), is(equalTo(true)));
    }

    @Test
    void shouldReturnFalseIfDifferentCause() {

        Exception e = new Exception("Test", new Exception("This exception has a cause"));

        assertThat(ErrorUtils.hasCause(e, "not in the cause"), is(equalTo(false)));
    }

    @Test
    void shouldReturnFalseIfCauseHasNoMessage() {

        Exception e = new Exception("Test", new Exception());

        assertThat(ErrorUtils.hasCause(e, "no message in the cause"), is(equalTo(false)));
    }

    @Test
    void shouldReturnFalseIfNoCause() {

        Exception e = new Exception("Test");

        assertThat(ErrorUtils.hasCause(e, "Test"), is(equalTo(false)));
    }
}
