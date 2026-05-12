package org.parosproxy.paros.extension.option;

import org.parosproxy.paros.common.AbstractParam;

public class DatabaseParam extends AbstractParam {

    public static final int NEW_SESSION_NOT_SPECIFIED = 0;
    public static final int NEW_SESSION_TIMESTAMPED = 1;
    public static final int NEW_SESSION_USER_SPECIFIED = 2;
    public static final int NEW_SESSION_TEMPORARY = 3;

    public static final int DEFAULT_BODY_SIZE = 16777216;

    private static final String PARAM_BASE_KEY = "database";

    private static final String PARAM_COMPACT_DATABASE = PARAM_BASE_KEY + ".compact";

    private static final String PARAM_REQUEST_BODY_SIZE = PARAM_BASE_KEY + ".request.bodysize";

    private static final String PARAM_RESPONSE_BODY_SIZE = PARAM_BASE_KEY + ".response.bodysize";

    private static final String PARAM_NEW_SESSION_OPTION = PARAM_BASE_KEY + ".newsession";

    private static final String PARAM_NEW_SESSION_PROMPT = PARAM_BASE_KEY + ".newsessionprompt";

    private static final String PARAM_RECOVERY_LOG_ENABLED = PARAM_BASE_KEY + ".recoverylog";

    private static final boolean DEFAULT_COMPACT_DATABASE = false;
    private static final int DEFAULT_NEW_SESSION_OPTION = NEW_SESSION_NOT_SPECIFIED;
    private static final boolean DEFAULT_NEW_SESSION_PROMPT = true;
    private static final boolean DEFAULT_RECOVERY_LOG_ENABLED = true;

    private boolean compactDatabase;

    private int requestbodysize;

    private int responsebodysize;

    private int newSessionOption;

    private boolean newSessionPrompt;

    private boolean recoveryLogEnabled;

    public DatabaseParam() {
        super();

        compactDatabase = DEFAULT_COMPACT_DATABASE;
        requestbodysize = DEFAULT_BODY_SIZE;
        responsebodysize = DEFAULT_BODY_SIZE;
        newSessionOption = DEFAULT_NEW_SESSION_OPTION;
        newSessionPrompt = DEFAULT_NEW_SESSION_PROMPT;
        recoveryLogEnabled = DEFAULT_RECOVERY_LOG_ENABLED;
    }

    @Override
    protected void parse() {
        compactDatabase = getBoolean(PARAM_COMPACT_DATABASE, DEFAULT_COMPACT_DATABASE);
        requestbodysize = getInt(PARAM_REQUEST_BODY_SIZE, DEFAULT_BODY_SIZE);
        responsebodysize = getInt(PARAM_RESPONSE_BODY_SIZE, DEFAULT_BODY_SIZE);
        newSessionOption = getInt(PARAM_NEW_SESSION_OPTION, DEFAULT_NEW_SESSION_OPTION);
        newSessionPrompt = getBoolean(PARAM_NEW_SESSION_PROMPT, DEFAULT_NEW_SESSION_PROMPT);
        recoveryLogEnabled = getBoolean(PARAM_RECOVERY_LOG_ENABLED, DEFAULT_RECOVERY_LOG_ENABLED);
    }

    public boolean isCompactDatabase() {
        return compactDatabase;
    }

    public void setCompactDatabase(boolean compactDatabase) {
        this.compactDatabase = compactDatabase;
        getConfig().setProperty(PARAM_COMPACT_DATABASE, compactDatabase);
    }

    public int getRequestBodySize() {
        return requestbodysize;
    }

    public void setRequestBodySize(int requestbodysize) {
        this.requestbodysize = requestbodysize;
        getConfig().setProperty(PARAM_REQUEST_BODY_SIZE, requestbodysize);
    }

    public int getResponseBodySize() {
        return responsebodysize;
    }

    public void setResponseBodySize(int responsebodysize) {
        this.responsebodysize = responsebodysize;
        getConfig().setProperty(PARAM_RESPONSE_BODY_SIZE, responsebodysize);
    }

    public int getNewSessionOption() {
        return newSessionOption;
    }

    public void setNewSessionOption(int newSessionOption) {
        this.newSessionOption = newSessionOption;
        getConfig().setProperty(PARAM_NEW_SESSION_OPTION, newSessionOption);
    }

    public boolean isNewSessionPrompt() {
        return newSessionPrompt;
    }

    public void setNewSessionPrompt(boolean newSessionPrompt) {
        this.newSessionPrompt = newSessionPrompt;
        getConfig().setProperty(PARAM_NEW_SESSION_PROMPT, newSessionPrompt);
    }

    public boolean isRecoveryLogEnabled() {
        return recoveryLogEnabled;
    }

    public void setRecoveryLogEnabled(boolean enabled) {
        this.recoveryLogEnabled = enabled;
        getConfig().setProperty(PARAM_RECOVERY_LOG_ENABLED, recoveryLogEnabled);
    }
}
