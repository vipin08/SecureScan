package org.zaproxy.zap.tasks;

import java.io.File;
import java.io.IOException;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;

public abstract class CreateMainRelease extends CreateTagAndGitHubRelease {

    public CreateMainRelease() {
        setDescription("Creates the main release.");
    }

    @Override
    public void createRelease() throws IOException {
        if (getTag().get().endsWith("-SNAPSHOT")) {
            getLogger().lifecycle("Ignoring, version is still SNAPSHOT: {}", getTag().get());
            return;
        }

        if (tagExists()) {
            getLogger().lifecycle("Ignoring, tag already exists: {}", getTag().get());
            return;
        }

        super.createRelease();
    }

    private boolean tagExists() throws IOException {
        Repository repository =
                new FileRepositoryBuilder()
                        .setGitDir(new File(getProject().getRootDir(), ".git"))
                        .build();
        return repository.findRef(getTag().get()) != null;
    }
}
