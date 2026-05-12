package org.zaproxy.zap.extension.script;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import javax.swing.ImageIcon;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;

public class DefaultEngineWrapper extends ScriptEngineWrapper {

    private Map<String, String> templateMap = new HashMap<>();

    private static final Logger LOGGER = LogManager.getLogger(DefaultEngineWrapper.class);

    @Deprecated
    public DefaultEngineWrapper(ScriptEngine engine) {
        super(engine);
    }

    public DefaultEngineWrapper(ScriptEngineFactory factory) {
        super(factory);
    }

    @Override
    public ImageIcon getIcon() {
        return null;
    }

    @Override
    public String getSyntaxStyle() {
        return null;
    }

    @Override
    public String getTemplate(String type) {
        if (!templateMap.containsKey(type)) {
            templateMap.put(
                    type,
                    this.getStringResource(
                            this.getLanguageName().toLowerCase()
                                    + File.separator
                                    + type.toLowerCase()
                                    + "-template."
                                    + this.getExtensions().get(0)));
        }
        return templateMap.get(type);
    }

    private String getStringResource(String resourceName) {

        File file = new File(ExtensionScript.TEMPLATES_DIR, resourceName);
        if (!file.exists()) {
            LOGGER.debug("No template at: {}", file.getAbsolutePath());
            file =
                    new File(
                            Constant.getZapHome() + File.separator + ExtensionScript.TEMPLATES_DIR,
                            resourceName);
            if (!file.exists()) {
                LOGGER.debug("No template at: {}", file.getAbsolutePath());
                return "";
            }
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader fr = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = fr.readLine()) != null) {
                sb.append(line);
                sb.append("\n");
            }
            return sb.toString();

        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
            return "";
        }
    }

    @Override
    public boolean isTextBased() {
        return true;
    }

    @Override
    public boolean isRawEngine() {
        return true;
    }

    @Override
    public boolean isSupportsMissingTemplates() {
        return true;
    }

    @Override
    public boolean isDefaultTemplate(ScriptWrapper script) {
        return false;
    }
}
