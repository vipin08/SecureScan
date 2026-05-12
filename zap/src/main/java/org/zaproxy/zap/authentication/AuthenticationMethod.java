package org.zaproxy.zap.authentication;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import net.sf.json.JSON;
import net.sf.json.JSONObject;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.parosproxy.paros.network.HttpSender;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.extension.api.ApiResponse;
import org.zaproxy.zap.extension.api.ApiResponseSet;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.SessionStructure;
import org.zaproxy.zap.session.SessionManagementMethod;
import org.zaproxy.zap.session.WebSession;
import org.zaproxy.zap.users.AuthenticationState;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.utils.Stats;

public abstract class AuthenticationMethod {

    private static final Logger LOGGER = LogManager.getLogger(AuthenticationMethod.class);

    public static final String CONTEXT_CONFIG_AUTH = Context.CONTEXT_CONFIG + ".authentication";
    public static final String CONTEXT_CONFIG_AUTH_TYPE = CONTEXT_CONFIG_AUTH + ".type";
    public static final String CONTEXT_CONFIG_AUTH_STRATEGY = CONTEXT_CONFIG_AUTH + ".strategy";
    public static final String CONTEXT_CONFIG_AUTH_POLL_URL = CONTEXT_CONFIG_AUTH + ".pollurl";
    public static final String CONTEXT_CONFIG_AUTH_POLL_DATA = CONTEXT_CONFIG_AUTH + ".polldata";
    public static final String CONTEXT_CONFIG_AUTH_POLL_HEADERS =
            CONTEXT_CONFIG_AUTH + ".pollheaders";
    public static final String CONTEXT_CONFIG_AUTH_POLL_FREQ = CONTEXT_CONFIG_AUTH + ".pollfreq";
    public static final String CONTEXT_CONFIG_AUTH_POLL_UNITS = CONTEXT_CONFIG_AUTH + ".pollunits";
    public static final String CONTEXT_CONFIG_AUTH_LOGGEDIN = CONTEXT_CONFIG_AUTH + ".loggedin";
    public static final String CONTEXT_CONFIG_AUTH_LOGGEDOUT = CONTEXT_CONFIG_AUTH + ".loggedout";

    public static final String AUTH_STATE_ASSUMED_IN_STATS = "stats.auth.state.assumedin";
    public static final String AUTH_STATE_LOGGED_IN_STATS = "stats.auth.state.loggedin";
    public static final String AUTH_STATE_LOGGED_OUT_STATS = "stats.auth.state.loggedout";
    public static final String AUTH_STATE_NO_INDICATOR_STATS = "stats.auth.state.noindicator";
    public static final String AUTH_STATE_UNKNOWN_STATS = "stats.auth.state.unknown";

    public static final String TOKEN_PREFIX = "{%";
    public static final String TOKEN_POSTFIX = "%}";

    public static final int DEFAULT_POLL_FREQUENCY = 60;

    public static enum AuthCheckingStrategy {
        EACH_RESP,
        EACH_REQ,
        EACH_REQ_RESP,
        POLL_URL,
        AUTO_DETECT
    }

    public static enum AuthPollFrequencyUnits {
        REQUESTS,
        SECONDS
    }

    private AuthCheckingStrategy authCheckingStrategy = AuthCheckingStrategy.EACH_RESP;

    private String pollUrl;

    private String pollData;

    private String pollHeaders;

    private int pollFrequency = DEFAULT_POLL_FREQUENCY;

    private AuthPollFrequencyUnits pollFrequencyUnits = AuthPollFrequencyUnits.REQUESTS;

    public abstract boolean isConfigured();

    @Override
    public AuthenticationMethod clone() {
        AuthenticationMethod method = duplicate();
        method.authCheckingStrategy = this.authCheckingStrategy;
        method.pollUrl = this.pollUrl;
        method.pollData = this.pollData;
        method.pollHeaders = this.pollHeaders;
        method.pollFrequency = this.pollFrequency;
        method.pollFrequencyUnits = this.pollFrequencyUnits;
        method.loggedInIndicatorPattern = this.loggedInIndicatorPattern;
        method.loggedOutIndicatorPattern = this.loggedOutIndicatorPattern;
        return method;
    }

    protected abstract AuthenticationMethod duplicate();

    public boolean validateCreationOfAuthenticationCredentials() {
        return true;
    }

    public abstract AuthenticationCredentials createAuthenticationCredentials();

    public abstract AuthenticationMethodType getType();

    public abstract WebSession authenticate(
            SessionManagementMethod sessionManagementMethod,
            AuthenticationCredentials credentials,
            User user)
            throws UnsupportedAuthenticationCredentialsException;

    public abstract ApiResponse getApiResponseRepresentation();

    public abstract void replaceUserDataInPollRequest(HttpMessage msg, User user);

    public void onMethodPersisted() {}

    public void onMethodDiscarded() {}

    protected Pattern loggedInIndicatorPattern = null;

    protected Pattern loggedOutIndicatorPattern = null;

    private HttpSender httpSender;

    private HttpSender getHttpSender() {
        if (this.httpSender == null) {
            this.httpSender = new HttpSender(HttpSender.AUTHENTICATION_POLL_INITIATOR);
        }
        return httpSender;
    }

    @Deprecated
    public boolean isAuthenticated(HttpMessage msg) {
        return this.isAuthenticated(msg, null, false);
    }

    public boolean isAuthenticated(HttpMessage msg, User user) {
        return this.isAuthenticated(msg, user, false);
    }

    public boolean isAuthenticated(HttpMessage msg, User user, boolean force) {

        if (msg == null
                || user == null
                || AuthCheckingStrategy.AUTO_DETECT.equals(this.authCheckingStrategy)) {
            return false;
        }
        AuthenticationState authState = user.getAuthenticationState();

        if (loggedInIndicatorPattern == null && loggedOutIndicatorPattern == null) {
            try {
                Stats.incCounter(SessionStructure.getHostName(msg), AUTH_STATE_NO_INDICATOR_STATS);
            } catch (URIException e) {

            }
            if (View.isInitialised()) {

                View.getSingleton()
                        .getOutputPanel()
                        .append(
                                Constant.messages.getString(
                                                "authentication.output.indicatorsNotSet",
                                                msg.getRequestHeader().getURI())
                                        + "\n");
            }
            return true;
        }

        HttpMessage msgToTest;

        switch (this.authCheckingStrategy) {
            case EACH_REQ:
            case EACH_REQ_RESP:
            case EACH_RESP:
                msgToTest = msg;
                break;
            case POLL_URL:
                if (!force
                        && authState.getLastPollResult() != null
                        && authState.getLastPollResult()) {

                    switch (pollFrequencyUnits) {
                        case SECONDS:
                            if ((System.currentTimeMillis() - authState.getLastPollTime()) / 1000
                                    < pollFrequency) {
                                try {
                                    Stats.incCounter(
                                            SessionStructure.getHostName(msg),
                                            AUTH_STATE_ASSUMED_IN_STATS);
                                } catch (URIException e) {

                                }
                                return true;
                            }
                            break;
                        case REQUESTS:
                        default:
                            if (authState.getRequestsSincePoll() < pollFrequency) {
                                authState.incRequestsSincePoll();
                                try {
                                    Stats.incCounter(
                                            SessionStructure.getHostName(msg),
                                            AUTH_STATE_ASSUMED_IN_STATS);
                                } catch (URIException e) {

                                }
                                return true;
                            }
                            break;
                    }
                }

                try {
                    HttpMessage pollMsg = pollAsUser(user);
                    msgToTest = pollMsg;
                } catch (Exception e1) {
                    LOGGER.warn("Failed sending poll request to {}", this.getPollUrl(), e1);
                    return false;
                }
                break;
            default:
                return false;
        }

        return evaluateAuthRequest(msgToTest, authState);
    }

    public boolean evaluateAuthRequest(HttpMessage msg, AuthenticationState authState) {
        List<String> contentToTest = new ArrayList<>();
        switch (authCheckingStrategy) {
            case EACH_REQ:
                contentToTest.add(msg.getRequestHeader().toString());
                contentToTest.add(msg.getRequestBody().toString());
                break;
            case EACH_REQ_RESP:
                contentToTest.add(msg.getRequestHeader().toString());
                contentToTest.add(msg.getRequestBody().toString());
                contentToTest.add(msg.getResponseHeader().toString());
                contentToTest.add(msg.getResponseBody().toString());
                break;
            case EACH_RESP:
            case POLL_URL:
                contentToTest.add(msg.getResponseHeader().toString());
                contentToTest.add(msg.getResponseBody().toString());
                break;
            case AUTO_DETECT:
                return false;
        }
        if (patternMatchesAny(loggedInIndicatorPattern, contentToTest)) {

            try {
                Stats.incCounter(SessionStructure.getHostName(msg), AUTH_STATE_LOGGED_IN_STATS);
            } catch (URIException e) {

            }
            if (authCheckingStrategy.equals(AuthCheckingStrategy.POLL_URL)) {
                authState.setLastPollResult(true);
            }
            return true;
        }

        if (loggedOutIndicatorPattern != null
                && !patternMatchesAny(loggedOutIndicatorPattern, contentToTest)) {

            try {
                Stats.incCounter(SessionStructure.getHostName(msg), AUTH_STATE_UNKNOWN_STATS);
            } catch (URIException e) {

            }
            if (this.authCheckingStrategy.equals(AuthCheckingStrategy.POLL_URL)) {
                authState.setLastPollResult(true);
            }
            return true;
        }

        try {
            Stats.incCounter(SessionStructure.getHostName(msg), AUTH_STATE_LOGGED_OUT_STATS);
        } catch (URIException e) {

        }
        if (this.authCheckingStrategy.equals(AuthCheckingStrategy.POLL_URL)) {
            authState.setLastPollResult(false);
        }
        return false;
    }

    public HttpMessage pollAsUser(User user) throws IOException {
        if (!this.authCheckingStrategy.equals(AuthCheckingStrategy.POLL_URL)) {
            throw new IllegalArgumentException("Authentication checking strategy is not POLL_URL");
        }
        HttpMessage pollMsg = new HttpMessage(new URI(this.getPollUrl(), true));
        if (this.getPollData() != null && this.getPollData().length() > 0) {
            pollMsg.getRequestHeader().setMethod(HttpRequestHeader.POST);
            pollMsg.getRequestBody().setBody(this.getPollData());
            pollMsg.getRequestHeader().setContentLength(pollMsg.getRequestBody().length());
        }
        if (this.getPollHeaders() != null && this.getPollHeaders().length() > 0) {
            for (String header : this.getPollHeaders().split("\n")) {
                String[] headerValue = header.split(":", 2);
                if (headerValue.length == 2) {
                    pollMsg.getRequestHeader()
                            .addHeader(headerValue[0].trim(), headerValue[1].trim());
                } else {
                    LOGGER.error(
                            "Invalid header '{}' for poll request to {}",
                            header,
                            this.getPollUrl());
                }
            }
        }
        pollMsg.setRequestingUser(user);
        replaceUserDataInPollRequest(pollMsg, user);

        getHttpSender().sendAndReceive(pollMsg);
        AuthenticationHelper.addAuthMessageToHistory(
                pollMsg, List.of(AuthenticationHelper.HISTORY_TAG_VERIFICATION));

        AuthenticationState authState = user.getAuthenticationState();
        authState.setLastPollTime(System.currentTimeMillis());
        authState.setRequestsSincePoll(0);

        return pollMsg;
    }

    private static boolean patternMatchesAny(Pattern pattern, List<String> content) {
        if (pattern != null) {
            for (String str : content) {
                if (pattern.matcher(str).find()) {
                    return true;
                }
            }
        }
        return false;
    }

    public Pattern getLoggedInIndicatorPattern() {
        return loggedInIndicatorPattern;
    }

    public void setLoggedInIndicatorPattern(String loggedInIndicatorPattern) {
        if (loggedInIndicatorPattern == null || loggedInIndicatorPattern.trim().length() == 0) {
            this.loggedInIndicatorPattern = null;
        } else {
            this.loggedInIndicatorPattern = Pattern.compile(loggedInIndicatorPattern);
        }
    }

    public Pattern getLoggedOutIndicatorPattern() {
        return loggedOutIndicatorPattern;
    }

    public void setLoggedOutIndicatorPattern(String loggedOutIndicatorPattern) {
        if (loggedOutIndicatorPattern == null || loggedOutIndicatorPattern.trim().length() == 0) {
            this.loggedOutIndicatorPattern = null;
        } else {
            this.loggedOutIndicatorPattern = Pattern.compile(loggedOutIndicatorPattern);
        }
    }

    public AuthCheckingStrategy getAuthCheckingStrategy() {
        return authCheckingStrategy;
    }

    public void setAuthCheckingStrategy(AuthCheckingStrategy authCheckingStrategy) {
        Objects.requireNonNull(authCheckingStrategy);
        this.authCheckingStrategy = authCheckingStrategy;
    }

    public String getPollUrl() {
        return pollUrl;
    }

    public void setPollUrl(String pollUrl) {
        this.pollUrl = pollUrl;
    }

    public String getPollData() {
        return pollData;
    }

    public void setPollData(String pollData) {
        this.pollData = pollData;
    }

    public String getPollHeaders() {
        return pollHeaders;
    }

    public void setPollHeaders(String pollHeaders) {
        this.pollHeaders = pollHeaders;
    }

    public int getPollFrequency() {
        return pollFrequency;
    }

    public void setPollFrequency(int pollFrequency) {
        this.pollFrequency = pollFrequency;
    }

    public AuthPollFrequencyUnits getPollFrequencyUnits() {
        return pollFrequencyUnits;
    }

    public void setPollFrequencyUnits(AuthPollFrequencyUnits pollFrequencyUnits) {
        this.pollFrequencyUnits = pollFrequencyUnits;
    }

    public boolean isSameType(AuthenticationMethod other) {
        if (other == null) return false;
        return other.getClass().equals(this.getClass());
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result =
                prime * result
                        + ((loggedInIndicatorPattern == null)
                                ? 0
                                : loggedInIndicatorPattern.pattern().hashCode());
        result =
                prime * result
                        + ((loggedOutIndicatorPattern == null)
                                ? 0
                                : loggedOutIndicatorPattern.pattern().hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;
        AuthenticationMethod other = (AuthenticationMethod) obj;
        if (!isSamePattern(loggedInIndicatorPattern, other.loggedInIndicatorPattern)) {
            return false;
        }
        if (!isSamePattern(loggedOutIndicatorPattern, other.loggedOutIndicatorPattern)) {
            return false;
        }
        if (!this.authCheckingStrategy.equals(other.authCheckingStrategy)) {
            return false;
        }
        if (!Objects.equals(this.pollUrl, other.pollUrl)) {
            return false;
        }
        if (!Objects.equals(this.pollData, other.pollData)) {
            return false;
        }
        if (!Objects.equals(this.pollHeaders, other.pollHeaders)) {
            return false;
        }
        if (this.pollFrequency != other.pollFrequency) {
            return false;
        }
        if (!this.pollFrequencyUnits.equals(other.pollFrequencyUnits)) {
            return false;
        }
        return true;
    }

    private static boolean isSamePattern(Pattern pattern, Pattern other) {
        if (pattern == null) {
            return other == null;
        }
        return other != null && pattern.pattern().equals(other.pattern());
    }

    public static class UnsupportedAuthenticationCredentialsException extends RuntimeException {

        private static final long serialVersionUID = 4802501809913124766L;

        public UnsupportedAuthenticationCredentialsException(String message) {
            super(message);
        }
    }

    static class AuthMethodApiResponseRepresentation<T> extends ApiResponseSet<T> {

        public AuthMethodApiResponseRepresentation(Map<String, T> values) {
            super("method", values);
        }

        @Override
        public JSON toJSON() {
            JSONObject response = new JSONObject();
            response.put(getName(), super.toJSON());
            return response;
        }
    }
}
