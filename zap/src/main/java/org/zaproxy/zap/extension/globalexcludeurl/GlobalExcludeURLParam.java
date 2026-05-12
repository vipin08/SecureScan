package org.zaproxy.zap.extension.globalexcludeurl;

import java.util.ArrayList;
import java.util.List;
import org.apache.commons.configuration.ConversionException;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.common.AbstractParam;
import org.zaproxy.zap.extension.api.ZapApiIgnore;

@SuppressWarnings("removal")
@Deprecated(since = "2.13.0", forRemoval = true)
public class GlobalExcludeURLParam extends AbstractParam {

    private static final Logger LOGGER = LogManager.getLogger(GlobalExcludeURLParam.class);

    private static final String GLOBAL_EXCLUDE_URL_BASE_KEY = "globalexcludeurl";

    private static final String ALL_TOKENS_KEY = GLOBAL_EXCLUDE_URL_BASE_KEY + ".url_list.url";

    private static final String TOKEN_REGEX_KEY = "regex";
    private static final String TOKEN_DESCRIPTION_KEY = "description";
    private static final String TOKEN_ENABLED_KEY = "enabled";

    private static final String CONFIRM_REMOVE_TOKEN_KEY =
            GLOBAL_EXCLUDE_URL_BASE_KEY + ".confirmRemoveToken";

    private static ArrayList<GlobalExcludeURLParamToken> defaultList = new ArrayList<>();

    private void setDefaultList() {

        final String defaultListArray[][] = {
            {
                "^.*\\.(?:gif|jpe?g|png|ico|icns|bmp)$",
                "Extension - Image (ends with .extension)",
                "false"
            },
            {
                "^.*\\.(?:mp[34]|mpe?g|m4[ap]|aac|avi|mov|wmv|og[gav])$",
                "Extension - Audio/Video (ends with .extension)",
                "false"
            },
            {
                "^.*\\.(?:pdf|docx?|xlsx?|pptx?)$",
                "Extension - PDF & Office (ends with .extension)",
                "false"
            },
            {
                "^.*\\.(?:css|js)$",
                "Extension - Stylesheet, JavaScript (ends with .extension)",
                "false"
            },
            {
                "^.*\\.(?:sw[fa]|flv)$",
                "Extension - Flash & related (ends with .extension)",
                "false"
            },
            {
                "^[^\\?]*\\.(?:gif|jpe?g|png|ico|icns|bmp)\\?.*$",
                "ExtParam - Image (extension plus ?params=values)",
                "false"
            },
            {
                "^[^\\?]*\\.(?:mp[34]|mpe?g|m4[ap]|aac|avi|mov|wmv|og[gav])\\?.*$",
                "ExtParam - Audio/Video (extension plus ?params=values)",
                "false"
            },
            {
                "^[^\\?]*\\.(?:pdf|docx?|xlsx?|pptx?)\\?.*$",
                "ExtParam - PDF & Office (extension plus ?params=values)",
                "false"
            },
            {
                "^[^\\?]*\\.(?:css|js)\\?.*$",
                "ExtParam - Stylesheet, JavaScript (extension plus ?params=values)",
                "false"
            },
            {
                "^[^\\?]*\\.(?:sw[fa]|flv)\\?.*$",
                "ExtParam - Flash & related (extension plus ?params=values)",
                "false"
            },
            {
                "^[^\\?]*/(?:WebResource|ScriptResource)\\.axd\\?d=.*$",
                "ExtParam - .NET adx resources (SR/WR.adx?d=)",
                "false"
            },
            {
                "^https?:
                "Site - Bing API queries",
                "false"
            },
            {
                "^https?:
                "Site - Google malware detector updates",
                "true"
            },
            {"^https?:
            {
                "^https?:
                "Site - Firefox browser updates",
                "true"
            },
            {
                "^https?:
                "Site - Firefox extensions phoning home",
                "false"
            },
            {

                "^https?:
                "Site - Microsoft Windows updates",
                "true"
            },
            {
                "^https?:
                "Site - Google Chrome extension updates",
                "true"
            },
            {
                "^https?:
                "Site - Firefox captive portal detection",
                "true"
            },
            {"^https?:
            {
                "^https?:
                "Site - Firefox h264 codec download", 
                "false"
            },
            {"^https?:
            {
                "^https?:
                "Site - Mozilla CDN (requests such as getpocket)",
                "true"
            },
            {
                "^https?:
                "Site - Firefox browser telemetry",
                "true"
            },
            {
                "^https?:
                "Site - Adblockplus updates and notifications",
                "false"
            },
            {"^https?:
            {"^https?:
        };

        for (String row[] : defaultListArray) {
            boolean b = row[2].equalsIgnoreCase("true") ? true : false;
            defaultList.add(new GlobalExcludeURLParamToken(row[0], row[1], b));
        }
    }

    private List<GlobalExcludeURLParamToken> tokens = null;
    private List<String> enabledTokensNames = null;

    private boolean confirmRemoveToken = true;

    public GlobalExcludeURLParam() {
        super();
        setDefaultList();
    }

    @Override
    protected void parse() {
        try {
            List<HierarchicalConfiguration> fields =
                    ((HierarchicalConfiguration) getConfig()).configurationsAt(ALL_TOKENS_KEY);
            this.tokens = new ArrayList<>(fields.size());
            enabledTokensNames = new ArrayList<>(fields.size());
            List<String> tempTokensNames = new ArrayList<>(fields.size());
            for (HierarchicalConfiguration sub : fields) {
                String regex = sub.getString(TOKEN_REGEX_KEY, "");
                if (!"".equals(regex) && !tempTokensNames.contains(regex)) {
                    boolean enabled = sub.getBoolean(TOKEN_ENABLED_KEY, true);
                    String desc = sub.getString(TOKEN_DESCRIPTION_KEY, "");
                    this.tokens.add(new GlobalExcludeURLParamToken(regex, desc, enabled));
                    tempTokensNames.add(regex);
                    if (enabled) {
                        enabledTokensNames.add(regex);
                    }
                }
            }
        } catch (ConversionException e) {
            LOGGER.error("Error while loading Global Exclude URL tokens: {}", e.getMessage(), e);
            this.tokens = new ArrayList<>(defaultList.size());
            this.enabledTokensNames = new ArrayList<>(defaultList.size());
        }

        if (this.tokens.isEmpty()) {
            for (GlobalExcludeURLParamToken geu : defaultList) {
                this.tokens.add(new GlobalExcludeURLParamToken(geu));
            }
        }

        this.confirmRemoveToken = getBoolean(CONFIRM_REMOVE_TOKEN_KEY, true);
    }

    public List<GlobalExcludeURLParamToken> getTokens() {
        return tokens;
    }

    public void setTokens(List<GlobalExcludeURLParamToken> tokens) {
        this.tokens = new ArrayList<>(tokens);

        ((HierarchicalConfiguration) getConfig()).clearTree(ALL_TOKENS_KEY);

        ArrayList<String> enabledTokens = new ArrayList<>(tokens.size());
        for (int i = 0, size = tokens.size(); i < size; ++i) {
            String elementBaseKey = ALL_TOKENS_KEY + "(" + i + ").";
            GlobalExcludeURLParamToken token = tokens.get(i);

            getConfig().setProperty(elementBaseKey + TOKEN_REGEX_KEY, token.getRegex());
            getConfig().setProperty(elementBaseKey + TOKEN_DESCRIPTION_KEY, token.getDescription());
            getConfig().setProperty(elementBaseKey + TOKEN_ENABLED_KEY, token.isEnabled());

            if (token.isEnabled()) {
                enabledTokens.add(token.getRegex());
            }
        }

        enabledTokens.trimToSize();
        this.enabledTokensNames = enabledTokens;
    }

    public void addToken(String regex) {
        this.tokens.add(new GlobalExcludeURLParamToken(regex));

        this.enabledTokensNames.add(regex);
    }

    public void removeToken(String regex) {
        this.tokens.remove(new GlobalExcludeURLParamToken(regex));

        this.enabledTokensNames.remove(regex);
    }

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
}
