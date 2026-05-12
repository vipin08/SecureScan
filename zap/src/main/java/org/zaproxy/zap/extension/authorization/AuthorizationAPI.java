package org.zaproxy.zap.extension.authorization;

import net.sf.json.JSONObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.zaproxy.zap.extension.api.ApiAction;
import org.zaproxy.zap.extension.api.ApiException;
import org.zaproxy.zap.extension.api.ApiException.Type;
import org.zaproxy.zap.extension.api.ApiImplementor;
import org.zaproxy.zap.extension.api.ApiResponse;
import org.zaproxy.zap.extension.api.ApiResponseElement;
import org.zaproxy.zap.extension.api.ApiView;
import org.zaproxy.zap.extension.authorization.BasicAuthorizationDetectionMethod.LogicalOperator;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.utils.ApiUtils;

public class AuthorizationAPI extends ApiImplementor {

    private static final Logger LOGGER = LogManager.getLogger(AuthorizationAPI.class);

    private static final String PREFIX = "authorization";

    private static final String VIEW_GET_AUTHORIZATION_METHOD = "getAuthorizationDetectionMethod";

    private static final String ACTION_SET_AUTHORIZATION_METHOD =
            "setBasicAuthorizationDetectionMethod";

    public static final String PARAM_CONTEXT_ID = "contextId";
    public static final String PARAM_HEADER_REGEX = "headerRegex";
    public static final String PARAM_BODY_REGEX = "bodyRegex";
    public static final String PARAM_STATUS_CODE = "statusCode";
    public static final String PARAM_LOGICAL_OPERATOR = "logicalOperator";
    public static final String RESPONSE_TYPE = "methodType";
    public static final String RESPONSE_TAG = "authorizationDetectionMethod";

    public AuthorizationAPI() {
        super();

        this.addApiView(
                new ApiView(VIEW_GET_AUTHORIZATION_METHOD, new String[] {PARAM_CONTEXT_ID}));

        this.addApiAction(
                new ApiAction(
                        ACTION_SET_AUTHORIZATION_METHOD,
                        new String[] {PARAM_CONTEXT_ID},
                        new String[] {
                            PARAM_HEADER_REGEX,
                            PARAM_BODY_REGEX,
                            PARAM_STATUS_CODE,
                            PARAM_LOGICAL_OPERATOR
                        }));
    }

    @Override
    public ApiResponse handleApiView(String name, JSONObject params) throws ApiException {
        LOGGER.debug("handleApiView {} {}", name, params);

        switch (name) {
            case VIEW_GET_AUTHORIZATION_METHOD:
                Context context = ApiUtils.getContextByParamId(params, PARAM_CONTEXT_ID);
                return new ApiResponseElement(
                        context.getAuthorizationDetectionMethod().getApiResponseRepresentation());
            default:
                throw new ApiException(Type.BAD_VIEW);
        }
    }

    @Override
    public ApiResponse handleApiAction(String name, JSONObject params) throws ApiException {
        LOGGER.debug("handleApiAction {} {}", name, params);
        Context context;
        switch (name) {
            case ACTION_SET_AUTHORIZATION_METHOD:
                context = ApiUtils.getContextByParamId(params, PARAM_CONTEXT_ID);

                String headerRegex = params.optString(PARAM_HEADER_REGEX, null);
                String bodyRegex = params.optString(PARAM_BODY_REGEX, null);

                LogicalOperator logicalOperator =
                        ApiUtils.getOptionalEnumParam(
                                params, PARAM_LOGICAL_OPERATOR, LogicalOperator.class);
                if (logicalOperator == null) {
                    logicalOperator = LogicalOperator.AND;
                }

                int statusCode =
                        params.optInt(
                                PARAM_STATUS_CODE,
                                BasicAuthorizationDetectionMethod.NO_STATUS_CODE);

                LOGGER.debug(
                        "Setting basic authorization detection to: {} / {} / {} / {}",
                        headerRegex,
                        bodyRegex,
                        statusCode,
                        logicalOperator);

                BasicAuthorizationDetectionMethod method =
                        new BasicAuthorizationDetectionMethod(
                                statusCode, headerRegex, bodyRegex, logicalOperator);
                context.setAuthorizationDetectionMethod(method);

                return ApiResponseElement.OK;
            default:
                throw new ApiException(Type.BAD_ACTION);
        }
    }

    @Override
    public String getPrefix() {
        return PREFIX;
    }
}
