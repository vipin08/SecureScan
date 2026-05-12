package org.zaproxy.zap.extension.api;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Year;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import org.parosproxy.paros.network.HttpRequestHeader;

public class NodeJSAPIGenerator extends AbstractAPIGenerator {

    private static final String DEFAULT_OUTPUT_DIR = "../zap-api-nodejs/src/";

    private final String HEADER =
            "\n"
                    + "\n\n";

    private static final Map<String, String> nameMap;

    static {
        Map<String, String> initMap = new HashMap<>();
        initMap.put("break", "brk");
        initMap.put("boolean", "bool");
        initMap.put("continue", "cont");
        nameMap = Collections.unmodifiableMap(initMap);
    }

    public NodeJSAPIGenerator() {
        super(DEFAULT_OUTPUT_DIR);
    }

    public NodeJSAPIGenerator(String path, boolean optional) {
        super(path, optional);
    }

    public NodeJSAPIGenerator(String path, boolean optional, ResourceBundle resourceBundle) {
        super(path, optional, resourceBundle);
    }

    private void generateNodeJSElement(
            ApiElement element, String component, String type, Writer out) throws IOException {
        String className = createClassName(component);
        boolean hasParams = !element.getParameters().isEmpty();

        String descTag = element.getDescriptionTag();
        try {
            String desc = getMessages().getString(descTag);
            out.write("\n");

        } catch (Exception e) {

            System.out.println("No i18n for: " + descTag);
            if (isOptional()) {
                out.write("\n");
            }
        }

        out.write(
                className + ".prototype." + createMethodName(element.getName()) + " = function (");

        if (hasParams) {
            out.write("args");
        }
        out.write(") {\n");
        String reqParams = "";
        if (hasParams) {
            StringBuilder reqParamsBuilder = new StringBuilder();
            reqParamsBuilder.append("{");
            reqParamsBuilder.append(
                    element.getParameters().stream()
                            .filter(ApiParameter::isRequired)
                            .map(ApiParameter::getName)
                            .map(
                                    name ->
                                            "'"
                                                    + name
                                                    + "': args."
                                                    + safeName(name.toLowerCase(Locale.ROOT)))
                            .collect(Collectors.joining(", ")));
            reqParamsBuilder.append(" }");
            reqParams = reqParamsBuilder.toString();

            List<ApiParameter> optionalParameters =
                    element.getParameters().stream()
                            .filter(e -> !e.isRequired())
                            .collect(Collectors.toList());
            if (!optionalParameters.isEmpty()) {
                out.write("  const params = ");
                out.write(reqParams);
                out.write(";\n");
                reqParams = "params";

                for (ApiParameter parameter : optionalParameters) {
                    String name = parameter.getName();
                    String varName = safeName(name.toLowerCase(Locale.ROOT));
                    out.write("  if (args." + varName + " && args." + varName + " !== null) {\n");
                    out.write("    params['" + name + "'] = args." + varName + ";\n");
                    out.write("  }\n");
                }
            }
        }
        out.write(
                "    return this.api.request"
                        + "('/"
                        + component
                        + "/"
                        + type
                        + "/"
                        + element.getName()
                        + "/'");
        if (hasParams) {
            out.write(", ");
            out.write(reqParams);
        }
        if (type.equals(OTHER_ENDPOINT)) {
            out.write(", 'other'");
        }
        String httpMethod = element.getDefaultMethod();
        if (!HttpRequestHeader.GET.equalsIgnoreCase(httpMethod)) {
            out.write(", '");
            out.write(httpMethod);
            out.write('\'');
        }
        out.write(")\n");
        out.write("}\n\n");
    }

    private static String safeName(String name) {
        if (nameMap.containsKey(name)) {
            return nameMap.get(name);
        }
        return name;
    }

    private static String createFileName(String name) {
        return safeName(name) + ".js";
    }

    private static String createMethodName(String name) {
        return removeAllFullStopCharacters(safeName(name));
    }

    private static String createClassName(String name) {
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    private static String removeAllFullStopCharacters(String string) {
        return string.replaceAll("\\.", "");
    }

    @Override
    protected void generateAPIFiles(ApiImplementor imp) throws IOException {
        String className = createClassName(imp.getPrefix());

        Path file = getDirectory().resolve(createFileName(imp.getPrefix()));
        System.out.println("Generating " + file.toAbsolutePath());
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.write(HEADER);
            out.write("'use strict';\n\n");

            out.write("\n");
            out.write("function " + className + "(clientApi) {\n");
            out.write("  this.api = clientApi;\n");
            out.write("}\n\n");

            for (ApiElement view : imp.getApiViews()) {
                this.generateNodeJSElement(view, imp.getPrefix(), VIEW_ENDPOINT, out);
            }
            for (ApiElement action : imp.getApiActions()) {
                this.generateNodeJSElement(action, imp.getPrefix(), ACTION_ENDPOINT, out);
            }
            for (ApiElement other : imp.getApiOthers()) {
                this.generateNodeJSElement(other, imp.getPrefix(), OTHER_ENDPOINT, out);
            }
            out.write("module.exports = " + className + ";\n");
        }
    }

    public static void main(String[] args) throws Exception {

        NodeJSAPIGenerator wapi = new NodeJSAPIGenerator();
        wapi.generateCoreAPIFiles();
    }
}
