package org.parosproxy.paros.core.proxy;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.common.AbstractParam;

@Deprecated
public class ProxyParam extends AbstractParam {

    private static final Logger logger = LogManager.getLogger(ProxyParam.class);

    private static final String PROXY_BASE_KEY = "proxy";

    private static final String PROXY_IP = "proxy.ip";
    private static final String PROXY_PORT = "proxy.port";

    private static final String USE_REVERSE_PROXY = "proxy.reverseProxy.use";
    private static final String REVERSE_PROXY_IP = "proxy.reverseProxy.ip";
    private static final String REVERSE_PROXY_HTTP_PORT = "proxy.reverseProxy.httpPort";
    private static final String REVERSE_PROXY_HTTPS_PORT = "proxy.reverseProxy.httpsPort";

    private static final String PROXY_BEHIND_NAT = PROXY_BASE_KEY + ".behindnat";

    private static final String SECURITY_PROTOCOLS_ENABLED =
            PROXY_BASE_KEY + ".securityProtocolsEnabled";
    private static final String ALL_SECURITY_PROTOCOLS_ENABLED_KEY =
            SECURITY_PROTOCOLS_ENABLED + ".protocol";

    private static final String REMOVE_UNSUPPORTED_ENCODINGS = "proxy.removeUnsupportedEncodings";

    private static final String ALWAYS_DECODE_GZIP = "proxy.decodeGzip";

    private String proxyIp = "localhost";
    private int proxyPort = 8080;
    private int useReverseProxy = 0;
    private String reverseProxyIp = "localhost";
    private int reverseProxyHttpPort = 80;
    private int reverseProxyHttpsPort = 443;

    private boolean proxyIpAnyLocalAddress;

    private boolean removeUnsupportedEncodings = true;

    private boolean alwaysDecodeGzip = true;

    private boolean behindNat;

    private String[] securityProtocolsEnabled;

    public ProxyParam() {}

    @Override
    protected void parse() {
        proxyIp = getString(PROXY_IP, "localhost");
        determineProxyIpAnyLocalAddress();

        proxyPort = getInt(PROXY_PORT, 8080);

        reverseProxyIp = getString(REVERSE_PROXY_IP, "localhost");
        if (reverseProxyIp.equalsIgnoreCase("localhost")
                || reverseProxyIp.equalsIgnoreCase("127.0.0.1")) {
            try {
                reverseProxyIp = InetAddress.getLocalHost().getHostAddress();

            } catch (UnknownHostException e1) {
                logger.error(e1.getMessage(), e1);
            }
        }

        reverseProxyHttpPort = getInt(REVERSE_PROXY_HTTP_PORT, 80);
        reverseProxyHttpsPort = getInt(REVERSE_PROXY_HTTPS_PORT, 443);
        useReverseProxy = getInt(USE_REVERSE_PROXY, 0);

        removeUnsupportedEncodings = getBoolean(REMOVE_UNSUPPORTED_ENCODINGS, true);
        alwaysDecodeGzip = getBoolean(ALWAYS_DECODE_GZIP, true);

        loadSecurityProtocolsEnabled();

        behindNat = getBoolean(PROXY_BEHIND_NAT, false);
    }

    public String getProxyIp() {
        if (isProxyIpAnyLocalAddress()) {
            try {
                return InetAddress.getLocalHost().getHostAddress();

            } catch (UnknownHostException ex) {
                return "localhost";
            }

        } else {
            return proxyIp;
        }
    }

    public String getRawProxyIP() {
        if (proxyIp == null || proxyIp.length() == 0) {
            return "0.0.0.0";
        }
        return proxyIp;
    }

    public void setProxyIp(String proxyIp) {
        if (this.proxyIp.equals(proxyIp)) {
            return;
        }
        this.proxyIp = proxyIp.trim();
    }

    public int getProxyPort() {
        return proxyPort;
    }

    public void setProxyPort(int proxyPort) {
        this.proxyPort = proxyPort;
    }

    public String getReverseProxyIp() {
        return reverseProxyIp;
    }

    public void setReverseProxyIp(String reverseProxyIp) {
        this.reverseProxyIp = reverseProxyIp.trim();
        getConfig().setProperty(REVERSE_PROXY_IP, this.reverseProxyIp);
    }

    public int getReverseProxyHttpPort() {
        return reverseProxyHttpPort;
    }

    public void setReverseProxyHttpPort(int reverseProxyHttpPort) {
        this.reverseProxyHttpPort = reverseProxyHttpPort;
        getConfig()
                .setProperty(REVERSE_PROXY_HTTP_PORT, Integer.toString(this.reverseProxyHttpPort));
    }

    public int getReverseProxyHttpsPort() {
        return reverseProxyHttpsPort;
    }

    public void setReverseProxyHttpsPort(int reverseProxyHttpsPort) {
        this.reverseProxyHttpsPort = reverseProxyHttpsPort;
        getConfig()
                .setProperty(
                        REVERSE_PROXY_HTTPS_PORT, Integer.toString(this.reverseProxyHttpsPort));
    }

    public boolean isUseReverseProxy() {
        return (useReverseProxy != 0);
    }

    public void setUseReverseProxy(boolean isUse) {
        if (isUse) {
            useReverseProxy = 1;
            getConfig().setProperty(USE_REVERSE_PROXY, Integer.toString(useReverseProxy));
            return;
        }

        useReverseProxy = 0;
        getConfig().setProperty(USE_REVERSE_PROXY, Integer.toString(useReverseProxy));
    }

    public void setRemoveUnsupportedEncodings(boolean remove) {
        if (removeUnsupportedEncodings != remove) {
            this.removeUnsupportedEncodings = remove;
            getConfig().setProperty(REMOVE_UNSUPPORTED_ENCODINGS, removeUnsupportedEncodings);
        }
    }

    public boolean isRemoveUnsupportedEncodings() {
        return removeUnsupportedEncodings;
    }

    public boolean isAlwaysDecodeGzip() {
        return alwaysDecodeGzip;
    }

    public void setAlwaysDecodeGzip(boolean alwaysDecodeGzip) {
        this.alwaysDecodeGzip = alwaysDecodeGzip;
        getConfig().setProperty(ALWAYS_DECODE_GZIP, alwaysDecodeGzip);
    }

    public String[] getSecurityProtocolsEnabled() {
        return Arrays.copyOf(securityProtocolsEnabled, securityProtocolsEnabled.length);
    }

    public void setSecurityProtocolsEnabled(String[] enabledProtocols) {
        if (enabledProtocols == null || enabledProtocols.length == 0) {
            return;
        }
        for (int i = 0; i < enabledProtocols.length; i++) {
            if (enabledProtocols[i] == null || enabledProtocols[i].isEmpty()) {
                throw new IllegalArgumentException(
                        "The parameter enabledProtocols must not contain null or empty elements.");
            }
        }

        ((HierarchicalConfiguration) getConfig()).clearTree(ALL_SECURITY_PROTOCOLS_ENABLED_KEY);

        for (int i = 0; i < enabledProtocols.length; ++i) {
            String elementBaseKey = ALL_SECURITY_PROTOCOLS_ENABLED_KEY + "(" + i + ")";
            getConfig().setProperty(elementBaseKey, enabledProtocols[i]);
        }

        this.securityProtocolsEnabled = Arrays.copyOf(enabledProtocols, enabledProtocols.length);
        setServerEnabledProtocols();
    }

    private void loadSecurityProtocolsEnabled() {
        List<Object> protocols = getConfig().getList(ALL_SECURITY_PROTOCOLS_ENABLED_KEY);
        if (!protocols.isEmpty()) {
            securityProtocolsEnabled = new String[protocols.size()];
            securityProtocolsEnabled = protocols.toArray(securityProtocolsEnabled);
            setServerEnabledProtocols();
        } else {
            setSecurityProtocolsEnabled(
                    org.parosproxy.paros.network.SSLConnector.getServerEnabledProtocols());
        }
    }

    private void setServerEnabledProtocols() {
        try {
            org.parosproxy.paros.network.SSLConnector.setServerEnabledProtocols(
                    securityProtocolsEnabled);
        } catch (IllegalArgumentException e) {
            logger.warn(
                    "Failed to set persisted protocols {} falling back to {} caused by: {}",
                    Arrays.toString(securityProtocolsEnabled),
                    Arrays.toString(
                            org.parosproxy.paros.network.SSLConnector.getFailSafeProtocols()),
                    e.getMessage());
            securityProtocolsEnabled =
                    org.parosproxy.paros.network.SSLConnector.getFailSafeProtocols();
            org.parosproxy.paros.network.SSLConnector.setServerEnabledProtocols(
                    securityProtocolsEnabled);
        }
    }

    public boolean isProxyIpAnyLocalAddress() {
        return proxyIpAnyLocalAddress;
    }

    private void determineProxyIpAnyLocalAddress() {
        try {
            proxyIpAnyLocalAddress =
                    proxyIp.isEmpty() || InetAddress.getByName(proxyIp).isAnyLocalAddress();
        } catch (UnknownHostException e) {
            proxyIpAnyLocalAddress = false;
        }
    }

    public boolean isBehindNat() {
        return behindNat;
    }

    public void setBehindNat(boolean behindNat) {
        this.behindNat = behindNat;
        getConfig().setProperty(PROXY_BEHIND_NAT, behindNat);
    }
}
