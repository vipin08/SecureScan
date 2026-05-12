package org.zaproxy.zap.network;

import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.users.User;

public interface HttpSenderContext {

    void setUseGlobalState(boolean use);

    void setUseCookies(boolean use);

    void setFollowRedirects(boolean followRedirects);

    void setMaxRedirects(int max);

    void setMaxRetriesOnIoError(int max);

    void setRemoveUserDefinedAuthHeaders(boolean remove);

    void setUser(User user);

    User getUser(HttpMessage msg);
}
