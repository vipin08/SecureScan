package org.zaproxy.zap.testutils;

import static org.mockito.Mockito.mock;

import java.io.IOException;
import java.nio.file.Path;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpSender;
import org.zaproxy.zap.network.HttpRequestConfig;
import org.zaproxy.zap.network.HttpSenderContext;
import org.zaproxy.zap.network.HttpSenderImpl;
import org.zaproxy.zap.network.HttpSenderListener;

public class TestHttpSender implements HttpSenderImpl<TestHttpSender.TestHttpSenderCtx> {

    private HttpMessageHandler messageHandler;
    private FileHandler fileHandler;

    void setMessageHandler(HttpMessageHandler messageHandler) {
        this.messageHandler = messageHandler;
    }

    void setFileHandler(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
    }

    @Override
    public boolean isGlobalStateEnabled() {
        return false;
    }

    @Override
    public void addListener(HttpSenderListener listener) {

    }

    @Override
    public void removeListener(HttpSenderListener listener) {

    }

    @Override
    public TestHttpSenderCtx createContext(HttpSender parent, int initiator) {
        return mock(TestHttpSenderCtx.class);
    }

    @Override
    public void sendAndReceive(
            TestHttpSenderCtx ctx, HttpRequestConfig config, HttpMessage msg, Path file)
            throws IOException {
        try {
            if (file != null) {
                fileHandler.handle(msg, config, file);
            } else {
                messageHandler.handle(msg);
            }
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public interface HttpMessageHandler {

        void handle(HttpMessage msg) throws Exception;
    }

    public interface FileHandler {

        void handle(HttpMessage msg, HttpRequestConfig config, Path file) throws Exception;
    }

    public abstract static class TestHttpSenderCtx implements HttpSenderContext {}
}
