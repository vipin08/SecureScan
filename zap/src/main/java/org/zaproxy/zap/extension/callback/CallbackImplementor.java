package org.zaproxy.zap.extension.callback;

import java.util.List;
import org.parosproxy.paros.network.HttpMessage;

@Deprecated
public interface CallbackImplementor {

    public void handleCallBack(HttpMessage msg);

    public List<String> getCallbackPrefixes();
}
