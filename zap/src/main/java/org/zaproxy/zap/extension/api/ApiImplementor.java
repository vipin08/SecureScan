package org.zaproxy.zap.extension.api;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.common.AbstractParam;
import org.parosproxy.paros.network.HttpInputStream;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpOutputStream;
import org.zaproxy.zap.extension.api.API.RequestType;

public abstract class ApiImplementor {

    private static final String GET_OPTION_PREFIX = "option";
    private static final String SET_OPTION_PREFIX = "setOption";
    private static final String ADD_OPTION_PREFIX = "addOption";
    private static final String REMOVE_OPTION_PREFIX = "removeOption";

    private static final Comparator<Method> METHOD_NAME_COMPARATOR;

    static {
        METHOD_NAME_COMPARATOR =
                new Comparator<>() {

                    @Override
                    public int compare(Method method, Method otherMethod) {
                        if (method == null) {
                            if (otherMethod == null) {
                                return 0;
                            }
                            return -1;
                        } else if (otherMethod == null) {
                            return 1;
                        }

                        return method.getName().compareTo(otherMethod.getName());
                    }
                };
    }

    private List<ApiAction> apiActions = new ArrayList<>();
    private List<ApiView> apiViews = new ArrayList<>();
    private List<ApiOther> apiOthers = new ArrayList<>();
    private List<String> apiShortcuts = new ArrayList<>();
    private List<ApiPersistentConnection> apiPersistentConnections = new ArrayList<>();
    private AbstractParam param = null;

    public List<ApiView> getApiViews() {
        return this.apiViews;
    }

    public List<ApiAction> getApiActions() {
        return this.apiActions;
    }

    public List<ApiOther> getApiOthers() {
        return this.apiOthers;
    }

    public void addApiView(ApiView view) {
        addApiElement(apiViews, view, RequestType.view);
    }

    private <T extends ApiElement> void addApiElement(
            List<T> elements, T element, RequestType type) {
        validateApiElement(elements, element);
        String descKey = element.getDescriptionTag();
        if (StringUtils.isEmpty(descKey)) {
            descKey = getI18nPrefix() + ".api." + type.name() + "." + element.getName();
            element.setDescriptionTag(descKey);
        }

        String descParamKeyPrefix = descKey + ".param.";
        for (ApiParameter parameter : element.getParameters()) {
            if (parameter.getDescriptionKey().isEmpty()) {
                parameter.setDescriptionKey(descParamKeyPrefix + parameter.getName());
            }
        }

        elements.add(element);
    }

    private static void validateApiElement(
            List<? extends ApiElement> apiElements, ApiElement apiElement) {
        String name = apiElement.getName();
        apiElements.stream()
                .filter(e -> name.equals(e.getName()))
                .findFirst()
                .ifPresent(
                        e -> {
                            throw new IllegalArgumentException(
                                    "An ApiElement with the given name already exists: " + name);
                        });
    }

    public void addApiOthers(ApiOther other) {
        addApiElement(apiOthers, other, RequestType.other);
    }

    public void addApiAction(ApiAction action) {
        addApiElement(apiActions, action, RequestType.action);
    }

    public void addApiShortcut(String shortcut) {
        this.apiShortcuts.add(shortcut);
    }

    public void addApiPersistentConnection(ApiPersistentConnection pconn) {
        addApiElement(apiPersistentConnections, pconn, RequestType.pconn);
    }

    public void addApiOptions(AbstractParam param) {

        this.param = param;
        Method[] methods = param.getClass().getDeclaredMethods();
        Arrays.sort(methods, METHOD_NAME_COMPARATOR);
        List<String> addedActions = new ArrayList<>();

        for (Method method : methods) {
            if (isIgnored(method)) {
                continue;
            }

            boolean deprecated = method.getAnnotation(Deprecated.class) != null;

            if (method.getName().startsWith("get") && method.getParameterTypes().length == 0) {
                ApiView view = new ApiView(GET_OPTION_PREFIX + method.getName().substring(3));
                setApiOptionDeprecated(view, deprecated);
                addApiView(view);
            }
            if (method.getName().startsWith("is") && method.getParameterTypes().length == 0) {
                ApiView view = new ApiView(GET_OPTION_PREFIX + method.getName().substring(2));
                setApiOptionDeprecated(view, deprecated);
                addApiView(view);
            }
            if (method.getName().startsWith("set")
                    && method.getParameterTypes().length == 1
                    && method.getParameterTypes()[0].equals(String.class)) {
                ApiAction action =
                        new ApiAction(
                                SET_OPTION_PREFIX + method.getName().substring(3),
                                new String[] {"String"});
                setApiOptionDeprecated(action, deprecated);
                this.addApiAction(action);
                addedActions.add(method.getName());
            }
            if (method.getName().startsWith("add")
                    && method.getParameterTypes().length == 1
                    && method.getParameterTypes()[0].equals(String.class)) {
                ApiAction action =
                        new ApiAction(
                                ADD_OPTION_PREFIX + method.getName().substring(3),
                                new String[] {"String"});
                setApiOptionDeprecated(action, deprecated);
                this.addApiAction(action);
                addedActions.add(method.getName());
            }
            if (method.getName().startsWith("remove")
                    && method.getParameterTypes().length == 1
                    && method.getParameterTypes()[0].equals(String.class)) {
                ApiAction action =
                        new ApiAction(
                                REMOVE_OPTION_PREFIX + method.getName().substring(6),
                                new String[] {"String"});
                setApiOptionDeprecated(action, deprecated);
                this.addApiAction(action);
                addedActions.add(method.getName());
            }
        }

        for (Method method : methods) {
            if (isIgnored(method)) {
                continue;
            }

            boolean deprecated = method.getAnnotation(Deprecated.class) != null;

            if (method.getName().startsWith("set")
                    && method.getParameterTypes().length == 1
                    && !addedActions.contains(method.getName())) {

                if (method.getParameterTypes()[0].equals(Integer.class)
                        || method.getParameterTypes()[0].equals(int.class)) {
                    ApiAction action =
                            new ApiAction(
                                    SET_OPTION_PREFIX + method.getName().substring(3),
                                    new String[] {"Integer"});
                    setApiOptionDeprecated(action, deprecated);
                    this.addApiAction(action);
                    addedActions.add(method.getName()); 
                } else if (method.getParameterTypes()[0].equals(Boolean.class)
                        || method.getParameterTypes()[0].equals(boolean.class)) {
                    ApiAction action =
                            new ApiAction(
                                    SET_OPTION_PREFIX + method.getName().substring(3),
                                    new String[] {"Boolean"});
                    setApiOptionDeprecated(action, deprecated);
                    this.addApiAction(action);
                    addedActions.add(method.getName()); 
                }
            }
        }
    }

    private static boolean isIgnored(Method method) {
        return method.getAnnotation(ZapApiIgnore.class) != null
                || !Modifier.isPublic(method.getModifiers());
    }

    private void setApiOptionDeprecated(ApiElement apiOption, boolean deprecated) {
        if (deprecated) {
            apiOption.setDeprecated(deprecated);
            if (Constant.messages != null) {

                apiOption.setDeprecatedDescription(
                        Constant.messages.getString("api.deprecated.option.endpoint"));
            }
        }
    }

    public ApiResponse handleApiOptionView(String name, JSONObject params) throws ApiException {
        if (this.param == null) {
            return null;
        }
        if (name.startsWith(GET_OPTION_PREFIX)) {
            name = name.substring(GET_OPTION_PREFIX.length());
            Method[] methods = param.getClass().getDeclaredMethods();
            for (Method method : methods) {
                if (isIgnored(method)) {
                    continue;
                }

                if ((method.getName().equals("get" + name) || method.getName().equals("is" + name))
                        && method.getParameterTypes().length == 0) {
                    try {
                        return new ApiResponseElement(name, method.invoke(this.param).toString());
                    } catch (Exception e) {
                        throw new ApiException(ApiException.Type.INTERNAL_ERROR, e.getMessage());
                    }
                }
            }
        }
        return null;
    }

    public ApiResponse handleApiOptionAction(String name, JSONObject params) throws ApiException {
        if (this.param == null) {
            return null;
        }
        boolean isApiOption = false;

        if (name.startsWith(SET_OPTION_PREFIX)) {
            name = "set" + name.substring(SET_OPTION_PREFIX.length());
            isApiOption = true;
        } else if (name.startsWith(ADD_OPTION_PREFIX)) {
            name = "add" + name.substring(ADD_OPTION_PREFIX.length());
            isApiOption = true;
        } else if (name.startsWith(REMOVE_OPTION_PREFIX)) {
            name = "remove" + name.substring(REMOVE_OPTION_PREFIX.length());
            isApiOption = true;
        }

        if (isApiOption) {
            try {
                Method[] methods = param.getClass().getDeclaredMethods();
                for (Method method : methods) {
                    if (isIgnored(method)) {
                        continue;
                    }

                    if (method.getName().equals(name) && method.getParameterTypes().length == 1) {
                        Object val = null;
                        if (method.getParameterTypes()[0].equals(String.class)) {
                            val = params.getString("String");
                        } else if (method.getParameterTypes()[0].equals(Integer.class)
                                || method.getParameterTypes()[0].equals(int.class)) {
                            try {
                                val = params.getInt("Integer");
                            } catch (JSONException e) {
                                throw new ApiException(
                                        ApiException.Type.ILLEGAL_PARAMETER, "Integer");
                            }
                        } else if (method.getParameterTypes()[0].equals(Boolean.class)
                                || method.getParameterTypes()[0].equals(boolean.class)) {
                            try {
                                val = params.getBoolean("Boolean");
                            } catch (JSONException e) {
                                throw new ApiException(
                                        ApiException.Type.ILLEGAL_PARAMETER, "Boolean");
                            }
                        }
                        if (val == null) {

                            continue;
                        }
                        method.invoke(this.param, val);
                        return ApiResponseElement.OK;
                    }
                }
            } catch (ApiException e) {
                throw e;
            } catch (Exception e) {
                throw new ApiException(ApiException.Type.INTERNAL_ERROR, e.getMessage());
            }
        }
        return null;
    }

    public ApiResponse handleApiView(String name, JSONObject params) throws ApiException {
        throw new ApiException(ApiException.Type.BAD_VIEW, name);
    }

    public ApiResponse handleApiAction(String name, JSONObject params) throws ApiException {
        throw new ApiException(ApiException.Type.BAD_ACTION, name);
    }

    public HttpMessage handleApiOther(HttpMessage msg, String name, JSONObject params)
            throws ApiException {
        throw new ApiException(ApiException.Type.BAD_OTHER, name);
    }

    public void handleApiPersistentConnection(
            HttpMessage msg,
            HttpInputStream httpIn,
            HttpOutputStream httpOut,
            String name,
            JSONObject params)
            throws ApiException {
        throw new ApiException(ApiException.Type.BAD_PCONN, name);
    }

    public String handleCallBack(HttpMessage msg) throws ApiException {
        throw new ApiException(
                ApiException.Type.URL_NOT_FOUND, msg.getRequestHeader().getURI().toString());
    }

    public HttpMessage handleShortcut(HttpMessage msg) throws ApiException {
        throw new ApiException(
                ApiException.Type.URL_NOT_FOUND, msg.getRequestHeader().getURI().toString());
    }

    public abstract String getPrefix();

    protected String getI18nPrefix() {
        return getPrefix();
    }

    public String getDescriptionKey() {
        return getI18nPrefix() + ".api.desc";
    }

    public ApiAction getApiAction(String name) {
        for (ApiAction action : this.apiActions) {
            if (action.getName().equals(name)) {
                return action;
            }
        }
        return null;
    }

    public ApiView getApiView(String name) {
        for (ApiView view : this.apiViews) {
            if (view.getName().equals(name)) {
                return view;
            }
        }
        return null;
    }

    public ApiOther getApiOther(String name) {
        for (ApiOther other : this.apiOthers) {
            if (other.getName().equals(name)) {
                return other;
            }
        }
        return null;
    }

    protected List<String> getApiShortcuts() {
        return this.apiShortcuts;
    }

    public ApiPersistentConnection getApiPersistentConnection(String name) {
        for (ApiPersistentConnection pconn : this.apiPersistentConnections) {
            if (pconn.getName().equals(name)) {
                return pconn;
            }
        }
        return null;
    }

    public List<ApiPersistentConnection> getApiPersistentConnections() {
        return this.apiPersistentConnections;
    }

    protected int getParam(JSONObject params, String name, int defaultValue) {
        try {
            return params.getInt(name);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    protected long getParam(JSONObject params, String name, long defaultValue) {
        try {
            return params.getLong(name);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    protected String getParam(JSONObject params, String name, String defaultValue) {
        try {
            return params.getString(name);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    protected boolean getParam(JSONObject params, String name, boolean defaultValue) {
        try {
            return params.getBoolean(name);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    protected void validateParamExists(JSONObject parameters, String name) throws ApiException {
        if (!parameters.has(name) || parameters.getString(name).length() == 0) {
            throw new ApiException(ApiException.Type.MISSING_PARAMETER, name);
        }
    }

    public void addCustomHeaders(String name, RequestType type, HttpMessage msg) {

    }

    boolean hasApiOptions() {
        return param != null;
    }
}
