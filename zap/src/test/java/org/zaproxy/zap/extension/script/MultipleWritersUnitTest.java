package org.zaproxy.zap.extension.script;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.io.Writer;
import org.junit.jupiter.api.Test;

class MultipleWritersUnitTest {

    @Test
    void shouldWriteToLaterWritersEvenIfEarlierWriterFails() throws Exception {
        MultipleWriters writers = new MultipleWriters();
        Writer failingWriter = mock(Writer.class);
        Writer succeedingWriter = mock(Writer.class);

        doThrow(new IOException("write failed")).when(failingWriter).append("abc");

        writers.addWriter(failingWriter);
        writers.addWriter(succeedingWriter);

        assertThrows(IOException.class, () -> writers.write("abc".toCharArray(), 0, 3));

        verify(failingWriter).append("abc");
        verify(succeedingWriter).append("abc");
    }

    @Test
    void shouldFlushLaterWritersEvenIfEarlierWriterFails() throws Exception {
        MultipleWriters writers = new MultipleWriters();
        Writer failingWriter = mock(Writer.class);
        Writer succeedingWriter = mock(Writer.class);

        doThrow(new IOException("flush failed")).when(failingWriter).flush();

        writers.addWriter(failingWriter);
        writers.addWriter(succeedingWriter);

        assertThrows(IOException.class, writers::flush);

        verify(failingWriter).flush();
        verify(succeedingWriter).flush();
    }

    @Test
    void shouldCloseLaterWritersEvenIfEarlierWriterFails() throws Exception {
        MultipleWriters writers = new MultipleWriters();
        Writer failingWriter = mock(Writer.class);
        Writer succeedingWriter = mock(Writer.class);

        doThrow(new IOException("close failed")).when(failingWriter).close();

        writers.addWriter(failingWriter);
        writers.addWriter(succeedingWriter);

        assertThrows(IOException.class, writers::close);

        verify(failingWriter).close();
        verify(succeedingWriter).close();
    }
}
