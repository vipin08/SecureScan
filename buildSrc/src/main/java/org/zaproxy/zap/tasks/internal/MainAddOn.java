package org.zaproxy.zap.tasks.internal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.nio.file.Path;

public class MainAddOn {

    private String id;
    private String url;
    private String hash;
    @JsonIgnore private Path outputFile;

    @JsonInclude(value = JsonInclude.Include.NON_DEFAULT)
    private boolean core;

    public String getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public boolean isCore() {
        return core;
    }

    public Path getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(Path outputFile) {
        this.outputFile = outputFile;
    }
}
