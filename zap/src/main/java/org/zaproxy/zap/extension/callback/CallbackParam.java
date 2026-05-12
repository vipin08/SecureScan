package org.zaproxy.zap.extension.callback;

import java.util.List;
import org.parosproxy.paros.common.AbstractParam;
import org.zaproxy.zap.utils.NetworkUtils;

@Deprecated
public class CallbackParam extends AbstractParam {

    private static final String PROXY_BASE_KEY = "callback";

    private static final String LOCAL_ADDRESS_KEY = PROXY_BASE_KEY + ".localaddr";
    private static final String REMOTE_ADDRESS_KEY = PROXY_BASE_KEY + ".remoteaddr";
    private static final String PORT_KEY = PROXY_BASE_KEY + ".port";

    private static final String SECURE_KEY = PROXY_BASE_KEY + ".secure";

    private String localAddress;
    private String remoteAddress;
    private int port;
    private boolean secure;

    public CallbackParam() {}

    @Override
    protected void parse() {
        localAddress = getString(LOCAL_ADDRESS_KEY, "0.0.0.0");
        remoteAddress = getString(REMOTE_ADDRESS_KEY, getDefaultAddress());
        port = getInt(PORT_KEY, 0);
        secure = getBoolean(SECURE_KEY, false);
    }

    private String getDefaultAddress() {
        List<String> addrs = NetworkUtils.getAvailableAddresses(false);
        for (String addr : addrs) {
            if (!addr.contains(":") && !addr.equals("localhost") && !addr.equals("127.0.0.1")) {

                return addr;
            }
        }
        if (addrs.size() > 0) {
            return addrs.get(0);
        }

        return "localhost";
    }

    public String getLocalAddress() {
        return localAddress;
    }

    public void setLocalAddress(String localAddress) {
        if (this.localAddress.equals(localAddress)) {
            return;
        }
        this.localAddress = localAddress.trim();
        getConfig().setProperty(LOCAL_ADDRESS_KEY, this.localAddress);
    }

    public String getRemoteAddress() {
        return remoteAddress;
    }

    public void setRemoteAddress(String remoteAddress) {
        if (this.remoteAddress.equals(remoteAddress)) {
            return;
        }
        this.remoteAddress = remoteAddress.trim();
        getConfig().setProperty(REMOTE_ADDRESS_KEY, this.remoteAddress);
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        if (this.port == port) {
            return;
        }
        this.port = port;
        getConfig().setProperty(PORT_KEY, Integer.toString(this.port));
    }

    public boolean isSecure() {
        return secure;
    }

    public void setSecure(boolean secure) {
        if (this.secure == secure) {
            return;
        }
        this.secure = secure;
        getConfig().setProperty(SECURE_KEY, Boolean.toString(this.secure));
    }
}
