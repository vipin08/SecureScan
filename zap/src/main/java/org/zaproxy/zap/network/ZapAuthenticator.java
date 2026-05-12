package org.zaproxy.zap.network;

import java.net.Authenticator;
import java.net.PasswordAuthentication;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.model.Model;

@Deprecated
public class ZapAuthenticator extends Authenticator {

    private static final ZapAuthenticator SINGLETON = new ZapAuthenticator();

    private static final Logger logger = LogManager.getLogger(ZapAuthenticator.class);

    private static org.parosproxy.paros.network.ConnectionParam connectionOptions;

    private ZapAuthenticator() {}

    public static ZapAuthenticator getSingleton() {
        return SINGLETON;
    }

    @Override
    protected PasswordAuthentication getPasswordAuthentication() {
        PasswordAuthentication passwordAuthentication = getPasswordAuthenticationImpl();
        if (logger.isDebugEnabled()) {
            StringBuilder strBuilder = new StringBuilder();
            strBuilder.append("Getting password authentication for:").append('\n');
            strBuilder.append("Host      = ").append(getRequestingHost()).append('\n');
            strBuilder.append("Site      = ").append(getRequestingSite()).append('\n');
            strBuilder.append("Port      = ").append(getRequestingPort()).append('\n');
            strBuilder.append("Protocol  = ").append(getRequestingProtocol()).append('\n');
            strBuilder.append("Prompt    = ").append(getRequestingPrompt()).append('\n');
            strBuilder.append("Scheme    = ").append(getRequestingScheme()).append('\n');
            strBuilder.append("URL       = ").append(getRequestingURL()).append('\n');
            strBuilder.append("Auth Type = ").append(getRequestorType()).append('\n');
            strBuilder.append("Result: ");
            if (passwordAuthentication == null) {
                strBuilder.append(passwordAuthentication);
            } else {
                strBuilder.append("[Username: ").append(passwordAuthentication.getUserName());
                strBuilder.append(", Password: *****]");
            }
            logger.debug(strBuilder);
        }
        return passwordAuthentication;
    }

    private PasswordAuthentication getPasswordAuthenticationImpl() {
        if (isForSocksProxy()) {
            return getConnectionOptions().getSocksProxyPasswordAuth();
        }

        if (isForHttpProxy()) {
            return new PasswordAuthentication(
                    getConnectionOptions().getProxyChainUserName(),
                    getConnectionOptions().getProxyChainPassword().toCharArray());
        }

        return null;
    }

    private boolean isForSocksProxy() {
        if (!getConnectionOptions().isUseSocksProxy()) {
            return false;
        }

        SocksProxy socksProxy = getConnectionOptions().getSocksProxy();
        return socksProxy.getVersion() == SocksProxy.Version.SOCKS5
                && getRequestorType() == RequestorType.SERVER
                && SocksProxy.Version.SOCKS5.name().equals(getRequestingProtocol())
                && socksProxy.getPort() == getRequestingPort()
                && socksProxy.getHost().equals(getRequestingHost());
    }

    private boolean isForHttpProxy() {
        return getRequestorType() == RequestorType.PROXY
                && getRequestingURL() != null
                && getConnectionOptions().isUseProxy(getRequestingURL().getHost())
                && getConnectionOptions().getProxyChainPort() == getRequestingPort()
                && getConnectionOptions().getProxyChainName().equals(getRequestingHost());
    }

    private static org.parosproxy.paros.network.ConnectionParam getConnectionOptions() {
        if (connectionOptions == null) {
            connectionOptions = Model.getSingleton().getOptionsParam().getConnectionParam();
        }
        return connectionOptions;
    }
}
