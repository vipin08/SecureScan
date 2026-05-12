package org.zaproxy.zap.extension.httpsessions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.commons.configuration.ConversionException;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.common.AbstractParam;
import org.zaproxy.zap.extension.api.ZapApiIgnore;

public class HttpSessionsParam extends AbstractParam {

    private static final String DEFAULT_TOKENS_KEY = "httpsessions.tokens";

    private static final String ALL_DEFAULT_TOKENS_KEY = DEFAULT_TOKENS_KEY + ".token";

    private static final String TOKEN_NAME_KEY = "name";
    private static final String TOKEN_ENABLED_KEY = "enabled";

    private static final String PROXY_ONLY_KEY = "httpsessions.proxyOnly";

    private static final String CONFIRM_REMOVE_TOKEN_KEY = "httpsessions.confirmRemoveToken";

    private static final String[] DEFAULT_TOKENS = {
        "asp.net_sessionid",
        "aspsessionid",
        "siteserver",
        "cfid",
        "cftoken",
        "jsessionid",
        "phpsessid",
        "sessid",
        "sid",
        "viewstate",
        "zenid"
    };

    private static final Logger log = LogManager.getLogger(HttpSessionsParam.class);

    private List<HttpSessionToken> defaultTokens = null;

    private List<String> defaultTokensEnabled = null;

    private boolean enabledProxyOnly = false;

    private boolean confirmRemove = true;

    public HttpSessionsParam() {}

    @Override
    protected void parse() {

        try {
            List<HierarchicalConfiguration> fields =
                    ((HierarchicalConfiguration) getConfig())
                            .configurationsAt(ALL_DEFAULT_TOKENS_KEY);
            this.defaultTokens = new ArrayList<>(fields.size());
            this.defaultTokensEnabled = new ArrayList<>(fields.size());
            List<String> tempTokensNames = new ArrayList<>(fields.size());
            for (HierarchicalConfiguration sub : fields) {
                String name = sub.getString(TOKEN_NAME_KEY, "");
                if (!"".equals(name) && !tempTokensNames.contains(name)) {
                    boolean enabled = sub.getBoolean(TOKEN_ENABLED_KEY, true);
                    this.defaultTokens.add(new HttpSessionToken(name, enabled));
                    tempTokensNames.add(name);
                    if (enabled) {
                        this.defaultTokensEnabled.add(name);
                    }
                }
            }
        } catch (ConversionException e) {
            this.defaultTokens = new ArrayList<>(DEFAULT_TOKENS.length);
            log.error("Error while parsing config file: {}", e.getMessage(), e);
        }
        if (this.defaultTokens.isEmpty()) {
            for (String tokenName : DEFAULT_TOKENS) {
                this.defaultTokens.add(new HttpSessionToken(tokenName));
                this.defaultTokensEnabled.add(tokenName);
            }
        }

        this.enabledProxyOnly = getBoolean(PROXY_ONLY_KEY, false);
        this.confirmRemove = getBoolean(CONFIRM_REMOVE_TOKEN_KEY, true);
    }

    public final List<HttpSessionToken> getDefaultTokens() {
        return Collections.unmodifiableList(defaultTokens);
    }

    public final List<String> getDefaultTokensEnabled() {
        return Collections.unmodifiableList(defaultTokensEnabled);
    }

    public void setDefaultTokens(final List<HttpSessionToken> tokens) {
        this.defaultTokens = tokens;

        saveDefaultTokens();
        this.defaultTokensEnabled =
                defaultTokens.stream()
                        .filter(HttpSessionToken::isEnabled)
                        .map(HttpSessionToken::getName)
                        .collect(Collectors.toList());
    }

    private void saveDefaultTokens() {
        ((HierarchicalConfiguration) getConfig()).clearTree(ALL_DEFAULT_TOKENS_KEY);

        for (int i = 0, size = defaultTokens.size(); i < size; ++i) {
            String elementBaseKey = ALL_DEFAULT_TOKENS_KEY + "(" + i + ").";
            HttpSessionToken token = defaultTokens.get(i);

            getConfig().setProperty(elementBaseKey + TOKEN_NAME_KEY, token.getName());
            getConfig().setProperty(elementBaseKey + TOKEN_ENABLED_KEY, token.isEnabled());
        }
    }

    public boolean addDefaultToken(String name, boolean enabled) {
        String normalisedName = getNormalisedSessionTokenName(name);
        if (!getDefaultToken(normalisedName).isPresent()) {
            defaultTokens.add(new HttpSessionToken(normalisedName, enabled));
            if (enabled) {
                defaultTokensEnabled.add(normalisedName);
            }
            saveDefaultTokens();
            return true;
        }
        return false;
    }

    private Optional<HttpSessionToken> getDefaultToken(String name) {
        return defaultTokens.stream().filter(e -> name.equalsIgnoreCase(e.getName())).findFirst();
    }

    public boolean setDefaultTokenEnabled(String name, boolean enabled) {
        Optional<HttpSessionToken> maybeToken =
                getDefaultToken(getNormalisedSessionTokenName(name));
        if (maybeToken.isPresent()) {
            HttpSessionToken token = maybeToken.get();
            if (token.isEnabled() == enabled) {
                return true;
            }
            if (token.isEnabled()) {
                defaultTokensEnabled.remove(token.getName());
            } else {
                defaultTokensEnabled.add(token.getName());
            }
            token.setEnabled(enabled);
            saveDefaultTokens();
            return true;
        }
        return false;
    }

    private static String getNormalisedSessionTokenName(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    public boolean removeDefaultToken(String name) {
        String normalisedName = getNormalisedSessionTokenName(name);
        Optional<HttpSessionToken> maybeToken = getDefaultToken(normalisedName);
        if (maybeToken.isPresent()) {
            defaultTokens.remove(maybeToken.get());
            defaultTokensEnabled.remove(normalisedName);
            saveDefaultTokens();
            return true;
        }
        return false;
    }

    public boolean isEnabledProxyOnly() {
        return enabledProxyOnly;
    }

    public void setEnabledProxyOnly(boolean enabledProxyOnly) {
        this.enabledProxyOnly = enabledProxyOnly;
        getConfig().setProperty(PROXY_ONLY_KEY, enabledProxyOnly);
    }

    @ZapApiIgnore
    public boolean isConfirmRemoveDefaultToken() {
        return this.confirmRemove;
    }

    @ZapApiIgnore
    public void setConfirmRemoveDefaultToken(boolean confirmRemove) {
        this.confirmRemove = confirmRemove;
        getConfig().setProperty(CONFIRM_REMOVE_TOKEN_KEY, confirmRemove);
    }
}
