package org.zaproxy.zap.extension.api;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

public class GoAPIGenerator extends AbstractAPIGenerator {

    private boolean addImports = false;

    private final String HEADER =
            "
                    + "
                    + "
                    + "
                    + "
                    + "
                    + "
                    + "
                    + "
                    + "
                    + "
                    + "
                    + "
                    + "
                    + "
                    + "
                    + "

    private static final Map<String, String> nameMap;

    static {
        Map<String, String> initMap = new HashMap<>();
        initMap.put("break", "brk");
        initMap.put("continue", "cont");
        nameMap = Collections.unmodifiableMap(initMap);
    }

    public GoAPIGenerator() {
        super("../zap-api-go/zap/");
    }

    public GoAPIGenerator(String path, boolean optional) {
        super(path, optional);
    }

    public GoAPIGenerator(String path, boolean optional, ResourceBundle resourceBundle) {
        super(path, optional, resourceBundle);
    }

    @Override
    protected void generateAPIFiles(ApiImplementor imp) throws IOException {
        String className =
                imp.getPrefix().substring(0, 1).toUpperCase() + imp.getPrefix().substring(1);
        String pkgName = safeName(camelCaseToLowerCaseDash(className));

        Path file = getDirectory().resolve(pkgName + "_generated.go");
        createDirAndFile(file);
        System.out.println("Generating " + file.toAbsolutePath());
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.write(HEADER);
            out.write("
            out.write("
            out.write("
            out.write("package zap\n\n");
            out.write("_imports_");
            out.write("type " + className + " struct {\n\tc *Client\n}" + "\n\n");

            for (ApiElement view : imp.getApiViews()) {
                this.generateGoElement(view, className, imp.getPrefix(), VIEW_ENDPOINT, out);
            }
            for (ApiElement action : imp.getApiActions()) {
                this.generateGoElement(action, className, imp.getPrefix(), ACTION_ENDPOINT, out);
            }
            for (ApiElement other : imp.getApiOthers()) {
                this.generateGoElement(other, className, imp.getPrefix(), OTHER_ENDPOINT, out);
            }
        }
        addImports(file, addImports);
        addImports = false;
    }

    private void generateGoElement(
            ApiElement element, String className, String component, String type, Writer out)
            throws IOException {

        boolean typeOther = type.equals(OTHER_ENDPOINT);
        boolean hasParams = !element.getParameters().isEmpty();

        String descTag = element.getDescriptionTag();
        try {
            String desc = getMessages().getString(descTag);
            out.write("
            if (isOptional()) {
                out.write("
                out.write("
            }
        } catch (Exception e) {

            System.out.println("No i18n for: " + descTag);
            if (isOptional()) {
                out.write("
            }
        }

        out.write("func (" + className.substring(0, 1).toLowerCase() + " " + className + ") ");
        out.write(toTitleCase(createMethodName(element.getName())));
        out.write("(");

        writeOutArgs(element.getParameters(), out);

        out.write(")");

        if (typeOther) {
            out.write(" ([]byte, error) ");
        } else {
            out.write(" (map[string]interface{}, error) ");
        }
        out.write("{\n");

        if (hasParams) {
            out.write("\tm := map[string]string{");

            writeOutRequestParams(element.getParameters(), out);

            out.write("\n\t}\n");
        }

        String method = className.substring(0, 1).toLowerCase() + ".c.Request";
        if (typeOther) {
            method += "Other";
        }
        out.write(
                "\treturn "
                        + method
                        + "(\""
                        + component
                        + "/"
                        + type
                        + "/"
                        + element.getName()
                        + "/\"");

        if (hasParams) {
            out.write(", m");
        } else {
            out.write(", nil");
        }
        out.write(")\n");
        out.write("}\n\n");
    }

    private void createDirAndFile(Path path) throws IOException {

        File file = new File(path.toAbsolutePath().toString());
        File dir = file.getParentFile();
        if (dir != null && !dir.exists()) {
            dir.mkdirs();
        }
        if (!file.exists()) {
            file.createNewFile();
        }
    }

    private void writeOutArgs(List<ApiParameter> parameters, Writer out) throws IOException {
        ArrayList<String> args = new ArrayList<>();
        for (ApiParameter parameter : parameters) {
            String name = parameter.getName();
            if (name.equalsIgnoreCase("boolean")) {
                args.add("boolean bool");
            } else if (name.equalsIgnoreCase("integer")) {
                args.add("i int");
            } else if (name.equalsIgnoreCase("string")) {
                args.add("str string");
            } else if (name.equalsIgnoreCase("type")) {
                args.add("t string");
            } else {
                args.add(name.toLowerCase(Locale.ROOT) + " string");
            }
        }
        out.write(String.join(", ", args));
    }

    private void writeOutRequestParams(List<ApiParameter> parameters, Writer out)
            throws IOException {
        for (ApiParameter parameter : parameters) {
            String name = parameter.getName();
            out.write("\n\t\t\"" + name + "\": ");
            if (name.equalsIgnoreCase("boolean")) {
                addImports = true;
                out.write("strconv.FormatBool(boolean)");
            } else if (name.equalsIgnoreCase("integer")) {
                addImports = true;
                out.write("strconv.Itoa(i)");
            } else if (name.equalsIgnoreCase("string")) {
                out.write("str");
            } else if (name.equalsIgnoreCase("type")) {
                out.write("t");
            } else {
                out.write(name.toLowerCase(Locale.ROOT));
            }
            out.write(",");
        }
    }

    private static String safeName(String name) {
        if (nameMap.containsKey(name)) {
            return nameMap.get(name);
        }
        return name;
    }

    private static String createMethodName(String name) {
        if (nameMap.containsKey(name)) {
            name = nameMap.get(name);
        }
        return removeAllFullStopCharacters(name);
    }

    private static String removeAllFullStopCharacters(String string) {
        return string.replaceAll("\\.", "");
    }

    public static String camelCaseToLowerCaseDash(String s) {

        return safeName(s)
                .replaceAll(
                        String.format(
                                "%s|%s|%s",
                                "(?<=[A-Z])(?=[A-Z][a-z])",
                                "(?<=[^A-Z])(?=[A-Z])",
                                "(?<=[A-Za-z])(?=[^A-Za-z])"),
                        "-")
                .toLowerCase();
    }

    private static String toTitleCase(String input) {
        StringBuilder titleCase = new StringBuilder();
        boolean nextTitleCase = true;
        for (char c : input.toCharArray()) {
            if (Character.isSpaceChar(c)) {
                nextTitleCase = true;
            } else if (nextTitleCase) {
                c = Character.toTitleCase(c);
                nextTitleCase = false;
            }
            titleCase.append(c);
        }
        return titleCase.toString();
    }

    private static void addImports(Path file, boolean addImports) throws IOException {
        Charset charset = StandardCharsets.UTF_8;
        String content = new String(Files.readAllBytes(file), charset);
        if (addImports) {
            content = content.replaceAll("_imports_", "import \"strconv\"\n\n");
        } else {
            content = content.replaceAll("_imports_", "");
        }
        Files.write(file, content.getBytes(charset));
    }

    public static void main(String[] args) throws Exception {

        GoAPIGenerator gapi = new GoAPIGenerator();
        gapi.generateCoreAPIFiles();
    }
}
