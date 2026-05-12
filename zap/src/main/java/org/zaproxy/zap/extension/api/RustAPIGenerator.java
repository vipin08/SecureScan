package org.zaproxy.zap.extension.api;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Year;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

public class RustAPIGenerator extends AbstractAPIGenerator {

    private static final String DEFAULT_OUTPUT_DIR = "../zap-api-rust/src";

    private static final String HEADER =
            "\n"
                    + "\n\n";

    private static final Map<String, String> nameMap;

    static {
        Map<String, String> initMap = new HashMap<>();
        initMap.put("break", "brk");
        initMap.put("continue", "cont");
        initMap.put("match", "mtch");
        initMap.put("type", "typ");
        nameMap = Collections.unmodifiableMap(initMap);
    }

    public RustAPIGenerator() {
        super(DEFAULT_OUTPUT_DIR);
    }

    public RustAPIGenerator(String path, boolean optional) {
        super(path, optional);
    }

    public RustAPIGenerator(String path, boolean optional, ResourceBundle resourceBundle) {
        super(path, optional, resourceBundle);
    }

    private void generateRustElement(ApiElement element, String component, String type, Writer out)
            throws IOException {

        String descTag = element.getDescriptionTag();
        try {
            String desc = getMessages().getString(descTag);
            out.write("\n");
            if (element.isDeprecated()) {
                out.write("#[deprecated");
                String deprecationDesc = element.getDeprecatedDescription();
                if (deprecationDesc != null && !deprecationDesc.isEmpty()) {
                    out.write("(note=\"" + deprecationDesc + "\")");
                }
                out.write("]\n");
            }
        } catch (Exception e) {

            System.out.println("No i18n for: " + descTag);
            if (isOptional()) {
                out.write("\n");
            }
        }
        int paramCount = element.getParameters().size();
        if (paramCount > 6) {

            out.write("#[allow(clippy::too_many_arguments)]\n");
        }

        out.write("pub fn " + getSafeName(element.getName()) + "(service: &ZapService");

        for (ApiParameter parameter : element.getParameters()) {
            out.write(", ");
            out.write(getSafeName(parameter.getName().toLowerCase(Locale.ROOT)));
            out.write(": String");
        }
        out.write(") -> Result<Value, ZapApiError> {\n");

        if (paramCount > 0) {
            out.write("    let mut params = HashMap::new();\n");
        } else {
            out.write("    let params = HashMap::new();\n");
        }

        for (ApiParameter parameter : element.getParameters()) {
            String name = parameter.getName();
            String varName = getSafeName(name.toLowerCase(Locale.ROOT));
            out.write("    params.insert(\"" + name + "\".to_string(), " + varName + ");\n");
        }

        out.write(
                "    super::call(service, \""
                        + component
                        + "\", \""
                        + type
                        + "\", \""
                        + element.getName()
                        + "\", params)\n");
        out.write("}\n\n");
    }

    private static String getSafeName(String name) {
        if (nameMap.containsKey(name)) {
            name = nameMap.get(name);
        }
        return removeAllFullStopCharacters(camelCaseToLcUnderscores(name));
    }

    private static String removeAllFullStopCharacters(String string) {
        return string.replaceAll("\\.", "");
    }

    public static String camelCaseToLcUnderscores(String s) {

        return s.replaceAll(
                        String.format(
                                "%s|%s|%s",
                                "(?<=[A-Z])(?=[A-Z][a-z])",
                                "(?<=[^A-Z])(?=[A-Z])",
                                "(?<=[A-Za-z])(?=[^A-Za-z])"),
                        "_")
                .replaceAll("__", "_")
                .toLowerCase();
    }

    @Override
    protected void generateAPIFiles(ApiImplementor imp) throws IOException {
        Path file = getDirectory().resolve(getSafeName(imp.getPrefix()) + ".rs");

        System.out.println("pub mod " + getSafeName(imp.getPrefix()) + ";");

        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.write(HEADER);

            out.write("use super::ZapApiError;\n");
            out.write("use super::ZapService;\n");
            out.write("use serde_json::Value;\n");
            out.write("use std::collections::HashMap;\n");
            out.write("\n");

            out.write("\n");
            out.write("\n");

            for (ApiElement view : imp.getApiViews()) {
                this.generateRustElement(view, imp.getPrefix(), VIEW_ENDPOINT, out);
            }
            for (ApiElement action : imp.getApiActions()) {
                this.generateRustElement(action, imp.getPrefix(), ACTION_ENDPOINT, out);
            }
            for (ApiElement other : imp.getApiOthers()) {
                this.generateRustElement(other, imp.getPrefix(), OTHER_ENDPOINT, out);
            }
        }
    }

    public static void main(String[] args) throws Exception {

        if (!Files.exists(Paths.get(DEFAULT_OUTPUT_DIR))) {
            System.err.println(
                    "The directory does not exist: "
                            + Paths.get(DEFAULT_OUTPUT_DIR).toAbsolutePath());
            System.exit(1);
        }

        RustAPIGenerator wapi = new RustAPIGenerator();
        wapi.generateCoreAPIFiles();
    }
}
