package org.zaproxy.zap.extension.script;

import java.util.List;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import javax.swing.ImageIcon;

public abstract class ScriptEngineWrapper {

    private final ScriptEngineFactory factory;

    @Deprecated
    public ScriptEngineWrapper(ScriptEngine engine) {
        this(engine.getFactory());
    }

    public ScriptEngineWrapper(ScriptEngineFactory factory) {
        this.factory = factory;
    }

    public String getLanguageName() {
        return factory.getLanguageName();
    }

    public String getEngineName() {
        return factory.getEngineName();
    }

    public ScriptEngine getEngine() {
        return factory.getScriptEngine();
    }

    ScriptEngineFactory getFactory() {
        return factory;
    }

    public abstract boolean isTextBased();

    public abstract String getTemplate(String type);

    public abstract String getSyntaxStyle();

    public abstract ImageIcon getIcon();

    public List<String> getExtensions() {
        return factory.getExtensions();
    }

    public boolean isSingleThreaded() {
        return false;
    }

    public boolean isVisible() {
        return true;
    }

    public abstract boolean isRawEngine();

    public abstract boolean isSupportsMissingTemplates();

    public abstract boolean isDefaultTemplate(ScriptWrapper script);
}
