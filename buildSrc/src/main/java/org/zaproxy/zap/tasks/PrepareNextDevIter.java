package org.zaproxy.zap.tasks;

import com.github.zafarkhaja.semver.Version;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import org.gradle.api.DefaultTask;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.TaskAction;
import org.zaproxy.zap.tasks.internal.JapicmpExcludedData;
import org.zaproxy.zap.tasks.internal.ProjectProperties;
import org.zaproxy.zap.tasks.internal.Utils;

public abstract class PrepareNextDevIter extends DefaultTask {

    @Input
    public abstract Property<File> getPropertiesFile();

    @Input
    public abstract Property<String> getVersionProperty();

    @Input
    public abstract Property<String> getVersionBcProperty();

    @Input
    public abstract Property<File> getJapicmpExcludedDataFile();

    @TaskAction
    public void prepare() throws Exception {
        updatePropertiesFile();

        Path japicmpExcludedDataFile = getJapicmpExcludedDataFile().get().toPath();
        Utils.updateYaml(
                new JapicmpExcludedData(), japicmpExcludedDataFile, japicmpExcludedDataFile);
    }

    private void updatePropertiesFile() throws IOException {
        String versionProperty = getVersionProperty().get();
        ProjectProperties properties = new ProjectProperties(getPropertiesFile().get().toPath());
        String currentVersion = properties.getProperty(versionProperty);
        Version newVersion =
                Version.valueOf(currentVersion)
                        .incrementMinorVersion()
                        .setPreReleaseVersion("SNAPSHOT");
        properties.setProperty(versionProperty, newVersion.toString());
        properties.setProperty(getVersionBcProperty().get(), currentVersion);
        properties.store();
    }
}
