package org.zaproxy.zap.extension.api;

import java.util.List;
import org.zaproxy.zap.extension.api.API.RequestType;

public class ApiPersistentConnection extends ApiElement {

    public ApiPersistentConnection(String name) {
        super(name);
    }

    public ApiPersistentConnection(String name, List<String> paramNames) {
        super(name, paramNames);
    }

    public ApiPersistentConnection(String name, String[] paramNames) {
        super(name, paramNames);
    }

    public ApiPersistentConnection(
            String name, List<String> mandatoryParamNames, List<String> optionalParamNames) {
        super(name, mandatoryParamNames, optionalParamNames);
    }

    public ApiPersistentConnection(
            String name, String[] mandatoryParamNames, String[] optionalParamNames) {
        super(name, mandatoryParamNames, optionalParamNames);
    }

    @Override
    public RequestType getType() {
        return RequestType.pconn;
    }
}
