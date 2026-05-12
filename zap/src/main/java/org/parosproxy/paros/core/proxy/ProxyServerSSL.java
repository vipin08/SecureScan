package org.parosproxy.paros.core.proxy;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import org.parosproxy.paros.network.HttpSender;

@Deprecated
public class ProxyServerSSL extends ProxyServer {

    private static org.parosproxy.paros.network.SSLConnector ssl = HttpSender.getSSLConnector();

    public ProxyServerSSL() {
        super();
    }

    @Override
    protected ServerSocket createServerSocket(String ip, int port)
            throws UnknownHostException, IOException {

        InetAddress addr = null;
        if ((ip != null) && !ip.isEmpty()) {
            addr = InetAddress.getByName(ip);
        }

        ServerSocket socket = ssl.listen(port, 300, addr);

        return socket;
    }

    @Override
    protected ProxyThread createProxyProcess(Socket clientSocket) {
        ProxyThreadSSL process = new ProxyThreadSSL(this, clientSocket);
        return process;
    }
}
