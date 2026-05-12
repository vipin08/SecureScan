package org.apache.commons.httpclient.protocol;

import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;

import org.apache.commons.httpclient.params.HttpConnectionParams;

@Deprecated
public interface SecureProtocolSocketFactory extends ProtocolSocketFactory {

    Socket createSocket(
        Socket socket,
        String host,
        int port,
        boolean autoClose
    ) throws IOException, UnknownHostException;

    default Socket createSocket(
        Socket socket,
        String host,
        int port,
        boolean autoClose,
        HttpConnectionParams params
    ) throws IOException {
        return createSocket(socket, host, port, autoClose);
    }

}
