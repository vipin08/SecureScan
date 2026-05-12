package org.zaproxy.zap.extension.script;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

public class MultipleWriters extends Writer {

    private List<Writer> writers = new ArrayList<>();

    @FunctionalInterface
    private interface WriterAction {
        void accept(Writer writer) throws IOException;
    }

    private void forEachWriter(WriterAction action) throws IOException {
        IOException first = null;
        for (Writer writer : writers) {
            try {
                action.accept(writer);
            } catch (IOException e) {
                if (first == null) {
                    first = e;
                } else {
                    first.addSuppressed(e);
                }
            }
        }
        if (first != null) {
            throw first;
        }
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        String str = new String(cbuf, off, len);
        forEachWriter(writer -> writer.append(str));
    }

    @Override
    public void flush() throws IOException {
        forEachWriter(Writer::flush);
    }

    @Override
    public void close() throws IOException {
        forEachWriter(Writer::close);
    }

    public void addWriter(Writer writer) {
        this.writers.add(writer);
    }

    public void removeWriter(Writer writer) {
        this.writers.remove(writer);
    }
}
