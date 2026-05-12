package org.zaproxy.zap.network;

import java.io.IOException;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Deprecated
public class ZapProxySelector extends ProxySelector {

    private static final ProxySelector DEFAULT_PROXY_SELECTOR = ProxySelector.getDefault();

    private static final ZapProxySelector SINGLETON = new ZapProxySelector();

    private static final Logger logger = LogManager.getLogger(ZapProxySelector.class);

    private ZapProxySelector() {}

    public static ZapProxySelector getSingleton() {
        return SINGLETON;
    }

    public static ProxySelector getDefaultProxySelector() {
        return DEFAULT_PROXY_SELECTOR;
    }

    @Override
    public List<Proxy> select(URI uri) {
        List<Proxy> proxies = getDefaultProxySelector().select(uri);
        logger.debug("Selected proxies for {} {}", uri, proxies);
        return proxies;
    }

    @Override
    public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
        logger.debug("Connect failed for {} {}", uri, sa, ioe);

        getDefaultProxySelector().connectFailed(uri, sa, ioe);
    }
}
