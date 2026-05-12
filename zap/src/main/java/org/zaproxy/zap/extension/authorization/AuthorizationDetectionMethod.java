package org.zaproxy.zap.extension.authorization;

import org.apache.commons.configuration.Configuration;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.api.ApiResponse;
import org.zaproxy.zap.model.Context;

public interface AuthorizationDetectionMethod {

    public static final String CONTEXT_CONFIG_AUTH = Context.CONTEXT_CONFIG + ".authorization";
    public static final String CONTEXT_CONFIG_AUTH_TYPE = CONTEXT_CONFIG_AUTH + ".type";

    public boolean isResponseForUnauthorizedRequest(HttpMessage message);

    public AuthorizationDetectionMethod clone();

    public int getMethodUniqueIdentifier();

    public void persistMethodToSession(Session session, int contextId) throws DatabaseException;

    public void exportMethodData(Configuration config);

    public ApiResponse getApiResponseRepresentation();
}
