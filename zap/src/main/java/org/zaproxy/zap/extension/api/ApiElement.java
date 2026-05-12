package org.zaproxy.zap.extension.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.parosproxy.paros.network.HttpRequestHeader;

public class ApiElement {

    private final String defaultMethod;
    private String name = null;
    private String descriptionTag = "";
    private List<ApiParameter> parameters = new ArrayList<>();

    private boolean deprecated;

    private String deprecatedDescription;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ApiElement(String name) {
        this(name, List.of());
    }

    public ApiElement(String name, List<String> mandatoryParamNames) {
        this(name, mandatoryParamNames, null);
    }

    public ApiElement(
            String name, List<String> mandatoryParamNames, List<String> optionalParamNames) {
        this(name, HttpRequestHeader.GET, mandatoryParamNames, optionalParamNames);
    }

    public ApiElement(
            String name,
            String defaultMethod,
            List<String> mandatoryParamNames,
            List<String> optionalParamNames) {
        super();
        this.name = name;
        if (defaultMethod == null || defaultMethod.isBlank()) {
            throw new IllegalArgumentException(
                    "The ApiElement " + name + " has null or blank default method.");
        }
        this.defaultMethod = defaultMethod;

        setParameters(mandatoryParamNames, optionalParamNames);
    }

    public ApiElement(String name, String[] mandatoryParamNames) {
        this(name, mandatoryParamNames, null);
    }

    public ApiElement(String name, String[] mandatoryParamNames, String[] optionalParamNames) {
        this(name, asList(mandatoryParamNames), asList(optionalParamNames));
    }

    private static List<String> asList(String[] elements) {
        return elements != null ? Arrays.asList(elements) : null;
    }

    public String getDefaultMethod() {
        return defaultMethod;
    }

    public void setMandatoryParamNames(String[] paramNames) {
        setMandatoryParamNames(asList(paramNames));
    }

    public void setMandatoryParamNames(List<String> paramNames) {
        setParameters(paramNames, getOptionalParamNames());
    }

    private void setParameters(List<String> mandatory, List<String> optional) {
        List<ApiParameter> newParameters = new ArrayList<>();
        var addedParams = new HashSet<String>();
        if (mandatory != null) {
            addParameters(addedParams, mandatory, true, newParameters);
        }
        if (optional != null) {
            addParameters(addedParams, optional, false, newParameters);
        }

        parameters = newParameters;
    }

    private void addParameters(
            Set<String> addedNames, List<String> from, boolean required, List<ApiParameter> to) {
        if (from == null) {
            return;
        }
        for (var paramName : from) {
            if (!addedNames.add(paramName)) {
                throw new IllegalArgumentException(
                        "The ApiElement " + name + " has duplicated parameter: " + paramName);
            }
            to.add(new ApiParameter(paramName, "", required));
        }
    }

    public List<String> getMandatoryParamNames() {
        return getParametersNames(ApiParameter::isRequired);
    }

    private List<String> getParametersNames(Predicate<ApiParameter> predicate) {
        return parameters.stream()
                .filter(predicate)
                .map(ApiParameter::getName)
                .collect(Collectors.toList());
    }

    public String getDescriptionTag() {
        return descriptionTag;
    }

    public void setDescriptionTag(String descriptionTag) {
        this.descriptionTag = descriptionTag == null ? "" : descriptionTag;
    }

    public List<String> getOptionalParamNames() {
        return getParametersNames(e -> !e.isRequired());
    }

    public void setOptionalParamNames(String[] optionalParamNames) {
        setOptionalParamNames(asList(optionalParamNames));
    }

    public void setOptionalParamNames(List<String> optionalParamNames) {
        setParameters(getMandatoryParamNames(), optionalParamNames);
    }

    public List<ApiParameter> getParameters() {
        return Collections.unmodifiableList(parameters);
    }

    public boolean isDeprecated() {
        return deprecated;
    }

    public void setDeprecated(boolean deprecated) {
        this.deprecated = deprecated;
    }

    public String getDeprecatedDescription() {
        return deprecatedDescription;
    }

    public void setDeprecatedDescription(String description) {
        this.deprecatedDescription = description;
    }

    public API.RequestType getType() {
        return null;
    }
}
