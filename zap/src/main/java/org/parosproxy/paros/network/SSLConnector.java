package org.parosproxy.paros.network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.UnknownHostException;
import java.security.InvalidKeyException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.SignatureException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.ExtendedSSLSession;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SNIServerName;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.StandardConstants;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509ExtendedTrustManager;
import javax.net.ssl.X509KeyManager;
import org.apache.commons.collections.MapIterator;
import org.apache.commons.collections.map.LRUMap;
import org.apache.commons.httpclient.ConnectTimeoutException;
import org.apache.commons.httpclient.params.HttpConnectionParams;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Deprecated
public class SSLConnector
        implements org.apache.commons.httpclient.protocol.SecureProtocolSocketFactory {

    private static final String SSL = "SSL";

    private static final String CONTENTS_UNRECOGNIZED_NAME_EXCEPTION = "unrecognized_name";

    public static final String SECURITY_PROTOCOL_SSL_V2_HELLO = "SSLv2Hello";
    public static final String SECURITY_PROTOCOL_SSL_V3 = "SSLv3";
    public static final String SECURITY_PROTOCOL_TLS_V1 = "TLSv1";
    public static final String SECURITY_PROTOCOL_TLS_V1_1 = "TLSv1.1";
    public static final String SECURITY_PROTOCOL_TLS_V1_2 = "TLSv1.2";
    public static final String SECURITY_PROTOCOL_TLS_V1_3 = "TLSv1.3";

    private static final String[] DEFAULT_ENABLED_PROTOCOLS = {
        SECURITY_PROTOCOL_SSL_V3,
        SECURITY_PROTOCOL_TLS_V1,
        SECURITY_PROTOCOL_TLS_V1_1,
        SECURITY_PROTOCOL_TLS_V1_2,
        SECURITY_PROTOCOL_TLS_V1_3
    };

    private static final String[] DEFAULT_SERVER_ENABLED_PROTOCOLS = {
        SECURITY_PROTOCOL_SSL_V3,
        SECURITY_PROTOCOL_TLS_V1,
        SECURITY_PROTOCOL_TLS_V1_1,
        SECURITY_PROTOCOL_TLS_V1_2,

    };

    private static final String[] FAIL_SAFE_DEFAULT_ENABLED_PROTOCOLS = {SECURITY_PROTOCOL_TLS_V1};

    private SSLSocketFactory clientSSLSockFactory = null;
    private SSLSocketFactory clientSSLSockCertFactory = null;

    private static String[] supportedProtocols;
    private static String[] clientEnabledProtocols;
    private static String[] serverEnabledProtocols;

    private static ServerSslSocketsDecorator serverSslSocketsDecorator;
    private ClientSslSocketsDecorator clientSslSocketsDecorator;

    private static long MAX_AGE_MISCONFIGURED_HOST_IN_MIN = 5;

    private static long MAX_AGE_MISCONFIGURED_HOST_IN_MS =
            TimeUnit.MINUTES.toMillis(MAX_AGE_MISCONFIGURED_HOST_IN_MIN);

    private static LRUMap misconfiguredHosts;

    private static long timeStampLastStaleCheck;

    private static final Logger logger = LogManager.getLogger(SSLConnector.class);

    @SuppressWarnings("deprecation")
    private static org.parosproxy.paros.security.SslCertificateService sslCertificateService;

    private boolean relaxedTrust = true;

    public SSLConnector() {
        this(true);
    }

    @SuppressWarnings("deprecation")
    public SSLConnector(boolean relaxedTrust) {
        this.relaxedTrust = relaxedTrust;
        if (clientSSLSockFactory == null) {
            serverSslSocketsDecorator = new ServerSslSocketsDecorator();
            clientSslSocketsDecorator = new ClientSslSocketsDecorator();

            clientSSLSockFactory = getClientSocketFactory(SSL);
            misconfiguredHosts = new LRUMap(10);
        }
    }

    public ServerSocket listen(int paramPortNum, int maxConnection, InetAddress ip)
            throws IOException {

        throw new UnsupportedOperationException(
                "this code is probably not needed any more, SSL server sockets are not \"static\", they're created on the fly");
    }

    public SSLSocketFactory getClientSocketFactory(String type) {

        TrustManager[] trustMgr = new TrustManager[] {new RelaxedX509TrustManager()};

        try {
            SSLContext sslContext = SSLContext.getInstance(type);
            java.security.SecureRandom x = new java.security.SecureRandom();
            x.setSeed(System.currentTimeMillis());
            if (relaxedTrust) {
                sslContext.init(null, trustMgr, x);
            } else {
                sslContext.init(null, null, x);
            }
            clientSSLSockFactory =
                    createDecoratedClientSslSocketFactory(sslContext.getSocketFactory());
            HttpsURLConnection.setDefaultSSLSocketFactory(clientSSLSockFactory);

        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return clientSSLSockFactory;
    }

    @Override
    @Deprecated
    public Socket createSocket(String host, int port, InetAddress clientHost, int clientPort)
            throws IOException, UnknownHostException {

        throw new UnsupportedOperationException(
                "Method no longer supported since it's no longer required/called by Commons HttpClient library (version >= 3.0).");
    }

    public static String[] getFailSafeProtocols() {
        return Arrays.copyOf(
                FAIL_SAFE_DEFAULT_ENABLED_PROTOCOLS, FAIL_SAFE_DEFAULT_ENABLED_PROTOCOLS.length);
    }

    public static String[] getSupportedProtocols() {
        if (supportedProtocols == null) {
            readSupportedProtocols(null);
        }
        return Arrays.copyOf(supportedProtocols, supportedProtocols.length);
    }

    private static synchronized void readSupportedProtocols(SSLSocket sslSocket) {
        if (supportedProtocols == null) {
            logger.info("Reading supported SSL/TLS protocols...");
            String[] tempSupportedProtocols;
            if (sslSocket != null) {
                logger.info("Using an existing SSLSocket...");
                tempSupportedProtocols = sslSocket.getSupportedProtocols();
            } else {
                logger.info("Using a SSLEngine...");
                try {
                    SSLContext ctx = SSLContext.getInstance(SSL);
                    ctx.init(null, null, null);
                    try {
                        tempSupportedProtocols = ctx.createSSLEngine().getSupportedProtocols();
                    } catch (UnsupportedOperationException e) {
                        logger.warn(
                                "Failed to use SSLEngine. Trying with unconnected socket...", e);
                        try (SSLSocket socket = (SSLSocket) ctx.getSocketFactory().createSocket()) {
                            tempSupportedProtocols = socket.getSupportedProtocols();
                        }
                    }
                } catch (NoSuchAlgorithmException | KeyManagementException | IOException e) {
                    logger.error(
                            "Failed to read the SSL/TLS supported protocols. Using default protocol versions: {}",
                            Arrays.toString(FAIL_SAFE_DEFAULT_ENABLED_PROTOCOLS),
                            e);
                    tempSupportedProtocols = FAIL_SAFE_DEFAULT_ENABLED_PROTOCOLS;
                }
            }
            Arrays.sort(tempSupportedProtocols);
            supportedProtocols = tempSupportedProtocols;
            logger.info(
                    "Done reading supported SSL/TLS protocols: {}",
                    Arrays.toString(supportedProtocols));
        }
    }

    public static String[] getClientEnabledProtocols() {
        if (clientEnabledProtocols == null) {
            setClientEnabledProtocols(DEFAULT_ENABLED_PROTOCOLS);
        }
        return Arrays.copyOf(clientEnabledProtocols, clientEnabledProtocols.length);
    }

    public static void setClientEnabledProtocols(String[] protocols) {
        clientEnabledProtocols = extractSupportedProtocols(protocols);
    }

    public static String[] getServerEnabledProtocols() {
        if (serverEnabledProtocols == null) {
            setServerEnabledProtocols(DEFAULT_SERVER_ENABLED_PROTOCOLS);
        }
        return Arrays.copyOf(serverEnabledProtocols, serverEnabledProtocols.length);
    }

    public static void setServerEnabledProtocols(String[] protocols) {
        serverEnabledProtocols = extractSupportedProtocols(protocols);
    }

    private static String[] extractSupportedProtocols(String[] enabledProtocols) {
        if (enabledProtocols == null || enabledProtocols.length == 0) {
            throw new IllegalArgumentException("Protocol(s) required but no protocol set.");
        }
        String[] supportedProtocols = getSupportedProtocols();
        ArrayList<String> enabledSupportedProtocols = new ArrayList<>(supportedProtocols.length);
        for (String protocol : enabledProtocols) {
            if (protocol != null && Arrays.binarySearch(supportedProtocols, protocol) >= 0) {
                enabledSupportedProtocols.add(protocol);
            }
        }
        enabledSupportedProtocols.trimToSize();

        if (enabledSupportedProtocols.isEmpty()) {
            throw new IllegalArgumentException("No supported protocol(s) set.");
        }

        if (enabledSupportedProtocols.size() == 1
                && enabledSupportedProtocols.contains(SECURITY_PROTOCOL_SSL_V2_HELLO)) {
            throw new IllegalArgumentException(
                    "Only SSLv2Hello set, must have at least one SSL/TLS version enabled.");
        }

        String[] extractedSupportedProtocols = new String[enabledSupportedProtocols.size()];
        enabledSupportedProtocols.toArray(extractedSupportedProtocols);
        return extractedSupportedProtocols;
    }

    @Override
    public Socket createSocket(
            final String host,
            final int port,
            final InetAddress localAddress,
            final int localPort,
            final HttpConnectionParams params)
            throws IOException, UnknownHostException, ConnectTimeoutException {
        if (params == null) {
            throw new IllegalArgumentException("Parameters may not be null");
        }
        int timeout = params.getConnectionTimeout();
        if (timeout == 0) {
            InetAddress hostAddress = getCachedMisconfiguredHost(host, port);
            if (hostAddress != null) {
                return clientSSLSockFactory.createSocket(
                        hostAddress, port, localAddress, localPort);
            }
            try {
                SSLSocket sslSocket =
                        (SSLSocket)
                                clientSSLSockFactory.createSocket(
                                        host, port, localAddress, localPort);
                sslSocket.startHandshake();

                return sslSocket;
            } catch (SSLException e) {
                if (!e.getMessage().contains(CONTENTS_UNRECOGNIZED_NAME_EXCEPTION)
                        || !params.getBooleanParameter(
                                org.apache.commons.httpclient.HttpMethodDirector
                                        .PARAM_RESOLVE_HOSTNAME,
                                true)) {
                    throw e;
                }

                hostAddress = InetAddress.getByName(host);
                cacheMisconfiguredHost(host, port, hostAddress);
                return clientSSLSockFactory.createSocket(
                        hostAddress, port, localAddress, localPort);
            }
        }
        Socket socket = clientSSLSockFactory.createSocket();
        SocketAddress localAddr = new InetSocketAddress(localAddress, localPort);
        socket.bind(localAddr);
        InetSocketAddress remoteAddr = createRemoteAddr(params, host, port);
        addSniHostName((SSLSocket) socket, remoteAddr);
        socket.connect(remoteAddr, timeout);

        return socket;
    }

    private static InetSocketAddress createRemoteAddr(
            HttpConnectionParams params, String host, int port) {
        if (params == null
                || params.getBooleanParameter(
                        org.apache.commons.httpclient.HttpMethodDirector.PARAM_RESOLVE_HOSTNAME,
                        true)) {
            return new InetSocketAddress(host, port);
        }
        return InetSocketAddress.createUnresolved(host, port);
    }

    private static void addSniHostName(SSLSocket sslSocket, InetSocketAddress remoteAddr) {
        if (!remoteAddr.isUnresolved()) {
            return;
        }

        SNIHostName sniHostName = createSniHostName(remoteAddr.getHostString());
        if (sniHostName == null) {
            return;
        }

        SSLParameters parameters = sslSocket.getSSLParameters();
        List<SNIServerName> serverNames = copy(parameters.getServerNames());
        serverNames.add(sniHostName);
        parameters.setServerNames(serverNames);
        sslSocket.setSSLParameters(parameters);
    }

    private static SNIHostName createSniHostName(String hostname) {
        if (isIpAddress(hostname)) {
            return null;
        }

        try {
            return new SNIHostName(hostname);
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to create the SNI hostname for: {}", hostname, e);
        }
        return null;
    }

    private static <T> List<T> copy(List<T> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>(1);
        }
        List<T> newList = new ArrayList<>(list.size() + 1);
        newList.addAll(list);
        return newList;
    }

    private static void cacheMisconfiguredHost(String host, int port, InetAddress address) {
        synchronized (misconfiguredHosts) {
            if (!misconfiguredHosts.isEmpty()) {
                removeStaleCachedMisconfiguredHosts();
            }

            logger.info(
                    "Caching address of misconfigured (\"unrecognized_name\") host [host={}, port={}] for the next {} minutes, following connections will not use the hostname.",
                    host,
                    port,
                    MAX_AGE_MISCONFIGURED_HOST_IN_MIN);
            misconfiguredHosts.put(
                    host + port, new MisconfiguredHostCacheEntry(host, port, address));
        }
    }

    private static void removeStaleCachedMisconfiguredHosts() {
        long currentTime = System.currentTimeMillis();
        if (!((currentTime - timeStampLastStaleCheck) >= MAX_AGE_MISCONFIGURED_HOST_IN_MS)) {
            return;
        }
        timeStampLastStaleCheck = currentTime;

        for (MapIterator it = misconfiguredHosts.mapIterator(); it.hasNext(); ) {
            it.next();

            MisconfiguredHostCacheEntry entry = (MisconfiguredHostCacheEntry) it.getValue();
            if (entry.isStale(currentTime)) {
                logger.info(
                        "Removing stale cached address of misconfigured (\"unrecognized_name\") host [host={}, port={}], following connections will be attempted with the hostname.",
                        entry.getHost(),
                        entry.getPort());
                it.remove();
            }
        }
    }

    private static InetAddress getCachedMisconfiguredHost(String host, int port) {
        synchronized (misconfiguredHosts) {
            if (misconfiguredHosts.isEmpty()) {
                return null;
            }
            removeStaleCachedMisconfiguredHosts();

            MisconfiguredHostCacheEntry entry =
                    (MisconfiguredHostCacheEntry) misconfiguredHosts.get(host + port);
            if (entry != null) {
                return entry.getAddress();
            }
            return null;
        }
    }

    @Override
    @Deprecated
    public Socket createSocket(String host, int port) throws IOException, UnknownHostException {
        throw new UnsupportedOperationException(
                "Method no longer supported since it's no longer required/called by Commons HttpClient library (version >= 3.0).");
    }

    @Override
    public Socket createSocket(Socket socket, String host, int port, boolean autoClose)
            throws IOException, UnknownHostException {
        return createSocket(socket, host, port, autoClose, null);
    }

    @Override
    public Socket createSocket(
            Socket socket, String host, int port, boolean autoClose, HttpConnectionParams params)
            throws IOException {
        InetAddress inetAddress = getCachedMisconfiguredHost(host, port);
        if (inetAddress != null) {
            return clientSSLSockFactory.createSocket(
                    socket, inetAddress.getHostAddress(), port, autoClose);
        }

        try {
            SSLSocket socketSSL =
                    (SSLSocket) clientSSLSockFactory.createSocket(socket, host, port, autoClose);
            socketSSL.startHandshake();

            return socketSSL;
        } catch (SSLException e) {
            if (e.getMessage().contains(CONTENTS_UNRECOGNIZED_NAME_EXCEPTION)
                    && params.getBooleanParameter(
                            org.apache.commons.httpclient.HttpMethodDirector.PARAM_RESOLVE_HOSTNAME,
                            true)) {
                cacheMisconfiguredHost(host, port, InetAddress.getByName(host));
            }

            throw e;
        }
    }

    public Socket createTunnelServerSocket(String targethost, Socket socket) throws IOException {
        InetAddress listeningAddress = socket.getLocalAddress();

        SSLSocket s =
                (SSLSocket)
                        getTunnelSSLSocketFactory(targethost, listeningAddress)
                                .createSocket(
                                        socket,
                                        socket.getInetAddress().getHostAddress(),
                                        socket.getPort(),
                                        true);

        s.setUseClientMode(false);
        s.startHandshake();
        return s;
    }

    @Deprecated
    public SSLSocketFactory getTunnelSSLSocketFactory(String hostname) {
        return getTunnelSSLSocketFactory(hostname, null);
    }

    public SSLSocketFactory getTunnelSSLSocketFactory(
            String hostname, InetAddress listeningAddress) {

        try {
            SSLContext ctx = SSLContext.getInstance(SSL);

            KeyManagerFactory kmf =
                    KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());

            KeyManager[] keyManagers;
            if (hostname != null && !hostname.isEmpty()) {
                initKeyManagerFactoryWithCertForHostname(kmf, hostname, listeningAddress);
                keyManagers = kmf.getKeyManagers();
            } else {
                keyManagers = new KeyManager[] {new SniX509KeyManager(kmf, listeningAddress)};
            }

            java.security.SecureRandom x = new java.security.SecureRandom();
            x.setSeed(System.currentTimeMillis());
            ctx.init(keyManagers, null, x);

            SSLSocketFactory tunnelSSLFactory =
                    createDecoratedServerSslSocketFactory(ctx.getSocketFactory());

            return tunnelSSLFactory;

        } catch (NoSuchAlgorithmException
                | KeyStoreException
                | CertificateException
                | UnrecoverableKeyException
                | KeyManagementException
                | InvalidKeyException
                | NoSuchProviderException
                | SignatureException
                | IOException e) {

            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("deprecation")
    static void initKeyManagerFactoryWithCertForHostname(
            KeyManagerFactory keyManagerFactory, String hostname, InetAddress listeningAddress)
            throws InvalidKeyException,
                    UnrecoverableKeyException,
                    NoSuchAlgorithmException,
                    CertificateException,
                    NoSuchProviderException,
                    SignatureException,
                    KeyStoreException,
                    IOException {

        boolean hostnameIsIpAddress = isIpAddress(hostname);

        org.parosproxy.paros.security.CertData certData =
                hostnameIsIpAddress
                        ? new org.parosproxy.paros.security.CertData()
                        : new org.parosproxy.paros.security.CertData(hostname);
        if (hostname == null && listeningAddress != null) {
            certData.addSubjectAlternativeName(
                    new org.parosproxy.paros.security.CertData.Name(
                            org.parosproxy.paros.security.CertData.Name.IP_ADDRESS,
                            listeningAddress.getHostAddress()));
        }

        if (hostnameIsIpAddress) {
            certData.addSubjectAlternativeName(
                    new org.parosproxy.paros.security.CertData.Name(
                            org.parosproxy.paros.security.CertData.Name.IP_ADDRESS, hostname));
        }

        if (sslCertificateService == null) {
            throw new org.parosproxy.paros.security.MissingRootCertificateException(
                    "The certificates service was not set.");
        }

        KeyStore ks = sslCertificateService.createCertForHost(certData);
        keyManagerFactory.init(ks, org.parosproxy.paros.security.SslCertificateService.PASSPHRASE);
    }

    @SuppressWarnings("deprecation")
    public static void setSslCertificateService(
            org.parosproxy.paros.security.SslCertificateService service) {
        sslCertificateService = service;
    }

    private static boolean isIpAddress(String value) {
        return false;
    }

    private static SSLSocketFactory createDecoratedServerSslSocketFactory(
            final SSLSocketFactory delegate) {
        return new DecoratedSocketsSslSocketFactory(delegate, serverSslSocketsDecorator);
    }

    private SSLSocketFactory createDecoratedClientSslSocketFactory(
            final SSLSocketFactory delegate) {
        return new DecoratedSocketsSslSocketFactory(delegate, clientSslSocketsDecorator);
    }

    private static class ServerSslSocketsDecorator
            implements DecoratedSocketsSslSocketFactory.SslSocketDecorator {

        @Override
        public void decorate(SSLSocket sslSocket) {
            if (supportedProtocols == null) {
                readSupportedProtocols(sslSocket);
            }
            sslSocket.setEnabledProtocols(getServerEnabledProtocols());
        }
    }

    private class ClientSslSocketsDecorator
            implements DecoratedSocketsSslSocketFactory.SslSocketDecorator {

        @Override
        public void decorate(SSLSocket sslSocket) {
            if (supportedProtocols == null) {
                readSupportedProtocols(sslSocket);
            }
            sslSocket.setEnabledProtocols(getClientEnabledProtocols());
            if (relaxedTrust) {
                sslSocket.setEnabledCipherSuites(sslSocket.getSupportedCipherSuites());
            }
        }
    }

    private static class MisconfiguredHostCacheEntry {

        private final String host;
        private final int port;
        private final InetAddress address;
        private final long timeStampCreation;

        public MisconfiguredHostCacheEntry(String host, int port, InetAddress address) {
            this.host = host;
            this.port = port;
            this.address = address;
            this.timeStampCreation = System.currentTimeMillis();
        }

        public String getHost() {
            return host;
        }

        public int getPort() {
            return port;
        }

        public InetAddress getAddress() {
            return address;
        }

        public boolean isStale(long currentTime) {
            return (currentTime - timeStampCreation) >= MAX_AGE_MISCONFIGURED_HOST_IN_MS;
        }
    }

    private static class SniX509KeyManager implements X509KeyManager {

        private final KeyManagerFactory keyManagerFactory;
        private InetAddress listeningAddress;
        private X509KeyManager x509KeyManager;

        public SniX509KeyManager(
                KeyManagerFactory keyManagerFactory, InetAddress listeningAddress) {
            this.keyManagerFactory = keyManagerFactory;
            this.listeningAddress = listeningAddress;
        }

        @Override
        public String chooseServerAlias(String keyType, Principal[] issuers, Socket socket) {
            if (x509KeyManager == null) {
                createX509KeyManager(socket);
            }
            return x509KeyManager.chooseServerAlias(keyType, issuers, socket);
        }

        private void createX509KeyManager(Socket socket) {
            if (!(socket instanceof SSLSocket)) {
                logAndThrow("Expected a SSLSocket to extract the domain from SNI extension.");
            }

            SSLSocket sslSocket = (SSLSocket) socket;
            String hostname = extractHostname(sslSocket.getHandshakeSession());

            if (hostname == null) {
                logger.debug("No domain extracted from SSL/TLS handshake session.");
            }

            try {
                initKeyManagerFactoryWithCertForHostname(
                        keyManagerFactory, hostname, listeningAddress);
            } catch (InvalidKeyException
                    | UnrecoverableKeyException
                    | NoSuchAlgorithmException
                    | CertificateException
                    | NoSuchProviderException
                    | SignatureException
                    | KeyStoreException
                    | IOException e) {
                logAndThrow(
                        "Failed to generate the certificate for '"
                                + hostname
                                + "' caused by: "
                                + e.getMessage(),
                        e);
            }

            x509KeyManager = getX509KeyManager(keyManagerFactory.getKeyManagers());
            if (x509KeyManager == null) {
                logAndThrow(
                        "No X509KeyManager found in: "
                                + Arrays.toString(keyManagerFactory.getKeyManagers()));
            }
        }

        private static void logAndThrow(String message) {
            logAndThrow(message, null);
        }

        private static void logAndThrow(String message, Throwable cause) {
            logger.warn(message, cause);
            throw new RuntimeException(message, cause);
        }

        private static X509KeyManager getX509KeyManager(KeyManager[] keyManagers) {
            for (int i = 0; i < keyManagers.length; i++) {
                KeyManager keyManager = keyManagers[i];
                if (keyManager instanceof X509KeyManager) {
                    return (X509KeyManager) keyManager;
                }
            }
            return null;
        }

        private static String extractHostname(SSLSession sslSession) {
            if (sslSession instanceof ExtendedSSLSession) {
                for (SNIServerName serverName :
                        ((ExtendedSSLSession) sslSession).getRequestedServerNames()) {
                    if (serverName.getType() == StandardConstants.SNI_HOST_NAME) {
                        return ((SNIHostName) serverName).getAsciiName();
                    }
                }
            }
            return null;
        }

        @Override
        public X509Certificate[] getCertificateChain(String alias) {
            return x509KeyManager.getCertificateChain(alias);
        }

        @Override
        public PrivateKey getPrivateKey(String alias) {
            return x509KeyManager.getPrivateKey(alias);
        }

        @Override
        public String[] getServerAliases(String keyType, Principal[] issuers) {
            return null;
        }

        @Override
        public String chooseClientAlias(String[] keyType, Principal[] issuers, Socket socket) {
            return null;
        }

        @Override
        public String[] getClientAliases(String keyType, Principal[] issuers) {
            return null;
        }
    }
}

class RelaxedX509TrustManager extends X509ExtendedTrustManager {
    public boolean checkClientTrusted(java.security.cert.X509Certificate[] chain) {
        return true;
    }

    public boolean isServerTrusted(java.security.cert.X509Certificate[] chain) {
        return true;
    }

    public boolean isClientTrusted(java.security.cert.X509Certificate[] chain) {
        return true;
    }

    @Override
    public java.security.cert.X509Certificate[] getAcceptedIssuers() {
        return null;
    }

    @Override
    public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType) {}

    @Override
    public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType) {}

    @Override
    public void checkClientTrusted(
            java.security.cert.X509Certificate[] chain, String authType, Socket socket)
            throws CertificateException {}

    @Override
    public void checkServerTrusted(
            java.security.cert.X509Certificate[] chain, String authType, Socket socket)
            throws CertificateException {}

    @Override
    public void checkClientTrusted(
            java.security.cert.X509Certificate[] chain, String authType, SSLEngine engine)
            throws CertificateException {}

    @Override
    public void checkServerTrusted(
            java.security.cert.X509Certificate[] chain, String authType, SSLEngine engine)
            throws CertificateException {}
}
