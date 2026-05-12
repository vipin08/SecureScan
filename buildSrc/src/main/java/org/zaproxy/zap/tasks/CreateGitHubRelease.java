package org.zaproxy.zap.tasks;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.zaproxy.zap.tasks.internal.Utils;
import org.gradle.api.Action;
import org.gradle.api.DefaultTask;
import org.gradle.api.InvalidUserDataException;
import org.gradle.api.NamedDomainObjectContainer;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.model.ObjectFactory;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.Nested;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.kohsuke.github.GHFileNotFoundException;
import org.kohsuke.github.GHRelease;
import org.kohsuke.github.GHRepository;
import org.kohsuke.github.GitHub;
import org.zaproxy.zap.GitHubUser;

public abstract class CreateGitHubRelease extends DefaultTask {

    private final Property<String> repo;
    private final Property<String> tag;
    private final Property<String> title;
    private final Property<String> body;
    private final Property<Boolean> addChecksums;
    private final Property<String> checksumAlgorithm;
    private final RegularFileProperty bodyFile;
    private final Property<Boolean> draft;
    private final Property<Boolean> prerelease;
    private NamedDomainObjectContainer<Asset> assets;

    public CreateGitHubRelease() {
        ObjectFactory objects = getProject().getObjects();
        this.repo = objects.property(String.class);
        this.tag = objects.property(String.class);
        this.title = objects.property(String.class);
        this.body = objects.property(String.class);
        this.addChecksums = objects.property(Boolean.class).value(true);
        this.checksumAlgorithm = objects.property(String.class);
        this.bodyFile = objects.fileProperty();
        this.draft = objects.property(Boolean.class).value(false);
        this.prerelease = objects.property(Boolean.class).value(false);
        this.assets = getProject().container(Asset.class, label -> new Asset(label, getProject()));

        setGroup("ZAP Misc");
        setDescription("Creates a GitHub release.");
    }

    @Input
    public Property<String> getRepo() {
        return repo;
    }

    @Input
    public abstract Property<GitHubUser> getUser();

    @Input
    public Property<String> getTag() {
        return tag;
    }

    @Input
    public Property<String> getTitle() {
        return title;
    }

    @Input
    @Optional
    public Property<String> getBody() {
        return body;
    }

    @Input
    public Property<Boolean> getAddChecksums() {
        return addChecksums;
    }

    @Input
    public Property<String> getChecksumAlgorithm() {
        return checksumAlgorithm;
    }

    @InputFile
    @Optional
    @PathSensitive(PathSensitivity.NONE)
    public RegularFileProperty getBodyFile() {
        return bodyFile;
    }

    @Input
    public Property<Boolean> getDraft() {
        return draft;
    }

    @Input
    public Property<Boolean> getPrerelease() {
        return prerelease;
    }

    @Nested
    @Optional
    public Iterable<Asset> getAssets() {
        return new ArrayList<>(assets);
    }

    public void setAssets(NamedDomainObjectContainer<Asset> assets) {
        this.assets = assets;
    }

    public void assets(Action<? super NamedDomainObjectContainer<Asset>> action) {
        action.execute(assets);
    }

    @TaskAction
    public void createRelease() throws IOException {
        if (bodyFile.isPresent() && body.isPresent()) {
            throw new InvalidUserDataException("Only one type of body property must be set.");
        }
        if (checksumAlgorithm.get().isEmpty()) {
            throw new IllegalArgumentException("The checksum algorithm must not be empty.");
        }

        GitHubUser ghUser = getUser().get();
        GHRepository ghRepo =
                GitHub.connect(ghUser.getName(), ghUser.getAuthToken()).getRepository(repo.get());

        validateTagExists(ghRepo, tag.get());
        validateReleaseDoesNotExist(ghRepo, tag.get());

        StringBuilder releaseBody = new StringBuilder(250);
        releaseBody.append(
                bodyFile.isPresent()
                        ? readContents(bodyFile.getAsFile().get().toPath())
                        : body.getOrElse(""));

        if (addChecksums.get()) {
            if (releaseBody.length() != 0) {
                releaseBody.append("\n\n---\n");
            }
            appendChecksumsTable(releaseBody);
        }

        GHRelease release =
                ghRepo.createRelease(tag.get())
                        .name(title.get())
                        .body(releaseBody.toString())
                        .prerelease(prerelease.get())
                        .draft(true)
                        .create();

        for (Asset asset : assets) {
            release.uploadAsset(asset.getFile().getAsFile().get(), asset.getContentType().get());
        }

        if (!draft.get()) {
            release.update().draft(false).update();
        }
    }

    private static void validateTagExists(GHRepository repo, String tag) throws IOException {
        try {
            repo.getRef("tags/" + tag);
        } catch (GHFileNotFoundException e) {
            throw new InvalidUserDataException("Tag does not exist: " + tag, e);
        }
    }

    private static void validateReleaseDoesNotExist(GHRepository repo, String tag)
            throws IOException {
        GHRelease release = repo.getReleaseByTagName(tag);
        if (release != null) {
            throw new InvalidUserDataException(
                    "Release for tag " + tag + " already exists: " + release.getHtmlUrl());
        }
    }

    private static String readContents(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }

    private void appendChecksumsTable(StringBuilder body) throws IOException {
        String algorithm = checksumAlgorithm.get();
        body.append("| File | Checksum (").append(algorithm).append(") |\n");
        body.append("|---|---|\n");

        String baseDownloadLink =
                "https:

        List<File> files =
                assets.stream()
                        .map(e -> e.getFile().getAsFile().get())
                        .sorted((a, b) -> a.getName().compareTo(b.getName()))
                        .collect(Collectors.toList());
        for (File file : files) {
            String fileName = file.getName();
            String hexDigest = Utils.digest(file.toPath(), algorithm);
            body.append("| [")
                    .append(fileName)
                    .append("](")
                    .append(baseDownloadLink)
                    .append(fileName)
                    .append(") | `")
                    .append(hexDigest)
                    .append("` |\n");
        }
    }
}
