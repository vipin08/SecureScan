package org.parosproxy.paros.network;

import java.net.PasswordAuthentication;
import java.security.Security;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.apache.commons.httpclient.HttpState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.common.AbstractParam;
import org.zaproxy.zap.extension.api.ZapApiIgnore;
import org.zaproxy.zap.network.DomainMatcher;

@Deprecated
public class ConnectionParam extends AbstractParam {

    private static Logger log = LogManager.getLogger(ConnectionParam.class);

    private static final String CONNECTION_BASE_KEY = "connection";

    private static final String USE_PROXY_CHAIN_KEY = CONNECTION_BASE_KEY + ".proxyChain.enabled";
    private static final String PROXY_CHAIN_NAME = CONNECTION_BASE_KEY + ".proxyChain.hostName";
    private static final String PROXY_CHAIN_PORT = CONNECTION_BASE_KEY + ".proxyChain.port";
    private static final String USE_PROXY_CHAIN_AUTH_KEY =
            CONNECTION_BASE_KEY + ".proxyChain.authEnabled";
    private static final String PROXY_CHAIN_REALM = CONNECTION_BASE_KEY + ".proxyChain.realm";
    private static final String PROXY_CHAIN_USER_NAME =
            CONNECTION_BASE_KEY + ".proxyChain.userName";
    private static final String PROXY_CHAIN_PASSWORD = CONNECTION_BASE_KEY + ".proxyChain.password";

    private static final String PROXY_EXCLUDED_DOMAIN_KEY =
            CONNECTION_BASE_KEY + ".proxyChain.exclusions";
    private static final String ALL_PROXY_EXCLUDED_DOMAINS_KEY =
            PROXY_EXCLUDED_DOMAIN_KEY + ".exclusion";
    private static final String PROXY_EXCLUDED_DOMAIN_VALUE_KEY = "name";
    private static final String PROXY_EXCLUDED_DOMAIN_REGEX_KEY = "regex";
    private static final String PROXY_EXCLUDED_DOMAIN_ENABLED_KEY = "enabled";
    private static final String CONFIRM_REMOVE_EXCLUDED_DOMAIN =
            CONNECTION_BASE_KEY + ".proxyChain.confirmRemoveExcludedDomain";

    private static final String SECURITY_PROTOCOLS_ENABLED =
            CONNECTION_BASE_KEY + ".securityProtocolsEnabled";
    private static final String SECURITY_PROTOCOL_ELEMENT_KEY = "protocol";
    private static final String ALL_SECURITY_PROTOCOLS_ENABLED_KEY =
            SECURITY_PROTOCOLS_ENABLED + "." + SECURITY_PROTOCOL_ELEMENT_KEY;

    private static final String PROXY_CHAIN_PROMPT = CONNECTION_BASE_KEY + ".proxyChain.prompt";
    private static final String TIMEOUT_IN_SECS = CONNECTION_BASE_KEY + ".timeoutInSecs";
    private static final String SINGLE_COOKIE_REQUEST_HEADER =
            CONNECTION_BASE_KEY + ".singleCookieRequestHeader";
    private static final String HTTP_STATE_ENABLED = CONNECTION_BASE_KEY + ".httpStateEnabled";
    public static final String DEFAULT_USER_AGENT = CONNECTION_BASE_KEY + ".defaultUserAgent";

    public static final String DEFAULT_DEFAULT_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:92.0) Gecko/20100101 Firefox/92.0";

    private static final String DNS_TTL_SUCCESSFUL_QUERIES_SECURITY_PROPERTY =
            "networkaddress.cache.ttl";

    public static final int DNS_DEFAULT_TTL_SUCCESSFUL_QUERIES = 30;

    private static final String DNS_TTL_SUCCESSFUL_QUERIES_KEY =
            CONNECTION_BASE_KEY + ".dnsTtlSuccessfulQueries";

    public static final int DEFAULT_TIMEOUT = 20;

    private static final String SOCKS_PROXY_BASE_KEY = CONNECTION_BASE_KEY + ".socksProxy.";
    private static final String USE_SOCKS_PROXY_KEY = SOCKS_PROXY_BASE_KEY + "enabled";
    private static final String SOCKS_PROXY_HOST_KEY = SOCKS_PROXY_BASE_KEY + "host";
    private static final String SOCKS_PROXY_PORT_KEY = SOCKS_PROXY_BASE_KEY + "port";
    private static final String SOCKS_PROXY_VERSION_KEY = SOCKS_PROXY_BASE_KEY + "version";
    private static final String SOCKS_PROXY_DNS_KEY = SOCKS_PROXY_BASE_KEY + "dns";
    private static final String SOCKS_PROXY_USERNAME_KEY = SOCKS_PROXY_BASE_KEY + "username";
    private static final String SOCKS_PROXY_PASSWORD_KEY = SOCKS_PROXY_BASE_KEY + "password";

    public static final org.zaproxy.zap.network.SocksProxy DEFAULT_SOCKS_PROXY =
            new org.zaproxy.zap.network.SocksProxy("localhost", 1080);

    private static final Pattern LOOPBACK_PATTERN =
            Pattern.compile("\\Qlocalhost\\E|\\Q127.\\E.*|\\Q[::1]\\E|\\Q0.0.0.0\\E|\\Q[::0]\\E");

    private boolean useProxyChain;
    private String proxyChainName = "";
    private int proxyChainPort = 8080;
    private boolean confirmRemoveProxyExcludeDomain = true;
    private boolean useProxyChainAuth;
    private String proxyChainRealm = "";
    private String proxyChainUserName = "";
    private String proxyChainPassword = "";

    private boolean useSocksProxy;
    private org.zaproxy.zap.network.SocksProxy socksProxy = DEFAULT_SOCKS_PROXY;
    private PasswordAuthentication socksProxyPasswordAuth =
            new PasswordAuthentication("", new char[0]);

    private HttpState httpState = null;
    private boolean httpStateEnabled = false;
    private List<DomainMatcher> proxyExcludedDomains = new ArrayList<>(0);
    private List<DomainMatcher> proxyExcludedDomainsEnabled = new ArrayList<>(0);

    private String[] securityProtocolsEnabled;

    private boolean proxyChainPrompt = false;
    private int timeoutInSecs = DEFAULT_TIMEOUT;

    private boolean singleCookieRequestHeader = true;
    private String defaultUserAgent = "";

    private int dnsTtlSuccessfulQueries = DNS_DEFAULT_TTL_SUCCESSFUL_QUERIES;

    public boolean isHttpStateEnabled() {
        return httpStateEnabled;
    }

    public void setHttpStateEnabled(boolean httpStateEnabled) {
        setHttpStateEnabledImpl(httpStateEnabled);
        getConfig().setProperty(HTTP_STATE_ENABLED, this.httpStateEnabled);
    }

    private void setHttpStateEnabledImpl(boolean httpStateEnabled) {
        this.httpStateEnabled = httpStateEnabled;
        if (this.httpStateEnabled) {
            httpState = new HttpState();
        } else {
            httpState = null;
        }
    }

    public ConnectionParam() {}

    @Override
    protected void parse() {
        updateOptions();

        dnsTtlSuccessfulQueries =
                getInt(DNS_TTL_SUCCESSFUL_QUERIES_KEY, DNS_DEFAULT_TTL_SUCCESSFUL_QUERIES);
        Security.setProperty(
                DNS_TTL_SUCCESSFUL_QUERIES_SECURITY_PROPERTY,
                Integer.toString(dnsTtlSuccessfulQueries));

        useProxyChain = getBoolean(USE_PROXY_CHAIN_KEY, false);
        useProxyChainAuth = getBoolean(USE_PROXY_CHAIN_AUTH_KEY, false);

        setProxyChainName(getString(PROXY_CHAIN_NAME, ""));
        setProxyChainPort(getInt(PROXY_CHAIN_PORT, 8080));

        loadProxyExcludedDomains();
        this.confirmRemoveProxyExcludeDomain = getBoolean(CONFIRM_REMOVE_EXCLUDED_DOMAIN, true);

        setProxyChainRealm(getString(PROXY_CHAIN_REALM, ""));
        setProxyChainUserName(getString(PROXY_CHAIN_USER_NAME, ""));

        try {

            if (getConfig().getProperty(PROXY_CHAIN_PROMPT) instanceof String
                    && ((String) getConfig().getProperty(PROXY_CHAIN_PROMPT)).isEmpty()) {

                setProxyChainPrompt(false);
            } else if (getBoolean(PROXY_CHAIN_PROMPT, false)) {
                setProxyChainPrompt(true);
            } else {
                setProxyChainPrompt(false);
                setProxyChainPassword(getString(PROXY_CHAIN_PASSWORD, ""));
            }
        } catch (Exception e) {

            log.error(e.getMessage(), e);
        }

        setTimeoutInSecsImpl(getInt(TIMEOUT_IN_SECS, DEFAULT_TIMEOUT));

        this.singleCookieRequestHeader = getBoolean(SINGLE_COOKIE_REQUEST_HEADER, true);

        setHttpStateEnabledImpl(getBoolean(HTTP_STATE_ENABLED, false));

        this.defaultUserAgent = getString(DEFAULT_USER_AGENT, DEFAULT_DEFAULT_USER_AGENT);
        HttpRequestHeader.setDefaultUserAgent(defaultUserAgent);

        loadSecurityProtocolsEnabled();

        parseSocksProxyOptions();
    }

    private void updateOptions() {
        final String oldKey = CONNECTION_BASE_KEY + "sslConnectPorts";
        if (getConfig().containsKey(oldKey)) {
            getConfig().clearProperty(oldKey);
        }

        final String oldSkipNameKey = CONNECTION_BASE_KEY + ".proxyChain.skipName";
        if (getConfig().containsKey(oldSkipNameKey)) {
            migrateOldSkipNameOption(getConfig().getString(oldSkipNameKey, ""));
            getConfig().clearProperty(oldSkipNameKey);
        }

        if (!getConfig().containsKey(USE_PROXY_CHAIN_KEY)) {
            String proxyName = getConfig().getString(PROXY_CHAIN_NAME, "");
            if (!proxyName.isEmpty()) {
                getConfig().setProperty(USE_PROXY_CHAIN_KEY, Boolean.TRUE);
            }
        }

        if (!getConfig().containsKey(USE_PROXY_CHAIN_AUTH_KEY)) {
            String proxyUserName = getConfig().getString(PROXY_CHAIN_USER_NAME, "");
            if (!proxyUserName.isEmpty()) {
                getConfig().setProperty(USE_PROXY_CHAIN_AUTH_KEY, Boolean.TRUE);
            }
        }
    }

    private void migrateOldSkipNameOption(String skipNames) {
        List<DomainMatcher> excludedDomains = convertOldSkipNameOption(skipNames);

        if (!excludedDomains.isEmpty()) {
            setProxyExcludedDomains(excludedDomains);
        }
    }

    private static List<DomainMatcher> convertOldSkipNameOption(String skipNames) {
        if (skipNames == null || skipNames.isEmpty()) {
            return Collections.emptyList();
        }

        ArrayList<DomainMatcher> excludedDomains = new ArrayList<>();
        String[] names = skipNames.split(";");
        for (String name : names) {
            String excludedDomain = name.trim();
            if (!excludedDomain.isEmpty()) {
                if (excludedDomain.contains("*")) {
                    excludedDomain = excludedDomain.replace(".", "\\.").replace("*", ".*?");
                    try {
                        Pattern pattern = Pattern.compile(excludedDomain, Pattern.CASE_INSENSITIVE);
                        excludedDomains.add(new DomainMatcher(pattern));
                    } catch (IllegalArgumentException e) {
                        log.error("Failed to migrate the excluded domain name: {}", name, e);
                    }
                } else {
                    excludedDomains.add(new DomainMatcher(excludedDomain));
                }
            }
        }
        excludedDomains.trimToSize();
        return excludedDomains;
    }

    public boolean isUseProxyChain() {
        return useProxyChain;
    }

    public void setUseProxyChain(boolean useProxyChain) {
        if (useProxyChain && (getProxyChainName() == null || getProxyChainName().isEmpty())) {
            return;
        }

        this.useProxyChain = useProxyChain;
        getConfig().setProperty(USE_PROXY_CHAIN_KEY, this.useProxyChain);
    }

    public String getProxyChainName() {
        return proxyChainName;
    }

    public void setProxyChainName(String proxyChainName) {
        if (proxyChainName == null) {
            return;
        }
        this.proxyChainName = proxyChainName.trim();
        if (proxyChainName.isEmpty()) {
            setUseProxyChain(false);
        }
        getConfig().setProperty(PROXY_CHAIN_NAME, this.proxyChainName);
    }

    public int getProxyChainPort() {
        return proxyChainPort;
    }

    public void setProxyChainPort(int proxyChainPort) {
        this.proxyChainPort = proxyChainPort;
        getConfig().setProperty(PROXY_CHAIN_PORT, Integer.toString(this.proxyChainPort));
    }

    public boolean isUseProxyChainAuth() {
        return useProxyChainAuth;
    }

    public void setUseProxyChainAuth(boolean useProxyChainAuth) {
        if (useProxyChainAuth
                && (getProxyChainUserName() == null || getProxyChainUserName().isEmpty())) {
            return;
        }

        this.useProxyChainAuth = useProxyChainAuth;
        getConfig().setProperty(USE_PROXY_CHAIN_AUTH_KEY, this.useProxyChainAuth);
    }

    public String getProxyChainRealm() {
        return proxyChainRealm;
    }

    public void setProxyChainRealm(String proxyChainRealm) {
        this.proxyChainRealm = proxyChainRealm.trim();
        getConfig().setProperty(PROXY_CHAIN_REALM, this.proxyChainRealm);
    }

    public String getProxyChainUserName() {
        return proxyChainUserName;
    }

    public void setProxyChainUserName(String proxyChainUserName) {
        this.proxyChainUserName = proxyChainUserName.trim();
        getConfig().setProperty(PROXY_CHAIN_USER_NAME, this.proxyChainUserName);
    }

    public String getProxyChainPassword() {
        return proxyChainPassword.trim();
    }

    public void setProxyChainPassword(String proxyChainPassword) {
        this.proxyChainPassword = proxyChainPassword;
        getConfig().setProperty(PROXY_CHAIN_PASSWORD, this.proxyChainPassword);
    }

    public void setProxyChainPassword(String proxyChainPassword, boolean save) {
        if (save) {
            this.setProxyChainPassword(proxyChainPassword);
        } else {
            this.proxyChainPassword = proxyChainPassword;
        }
    }

    public void setProxyChainPrompt(boolean proxyPrompt) {
        this.proxyChainPrompt = proxyPrompt;
        getConfig().setProperty(PROXY_CHAIN_PROMPT, this.proxyChainPrompt);
    }

    public boolean isProxyChainPrompt() {
        return this.proxyChainPrompt;
    }

    private boolean isDomainExcludedFromProxy(String domainName) {
        if (domainName == null || domainName.isEmpty()) {
            return false;
        }

        for (DomainMatcher excludedDomain : proxyExcludedDomainsEnabled) {
            if (excludedDomain.matches(domainName)) {
                return true;
            }
        }
        return false;
    }

    public boolean isUseProxy(String hostName) {
        if (!isUseProxyChain() || isDomainExcludedFromProxy(hostName)) {
            return false;
        } else {
            return true;
        }
    }

    public HttpState getHttpState() {
        return httpState;
    }

    public void setHttpState(HttpState httpState) {
        this.httpState = httpState;
    }

    public int getTimeoutInSecs() {
        return timeoutInSecs;
    }

    public void setTimeoutInSecs(int timeoutInSecs) {
        setTimeoutInSecsImpl(timeoutInSecs);
        getConfig().setProperty(TIMEOUT_IN_SECS, this.timeoutInSecs);
    }

    private void setTimeoutInSecsImpl(int timeoutInSecs) {
        if (timeoutInSecs < 0) {
            this.timeoutInSecs = 0;
            return;
        }

        this.timeoutInSecs = timeoutInSecs;
    }

    @Deprecated
    public boolean isSingleCookieRequestHeader() {
        return true;
    }

    @Deprecated
    public void setSingleCookieRequestHeader(boolean singleCookieRequestHeader) {}

    @ZapApiIgnore
    public List<DomainMatcher> getProxyExcludedDomains() {
        return proxyExcludedDomains;
    }

    @ZapApiIgnore
    public List<DomainMatcher> getProxyExcludedDomainsEnabled() {
        return proxyExcludedDomainsEnabled;
    }

    public void setProxyExcludedDomains(List<DomainMatcher> proxyExcludedDomains) {
        if (proxyExcludedDomains == null || proxyExcludedDomains.isEmpty()) {
            ((HierarchicalConfiguration) getConfig()).clearTree(ALL_PROXY_EXCLUDED_DOMAINS_KEY);

            this.proxyExcludedDomains = Collections.emptyList();
            this.proxyExcludedDomainsEnabled = Collections.emptyList();
            return;
        }

        this.proxyExcludedDomains = new ArrayList<>(proxyExcludedDomains);

        ((HierarchicalConfiguration) getConfig()).clearTree(ALL_PROXY_EXCLUDED_DOMAINS_KEY);

        int size = proxyExcludedDomains.size();
        ArrayList<DomainMatcher> enabledExcludedDomains = new ArrayList<>(size);
        for (int i = 0; i < size; ++i) {
            String elementBaseKey = ALL_PROXY_EXCLUDED_DOMAINS_KEY + "(" + i + ").";
            DomainMatcher excludedDomain = proxyExcludedDomains.get(i);

            getConfig()
                    .setProperty(
                            elementBaseKey + PROXY_EXCLUDED_DOMAIN_VALUE_KEY,
                            excludedDomain.getValue());
            getConfig()
                    .setProperty(
                            elementBaseKey + PROXY_EXCLUDED_DOMAIN_REGEX_KEY,
                            excludedDomain.isRegex());
            getConfig()
                    .setProperty(
                            elementBaseKey + PROXY_EXCLUDED_DOMAIN_ENABLED_KEY,
                            excludedDomain.isEnabled());

            if (excludedDomain.isEnabled()) {
                enabledExcludedDomains.add(excludedDomain);
            }
        }

        enabledExcludedDomains.trimToSize();
        this.proxyExcludedDomainsEnabled = enabledExcludedDomains;
    }

    private void loadProxyExcludedDomains() {
        List<HierarchicalConfiguration> fields =
                ((HierarchicalConfiguration) getConfig())
                        .configurationsAt(ALL_PROXY_EXCLUDED_DOMAINS_KEY);
        this.proxyExcludedDomains = new ArrayList<>(fields.size());
        ArrayList<DomainMatcher> excludedDomainsEnabled = new ArrayList<>(fields.size());
        for (HierarchicalConfiguration sub : fields) {
            String value = sub.getString(PROXY_EXCLUDED_DOMAIN_VALUE_KEY, "");
            if (value.isEmpty()) {
                log.warn(
                        "Failed to read an outgoing proxy excluded domain entry, required value is empty.");
                continue;
            }

            DomainMatcher excludedDomain = null;
            boolean regex = sub.getBoolean(PROXY_EXCLUDED_DOMAIN_REGEX_KEY, false);
            if (regex) {
                try {
                    Pattern pattern = DomainMatcher.createPattern(value);
                    excludedDomain = new DomainMatcher(pattern);
                } catch (IllegalArgumentException e) {
                    log.error(
                            "Failed to read an outgoing proxy excluded domain entry with regex: {}",
                            value,
                            e);
                }
            } else {
                excludedDomain = new DomainMatcher(value);
            }

            if (excludedDomain != null) {
                excludedDomain.setEnabled(sub.getBoolean(PROXY_EXCLUDED_DOMAIN_ENABLED_KEY, true));

                proxyExcludedDomains.add(excludedDomain);

                if (excludedDomain.isEnabled()) {
                    excludedDomainsEnabled.add(excludedDomain);
                }
            }
        }

        excludedDomainsEnabled.trimToSize();
        this.proxyExcludedDomainsEnabled = excludedDomainsEnabled;
    }

    @ZapApiIgnore
    public boolean isConfirmRemoveProxyExcludedDomain() {
        return this.confirmRemoveProxyExcludeDomain;
    }

    @ZapApiIgnore
    public void setConfirmRemoveProxyExcludedDomain(boolean confirmRemove) {
        this.confirmRemoveProxyExcludeDomain = confirmRemove;
        getConfig().setProperty(CONFIRM_REMOVE_EXCLUDED_DOMAIN, confirmRemoveProxyExcludeDomain);
    }

    @ZapApiIgnore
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
        setClientEnabledProtocols();
    }

    private void loadSecurityProtocolsEnabled() {
        List<Object> protocols = getConfig().getList(ALL_SECURITY_PROTOCOLS_ENABLED_KEY);
        if (!protocols.isEmpty()) {
            securityProtocolsEnabled = new String[protocols.size()];
            securityProtocolsEnabled = protocols.toArray(securityProtocolsEnabled);
            setClientEnabledProtocols();
        } else {
            setSecurityProtocolsEnabled(SSLConnector.getClientEnabledProtocols());
        }
    }

    private void setClientEnabledProtocols() {
        try {
            SSLConnector.setClientEnabledProtocols(securityProtocolsEnabled);
        } catch (IllegalArgumentException e) {
            log.warn(
                    "Failed to set persisted protocols {} falling back to {} caused by: {}",
                    Arrays.toString(securityProtocolsEnabled),
                    Arrays.toString(SSLConnector.getFailSafeProtocols()),
                    e.getMessage());
            securityProtocolsEnabled = SSLConnector.getFailSafeProtocols();
            SSLConnector.setClientEnabledProtocols(securityProtocolsEnabled);
        }
    }

    public String getDefaultUserAgent() {
        return this.defaultUserAgent;
    }

    public void setDefaultUserAgent(String defaultUserAgent) {
        this.defaultUserAgent = defaultUserAgent;
        HttpRequestHeader.setDefaultUserAgent(defaultUserAgent);
        getConfig().setProperty(DEFAULT_USER_AGENT, defaultUserAgent);
    }

    public int getDnsTtlSuccessfulQueries() {
        return dnsTtlSuccessfulQueries;
    }

    public void setDnsTtlSuccessfulQueries(int ttl) {
        if (dnsTtlSuccessfulQueries == ttl) {
            return;
        }

        dnsTtlSuccessfulQueries = ttl;
        getConfig().setProperty(DNS_TTL_SUCCESSFUL_QUERIES_KEY, ttl);
    }

    private void parseSocksProxyOptions() {
        String host = System.getProperty("socksProxyHost");
        int port;
        String version;
        boolean useDns = getBoolean(SOCKS_PROXY_DNS_KEY, DEFAULT_SOCKS_PROXY.isUseDns());

        if (host != null && !host.isEmpty()) {
            port = parseSocksPort(System.getProperty("socksProxyPort"));
            version = System.getProperty("socksProxyVersion");

            useSocksProxy = true;
        } else {
            host = getString(SOCKS_PROXY_HOST_KEY, DEFAULT_SOCKS_PROXY.getHost());
            port = parseSocksPort(getConfig().getString(SOCKS_PROXY_PORT_KEY));
            version =
                    getString(
                            SOCKS_PROXY_VERSION_KEY,
                            String.valueOf(DEFAULT_SOCKS_PROXY.getVersion().number()));

            useSocksProxy = getBoolean(USE_SOCKS_PROXY_KEY, false);
        }

        socksProxy =
                new org.zaproxy.zap.network.SocksProxy(
                        host,
                        port,
                        org.zaproxy.zap.network.SocksProxy.Version.from(version),
                        useDns);
        if (useSocksProxy) {
            apply(socksProxy);
        }

        socksProxyPasswordAuth =
                new PasswordAuthentication(
                        getString(SOCKS_PROXY_USERNAME_KEY, ""),
                        getString(SOCKS_PROXY_PASSWORD_KEY, "").toCharArray());
    }

    private static int parseSocksPort(String value) {
        if (value == null || value.isEmpty()) {
            return DEFAULT_SOCKS_PROXY.getPort();
        }

        int port;
        try {
            port = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            log.warn("Failed to parse the SOCKS port: {}", value, e);
            return DEFAULT_SOCKS_PROXY.getPort();
        }

        if (port > 0 && port <= 65535) {
            return port;
        }

        log.warn("Invalid SOCKS port: {}", value);
        return DEFAULT_SOCKS_PROXY.getPort();
    }

    private void apply(org.zaproxy.zap.network.SocksProxy socksProxy) {
        String host = "";
        String port = "";
        String version = "";
        if (useSocksProxy) {
            host = socksProxy.getHost();
            port = Integer.toString(socksProxy.getPort());
            version = Integer.toString(socksProxy.getVersion().number());
        }
        System.setProperty("socksProxyHost", host);
        System.setProperty("socksProxyPort", port);
        System.setProperty("socksProxyVersion", version);
    }

    @ZapApiIgnore
    public boolean shouldResolveRemoteHostname(String hostname) {
        if (!useSocksProxy
                || !socksProxy.isUseDns()
                || socksProxy.getVersion() != org.zaproxy.zap.network.SocksProxy.Version.SOCKS5) {
            return true;
        }
        return LOOPBACK_PATTERN.matcher(hostname).matches();
    }

    public boolean isUseSocksProxy() {
        return useSocksProxy;
    }

    public void setUseSocksProxy(boolean useSocksProxy) {
        if (this.useSocksProxy == useSocksProxy) {
            return;
        }

        this.useSocksProxy = useSocksProxy;

        getConfig().setProperty(USE_SOCKS_PROXY_KEY, useSocksProxy);

        apply(socksProxy);
    }

    @ZapApiIgnore
    public org.zaproxy.zap.network.SocksProxy getSocksProxy() {
        return socksProxy;
    }

    public void setSocksProxy(org.zaproxy.zap.network.SocksProxy socksProxy) {
        if (this.socksProxy.equals(socksProxy)) {
            return;
        }

        this.socksProxy = Objects.requireNonNull(socksProxy);

        getConfig().setProperty(SOCKS_PROXY_HOST_KEY, socksProxy.getHost());
        getConfig().setProperty(SOCKS_PROXY_PORT_KEY, socksProxy.getPort());
        getConfig().setProperty(SOCKS_PROXY_VERSION_KEY, socksProxy.getVersion().number());
        getConfig().setProperty(SOCKS_PROXY_DNS_KEY, socksProxy.isUseDns());

        if (useSocksProxy) {
            apply(socksProxy);
        }
    }

    @ZapApiIgnore
    public PasswordAuthentication getSocksProxyPasswordAuth() {
        return socksProxyPasswordAuth;
    }

    public void setSocksProxyPasswordAuth(PasswordAuthentication passwordAuth) {
        this.socksProxyPasswordAuth = Objects.requireNonNull(passwordAuth);

        getConfig().setProperty(SOCKS_PROXY_USERNAME_KEY, passwordAuth.getUserName());
        getConfig().setProperty(SOCKS_PROXY_PASSWORD_KEY, new String(passwordAuth.getPassword()));
    }
}
