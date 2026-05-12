package org.zaproxy.zap.extension.anticsrf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.apache.commons.configuration.ConversionException;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.common.AbstractParam;
import org.zaproxy.zap.extension.api.ZapApiIgnore;

public class AntiCsrfParam extends AbstractParam {

    private static final Logger LOGGER = LogManager.getLogger(AntiCsrfParam.class);

    private static final String ANTI_CSRF_BASE_KEY = "anticsrf";

    private static final String ALL_TOKENS_KEY = ANTI_CSRF_BASE_KEY + ".tokens.token";

    private static final String TOKEN_NAME_KEY = "name";
    private static final String TOKEN_ENABLED_KEY = "enabled";

    private static final String CONFIRM_REMOVE_TOKEN_KEY =
            ANTI_CSRF_BASE_KEY + ".confirmRemoveToken";

    private static final String PARTIAL_MATCHING_ENABLED =
            ANTI_CSRF_BASE_KEY + ".partialMatchingEnabled";

    private static final String[] DEFAULT_TOKENS_NAMES = {
        "anticsrf",
        "CSRFToken",
        "__RequestVerificationToken",
        "csrfmiddlewaretoken",
        "authenticity_token",
        "OWASP_CSRFTOKEN",
        "anoncsrf",
        "csrf_token",
        "_csrf",
        "_csrfSecret",
        "__csrf_magic",
        "CSRF",
        "_token",
        "_csrf_token",
        "_csrfToken"
    };

    private List<AntiCsrfParamToken> tokens = null;
    private List<String> enabledTokensNames = null;

    private boolean confirmRemoveToken = true;

    private boolean partialMatchingEnabled = true;

    public AntiCsrfParam() {}

    @Override
    protected void parse() {
        try {
            List<HierarchicalConfiguration> fields =
                    ((HierarchicalConfiguration) getConfig()).configurationsAt(ALL_TOKENS_KEY);
            this.tokens = new ArrayList<>(fields.size());
            enabledTokensNames = new ArrayList<>(fields.size());
            List<String> tempTokensNames = new ArrayList<>(fields.size());
            for (HierarchicalConfiguration sub : fields) {
                String name = sub.getString(TOKEN_NAME_KEY, "");
                if (!"".equals(name) && !tempTokensNames.contains(name)) {
                    boolean enabled = sub.getBoolean(TOKEN_ENABLED_KEY, true);
                    this.tokens.add(new AntiCsrfParamToken(name, enabled));
                    tempTokensNames.add(name);
                    if (enabled) {
                        enabledTokensNames.add(name);
                    }
                }
            }
        } catch (ConversionException e) {
            LOGGER.error("Error while loading anti CSRF tokens: {}", e.getMessage(), e);
            this.tokens = new ArrayList<>(DEFAULT_TOKENS_NAMES.length);
            this.enabledTokensNames = new ArrayList<>(DEFAULT_TOKENS_NAMES.length);
        }

        addMissingTokens();

        this.confirmRemoveToken = getBoolean(CONFIRM_REMOVE_TOKEN_KEY, true);
        this.partialMatchingEnabled = getBoolean(PARTIAL_MATCHING_ENABLED, true);
    }

    private void addMissingTokens() {
        List<String> defaultTokensNames = Arrays.asList(DEFAULT_TOKENS_NAMES);
        if (getTokensNames().containsAll(defaultTokensNames)) {
            return;
        }
        defaultTokensNames.forEach((token) -> addToken(token));

        setTokens(tokens);
    }

    @ZapApiIgnore
    public List<AntiCsrfParamToken> getTokens() {
        return tokens;
    }

    @ZapApiIgnore
    public void setTokens(List<AntiCsrfParamToken> tokens) {
        this.tokens = new ArrayList<>(tokens);

        ((HierarchicalConfiguration) getConfig()).clearTree(ALL_TOKENS_KEY);

        ArrayList<String> enabledTokens = new ArrayList<>(tokens.size());
        for (int i = 0, size = tokens.size(); i < size; ++i) {
            String elementBaseKey = ALL_TOKENS_KEY + "(" + i + ").";
            AntiCsrfParamToken token = tokens.get(i);

            getConfig().setProperty(elementBaseKey + TOKEN_NAME_KEY, token.getName());
            getConfig().setProperty(elementBaseKey + TOKEN_ENABLED_KEY, token.isEnabled());

            if (token.isEnabled()) {
                enabledTokens.add(token.getName());
            }
        }

        enabledTokens.trimToSize();
        this.enabledTokensNames = enabledTokens;
    }

    public void addToken(String name) {
        if (name == null || name.isEmpty()) {
            return;
        }

        if (tokens.stream().noneMatch(token -> name.equals(token.getName()))) {
            this.tokens.add(new AntiCsrfParamToken(name));
            this.enabledTokensNames.add(name);
        }
    }

    public void removeToken(String name) {
        if (name == null || name.isEmpty()) {
            return;
        }

        for (Iterator<AntiCsrfParamToken> it = tokens.iterator(); it.hasNext(); ) {
            AntiCsrfParamToken token = it.next();
            if (name.equals(token.getName())) {
                it.remove();
                if (token.isEnabled()) {
                    this.enabledTokensNames.remove(name);
                }
                break;
            }
        }
    }

    @ZapApiIgnore
    public List<String> getTokensNames() {
        return enabledTokensNames;
    }

    @ZapApiIgnore
    public boolean isConfirmRemoveToken() {
        return this.confirmRemoveToken;
    }

    @ZapApiIgnore
    public void setConfirmRemoveToken(boolean confirmRemove) {
        this.confirmRemoveToken = confirmRemove;
        getConfig().setProperty(CONFIRM_REMOVE_TOKEN_KEY, confirmRemoveToken);
    }

    public boolean isPartialMatchingEnabled() {
        return partialMatchingEnabled;
    }

    public void setPartialMatchingEnabled(boolean enabled) {
        this.partialMatchingEnabled = enabled;
        getConfig().setProperty(PARTIAL_MATCHING_ENABLED, partialMatchingEnabled);
    }
}
