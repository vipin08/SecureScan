package org.zaproxy.zap.authentication;

import java.time.Instant;
import org.zaproxy.zap.extension.api.ApiResponse;

public interface AuthenticationCredentials {

    boolean isConfigured();

    String encode(String parentFieldSeparator);

    void decode(String encodedCredentials);

    public abstract ApiResponse getApiResponseRepresentation();

    default String getTotpCode(Instant when) {
        return null;
    }
}
