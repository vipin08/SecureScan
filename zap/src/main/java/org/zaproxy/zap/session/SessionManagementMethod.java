package org.zaproxy.zap.session;

import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.api.ApiResponse;

public interface SessionManagementMethod {

    public boolean isConfigured();

    public SessionManagementMethodType getType();

    public SessionManagementMethod clone();

    public WebSession extractWebSession(HttpMessage msg);

    public WebSession createEmptyWebSession();

    public void clearWebSessionIdentifiers(HttpMessage msg);

    public abstract ApiResponse getApiResponseRepresentation();

    public void processMessageToMatchSession(HttpMessage message, WebSession session)
            throws UnsupportedWebSessionException;

    public class UnsupportedWebSessionException extends RuntimeException {

        private static final long serialVersionUID = 4802501809913124766L;

        public UnsupportedWebSessionException(String message) {
            super(message);
        }
    }
}
