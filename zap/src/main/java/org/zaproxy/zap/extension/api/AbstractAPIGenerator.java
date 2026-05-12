package org.zaproxy.zap.extension.api;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.I18N;

public abstract class AbstractAPIGenerator {

    protected static final String OPTIONAL_MESSAGE =
            "This component is optional and therefore the API will only work if it is installed";

    protected static final String VIEW_ENDPOINT = "view";
    protected static final String ACTION_ENDPOINT = "action";
    protected static final String OTHER_ENDPOINT = "other";

    private final Path directory;
    private final boolean optional;

    private final ResourceBundle messages;

    protected AbstractAPIGenerator(String directory) {
        this(directory, false);
    }

    protected AbstractAPIGenerator(String directory, boolean optional) {
        this(directory, optional, null);
    }

    protected AbstractAPIGenerator(
            String directory, boolean optional, ResourceBundle resourceBundle) {
        this.directory = Paths.get(directory);
        this.optional = optional;

        Constant.messages = new I18N(Locale.ENGLISH);
        messages =
                resourceBundle != null ? resourceBundle : Constant.messages.getCoreResourceBundle();
    }

    protected Path getDirectory() {
        return directory;
    }

    protected boolean isOptional() {
        return optional;
    }

    protected ResourceBundle getMessages() {
        return messages;
    }

    public void generateCoreAPIFiles() throws IOException {
        generateAPIFiles(ApiGeneratorUtils.getAllImplementors());
    }

    public void generateAPIFiles(List<ApiImplementor> implementors) throws IOException {
        for (ApiImplementor implementor : implementors) {
            this.generateAPIFiles(implementor);
        }
    }

    protected abstract void generateAPIFiles(ApiImplementor implementor) throws IOException;
}
