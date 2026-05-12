package org.parosproxy.paros.core.proxy;

import java.io.IOException;
import java.net.BindException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Vector;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import org.apache.commons.httpclient.URI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.PersistentConnectionListener;

@Deprecated
public class ProxyServer implements Runnable {

    protected Thread thread = null;
    protected static final int PORT_TIME_OUT = 0;
    protected ServerSocket proxySocket = null;
    protected boolean isProxyRunning = false;
    protected ProxyParam proxyParam = new ProxyParam();
    protected org.parosproxy.paros.network.ConnectionParam connectionParam =
            new org.parosproxy.paros.network.ConnectionParam();
    protected Vector<ProxyListener> listenerList = new Vector<>();
    protected Vector<OverrideMessageProxyListener> overrideListeners = new Vector<>();
    protected Vector<PersistentConnectionListener> persistentConnectionListenerList =
            new Vector<>();
    private final List<ConnectRequestProxyListener> connectRequestProxyListeners;

    private static Comparator<ArrangeableProxyListener> listenersComparator;
    protected boolean serialize = false;
    protected boolean enableCacheProcessing = false;
    protected Vector<CacheProcessingItem> cacheProcessingList = new Vector<>();
    private List<Pattern> excludeUrls = null;
    private boolean enableApi = false;
    private static Logger log = LogManager.getLogger(ProxyServer.class);
    private String threadName = "ZAP-ProxyServer";
    private boolean shouldPrompt = false;

    public boolean isEnableCacheProcessing() {
        return enableCacheProcessing;
    }

    public void setEnableCacheProcessing(boolean enableCacheProcessing) {
        this.enableCacheProcessing = enableCacheProcessing;

        if (!enableCacheProcessing) {
            cacheProcessingList.clear();
        }
    }

    public boolean isSerialize() {
        return serialize;
    }

    public ProxyServer() {
        this(null);
    }

    public ProxyServer(String threadName) {
        connectRequestProxyListeners = new ArrayList<>(1);
        if (threadName != null) {
            this.threadName = threadName;
        }
    }

    public void setProxyParam(ProxyParam param) {
        proxyParam = param;
    }

    public ProxyParam getProxyParam() {
        return proxyParam;
    }

    public void setConnectionParam(org.parosproxy.paros.network.ConnectionParam connection) {
        connectionParam = connection;
    }

    public org.parosproxy.paros.network.ConnectionParam getConnectionParam() {
        return connectionParam;
    }

    public synchronized int startServer(String ip, int port, boolean isDynamicPort) {

        if (isProxyRunning) {
            stopServer();
        }

        isProxyRunning = false;

        thread = new Thread(this, threadName);
        thread.setDaemon(true);

        thread.setPriority(Thread.NORM_PRIORITY + 1);

        proxySocket = null;
        for (int i = 0; i < 20 && proxySocket == null; i++) {
            try {
                proxySocket = createServerSocket(ip, port);
                proxySocket.setSoTimeout(PORT_TIME_OUT);
                isProxyRunning = true;

            } catch (UnknownHostException e) {

                if (View.isInitialised()) {
                    View.getSingleton()
                            .showWarningDialog(
                                    Constant.messages.getString("proxy.error.host.unknown")
                                            + " "
                                            + ip);

                } else {
                    System.out.println(
                            Constant.messages.getString("proxy.error.host.unknown") + " " + ip);
                }

                return -1;
            } catch (BindException e) {
                String message = e.getMessage();
                if (message == null || message.isEmpty()) {
                    handleUnknownException(e);
                    return -1;
                }

                if (message.startsWith("Cannot assign requested address")) {
                    showErrorMessage(Constant.messages.getString("proxy.error.address") + " " + ip);
                    return -1;
                } else if (message.startsWith("Permission denied")
                        || message.startsWith("Address already in use")) {
                    if (!isDynamicPort) {
                        int originalPort = port;
                        if (shouldPrompt) {
                            port = promptForPort(ip, port);
                        }
                        if (!shouldPrompt || port == -1) {
                            showErrorMessage(
                                    Constant.messages.getString(
                                            "proxy.error.port",
                                            ip,
                                            Integer.toString(originalPort)));
                            return -1;
                        }
                    } else if (port < 65535) {
                        port++;
                    }
                } else {
                    handleUnknownException(e);
                    return -1;
                }
            } catch (IOException e) {
                handleUnknownException(e);
                return -1;
            }
        }

        if (proxySocket == null) {
            return -1;
        }

        thread.start();

        return proxySocket.getLocalPort();
    }

    private int promptForPort(String ip, int port) {
        if (!View.isInitialised()) {
            return -1;
        }
        String retryMessage =
                Constant.messages.getString("proxy.error.port.retry", String.valueOf(port));
        int tryPort;
        if (port > 65535 - 20) {
            port = 1024;
        }
        for (tryPort = port + 1; tryPort < port + 21; tryPort++) {
            try (ServerSocket trySocket = createServerSocket(ip, tryPort)) {
                if (trySocket != null) {
                    break;
                }
            } catch (IOException ioe) {

            }
        }
        ProxyPortRetryPanel pprp = new ProxyPortRetryPanel(retryMessage, tryPort);
        int result =
                JOptionPane.showConfirmDialog(
                        null,
                        pprp,
                        "",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null);
        if (result == JOptionPane.YES_OPTION) {
            return pprp.getProxyPort();
        }
        return -1;
    }

    private static void showErrorMessage(String error) {
        if (View.isInitialised()) {
            View.getSingleton().showWarningDialog(error);
        } else {
            log.error(error);
            System.out.println(error);
        }
    }

    private static void handleUnknownException(Exception e) {
        log.error("Failed to start the proxy server: ", e);
        showErrorMessage(
                Constant.messages.getString("proxy.error.generic") + e.getLocalizedMessage());
    }

    public synchronized boolean stopServer() {

        if (!isProxyRunning) {
            return false;
        }

        isProxyRunning = false;
        org.parosproxy.paros.network.HttpUtil.closeServerSocket(proxySocket);

        try {
            thread.join(); 

        } catch (Exception e) {
        }

        proxySocket = null;

        return true;
    }

    @Override
    public void run() {

        Socket clientSocket;
        ProxyThread process;

        while (isProxyRunning) {
            try {
                clientSocket = proxySocket.accept();
                process = createProxyProcess(clientSocket);
                process.start();

            } catch (SocketTimeoutException e) {

            } catch (IOException e) {

                try {
                    Thread.sleep(100);

                } catch (InterruptedException e1) {
                }
            }
        }
    }

    protected ServerSocket createServerSocket(String ip, int port)
            throws UnknownHostException, IOException {

        InetAddress addr = null;
        if ((ip != null) && !ip.isEmpty()) {
            addr = InetAddress.getByName(ip);
        }

        ServerSocket socket = new ServerSocket(port, 400, addr);

        return socket;
    }

    protected ProxyThread createProxyProcess(Socket clientSocket) {
        ProxyThread process = new ProxyThread(this, clientSocket);
        return process;
    }

    protected void writeOutput(String s) {}

    public void addProxyListener(ProxyListener listener) {
        listenerList.add(listener);

        Collections.sort(listenerList, getListenersComparator());
    }

    public void removeProxyListener(ProxyListener listener) {
        listenerList.remove(listener);
    }

    synchronized List<ProxyListener> getListenerList() {
        return listenerList;
    }

    public void addPersistentConnectionListener(PersistentConnectionListener listener) {
        persistentConnectionListenerList.add(listener);
        Collections.sort(persistentConnectionListenerList, getListenersComparator());
    }

    public void removePersistentConnectionListener(PersistentConnectionListener listener) {
        persistentConnectionListenerList.remove(listener);
    }

    synchronized List<PersistentConnectionListener> getPersistentConnectionListenerList() {
        return persistentConnectionListenerList;
    }

    public void addOverrideMessageProxyListener(OverrideMessageProxyListener listener) {
        overrideListeners.add(listener);
        Collections.sort(overrideListeners, getListenersComparator());
    }

    public void removeOverrideMessageProxyListener(OverrideMessageProxyListener listener) {
        overrideListeners.remove(listener);
    }

    List<OverrideMessageProxyListener> getOverrideMessageProxyListeners() {
        return overrideListeners;
    }

    public void addConnectRequestProxyListener(ConnectRequestProxyListener listener) {
        connectRequestProxyListeners.add(listener);
    }

    private static void validateListenerNotNull(Object listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Parameter listener must not be null.");
        }
    }

    public void removeConnectRequestProxyListener(ConnectRequestProxyListener listener) {
        validateListenerNotNull(listener);
        connectRequestProxyListeners.remove(listener);
    }

    List<ConnectRequestProxyListener> getConnectRequestProxyListeners() {
        return Collections.unmodifiableList(connectRequestProxyListeners);
    }

    public boolean isAnyProxyThreadRunning() {
        return ProxyThread.isAnyProxyThreadRunning();
    }

    public void setSerialize(boolean serialize) {
        this.serialize = serialize;
    }

    public void addCacheProcessingList(CacheProcessingItem item) {
        cacheProcessingList.add(item);
    }

    Vector<CacheProcessingItem> getCacheProcessingList() {
        return cacheProcessingList;
    }

    public void setExcludeList(List<String> urls) {
        excludeUrls = new ArrayList<>(urls.size());
        for (String url : urls) {
            Pattern p = Pattern.compile(url, Pattern.CASE_INSENSITIVE);
            excludeUrls.add(p);
        }
    }

    public boolean excludeUrl(URI uri) {
        boolean ignore = false;
        if (excludeUrls != null) {
            String uriString = uri.toString();
            for (Pattern p : excludeUrls) {
                if (p.matcher(uriString).matches()) {
                    ignore = true;
                    log.debug("URL excluded: {} Regex: {}", uriString, p.pattern());

                    break;
                }
            }
        }

        return ignore;
    }

    private Comparator<ArrangeableProxyListener> getListenersComparator() {
        if (listenersComparator == null) {
            createListenersComparator();
        }

        return listenersComparator;
    }

    private synchronized void createListenersComparator() {
        if (listenersComparator == null) {
            listenersComparator =
                    new Comparator<>() {
                        @Override
                        public int compare(
                                ArrangeableProxyListener o1, ArrangeableProxyListener o2) {
                            int order1 = o1.getArrangeableListenerOrder();
                            int order2 = o2.getArrangeableListenerOrder();

                            if (order1 < order2) {
                                return -1;

                            } else if (order1 > order2) {
                                return 1;
                            }

                            return 0;
                        }
                    };
        }
    }

    public void setEnableApi(boolean enableApi) {
        this.enableApi = enableApi;
    }

    public boolean isEnableApi() {
        return enableApi;
    }

    public void setShouldPrompt(boolean shouldPrompt) {
        this.shouldPrompt = shouldPrompt;
    }
}
