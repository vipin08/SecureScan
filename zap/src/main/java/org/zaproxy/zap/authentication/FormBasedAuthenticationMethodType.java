package org.zaproxy.zap.authentication;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.DefaultNameValuePair;
import org.zaproxy.zap.model.NameValuePair;
import org.zaproxy.zap.users.User;

public class FormBasedAuthenticationMethodType extends PostBasedAuthenticationMethodType {

    private static final int METHOD_IDENTIFIER = 2;

    private static final String METHOD_NAME =
            Constant.messages.getString("authentication.method.fb.name");

    private static final String API_METHOD_NAME = "formBasedAuthentication";

    private static final Logger LOGGER =
            LogManager.getLogger(FormBasedAuthenticationMethodType.class);

    private static final UnaryOperator<String> PARAM_ENCODER =
            value -> {
                try {
                    return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
                } catch (UnsupportedEncodingException ignore) {

                }
                return "";
            };

    private static final UnaryOperator<String> PARAM_DECODER =
            value -> {
                try {
                    return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
                } catch (UnsupportedEncodingException ignore) {

                } catch (IllegalArgumentException e) {
                    LOGGER.debug("Failed to URL decode: {}", value, e);
                }
                return "";
            };

    public FormBasedAuthenticationMethodType() {
        super(
                METHOD_NAME,
                METHOD_IDENTIFIER,
                API_METHOD_NAME,
                "authentication.method.fb.popup.login.request",
                false);
    }

    public class FormBasedAuthenticationMethod extends PostBasedAuthenticationMethod {

        public FormBasedAuthenticationMethod() {
            this(null);
        }

        private FormBasedAuthenticationMethod(
                FormBasedAuthenticationMethod formBasedAuthenticationMethod) {
            super(
                    HttpHeader.FORM_URLENCODED_CONTENT_TYPE,
                    PARAM_ENCODER,
                    formBasedAuthenticationMethod);
        }

        @Override
        public AuthenticationMethodType getType() {
            return new FormBasedAuthenticationMethodType();
        }

        @Override
        public AuthenticationMethod duplicate() {
            return new FormBasedAuthenticationMethod(this);
        }

        @Override
        public void replaceUserDataInPollRequest(HttpMessage msg, User user) {
            PostBasedAuthenticationMethodType.replaceUserCredentialsDataInPollRequest(
                    msg, user, PARAM_ENCODER);
        }
    }

    private class FormBasedAuthenticationMethodOptionsPanel
            extends PostBasedAuthenticationMethodOptionsPanel {

        private static final long serialVersionUID = 1L;

        public FormBasedAuthenticationMethodOptionsPanel(Context context) {
            super(context, PARAM_DECODER);
        }

        @Override
        protected List<NameValuePair> extractParameters(String postData) {
            List<NameValuePair> parameters = new ArrayList<>();
            getContext()
                    .getPostParamParser()
                    .parseParameters(postData)
                    .forEach(
                            (nvp) ->
                                    parameters.add(
                                            new DefaultNameValuePair(
                                                    nvp.getName(), nvp.getValue())));
            return parameters;
        }

        @Override
        protected String replaceParameterValue(
                String originalString, NameValuePair parameter, String replaceString) {
            String name = PARAM_ENCODER.apply(parameter.getName());
            String value = PARAM_ENCODER.apply(parameter.getValue());

            String keyValueSeparator =
                    getContext().getPostParamParser().getDefaultKeyValueSeparator();
            String nameAndSeparator = name + keyValueSeparator;

            if (originalString.contains(nameAndSeparator)) {
                return originalString.replace(
                        nameAndSeparator + value, nameAndSeparator + replaceString);
            }
            return originalString.replace(name, nameAndSeparator + replaceString);
        }
    }

    @Override
    public boolean isTypeForMethod(AuthenticationMethod method) {
        return method != null && FormBasedAuthenticationMethod.class.equals(method.getClass());
    }

    @Override
    public FormBasedAuthenticationMethod createAuthenticationMethod(int contextId) {
        return new FormBasedAuthenticationMethod();
    }

    @Override
    public AbstractAuthenticationMethodOptionsPanel buildOptionsPanel(Context uiSharedContext) {
        return new FormBasedAuthenticationMethodOptionsPanel(uiSharedContext);
    }
}
