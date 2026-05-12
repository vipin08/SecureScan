package org.parosproxy.paros.core.proxy;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Vector;
import javax.net.ssl.SSLException;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.db.RecordHistory;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HttpBody;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpInputStream;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpOutputStream;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.parosproxy.paros.network.HttpResponseHeader;
import org.parosproxy.paros.network.HttpSender;
import org.zaproxy.zap.PersistentConnectionListener;
import org.zaproxy.zap.extension.api.API;
import org.zaproxy.zap.network.HttpRequestBody;
import org.zaproxy.zap.network.HttpRequestConfig;

@Deprecated
public class ProxyThread implements Runnable {

    private static final String CONNECT_HTTP_200 = "HTTP/1.1 200 Connection established\r\n\r\n";

    private static Logger log = LogManager.getLogger(ProxyThread.class);

    private static final String BAD_GATEWAY_RESPONSE_STATUS = "502 Bad Gateway";
    private static final String GATEWAY_TIMEOUT_RESPONSE_STATUS = "504 Gateway Timeout";

    private static final HttpRequestConfig EXCLUDED_REQ_CONFIG =
            HttpRequestConfig.builder().setNotifyListeners(false).build();

    protected ProxyServer parentServer = null;
    protected ProxyParam proxyParam = null;
    protected org.parosproxy.paros.network.ConnectionParam connectionParam = null;
    protected Thread thread = null;
    protected Socket inSocket = null;
    protected Socket outSocket = null;
    protected HttpInputStream httpIn = null;
    protected HttpOutputStream httpOut = null;
    protected ProxyThread originProcess = this;

    private HttpSender httpSender = null;
    private Object semaphore = this;

    private boolean keepSocketOpen = false;

    private static Object semaphoreSingleton = new Object();
    private static int id = 1;

    private static Vector<Thread> proxyThreadList = new Vector<>();

    protected ProxyThread(ProxyServer server, Socket socket) {
        this(server, socket, null);
    }

    protected ProxyThread(ProxyServer server, Socket socket, HttpSender httpSender) {
        parentServer = server;
        proxyParam = parentServer.getProxyParam();
        connectionParam = parentServer.getConnectionParam();
        this.httpSender = httpSender;

        inSocket = socket;
        try {
            inSocket.setTcpNoDelay(true);

            inSocket.setSoTimeout(connectionParam.getTimeoutInSecs() * 1000);
        } catch (SocketException e) {

            log.warn(e.getMessage(), e);
        }

        thread = new Thread(this, "ZAP-ProxyThread-" + id++); 
        thread.setDaemon(true);
        thread.setPriority(Thread.NORM_PRIORITY - 1);
    }

    public void start() {
        thread.start();
    }

    @SuppressWarnings("deprecation")
    private void beginSSL(String targethost) throws IOException {

        try {
            inSocket = HttpSender.getSSLConnector().createTunnelServerSocket(targethost, inSocket);
        } catch (org.parosproxy.paros.security.MissingRootCertificateException e) {

            throw new org.parosproxy.paros.security.MissingRootCertificateException(e);
        } catch (Exception e) {
            StringBuilder strBuilder = new StringBuilder(125);
            strBuilder.append("Error while establishing SSL connection for ");
            if (targethost == null) {
                strBuilder.append(
                        "an unknown target domain (relying on SNI extension), cause: "
                                + e.getMessage());
            } else {
                strBuilder.append("'" + targethost + "'!");
            }
            throw new IOException(strBuilder.toString(), e);
        }

        httpIn = new HttpInputStream(inSocket);
        httpOut = new HttpOutputStream(inSocket.getOutputStream());
    }

    private static boolean isSslTlsHandshake(BufferedInputStream inputStream) throws IOException {
        byte[] bytes = new byte[3];
        inputStream.mark(3);
        int bytesRead = inputStream.read(bytes);
        inputStream.reset();

        if (bytesRead == -1) {
            throw new IOException(
                    "Failed to check if SSL/TLS handshake, reached end of the stream.");
        }

        if (bytesRead < 3) {
            log.debug(
                    "Failed to check if SSL/TLS handshake, got just {} bytes: {}",
                    bytesRead,
                    Arrays.toString(bytes));
            return false;
        }

        if (bytes[0] == 0x16) {

            if (bytes[1] >= 0x03 || (bytes[1] == 0x00 && bytes[2] == 0x02)) {
                return true;
            }
        }
        return false;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void run() {
        proxyThreadList.add(thread);
        boolean isSecure = false;
        HttpRequestHeader firstHeader = null;

        try {
            BufferedInputStream bufferedInputStream =
                    new BufferedInputStream(inSocket.getInputStream(), 2048);
            inSocket =
                    new CustomStreamsSocket(
                            inSocket, bufferedInputStream, inSocket.getOutputStream());

            if (isSslTlsHandshake(bufferedInputStream)) {
                isSecure = true;
                beginSSL(null);
            }

            httpIn = new HttpInputStream(inSocket);
            httpOut = new HttpOutputStream(inSocket.getOutputStream());

            firstHeader = httpIn.readRequestHeader(isSecure);
            firstHeader.setSenderAddress(inSocket.getInetAddress());

            if (firstHeader.getMethod().equalsIgnoreCase(HttpRequestHeader.CONNECT)) {
                HttpMessage connectMsg = new HttpMessage(firstHeader);
                connectMsg.setTimeSentMillis(System.currentTimeMillis());
                try {
                    httpOut.write(CONNECT_HTTP_200);
                    httpOut.flush();
                    connectMsg.setResponseHeader(CONNECT_HTTP_200);
                    connectMsg.setTimeElapsedMillis(
                            (int) (System.currentTimeMillis() - connectMsg.getTimeSentMillis()));
                    notifyConnectMessage(connectMsg);

                    if (isSslTlsHandshake(bufferedInputStream)) {
                        isSecure = true;
                        beginSSL(firstHeader.getHostName());
                    }

                    firstHeader = httpIn.readRequestHeader(isSecure);
                    firstHeader.setSenderAddress(inSocket.getInetAddress());
                    processHttp(firstHeader, isSecure);
                } catch (org.parosproxy.paros.security.MissingRootCertificateException e) {

                    final HttpMessage errmsg = new HttpMessage(firstHeader);
                    setErrorResponse(errmsg, BAD_GATEWAY_RESPONSE_STATUS, e, "ZAP SSL Error");

                    writeHttpResponse(errmsg, httpOut);

                    throw new IOException(e);
                }
            } else {
                processHttp(firstHeader, isSecure);
            }
        } catch (SocketTimeoutException e) {

            if (firstHeader != null) {
                if (HttpRequestHeader.CONNECT.equalsIgnoreCase(firstHeader.getMethod())) {
                    log.warn(
                            "Timeout reading (client) message after CONNECT to {}",
                            firstHeader.getURI());
                } else {
                    log.warn("Timeout accessing {}", firstHeader.getURI());
                }
            } else {
                log.warn("Socket timeout while reading first message.");
                log.debug(e, e);
            }
        } catch (HttpMalformedHeaderException e) {
            log.warn("Malformed Header: ", e);
        } catch (org.apache.commons.httpclient.HttpException e) {
            log.error(e.getMessage(), e);
        } catch (IOException e) {
            log.debug("IOException: ", e);
        } finally {
            proxyThreadList.remove(thread);

            if (!keepSocketOpen) {
                disconnect();
            }
        }
    }

    private void notifyConnectMessage(HttpMessage connectMessage) {
        for (ConnectRequestProxyListener listener :
                parentServer.getConnectRequestProxyListeners()) {
            try {
                listener.receivedConnectRequest(connectMessage);
            } catch (Exception e) {
                log.error("An error occurred while notifying listener:", e);
            }
        }
    }

    private void setErrorResponse(HttpMessage msg, String responseStatus, Exception cause)
            throws HttpMalformedHeaderException {
        setErrorResponse(msg, responseStatus, cause, "ZAP Error");
    }

    private void setErrorResponse(
            HttpMessage msg, String responseStatus, Exception cause, String errorType)
            throws HttpMalformedHeaderException {
        StringBuilder strBuilder = new StringBuilder();

        if (cause instanceof SSLException) {
            strBuilder.append(Constant.messages.getString("network.ssl.error.connect"));
            strBuilder.append(msg.getRequestHeader().getURI().toString()).append('\n');
            strBuilder
                    .append(Constant.messages.getString("network.ssl.error.exception"))
                    .append(cause.getMessage())
                    .append('\n');
            strBuilder
                    .append(Constant.messages.getString("network.ssl.error.exception.rootcause"))
                    .append(ExceptionUtils.getRootCauseMessage(cause))
                    .append('\n');
            strBuilder.append(
                    Constant.messages.getString(
                            "network.ssl.error.help",
                            Constant.messages.getString("network.ssl.error.help.url")));

            log.warn(strBuilder.toString());
            if (log.isDebugEnabled()) {
                log.debug(cause, cause);
                strBuilder.append("\n\nStack Trace:\n");
                for (String stackTraceFrame : ExceptionUtils.getRootCauseStackTrace(cause)) {
                    strBuilder.append(stackTraceFrame).append('\n');
                }
            }
        } else {
            strBuilder
                    .append(errorType)
                    .append(" [")
                    .append(cause.getClass().getName())
                    .append("]: ")
                    .append(cause.getLocalizedMessage())
                    .append("\n");
            if (cause instanceof UnknownHostException
                    && connectionParam.isUseProxyChain()
                    && connectionParam.getProxyChainName().equalsIgnoreCase(cause.getMessage())) {
                strBuilder.append(
                        Constant.messages.getString("conn.options.proxy.error.response.msg"));
            }
            strBuilder.append("\n\nStack Trace:\n");
            for (String stackTraceFrame : ExceptionUtils.getRootCauseStackTrace(cause)) {
                strBuilder.append(stackTraceFrame).append('\n');
            }
        }

        setErrorResponse(msg, responseStatus, strBuilder.toString());
    }

    private static void setErrorResponse(HttpMessage msg, String responseStatus, String message)
            throws HttpMalformedHeaderException {
        HttpResponseHeader responseHeader = new HttpResponseHeader("HTTP/1.1 " + responseStatus);
        responseHeader.setHeader(HttpHeader.CONTENT_TYPE, "text/plain; charset=UTF-8");
        responseHeader.setHeader(
                HttpHeader.CONTENT_LENGTH,
                Integer.toString(message.getBytes(StandardCharsets.UTF_8).length));
        msg.setResponseHeader(responseHeader);

        if (!HttpRequestHeader.HEAD.equals(msg.getRequestHeader().getMethod())) {
            msg.setResponseBody(message);
        }
    }

    private static void writeHttpResponse(HttpMessage msg, HttpOutputStream outputStream)
            throws IOException {
        outputStream.write(msg.getResponseHeader());
        outputStream.flush();

        if (msg.getResponseBody().length() > 0) {
            outputStream.write(msg.getResponseBody().getBytes());
            outputStream.flush();
        }
    }

    protected void processHttp(HttpRequestHeader requestHeader, boolean isSecure)
            throws IOException {

        HttpRequestBody reqBody =
                null; 
        boolean isFirstRequest = true;
        HttpMessage msg = null;

        inSocket.setSoTimeout(2500);

        do {

            if (isFirstRequest) {
                isFirstRequest = false;
            } else {
                try {
                    requestHeader = httpIn.readRequestHeader(isSecure);
                    requestHeader.setSenderAddress(inSocket.getInetAddress());

                } catch (SocketTimeoutException e) {

                    log.debug("Timed out while reading a new HTTP request.");
                    return;
                }
            }
            if (parentServer.isEnableApi()) {
                msg =
                        API.getInstance()
                                .handleApiRequest(
                                        requestHeader, httpIn, httpOut, isRecursive(requestHeader));
                if (msg != null) {
                    if (msg.getRequestHeader().isEmpty()) {
                        return;
                    }
                    org.zaproxy.zap.ZapGetMethod method = new org.zaproxy.zap.ZapGetMethod();
                    method.setUpgradedSocket(inSocket);
                    method.setUpgradedInputStream(httpIn);
                    keepSocketOpen = notifyPersistentConnectionListener(msg, inSocket, method);
                    return;
                }
            }
            msg = new HttpMessage();
            msg.setRequestHeader(requestHeader);

            if (msg.getRequestHeader().getContentLength() > 0) {
                reqBody =
                        httpIn.readRequestBody(
                                requestHeader); 
                msg.setRequestBody(reqBody);
            }

            if (proxyParam.isRemoveUnsupportedEncodings()) {
                removeUnsupportedEncodings(msg);
            }

            if (isProcessCache(msg)) {
                continue;
            }

            if (parentServer.isSerialize()) {
                semaphore = semaphoreSingleton;
            } else {
                semaphore = this;
            }

            boolean send = true;
            boolean excluded = parentServer.excludeUrl(msg.getRequestHeader().getURI());
            synchronized (semaphore) {
                if (!excluded) {
                    if (notifyOverrideListenersRequestSend(msg)) {
                        send = false;
                    } else if (!notifyListenerRequestSend(msg)) {

                        return;
                    }
                }

                try {

                    if (excluded) {
                        getHttpSender().sendAndReceive(msg, EXCLUDED_REQ_CONFIG);
                    } else if (send) {
                        if (msg.getResponseHeader().isEmpty()) {

                            getHttpSender().sendAndReceive(msg);
                        }

                        if (proxyParam.isAlwaysDecodeGzip()) {
                            decodeResponseIfNeeded(msg);
                        }

                        if (!notifyOverrideListenersResponseReceived(msg)) {
                            if (!notifyListenerResponseReceive(msg)) {

                                return;
                            }
                        }
                    }

                } catch (org.apache.commons.httpclient.HttpException e) {

                    throw e;
                } catch (SocketTimeoutException e) {
                    String message =
                            Constant.messages.getString(
                                    "proxy.error.readtimeout",
                                    msg.getRequestHeader().getURI(),
                                    connectionParam.getTimeoutInSecs());
                    log.warn(message);
                    setErrorResponse(msg, GATEWAY_TIMEOUT_RESPONSE_STATUS, message);

                    if (!excluded) {
                        notifyListenerResponseReceive(msg);
                    }
                } catch (IOException e) {
                    setErrorResponse(msg, BAD_GATEWAY_RESPONSE_STATUS, e);

                    if (!excluded) {
                        notifyListenerResponseReceive(msg);
                    }

                }

                try {
                    writeHttpResponse(msg, httpOut);
                } catch (IOException e) {
                    StringBuilder strBuilder = new StringBuilder(200);
                    strBuilder.append("Failed to write/forward the HTTP response to the client: ");
                    strBuilder.append(e.getClass().getName());
                    if (e.getMessage() != null) {
                        strBuilder.append(": ").append(e.getMessage());
                    }
                    log.warn(strBuilder.toString());
                }
            } 

            org.zaproxy.zap.ZapGetMethod method =
                    (org.zaproxy.zap.ZapGetMethod) msg.getUserObject();
            keepSocketOpen = notifyPersistentConnectionListener(msg, inSocket, method);
            if (keepSocketOpen) {

                break;
            }
        } while (!isConnectionClose(msg) && !inSocket.isClosed());
    }

    static void decodeResponseIfNeeded(HttpMessage msg) {
        HttpBody body = msg.getResponseBody();
        if (body.getContentEncodings().isEmpty() || body.hasContentEncodingErrors()) {
            return;
        }

        body.setBody(body.getContent());
        body.setContentEncodings(Collections.emptyList());
        HttpHeader header = msg.getResponseHeader();
        header.setHeader(HttpHeader.CONTENT_ENCODING, null);
        if (header.getHeader(HttpHeader.CONTENT_LENGTH) != null) {
            header.setContentLength(body.length());
        }
    }

    private boolean isConnectionClose(HttpMessage msg) {

        if (msg == null || msg.getResponseHeader().isEmpty()) {
            return true;
        }

        if (msg.getRequestHeader().isConnectionClose()) {
            return true;
        }

        if (msg.getResponseHeader().isConnectionClose()) {
            return true;
        }

        if (msg.getResponseHeader().getContentLength() == -1
                && msg.getResponseBody().length() > 0) {

            return true;
        }

        return false;
    }

    protected void disconnect() {
        try {
            if (httpIn != null) {
                httpIn.close();
            }
        } catch (Exception e) {
            log.debug(e.getMessage(), e);
        }

        try {
            if (httpOut != null) {
                httpOut.close();
            }
        } catch (Exception e) {
            log.debug(e.getMessage(), e);
        }

        org.parosproxy.paros.network.HttpUtil.closeSocket(inSocket);

        if (httpSender != null) {
            httpSender.shutdown();
        }
    }

    private boolean notifyListenerRequestSend(HttpMessage httpMessage) {
        ProxyListener listener = null;
        List<ProxyListener> listenerList = parentServer.getListenerList();
        for (int i = 0; i < listenerList.size(); i++) {
            listener = listenerList.get(i);
            try {
                if (!listener.onHttpRequestSend(httpMessage)) {
                    return false;
                }
            } catch (Exception e) {
                log.error("An error occurred while notifying listener:", e);
            }
        }
        return true;
    }

    private boolean notifyListenerResponseReceive(HttpMessage httpMessage) {
        ProxyListener listener = null;
        List<ProxyListener> listenerList = parentServer.getListenerList();
        for (int i = 0; i < listenerList.size(); i++) {
            listener = listenerList.get(i);
            try {
                if (!listener.onHttpResponseReceive(httpMessage)) {
                    return false;
                }
            } catch (Exception e) {
                log.error("An error occurred while notifying listener:", e);
            }
        }
        return true;
    }

    private boolean notifyOverrideListenersRequestSend(HttpMessage httpMessage) {
        for (OverrideMessageProxyListener listener :
                parentServer.getOverrideMessageProxyListeners()) {
            try {
                if (listener.onHttpRequestSend(httpMessage)) {
                    return true;
                }
            } catch (Exception e) {
                log.error("An error occurred while notifying listener:", e);
            }
        }
        return false;
    }

    private boolean notifyOverrideListenersResponseReceived(HttpMessage httpMessage) {
        for (OverrideMessageProxyListener listener :
                parentServer.getOverrideMessageProxyListeners()) {
            try {
                if (listener.onHttpResponseReceived(httpMessage)) {
                    return true;
                }
            } catch (Exception e) {
                log.error("An error occurred while notifying listener:", e);
            }
        }
        return false;
    }

    private boolean notifyPersistentConnectionListener(
            HttpMessage httpMessage, Socket inSocket, org.zaproxy.zap.ZapGetMethod method) {
        boolean keepSocketOpen = false;
        PersistentConnectionListener listener = null;
        List<PersistentConnectionListener> listenerList =
                parentServer.getPersistentConnectionListenerList();
        for (int i = 0; i < listenerList.size(); i++) {
            listener = listenerList.get(i);
            try {
                if (listener.onHandshakeResponse(httpMessage, inSocket, method)) {

                    keepSocketOpen = true;
                    break;
                }
            } catch (Exception e) {
                log.error("An error occurred while notifying listener:", e);
            }
        }
        return keepSocketOpen;
    }

    private boolean isRecursive(HttpRequestHeader header) {
        try {
            if (header.getHostPort() == inSocket.getLocalPort()) {
                String targetDomain = header.getHostName();
                if (API.API_DOMAIN.equals(targetDomain)) {
                    return true;
                }

                if (isProxyAddress(InetAddress.getByName(targetDomain))) {
                    return true;
                }
            }
        } catch (Exception e) {

            log.warn(e.getMessage(), e);
        }
        return false;
    }

    private boolean isProxyAddress(InetAddress address) {
        if (parentServer.getProxyParam().isProxyIpAnyLocalAddress()) {
            if (isLocalAddress(address) || isNetworkInterfaceAddress(address)) {
                return true;
            }
        } else if (address.equals(inSocket.getLocalAddress())) {
            return true;
        }
        return false;
    }

    private static boolean isLocalAddress(InetAddress address) {
        return address.isLoopbackAddress()
                || address.isSiteLocalAddress()
                || address.isAnyLocalAddress();
    }

    private static boolean isNetworkInterfaceAddress(InetAddress address) {
        try {
            if (NetworkInterface.getByInetAddress(address) != null) {
                return true;
            }
        } catch (SocketException e) {
            log.warn("Failed to check if an address is from a network interface:", e);
        }
        return false;
    }

    private void removeUnsupportedEncodings(HttpMessage msg) {
        String encoding = msg.getRequestHeader().getHeader(HttpHeader.ACCEPT_ENCODING);
        if (encoding == null) {
            return;
        }

        msg.getRequestHeader().setHeader(HttpHeader.ACCEPT_ENCODING, null);
    }

    protected HttpSender getHttpSender() {

        if (httpSender == null) {
            httpSender = new HttpSender(connectionParam, true, HttpSender.PROXY_INITIATOR);
        }

        return httpSender;
    }

    static boolean isAnyProxyThreadRunning() {
        return !proxyThreadList.isEmpty();
    }

    protected boolean isProcessCache(HttpMessage msg) throws IOException {
        if (!parentServer.isEnableCacheProcessing()) {
            return false;
        }

        if (parentServer.getCacheProcessingList().isEmpty()) {
            return false;
        }

        CacheProcessingItem item = parentServer.getCacheProcessingList().get(0);
        if (msg.equals(item.message)) {
            HttpMessage newMsg = item.message.cloneAll();
            msg.setResponseHeader(newMsg.getResponseHeader());
            msg.setResponseBody(newMsg.getResponseBody());

            writeHttpResponse(msg, httpOut);

            return true;

        } else {

            try {
                RecordHistory history =
                        Model.getSingleton()
                                .getDb()
                                .getTableHistory()
                                .getHistoryCache(item.reference, msg);
                if (history == null) {
                    return false;
                }

                msg.setResponseHeader(history.getHttpMessage().getResponseHeader());
                msg.setResponseBody(history.getHttpMessage().getResponseBody());

                writeHttpResponse(msg, httpOut);

                return true;

            } catch (Exception e) {
                return true;
            }
        }

    }
}
