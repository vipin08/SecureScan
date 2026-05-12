package org.parosproxy.paros.network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

@Deprecated
public class DecoratedSocketsSslSocketFactory extends SSLSocketFactory {

    private final SSLSocketFactory delegate;

    private final SslSocketDecorator socketDecorator;

    public DecoratedSocketsSslSocketFactory(
            final SSLSocketFactory delegate, SslSocketDecorator socketDecorator) {
        super();

        if (delegate == null) {
            throw new IllegalArgumentException("Parameter delegate must not be null.");
        }
        if (socketDecorator == null) {
            throw new IllegalArgumentException("Parameter socketDecorator must not be null.");
        }

        this.delegate = delegate;
        this.socketDecorator = socketDecorator;
    }

    private void decorate(final SSLSocket sslSocket) {
        socketDecorator.decorate(sslSocket);
    }

    @Override
    public String[] getDefaultCipherSuites() {
        return delegate.getDefaultCipherSuites();
    }

    @Override
    public String[] getSupportedCipherSuites() {
        return delegate.getSupportedCipherSuites();
    }

    @Override
    public Socket createSocket() throws IOException {
        Socket socket = delegate.createSocket();
        decorate((SSLSocket) socket);
        return socket;
    }

    @Override
    public Socket createSocket(final String host, final int port)
            throws IOException, UnknownHostException {
        Socket socket = delegate.createSocket(host, port);
        decorate((SSLSocket) socket);
        return socket;
    }

    @Override
    public Socket createSocket(
            final Socket s, final String host, final int port, final boolean autoClose)
            throws IOException {
        Socket socket = delegate.createSocket(s, host, port, autoClose);
        decorate((SSLSocket) socket);
        return socket;
    }

    @Override
    public Socket createSocket(
            final String host, final int port, final InetAddress localHost, final int localPort)
            throws IOException, UnknownHostException {
        Socket socket = delegate.createSocket(host, port, localHost, localPort);
        decorate((SSLSocket) socket);
        return socket;
    }

    @Override
    public Socket createSocket(final InetAddress host, final int port) throws IOException {
        Socket socket = delegate.createSocket(host, port);
        decorate((SSLSocket) socket);
        return socket;
    }

    @Override
    public Socket createSocket(
            final InetAddress address,
            final int port,
            final InetAddress localAddress,
            final int localPort)
            throws IOException {
        Socket socket = delegate.createSocket(address, port, localAddress, localPort);
        decorate((SSLSocket) socket);
        return socket;
    }

    public interface SslSocketDecorator {

        void decorate(SSLSocket sslSocket);
    }
}
