package org.zaproxy.zap.extension.api;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.sf.json.JSONObject;
import org.zaproxy.zap.extension.api.API.RequestType;

public abstract class ApiDynamicActionImplementor extends ApiElement {

    public ApiDynamicActionImplementor(
            String name, String[] mandatoryParamNames, String[] optionalParamNames) {
        super(name, mandatoryParamNames, optionalParamNames);
    }

    public ApiDynamicActionImplementor(
            String name, List<String> mandatoryParamNames, List<String> optionalParamNames) {
        super(name, mandatoryParamNames, optionalParamNames);
    }

    public abstract void handleAction(JSONObject params) throws ApiException;

    public ApiResponse buildParamsDescription() {
        ApiResponseList configParams = new ApiResponseList("methodConfigParams");
        for (ApiParameter param : this.getParameters())
            configParams.addItem(buildParamMap(param.getName(), param.isRequired()));
        return configParams;
    }

    private static ApiResponseSet<String> buildParamMap(String paramName, boolean mandatory) {
        Map<String, String> m = new HashMap<>();
        m.put("name", paramName);
        m.put("mandatory", mandatory ? "true" : "false");
        return new ApiResponseSet<>("param", m);
    }

    @Override
    public RequestType getType() {
        return RequestType.action;
    }
}
