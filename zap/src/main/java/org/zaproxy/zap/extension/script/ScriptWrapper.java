package org.zaproxy.zap.extension.script;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import javax.script.ScriptException;

public class ScriptWrapper {

    private String name;
    private String description;
    private ScriptEngineWrapper engine;
    private String engineName;
    private ScriptType type;
    private String typeName;
    private String contents = "";
    private String lastOutput = "";
    private boolean changed = false;
    private boolean enabled = false;

    private boolean previouslyEnabled;

    private boolean error = false;
    private boolean loadOnStart = false;
    private File file;
    private long lastModified;
    private String lastErrorDetails = "";
    private Exception lastException = null;
    private Writer writer = null;
    private Charset charset = ExtensionScript.DEFAULT_CHARSET;
    private int modCount;
    private final Object lock = new Object();

    public ScriptWrapper() {}

    public ScriptWrapper(
            String name, String description, ScriptEngineWrapper engine, ScriptType type) {
        super();
        this.name = name;
        this.description = description;
        this.engine = engine;
        if (engine != null) {
            this.engineName = engine.getEngineName();
        }
        this.type = type;
    }

    public ScriptWrapper(
            String name,
            String description,
            String engineName,
            ScriptType type,
            boolean enabled,
            File file) {
        super();
        this.name = name;
        this.description = description;
        this.engineName = engineName;
        this.type = type;
        this.enabled = enabled;
        this.setFile(file);
    }

    public ScriptWrapper(
            String name,
            String description,
            ScriptEngineWrapper engine,
            ScriptType type,
            boolean enabled,
            File file) {
        super();
        this.name = name;
        this.description = description;
        this.engine = engine;
        if (engine != null) {
            this.engineName = engine.getEngineName();
        }
        this.type = type;
        this.enabled = enabled;
        this.setFile(file);
    }

    protected ScriptWrapper(
            String name,
            String description,
            String engineName,
            String typeName,
            boolean enabled,
            File file) {
        super();
        this.name = name;
        this.description = description;
        this.engineName = engineName;
        this.typeName = typeName;
        this.enabled = enabled;
        this.setFile(file);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ScriptEngineWrapper getEngine() {
        return engine;
    }

    public void setEngine(ScriptEngineWrapper engine) {
        if (engine != null) {
            engineName = engine.getEngineName();
        }
        this.engine = engine;
    }

    public void setEngineName(String engineName) {
        this.engineName = engineName;
    }

    public String getEngineName() {
        if (engine != null) {
            return engine.getEngineName();
        }
        return engineName;
    }

    public ScriptType getType() {
        return type;
    }

    public void setType(ScriptType type) {
        this.type = type;
    }

    public String getTypeName() {
        if (type != null) {
            return type.getName();
        }
        return typeName;
    }

    public String getContents() {
        synchronized (lock) {
            return contents;
        }
    }

    public void setContents(String contents) {
        synchronized (lock) {
            if (!contents.equals(this.contents)) {
                this.contents = contents;
                this.changed = true;
                this.modCount++;
            }
        }
    }

    public int getModCount() {
        synchronized (lock) {
            return modCount;
        }
    }

    public String getLastOutput() {
        return lastOutput;
    }

    public void setLastOutput(String lastOutput) {
        this.lastOutput = lastOutput;
    }

    public boolean isChanged() {
        synchronized (lock) {
            return changed;
        }
    }

    public void setChanged(boolean changed) {
        synchronized (lock) {
            this.changed = changed;
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        if (enabled && engine == null) {
            return;
        }
        this.enabled = enabled;
    }

    public String getLastErrorDetails() {
        return lastErrorDetails;
    }

    public void setLastErrorDetails(String lastErrorDetails) {
        this.lastErrorDetails = lastErrorDetails;
    }

    public Exception getLastException() {
        return lastException;
    }

    public void setLastException(Exception lastException) {
        this.lastException = lastException;
    }

    public boolean isError() {
        return error;
    }

    public void setError(boolean error) {
        this.error = error;
    }

    public boolean isLoadOnStart() {
        return loadOnStart;
    }

    public void setLoadOnStart(boolean loadOnStart) {
        this.loadOnStart = loadOnStart;
    }

    public File getFile() {
        synchronized (lock) {
            return file;
        }
    }

    public void setFile(File file) {
        synchronized (lock) {
            this.file = file;
            if (file != null) {
                this.lastModified = file.lastModified();
            }
        }
    }

    public <T> T getInterface(Class<T> class1) throws ScriptException, IOException {
        return null;
    }

    @Deprecated
    public boolean isRunableStandalone() {
        return isRunnableStandalone();
    }

    public boolean isRunnableStandalone() {
        return this.getType() != null
                && ExtensionScript.TYPE_STANDALONE.equals(this.getType().getName());
    }

    public Writer getWriter() {
        return writer;
    }

    public void setWriter(Writer writer) {
        this.writer = writer;
    }

    void setPreviouslyEnabled(boolean enabled) {
        previouslyEnabled = enabled;
    }

    boolean isPreviouslyEnabled() {
        return previouslyEnabled;
    }

    public void reloadScript() throws IOException {
        this.loadScript(charset);
    }

    void loadScript(Charset charset) throws IOException {
        synchronized (lock) {
            this.charset = charset;
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = Files.newBufferedReader(file.toPath(), charset)) {
                int len;
                char[] buf = new char[1024];
                while ((len = br.read(buf)) != -1) {
                    sb.append(buf, 0, len);
                }
            }
            setContents(sb.toString());
            setChanged(false);
            this.lastModified = file.lastModified();
        }
    }

    void saveScript() throws IOException {
        synchronized (lock) {

            this.charset = ExtensionScript.DEFAULT_CHARSET;
            try (BufferedWriter bw = Files.newBufferedWriter(file.toPath(), charset)) {
                bw.append(getContents());
            }
            this.lastModified = file.lastModified();
        }
    }

    public boolean hasChangedOnDisk() {
        synchronized (lock) {
            return this.file != null && file.lastModified() > this.lastModified;
        }
    }
}
