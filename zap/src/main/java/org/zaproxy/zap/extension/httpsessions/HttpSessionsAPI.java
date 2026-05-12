package org.zaproxy.zap.extension.httpsessions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import net.sf.json.JSONObject;
import org.apache.commons.httpclient.Cookie;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.zaproxy.zap.extension.api.ApiAction;
import org.zaproxy.zap.extension.api.ApiException;
import org.zaproxy.zap.extension.api.ApiImplementor;
import org.zaproxy.zap.extension.api.ApiResponse;
import org.zaproxy.zap.extension.api.ApiResponseElement;
import org.zaproxy.zap.extension.api.ApiResponseList;
import org.zaproxy.zap.extension.api.ApiResponseSet;
import org.zaproxy.zap.extension.api.ApiView;
import org.zaproxy.zap.utils.ApiUtils;
import org.zaproxy.zap.utils.Pair;
import org.zaproxy.zap.utils.XMLStringUtil;

public class HttpSessionsAPI extends ApiImplementor {

    private static final Logger LOGGER = LogManager.getLogger(HttpSessionsAPI.class);

    private static final String PREFIX = "httpSessions";

    private static final String ACTION_CREATE_EMPTY_SESSION = "createEmptySession";

    private static final String ACTION_REMOVE_SESSION = "removeSession";

    private static final String ACTION_SET_ACTIVE_SESSION = "setActiveSession";

    private static final String ACTION_ADD_SESSION_TOKEN = "addSessionToken";

    private static final String ACTION_REMOVE_SESSION_TOKEN = "removeSessionToken";

    private static final String ACTION_UNSET_ACTIVE_SESSION = "unsetActiveSession";

    private static final String ACTION_SET_SESSION_TOKEN = "setSessionTokenValue";

    private static final String ACTION_ADD_DEFAULT_SESSION_TOKEN = "addDefaultSessionToken";

    private static final String ACTION_SET_DEFAULT_SESSION_TOKEN_ENABLED =
            "setDefaultSessionTokenEnabled";

    private static final String ACTION_REMOVE_DEFAULT_SESSION_TOKEN = "removeDefaultSessionToken";

    private static final String ACTION_RENAME_SESSION = "renameSession";

    private static final String ACTION_PARAM_SITE = "site";

    private static final String ACTION_PARAM_SESSION = "session";

    private static final String ACTION_PARAM_SESSION_OLD_NAME = "oldSessionName";

    private static final String ACTION_PARAM_SESSION_NEW_NAME = "newSessionName";

    private static final String ACTION_PARAM_TOKEN_NAME = "sessionToken";

    private static final String ACTION_PARAM_TOKEN_VALUE = "tokenValue";

    private static final String ACTION_PARAM_TOKEN_ENABLED = "tokenEnabled";

    private static final String VIEW_SITES = "sites";

    private static final String VIEW_SESSIONS = "sessions";

    private static final String VIEW_ACTIVE_SESSION = "activeSession";

    private static final String VIEW_SESSION_TOKENS = "sessionTokens";

    private static final String VIEW_DEFAULT_SESSION_TOKENS = "defaultSessionTokens";

    private static final String VIEW_PARAM_SITE = "site";

    private static final String VIEW_PARAM_SESSION = "session";

    private ExtensionHttpSessions extension;

    public HttpSessionsAPI(ExtensionHttpSessions extension) {
        super();
        this.extension = extension;

        this.addApiAction(
                new ApiAction(
                        ACTION_CREATE_EMPTY_SESSION,
                        new String[] {ACTION_PARAM_SITE},
                        new String[] {ACTION_PARAM_SESSION}));
        this.addApiAction(
                new ApiAction(
                        ACTION_REMOVE_SESSION,
                        new String[] {ACTION_PARAM_SITE, ACTION_PARAM_SESSION}));
        this.addApiAction(
                new ApiAction(
                        ACTION_SET_ACTIVE_SESSION,
                        new String[] {ACTION_PARAM_SITE, ACTION_PARAM_SESSION}));
        this.addApiAction(
                new ApiAction(ACTION_UNSET_ACTIVE_SESSION, new String[] {ACTION_PARAM_SITE}));
        this.addApiAction(
                new ApiAction(
                        ACTION_ADD_SESSION_TOKEN,
                        new String[] {ACTION_PARAM_SITE, ACTION_PARAM_TOKEN_NAME}));
        this.addApiAction(
                new ApiAction(
                        ACTION_REMOVE_SESSION_TOKEN,
                        new String[] {ACTION_PARAM_SITE, ACTION_PARAM_TOKEN_NAME}));
        this.addApiAction(
                new ApiAction(
                        ACTION_SET_SESSION_TOKEN,
                        new String[] {
                            ACTION_PARAM_SITE,
                            ACTION_PARAM_SESSION,
                            ACTION_PARAM_TOKEN_NAME,
                            ACTION_PARAM_TOKEN_VALUE
                        }));
        this.addApiAction(
                new ApiAction(
                        ACTION_RENAME_SESSION,
                        new String[] {
                            ACTION_PARAM_SITE,
                            ACTION_PARAM_SESSION_OLD_NAME,
                            ACTION_PARAM_SESSION_NEW_NAME
                        }));
        this.addApiAction(
                new ApiAction(
                        ACTION_ADD_DEFAULT_SESSION_TOKEN,
                        new String[] {ACTION_PARAM_TOKEN_NAME},
                        new String[] {ACTION_PARAM_TOKEN_ENABLED}));
        this.addApiAction(
                new ApiAction(
                        ACTION_SET_DEFAULT_SESSION_TOKEN_ENABLED,
                        new String[] {ACTION_PARAM_TOKEN_NAME, ACTION_PARAM_TOKEN_ENABLED}));
        this.addApiAction(
                new ApiAction(
                        ACTION_REMOVE_DEFAULT_SESSION_TOKEN,
                        new String[] {ACTION_PARAM_TOKEN_NAME}));

        this.addApiView(new ApiView(VIEW_SITES));
        this.addApiView(
                new ApiView(
                        VIEW_SESSIONS,
                        new String[] {VIEW_PARAM_SITE},
                        new String[] {VIEW_PARAM_SESSION}));
        this.addApiView(new ApiView(VIEW_ACTIVE_SESSION, new String[] {VIEW_PARAM_SITE}));
        this.addApiView(new ApiView(VIEW_SESSION_TOKENS, new String[] {VIEW_PARAM_SITE}));
        this.addApiView(new ApiView(VIEW_DEFAULT_SESSION_TOKENS));
    }

    @Override
    public String getPrefix() {
        return PREFIX;
    }

    @Override
    public ApiResponse handleApiAction(String name, JSONObject params) throws ApiException {
        LOGGER.debug("Request for handleApiAction: {} (params: {}]", name, params);

        HttpSessionsSite site;
        switch (name) {
            case ACTION_CREATE_EMPTY_SESSION:
                site =
                        extension.getHttpSessionsSite(
                                ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE)), true);
                if (site == null) {
                    throw new ApiException(ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SITE);
                }
                final String sessionName = getParam(params, ACTION_PARAM_SESSION, "");
                if ("".equals(sessionName)) {
                    site.createEmptySession();
                } else {
                    site.createEmptySession(sessionName);
                }
                return ApiResponseElement.OK;
            case ACTION_REMOVE_SESSION:
                site =
                        extension.getHttpSessionsSite(
                                ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE)), false);
                if (site == null) {
                    throw new ApiException(ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SITE);
                }
                HttpSession sessionRS = site.getHttpSession(params.getString(ACTION_PARAM_SESSION));
                if (sessionRS == null) {
                    throw new ApiException(
                            ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SESSION);
                }
                site.removeHttpSession(sessionRS);
                return ApiResponseElement.OK;
            case ACTION_SET_ACTIVE_SESSION:
                site =
                        extension.getHttpSessionsSite(
                                ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE)), false);
                if (site == null) {
                    throw new ApiException(ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SITE);
                }
                String sname = params.getString(ACTION_PARAM_SESSION);
                for (HttpSession session : site.getHttpSessions()) {
                    if (session.getName().equals(sname)) {
                        site.setActiveSession(session);
                        return ApiResponseElement.OK;
                    }
                }

                throw new ApiException(ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SESSION);
            case ACTION_UNSET_ACTIVE_SESSION:
                site =
                        extension.getHttpSessionsSite(
                                ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE)), false);
                if (site == null) {
                    throw new ApiException(ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SITE);
                }
                site.unsetActiveSession();
                return ApiResponseElement.OK;
            case ACTION_ADD_SESSION_TOKEN:
                extension.addHttpSessionToken(
                        ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE)),
                        params.getString(ACTION_PARAM_TOKEN_NAME));
                return ApiResponseElement.OK;
            case ACTION_REMOVE_SESSION_TOKEN:
                extension.removeHttpSessionToken(
                        ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE)),
                        params.getString(ACTION_PARAM_TOKEN_NAME));
                return ApiResponseElement.OK;
            case ACTION_SET_SESSION_TOKEN:
                site =
                        extension.getHttpSessionsSite(
                                ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE)), false);
                if (site == null) {
                    throw new ApiException(ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SITE);
                }
                HttpSession sessionSST =
                        site.getHttpSession(params.getString(ACTION_PARAM_SESSION));
                if (sessionSST == null) {
                    throw new ApiException(
                            ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SESSION);
                }
                extension.addHttpSessionToken(
                        ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE)),
                        params.getString(ACTION_PARAM_TOKEN_NAME));
                sessionSST.setTokenValue(
                        params.getString(ACTION_PARAM_TOKEN_NAME),
                        new Cookie(
                                null ,
                                params.getString(ACTION_PARAM_TOKEN_NAME),
                                params.getString(ACTION_PARAM_TOKEN_VALUE)));
                return ApiResponseElement.OK;
            case ACTION_RENAME_SESSION:
                site =
                        extension.getHttpSessionsSite(
                                ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE)), false);
                if (site == null) {
                    throw new ApiException(ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SITE);
                }
                if (!site.renameHttpSession(
                        params.getString(ACTION_PARAM_SESSION_OLD_NAME),
                        params.getString(ACTION_PARAM_SESSION_NEW_NAME))) {
                    throw new ApiException(
                            ApiException.Type.INTERNAL_ERROR,
                            Constant.messages.getString("httpsessions.api.error.rename"));
                }
                return ApiResponseElement.OK;
            case ACTION_ADD_DEFAULT_SESSION_TOKEN:
                if (!extension
                        .getParam()
                        .addDefaultToken(
                                params.getString(ACTION_PARAM_TOKEN_NAME),
                                getParam(params, ACTION_PARAM_TOKEN_ENABLED, true))) {
                    throw new ApiException(
                            ApiException.Type.ALREADY_EXISTS, ACTION_PARAM_TOKEN_NAME);
                }
                return ApiResponseElement.OK;
            case ACTION_SET_DEFAULT_SESSION_TOKEN_ENABLED:
                if (!extension
                        .getParam()
                        .setDefaultTokenEnabled(
                                params.getString(ACTION_PARAM_TOKEN_NAME),
                                params.getBoolean(ACTION_PARAM_TOKEN_ENABLED))) {
                    throw new ApiException(
                            ApiException.Type.DOES_NOT_EXIST, ACTION_PARAM_TOKEN_NAME);
                }
                return ApiResponseElement.OK;
            case ACTION_REMOVE_DEFAULT_SESSION_TOKEN:
                if (!extension
                        .getParam()
                        .removeDefaultToken(params.getString(ACTION_PARAM_TOKEN_NAME))) {
                    throw new ApiException(
                            ApiException.Type.DOES_NOT_EXIST, ACTION_PARAM_TOKEN_NAME);
                }
                return ApiResponseElement.OK;
            default:
                throw new ApiException(ApiException.Type.BAD_ACTION);
        }
    }

    @Override
    public ApiResponse handleApiView(String name, JSONObject params) throws ApiException {
        LOGGER.debug("Request for handleApiView: {} (params: {})", name, params);

        HttpSessionsSite site;
        switch (name) {
            case VIEW_SITES:

                ApiResponseList responseSites = new ApiResponseList(name);
                for (String s : extension.getSites()) {
                    responseSites.addItem(new ApiResponseElement("site", s));
                }
                return responseSites;
            case VIEW_SESSIONS:

                site =
                        extension.getHttpSessionsSite(
                                ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE)), false);
                if (site == null) {
                    throw new ApiException(ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SITE);
                }

                ApiResponseList response = new ApiResponseList(name);
                String vsName = getParam(params, VIEW_PARAM_SESSION, "");

                if (vsName == null || vsName.isEmpty()) {
                    Set<HttpSession> sessions = site.getHttpSessions();
                    if (LOGGER.isDebugEnabled()) {
                        LOGGER.debug(
                                "API View for sessions for {}:{}",
                                ApiUtils.getAuthority(params.getString(VIEW_PARAM_SITE)),
                                site);
                    }

                    for (HttpSession session : sessions) {

                        if (session.getTokenValuesUnmodifiableMap().size() > 0) {
                            response.addItem(createSessionResponse(session));
                        }
                    }
                } 
                else {
                    HttpSession session = site.getHttpSession(vsName);
                    if (session != null) {
                        response.addItem(createSessionResponse(session));
                    }
                }
                return response;

            case VIEW_ACTIVE_SESSION:

                site =
                        extension.getHttpSessionsSite(
                                ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE)), false);
                if (site == null) {
                    throw new ApiException(ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SITE);
                }
                if (LOGGER.isDebugEnabled()) {
                    LOGGER.debug(
                            "API View for active session for {}:{}",
                            ApiUtils.getAuthority(params.getString(VIEW_PARAM_SITE)),
                            site);
                }
                if (site.getActiveSession() != null) {
                    return new ApiResponseElement(
                            "active_session", site.getActiveSession().getName());
                } else {
                    return new ApiResponseElement("active_session", "");
                }
            case VIEW_SESSION_TOKENS:
                final String siteName = ApiUtils.getAuthority(params.getString(ACTION_PARAM_SITE));

                if (extension.getHttpSessionsSite(siteName, false) == null) {
                    throw new ApiException(ApiException.Type.ILLEGAL_PARAMETER, ACTION_PARAM_SITE);
                }

                HttpSessionTokensSet sessionTokens = extension.getHttpSessionTokensSet(siteName);
                ApiResponseList responseST = new ApiResponseList("session_tokens");

                if (sessionTokens != null) {
                    Set<String> tokens = sessionTokens.getTokensSet();

                    if (tokens != null) {
                        for (String token : tokens) {
                            responseST.addItem(new ApiResponseElement("token", token));
                        }
                    }
                }
                return responseST;
            case VIEW_DEFAULT_SESSION_TOKENS:
                ApiResponseList defaultSessionTokens = new ApiResponseList(name);
                for (HttpSessionToken token : extension.getParam().getDefaultTokens()) {
                    Map<String, Object> tokenFields = new HashMap<>();
                    tokenFields.put("name", token.getName());
                    tokenFields.put("enabled", token.isEnabled());
                    defaultSessionTokens.addItem(new ApiResponseSet<>("token", tokenFields));
                }
                return defaultSessionTokens;
            default:
                throw new ApiException(ApiException.Type.BAD_VIEW);
        }
    }

    private ApiResponseList createSessionResponse(HttpSession session) {
        ApiResponseList sessionResult = new ApiResponseList("session");
        sessionResult.addItem(new ApiResponseElement("name", session.getName()));
        sessionResult.addItem(new TokenValuesResponseSet(session.getTokenValuesUnmodifiableMap()));
        sessionResult.addItem(
                new ApiResponseElement(
                        "messages_matched", Integer.toString(session.getMessagesMatched())));
        return sessionResult;
    }

    private static class TokenValuesResponseSet extends ApiResponseSet<Cookie> {

        private final List<List<Pair<String, String>>> xmlTokenElements;

        public TokenValuesResponseSet(Map<String, Cookie> values) {
            super("tokens", values);
            this.xmlTokenElements = convertTokenValues(values);
        }

        @Override
        public void toXML(Document doc, Element parent) {
            parent.setAttribute("type", "set");

            for (List<Pair<String, String>> tokenElements : xmlTokenElements) {
                Element tokenSet = doc.createElement("token");
                tokenSet.setAttribute("type", "set");
                for (Pair<String, String> element : tokenElements) {
                    Element el = doc.createElement(element.first);
                    el.appendChild(
                            doc.createTextNode(XMLStringUtil.escapeControlChrs(element.second)));
                    tokenSet.appendChild(el);
                }
                parent.appendChild(tokenSet);
            }
        }

        private static List<List<Pair<String, String>>> convertTokenValues(
                Map<String, Cookie> values) {
            List<List<Pair<String, String>>> tokens = new ArrayList<>();
            for (Entry<String, Cookie> token : values.entrySet()) {
                Cookie cookie = token.getValue();
                List<Pair<String, String>> fields = new ArrayList<>();
                fields.add(new Pair<>("name", token.getKey()));
                fields.add(new Pair<>("value", cookie.getValue()));
                fields.add(new Pair<>("domain", cookie.getDomain()));
                fields.add(new Pair<>("path", cookie.getPath()));
                fields.add(new Pair<>("secure", Boolean.toString(cookie.getSecure())));
                tokens.add(fields);
            }
            return tokens;
        }
    }
}
