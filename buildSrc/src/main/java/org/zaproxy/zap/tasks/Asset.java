package org.zaproxy.zap.tasks;

import org.gradle.api.Named;
import org.gradle.api.Project;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.model.ObjectFactory;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;

public final class Asset implements Named {

    private final String label;
    private final RegularFileProperty file;
    private final Property<String> contentType;

    public Asset(String label, Project project) {
        this.label = label;

        ObjectFactory objectFactory = project.getObjects();
        this.file = objectFactory.fileProperty();
        this.contentType = objectFactory.property(String.class).value("application/octet-stream");
    }

    @Internal
    @Override
    public String getName() {
        return label;
    }

    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    public RegularFileProperty getFile() {
        return file;
    }

    @Input
    public Property<String> getContentType() {
        return contentType;
    }
}
