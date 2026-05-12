package org.zaproxy.zap.extension.api;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import org.parosproxy.paros.Constant;

public class WikiAPIGenerator extends AbstractAPIGenerator {

    private static final String WIKI_FILE_EXTENSION = ".md";

    private String base = "ApiGen_";
    private String title = "# ZAP " + Constant.PROGRAM_VERSION + " API\n";
    private int methods = 0;

    public WikiAPIGenerator() {
        super("../zaproxy-wiki");
    }

    public WikiAPIGenerator(String path, boolean optional) {
        super(path, optional);
    }

    public WikiAPIGenerator(String path, boolean optional, ResourceBundle resourceBundle) {
        super(path, optional, resourceBundle);
    }

    private void generateWikiIndex() throws IOException {
        Path file = getDirectory().resolve(base + "Index" + WIKI_FILE_EXTENSION);
        System.out.println("Generating " + file.toAbsolutePath());
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.write(title);
            out.write("## Components\n");
            List<ApiImplementor> apis =
                    ApiGeneratorUtils.getAllImplementors().stream()
                            .sorted((a, b) -> a.getPrefix().compareTo(b.getPrefix()))
                            .collect(Collectors.toList());
            for (ApiImplementor imp : apis) {
                out.write("  * [" + imp.getPrefix() + "](" + base + imp.getPrefix() + ")\n");
            }
            out.write("\n[Full list.](" + base + "Full)\n");

        }
    }

    private void generateWikiFull() throws IOException {
        Path file = getDirectory().resolve(base + "Full" + WIKI_FILE_EXTENSION);
        System.out.println("Generating " + file.toAbsolutePath());
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.write(title);
            out.write("## Full List\n");
            out.write("| _Component_ | _Name_ | _Type_ | _Parameters_ | _Description_ |\n");
            out.write("|:------------|:-------|:-------|:-------------|:--------------|\n");
            for (ApiImplementor imp : ApiGeneratorUtils.getAllImplementors()) {
                for (ApiElement view : imp.getApiViews()) {
                    this.generateWikiElement(view, imp.getPrefix(), VIEW_ENDPOINT, out, true);
                }
                for (ApiElement action : imp.getApiActions()) {
                    this.generateWikiElement(action, imp.getPrefix(), ACTION_ENDPOINT, out, true);
                }
                for (ApiElement other : imp.getApiOthers()) {
                    this.generateWikiElement(other, imp.getPrefix(), OTHER_ENDPOINT, out, true);
                }
            }
            out.write("\n");
            out.write("Starred parameters are mandatory.\n\n");
            if (isOptional()) {
                out.write(OPTIONAL_MESSAGE + "\n\n");
            }
            out.write("Back to [index](" + base + "Index)\n\n");

        }
    }

    @Override
    public void generateAPIFiles(List<ApiImplementor> implementors) throws IOException {

        this.generateWikiIndex();
        for (ApiImplementor imp : implementors) {
            this.generateAPIFiles(imp);
        }
        this.methods = 0;
        this.generateWikiFull();
        System.out.println("Generated a total of " + methods + " methods");
    }

    private void generateWikiElement(ApiElement element, String component, String type, Writer out)
            throws IOException {
        this.generateWikiElement(element, component, type, out, false);
    }

    private void generateWikiElement(
            ApiElement element, String component, String type, Writer out, boolean incComponentCol)
            throws IOException {
        if (incComponentCol) {
            out.write("| " + component);
        }
        out.write("| " + element.getName() + "| " + type + " | ");
        for (ApiParameter parameter : element.getParameters()) {
            out.write(parameter.getName());
            if (parameter.isRequired()) {
                out.write('*');
            }
            out.write(' ');
        }
        out.write(" | ");

        String descTag = element.getDescriptionTag();
        try {
            out.write(getMessages().getString(descTag));
        } catch (Exception e) {

            System.out.println("No i18n for: " + descTag);
        }

        out.write(" |\n");
        methods++;
    }

    @Override
    protected void generateAPIFiles(ApiImplementor imp) throws IOException {
        Path file = getDirectory().resolve(base + imp.getPrefix() + WIKI_FILE_EXTENSION);
        System.out.println("Generating " + file.toAbsolutePath());
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.write(title);
            out.write("## Component: " + imp.getPrefix() + "\n");
            out.write("| _Name_ | _Type_ | _Parameters_ | _Description_ |\n");
            out.write("|:-------|:-------|:-------------|:--------------|\n");
            for (ApiElement view : imp.getApiViews()) {
                this.generateWikiElement(view, imp.getPrefix(), VIEW_ENDPOINT, out);
            }
            for (ApiElement action : imp.getApiActions()) {
                this.generateWikiElement(action, imp.getPrefix(), ACTION_ENDPOINT, out);
            }
            for (ApiElement other : imp.getApiOthers()) {
                this.generateWikiElement(other, imp.getPrefix(), OTHER_ENDPOINT, out);
            }
            out.write("\n");
            out.write("Starred parameters are mandatory\n\n");
            out.write("Back to [index](" + base + "Index)\n\n");

        }
    }

    public static void main(String[] args) throws Exception {

        WikiAPIGenerator wapi = new WikiAPIGenerator();
        wapi.generateCoreAPIFiles();
    }
}
