package org.zaproxy.zap.extension.proxies;

import org.zaproxy.zap.utils.Enableable;

@Deprecated
public class ProxiesParamProxy extends Enableable {

    private String address = "localhost";
    private int port = 8080;

    private boolean proxyIpAnyLocalAddress;

    private boolean removeUnsupportedEncodings = true;

    private boolean alwaysDecodeGzip = true;

    private boolean behindNat;

    public ProxiesParamProxy(boolean enabled) {
        super(enabled);
    }

    public ProxiesParamProxy(String address, int port, boolean enabled) {
        this(enabled);

        this.address = address;
        this.port = port;
    }

    public ProxiesParamProxy(
            String address,
            int port,
            boolean enabled,
            boolean proxyIpAnyLocalAddress,
            boolean removeUnsupportedEncodings,
            boolean alwaysDecodeGzip,
            boolean behindNat) {
        super(enabled);
        this.address = address;
        this.port = port;
        this.proxyIpAnyLocalAddress = proxyIpAnyLocalAddress;
        this.removeUnsupportedEncodings = removeUnsupportedEncodings;
        this.alwaysDecodeGzip = alwaysDecodeGzip;
        this.behindNat = behindNat;
    }

    public ProxiesParamProxy(ProxiesParamProxy proxy) {
        this(
                proxy.address,
                proxy.port,
                proxy.isEnabled(),
                proxy.proxyIpAnyLocalAddress,
                proxy.removeUnsupportedEncodings,
                proxy.alwaysDecodeGzip,
                proxy.behindNat);
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public boolean isProxyIpAnyLocalAddress() {
        return proxyIpAnyLocalAddress;
    }

    public void setProxyIpAnyLocalAddress(boolean proxyIpAnyLocalAddress) {
        this.proxyIpAnyLocalAddress = proxyIpAnyLocalAddress;
    }

    public boolean isRemoveUnsupportedEncodings() {
        return removeUnsupportedEncodings;
    }

    public void setRemoveUnsupportedEncodings(boolean removeUnsupportedEncodings) {
        this.removeUnsupportedEncodings = removeUnsupportedEncodings;
    }

    public boolean isAlwaysDecodeGzip() {
        return alwaysDecodeGzip;
    }

    public void setAlwaysDecodeGzip(boolean alwaysDecodeGzip) {
        this.alwaysDecodeGzip = alwaysDecodeGzip;
    }

    public boolean isBehindNat() {
        return behindNat;
    }

    public void setBehindNat(boolean behindNat) {
        this.behindNat = behindNat;
    }
}
