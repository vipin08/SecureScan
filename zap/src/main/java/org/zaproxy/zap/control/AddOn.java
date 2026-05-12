package org.zaproxy.zap.control;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import org.apache.commons.configuration.SubnodeConfiguration;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.SystemUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jgrapht.DirectedGraph;
import org.jgrapht.alg.CycleDetector;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.traverse.TopologicalOrderIterator;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.AbstractPlugin;
import org.parosproxy.paros.extension.Extension;
import org.zaproxy.zap.Version;
import org.zaproxy.zap.control.BaseZapAddOnXmlData.AddOnDep;
import org.zaproxy.zap.control.BaseZapAddOnXmlData.Dependencies;
import org.zaproxy.zap.control.BaseZapAddOnXmlData.ExtensionWithDeps;
import org.zaproxy.zap.extension.pscan.PluginPassiveScanner;

public class AddOn {

    public static final String MANIFEST_FILE_NAME = "ZapAddOn.xml";

    protected static final String BOM_FILE_NAME = "bom.json";

    public enum Status {
        unknown,
        example,
        alpha,
        beta,
        weekly,
        release
    }

    private static ZapRelease v2_4 = new ZapRelease("2.4.0");

    public enum InstallationStatus {

        AVAILABLE,

        NOT_INSTALLED,

        INSTALLED,

        DOWNLOADING,

        UNINSTALLATION_FAILED,

        SOFT_UNINSTALLATION_FAILED
    }

    public static class ValidationResult {

        public enum Validity {

            VALID,

            INVALID_PATH,

            INVALID_FILE_NAME,

            FILE_NOT_READABLE,

            UNREADABLE_ZIP_FILE,

            IO_ERROR_FILE,

            MISSING_MANIFEST,

            INVALID_MANIFEST,

            INVALID_LIB,
        }

        private final Validity validity;
        private final Exception exception;
        private final ZapAddOnXmlFile manifest;

        private ValidationResult(Validity validity) {
            this(validity, null);
        }

        private ValidationResult(ZapAddOnXmlFile manifest) {
            this(Validity.VALID, null, manifest);
        }

        private ValidationResult(Validity validity, Exception exception) {
            this(validity, exception, null);
        }

        private ValidationResult(Validity validity, Exception exception, ZapAddOnXmlFile manifest) {
            this.validity = validity;
            this.exception = exception;
            this.manifest = manifest;
        }

        public Validity getValidity() {
            return validity;
        }

        public Exception getException() {
            return exception;
        }

        public ZapAddOnXmlFile getManifest() {
            return manifest;
        }
    }

    public static final String FILE_EXTENSION = ".zap";

    private String id;
    private String name;
    private String description = "";
    private String author = "";

    private Version version;

    private Version semVer;

    private Status status;
    private String changes = "";
    private File file = null;
    private URL url = null;
    private URL info = null;
    private URL repo;
    private long size = 0;
    private boolean hasZapAddOnEntry = false;

    private boolean manifestRead;

    private String notBeforeVersion = null;
    private String notFromVersion = null;
    private String hash = null;
    private String releaseDate;

    private InstallationStatus installationStatus = InstallationStatus.NOT_INSTALLED;

    private List<String> extensions = Collections.emptyList();
    private List<ExtensionWithDeps> extensionsWithDeps = Collections.emptyList();

    private List<Extension> loadedExtensions;

    private List<String> ascanrules = Collections.emptyList();
    private List<AbstractPlugin> loadedAscanrules = Collections.emptyList();
    private boolean loadedAscanRulesSet;
    private List<String> pscanrules = Collections.emptyList();
    private List<String> files = Collections.emptyList();
    private List<Lib> libs = Collections.emptyList();

    private AddOnClassnames addOnClassnames = AddOnClassnames.ALL_ALLOWED;

    private ClassLoader classLoader;

    private Dependencies dependencies;

    private BundleData bundleData = BundleData.EMPTY_BUNDLE;

    private ResourceBundle resourceBundle;

    private HelpSetData helpSetData = HelpSetData.EMPTY_HELP_SET;

    private boolean mandatory;

    private static final Logger LOGGER = LogManager.getLogger(AddOn.class);

    public static boolean isAddOnFileName(String fileName) {
        if (fileName == null) {
            return false;
        }
        return fileName.toLowerCase(Locale.ROOT).endsWith(FILE_EXTENSION);
    }

    public static boolean isAddOn(Path file) {
        return isValidAddOn(file).getValidity() == ValidationResult.Validity.VALID;
    }

    public static ValidationResult isValidAddOn(Path file) {
        if (file == null || file.getNameCount() == 0) {
            return new ValidationResult(ValidationResult.Validity.INVALID_PATH);
        }

        if (!isAddOnFileName(file.getFileName().toString())) {
            return new ValidationResult(ValidationResult.Validity.INVALID_FILE_NAME);
        }

        if (!Files.isRegularFile(file) || !Files.isReadable(file)) {
            return new ValidationResult(ValidationResult.Validity.FILE_NOT_READABLE);
        }

        try (ZipFile zip = new ZipFile(file.toFile())) {
            ZipEntry manifestEntry = zip.getEntry(MANIFEST_FILE_NAME);
            if (manifestEntry == null) {
                return new ValidationResult(ValidationResult.Validity.MISSING_MANIFEST);
            }

            try (InputStream zis = zip.getInputStream(manifestEntry)) {
                ZapAddOnXmlFile manifest;
                try {
                    manifest = new ZapAddOnXmlFile(zis);
                } catch (IOException e) {
                    return new ValidationResult(ValidationResult.Validity.INVALID_MANIFEST, e);
                }

                if (hasInvalidLibs(file, manifest, zip)) {
                    return new ValidationResult(ValidationResult.Validity.INVALID_LIB);
                }
                return new ValidationResult(manifest);
            }
        } catch (ZipException e) {
            return new ValidationResult(ValidationResult.Validity.UNREADABLE_ZIP_FILE, e);
        } catch (Exception e) {
            return new ValidationResult(ValidationResult.Validity.IO_ERROR_FILE, e);
        }
    }

    private static boolean hasInvalidLibs(Path file, ZapAddOnXmlFile manifest, ZipFile zip) {
        return manifest.getLibs().stream()
                .anyMatch(
                        e -> {
                            ZipEntry libEntry = zip.getEntry(e);
                            if (libEntry == null) {
                                LOGGER.warn("The add-on {} does not have the lib: {}", file, e);
                                return true;
                            }
                            if (libEntry.isDirectory()) {
                                LOGGER.warn("The add-on {} does not have a file lib: {}", file, e);
                                return true;
                            }
                            return false;
                        });
    }

    public static Optional<AddOn> createAddOn(Path file) {
        try {
            return Optional.of(new AddOn(file));
        } catch (AddOn.InvalidAddOnException e) {
            String logMessage = "Invalid add-on: " + file.toString() + ".";
            if (LOGGER.isDebugEnabled() || Constant.isDevMode()) {
                LOGGER.warn(logMessage, e);
            } else {
                LOGGER.warn("{} {}", logMessage, e.getMessage());
            }
        } catch (Exception e) {
            LOGGER.error("Failed to create an add-on from: {}", file, e);
        }
        return Optional.empty();
    }

    public AddOn(Path file) throws IOException {
        ValidationResult result = isValidAddOn(file);
        if (result.getValidity() != ValidationResult.Validity.VALID) {
            throw new InvalidAddOnException(result);
        }
        this.id = extractAddOnId(file.getFileName().toString());
        this.file = file.toFile();
        this.size = Files.size(file);
        readZapAddOnXmlFile(result.getManifest());
    }

    private static String extractAddOnId(String fileName) {
        return fileName.substring(0, fileName.lastIndexOf('.')).split("-")[0];
    }

    private void loadManifestFile() throws IOException {
        manifestRead = true;
        if (file.exists()) {

            try (ZipFile zip = new ZipFile(file)) {
                ZipEntry zapAddOnEntry = zip.getEntry(MANIFEST_FILE_NAME);
                if (zapAddOnEntry == null) {
                    throw new IOException(
                            "Add-on does not have the " + MANIFEST_FILE_NAME + " file.");
                }

                try (InputStream zis = zip.getInputStream(zapAddOnEntry)) {
                    ZapAddOnXmlFile zapAddOnXml = new ZapAddOnXmlFile(zis);
                    readZapAddOnXmlFile(zapAddOnXml);
                }
            }
        }
    }

    private void readZapAddOnXmlFile(ZapAddOnXmlFile zapAddOnXml) {
        this.name = zapAddOnXml.getName();
        this.version = zapAddOnXml.getVersion();
        this.semVer = zapAddOnXml.getSemVer();
        this.status = AddOn.Status.valueOf(zapAddOnXml.getStatus());
        this.description = zapAddOnXml.getDescription();
        this.changes = zapAddOnXml.getChanges();
        this.author = zapAddOnXml.getAuthor();
        this.notBeforeVersion = zapAddOnXml.getNotBeforeVersion();
        this.notFromVersion = zapAddOnXml.getNotFromVersion();
        this.dependencies = zapAddOnXml.getDependencies();
        this.info = createUrl(zapAddOnXml.getUrl());
        this.repo = createUrl(zapAddOnXml.getRepo());

        this.ascanrules = zapAddOnXml.getAscanrules();
        this.extensions = zapAddOnXml.getExtensions();
        this.extensionsWithDeps = zapAddOnXml.getExtensionsWithDeps();
        this.files = zapAddOnXml.getFiles();
        this.libs = createLibs(zapAddOnXml.getLibs());
        this.pscanrules = zapAddOnXml.getPscanrules();

        this.addOnClassnames = zapAddOnXml.getAddOnClassnames();

        String bundleBaseName = zapAddOnXml.getBundleBaseName();
        if (!bundleBaseName.isEmpty()) {
            bundleData = new BundleData(bundleBaseName, zapAddOnXml.getBundlePrefix());
        }

        String helpSetBaseName = zapAddOnXml.getHelpSetBaseName();
        if (!helpSetBaseName.isEmpty()) {
            this.helpSetData =
                    new HelpSetData(helpSetBaseName, zapAddOnXml.getHelpSetLocaleToken());
        }

        hasZapAddOnEntry = true;
    }

    public AddOn(String id, File baseDir, SubnodeConfiguration xmlData)
            throws MalformedURLException, IOException {
        this.id = id;
        ZapVersionsAddOnEntry addOnData = new ZapVersionsAddOnEntry(xmlData);
        this.name = addOnData.getName();
        this.description = addOnData.getDescription();
        this.author = addOnData.getAuthor();
        this.dependencies = addOnData.getDependencies();
        this.extensionsWithDeps = addOnData.getExtensionsWithDeps();
        this.version = addOnData.getVersion();
        this.semVer = addOnData.getSemVer();
        this.status = AddOn.Status.valueOf(addOnData.getStatus());
        this.changes = addOnData.getChanges();
        try {
            this.url = new URI(addOnData.getUrl()).toURL();
        } catch (URISyntaxException e) {
            throw new MalformedURLException(e.getMessage());
        }
        this.file = new File(baseDir, addOnData.getFile());
        this.size = addOnData.getSize();
        this.notBeforeVersion = addOnData.getNotBeforeVersion();
        this.notFromVersion = addOnData.getNotFromVersion();
        this.info = createUrl(addOnData.getInfo());
        this.repo = createUrl(addOnData.getRepo());
        this.releaseDate = addOnData.getDate();
        this.hash = addOnData.getHash();

        loadManifestFile();
    }

    private URL createUrl(String url) {
        if (url != null && !url.isEmpty()) {
            try {
                return new URI(url).toURL();
            } catch (Exception e) {
                LOGGER.warn("Invalid URL for add-on \"{}\": {}", id, url, e);
            }
        }
        return null;
    }

    private static List<Lib> createLibs(List<String> libPaths) {
        if (libPaths.isEmpty()) {
            return Collections.emptyList();
        }
        return libPaths.stream().map(Lib::new).collect(Collectors.toList());
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    @Deprecated
    public int getFileVersion() {
        return getVersion().getMajorVersion();
    }

    public Version getVersion() {
        return version;
    }

    Version getSemVer() {
        return semVer;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getChanges() {
        return changes;
    }

    public void setChanges(String changes) {
        this.changes = changes;
    }

    public String getNormalisedFileName() {
        return getId() + "-" + getVersion() + FILE_EXTENSION;
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    public URL getUrl() {
        return url;
    }

    public void setUrl(URL url) {
        this.url = url;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public ClassLoader getClassLoader() {
        return classLoader;
    }

    public void setClassLoader(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    public void setInstallationStatus(InstallationStatus installationStatus) {
        if (installationStatus == null) {
            throw new IllegalArgumentException("Parameter installationStatus must not be null.");
        }

        this.installationStatus = installationStatus;
    }

    public InstallationStatus getInstallationStatus() {
        return installationStatus;
    }

    public boolean hasZapAddOnEntry() {
        if (!hasZapAddOnEntry) {
            if (!manifestRead) {

                try {
                    this.loadManifestFile();
                } catch (IOException e) {
                    LOGGER.debug(
                            "Failed to read the {} file of {}:", AddOn.MANIFEST_FILE_NAME, id, e);
                }
            }
        }
        return hasZapAddOnEntry;
    }

    public AddOnClassnames getAddOnClassnames() {
        return addOnClassnames;
    }

    public List<String> getExtensions() {
        return extensions;
    }

    public List<String> getExtensionsWithDeps() {
        if (extensionsWithDeps.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> extensionClassnames = new ArrayList<>(extensionsWithDeps.size());
        for (ExtensionWithDeps extension : extensionsWithDeps) {
            extensionClassnames.add(extension.getClassname());
        }
        return extensionClassnames;
    }

    public AddOnClassnames getExtensionAddOnClassnames(String classname) {
        if (extensionsWithDeps.isEmpty() || classname == null || classname.isEmpty()) {
            return AddOnClassnames.ALL_ALLOWED;
        }

        for (ExtensionWithDeps extension : extensionsWithDeps) {
            if (classname.equals(extension.getClassname())) {
                return extension.getAddOnClassnames();
            }
        }
        return AddOnClassnames.ALL_ALLOWED;
    }

    public boolean hasExtensionsWithDeps() {
        return !extensionsWithDeps.isEmpty();
    }

    public List<Extension> getLoadedExtensionsWithDeps() {
        List<String> classnames = getExtensionsWithDeps();
        ArrayList<Extension> loadedExtensions = new ArrayList<>(extensionsWithDeps.size());
        for (Extension extension : getLoadedExtensions()) {
            if (classnames.contains(extension.getClass().getCanonicalName())) {
                loadedExtensions.add(extension);
            }
        }
        loadedExtensions.trimToSize();
        return loadedExtensions;
    }

    public List<Extension> getLoadedExtensions() {
        if (loadedExtensions == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(loadedExtensions);
    }

    public void addLoadedExtension(Extension extension) {
        if (extension == null) {
            throw new IllegalArgumentException("Parameter extension must not be null.");
        }

        if (loadedExtensions == null) {
            loadedExtensions = new ArrayList<>(1);
        }

        if (!loadedExtensions.contains(extension)) {
            loadedExtensions.add(extension);
            extension.setAddOn(this);
        }
    }

    public void removeLoadedExtension(Extension extension) {
        if (extension == null) {
            throw new IllegalArgumentException("Parameter extension must not be null.");
        }

        if (loadedExtensions != null && loadedExtensions.contains(extension)) {
            loadedExtensions.remove(extension);
            extension.setAddOn(null);
        }
    }

    public List<String> getAscanrules() {
        return ascanrules;
    }

    public List<AbstractPlugin> getLoadedAscanrules() {
        return loadedAscanrules;
    }

    void setLoadedAscanrules(List<AbstractPlugin> ascanrules) {
        if (ascanrules == null) {
            throw new IllegalArgumentException("Parameter ascanrules must not be null.");
        }

        if (ascanrules.isEmpty()) {
            loadedAscanrules = Collections.emptyList();
            return;
        }

        for (AbstractPlugin ascanrule : ascanrules) {
            ascanrule.setStatus(getStatus());
        }
        loadedAscanrules = Collections.unmodifiableList(new ArrayList<>(ascanrules));
    }

    boolean isLoadedAscanrulesSet() {
        return loadedAscanRulesSet;
    }

    void setLoadedAscanrulesSet(boolean ascanrulesSet) {
        loadedAscanRulesSet = ascanrulesSet;
    }

    public List<String> getPscanrules() {
        return pscanrules;
    }

    @Deprecated(since = "2.15.0", forRemoval = true)
    public List<PluginPassiveScanner> getLoadedPscanrules() {
        return List.of();
    }

    public List<String> getFiles() {
        return files;
    }

    List<Lib> getLibs() {
        return libs;
    }

    private boolean hasMissingLibs() {
        return libs.stream().anyMatch(lib -> lib.getFileSystemUrl() == null);
    }

    public boolean isSameAddOn(AddOn addOn) {
        return this.getId().equals(addOn.getId());
    }

    public boolean isUpdateTo(AddOn addOn) throws IllegalArgumentException {
        if (!this.isSameAddOn(addOn)) {
            throw new IllegalArgumentException(
                    "Different addons: " + this.getId() + " != " + addOn.getId());
        }
        int result = this.getVersion().compareTo(addOn.getVersion());
        if (result != 0) {
            return result > 0;
        }

        result = this.getStatus().compareTo(addOn.getStatus());
        if (result != 0) {
            return result > 0;
        }

        if (getFile() == null) {
            return false;
        }
        if (addOn.getFile() == null) {
            return true;
        }
        return getFile().lastModified() > addOn.getFile().lastModified();
    }

    public boolean canLoadInCurrentVersion() {
        return canLoadInVersion(Constant.PROGRAM_VERSION);
    }

    public boolean canRunInCurrentJavaVersion() {
        return canRunInJavaVersion(SystemUtils.JAVA_VERSION);
    }

    public boolean canRunInJavaVersion(String javaVersion) {
        if (dependencies == null) {
            return true;
        }

        String requiredVersion = dependencies.getJavaVersion();
        if (requiredVersion == null) {
            return true;
        }

        if (javaVersion == null) {
            return false;
        }

        return getJavaVersion(javaVersion) >= getJavaVersion(requiredVersion);
    }

    public AddOnRunRequirements calculateRunRequirements(Collection<AddOn> availableAddOns) {
        return calculateRunRequirements(availableAddOns, true);
    }

    public AddOnRunRequirements calculateInstallRequirements(Collection<AddOn> availableAddOns) {
        return calculateRunRequirements(availableAddOns, false);
    }

    private AddOnRunRequirements calculateRunRequirements(
            Collection<AddOn> availableAddOns, boolean checkLibs) {
        AddOnRunRequirements requirements = new AddOnRunRequirements(this);
        calculateRunRequirementsImpl(availableAddOns, requirements, null, this, checkLibs);
        if (requirements.isRunnable()) {
            checkExtensionsWithDeps(availableAddOns, requirements, this, checkLibs);
        }
        return requirements;
    }

    private static void calculateRunRequirementsImpl(
            Collection<AddOn> availableAddOns,
            BaseRunRequirements requirements,
            AddOn parent,
            AddOn addOn,
            boolean checkLibs) {
        if (checkLibs && addOn.hasMissingLibs()) {
            requirements.setMissingLibsIssue(addOn);
            return;
        }

        AddOn installedVersion = getAddOn(availableAddOns, addOn.getId());
        if (installedVersion != null && !addOn.equals(installedVersion)) {
            requirements.setIssue(
                    BaseRunRequirements.DependencyIssue.OLDER_VERSION, installedVersion);
            LOGGER.debug(
                    "Add-on {} not runnable, old version still installed: {}",
                    addOn,
                    installedVersion);
            return;
        }

        if (!requirements.addDependency(parent, addOn)) {
            LOGGER.warn("Cyclic dependency detected with: {}", requirements.getDependencies());
            requirements.setIssue(
                    BaseRunRequirements.DependencyIssue.CYCLIC, requirements.getDependencies());
            return;
        }

        if (addOn.dependencies == null) {
            return;
        }

        if (!addOn.canRunInCurrentJavaVersion()) {
            requirements.setMinimumJavaVersionIssue(addOn, addOn.dependencies.getJavaVersion());
        }

        for (AddOnDep dependency : addOn.dependencies.getAddOns()) {
            String addOnId = dependency.getId();
            if (addOnId != null) {
                AddOn addOnDep = getAddOn(availableAddOns, addOnId);
                if (addOnDep == null) {
                    requirements.setIssue(BaseRunRequirements.DependencyIssue.MISSING, addOnId);
                    return;
                }

                if (!dependency.getVersion().isEmpty()) {
                    if (!versionMatches(addOnDep, dependency)) {
                        requirements.setIssue(
                                BaseRunRequirements.DependencyIssue.VERSION,
                                addOnDep,
                                dependency.getVersion());
                        return;
                    }
                }

                calculateRunRequirementsImpl(
                        availableAddOns, requirements, addOn, addOnDep, checkLibs);
                if (requirements.hasDependencyIssue()) {
                    return;
                }
            }
        }
    }

    private static void checkExtensionsWithDeps(
            Collection<AddOn> availableAddOns,
            AddOnRunRequirements requirements,
            AddOn addOn,
            boolean checkLibs) {
        if (addOn.extensionsWithDeps.isEmpty()) {
            return;
        }

        for (ExtensionWithDeps extension : addOn.extensionsWithDeps) {
            calculateExtensionRunRequirements(
                    extension, availableAddOns, requirements, addOn, checkLibs);
        }
    }

    private static void calculateExtensionRunRequirements(
            ExtensionWithDeps extension,
            Collection<AddOn> availableAddOns,
            AddOnRunRequirements requirements,
            AddOn addOn,
            boolean checkLibs) {
        ExtensionRunRequirements extensionRequirements =
                new ExtensionRunRequirements(addOn, extension.getClassname());
        requirements.addExtensionRequirements(extensionRequirements);
        for (AddOnDep dependency : extension.getDependencies()) {
            String addOnId = dependency.getId();
            if (addOnId == null) {
                continue;
            }

            AddOn addOnDep = getAddOn(availableAddOns, addOnId);
            if (addOnDep == null) {
                if (addOn.hasOnlyOneExtensionWithDependencies()) {
                    requirements.setIssue(BaseRunRequirements.DependencyIssue.MISSING, addOnId);
                    return;
                }
                extensionRequirements.setIssue(
                        BaseRunRequirements.DependencyIssue.MISSING, addOnId);
                continue;
            }

            if (!dependency.getVersion().isEmpty()) {
                if (!versionMatches(addOnDep, dependency)) {
                    if (addOn.hasOnlyOneExtensionWithDependencies()) {
                        requirements.setIssue(
                                BaseRunRequirements.DependencyIssue.VERSION,
                                addOnDep,
                                dependency.getVersion());
                        return;
                    }
                    extensionRequirements.setIssue(
                            BaseRunRequirements.DependencyIssue.VERSION,
                            addOnDep,
                            dependency.getVersion());
                    continue;
                }
            }

            calculateRunRequirementsImpl(
                    availableAddOns, extensionRequirements, addOn, addOnDep, checkLibs);
        }
    }

    private boolean hasOnlyOneExtensionWithDependencies() {
        if (extensionsWithDeps.size() != 1) {
            return false;
        }
        if (extensions.isEmpty()
                && files.isEmpty()
                && pscanrules.isEmpty()
                && ascanrules.isEmpty()) {
            return true;
        }
        return false;
    }

    public AddOnRunRequirements calculateExtensionRunRequirements(
            Extension extension, Collection<AddOn> availableAddOns) {
        return calculateExtensionRunRequirementsImpl(
                extension.getClass().getCanonicalName(), availableAddOns, true);
    }

    public AddOnRunRequirements calculateExtensionInstallRequirements(
            Extension extension, Collection<AddOn> availableAddOns) {
        return calculateExtensionRunRequirementsImpl(
                extension.getClass().getCanonicalName(), availableAddOns, false);
    }

    public AddOnRunRequirements calculateExtensionRunRequirements(
            String classname, Collection<AddOn> availableAddOns) {
        return calculateExtensionRunRequirementsImpl(classname, availableAddOns, true);
    }

    public AddOnRunRequirements calculateExtensionInstallRequirements(
            String classname, Collection<AddOn> availableAddOns) {
        return calculateExtensionRunRequirementsImpl(classname, availableAddOns, false);
    }

    private AddOnRunRequirements calculateExtensionRunRequirementsImpl(
            String classname, Collection<AddOn> availableAddOns, boolean checkLibs) {
        AddOnRunRequirements requirements = new AddOnRunRequirements(this);
        for (ExtensionWithDeps extensionWithDeps : extensionsWithDeps) {
            if (extensionWithDeps.getClassname().equals(classname)) {
                calculateExtensionRunRequirements(
                        extensionWithDeps, availableAddOns, requirements, this, checkLibs);
                break;
            }
        }
        return requirements;
    }

    public boolean dependsOn(Extension extension, AddOn addOn) {
        String classname = extension.getClass().getCanonicalName();

        for (ExtensionWithDeps extensionWithDeps : extensionsWithDeps) {
            if (extensionWithDeps.getClassname().equals(classname)) {
                return dependsOn(extensionWithDeps.getDependencies(), addOn);
            }
        }
        return false;
    }

    private static boolean dependsOn(List<AddOnDep> dependencies, AddOn addOn) {
        for (AddOnDep dependency : dependencies) {
            if (dependency.getId().equals(addOn.id)) {
                if (!dependency.getVersion().isEmpty()) {
                    return versionMatches(addOn, dependency);
                }
                return true;
            }
        }
        return false;
    }

    private static boolean versionMatches(AddOn addOn, AddOnDep dependency) {
        if (addOn.version.matches(dependency.getVersion())) {
            return true;
        }

        if (addOn.semVer != null && addOn.semVer.matches(dependency.getVersion())) {
            return true;
        }

        return false;
    }

    public boolean isExtensionLoaded(String classname) {
        for (Extension extension : getLoadedExtensions()) {
            if (classname.equals(extension.getClass().getCanonicalName())) {
                return true;
            }
        }
        return false;
    }

    public String getMinimumJavaVersion() {
        if (dependencies == null) {
            return "";
        }
        return dependencies.getJavaVersion();
    }

    private static AddOn getAddOn(Collection<AddOn> addOns, String id) {
        for (AddOn addOn : addOns) {
            if (addOn.getId().equals(id)) {
                return addOn;
            }
        }
        return null;
    }

    public boolean canLoadInVersion(String zapVersion) {

        if (this.notBeforeVersion == null || this.notBeforeVersion.isEmpty()) {
            return false;
        }

        ZapReleaseComparitor zrc = new ZapReleaseComparitor();
        ZapRelease zr = new ZapRelease(zapVersion);
        ZapRelease notBeforeRelease = new ZapRelease(this.notBeforeVersion);
        if (zrc.compare(zr, notBeforeRelease) < 0) {
            return false;
        }

        if (zrc.compare(notBeforeRelease, v2_4) < 0) {

            return false;
        }
        if (this.notFromVersion != null && this.notFromVersion.length() > 0) {
            ZapRelease notFromRelease = new ZapRelease(this.notFromVersion);
            return (zrc.compare(zr, notFromRelease) < 0);
        }
        return true;
    }

    public void setNotBeforeVersion(String notBeforeVersion) {
        this.notBeforeVersion = notBeforeVersion;
    }

    public void setNotFromVersion(String notFromVersion) {
        this.notFromVersion = notFromVersion;
    }

    public String getNotBeforeVersion() {
        return notBeforeVersion;
    }

    public String getNotFromVersion() {
        return notFromVersion;
    }

    public URL getInfo() {
        return info;
    }

    public void setInfo(URL info) {
        this.info = info;
    }

    public URL getRepo() {
        return repo;
    }

    public String getHash() {
        return hash;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public BundleData getBundleData() {
        return bundleData;
    }

    public ResourceBundle getResourceBundle() {
        return resourceBundle;
    }

    public void setResourceBundle(ResourceBundle resourceBundle) {
        this.resourceBundle = resourceBundle;
    }

    public HelpSetData getHelpSetData() {
        return helpSetData;
    }

    public void setMandatory(boolean mandatory) {
        this.mandatory = mandatory;
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public List<String> getIdsAddOnDependencies() {
        if (dependencies == null) {
            return Collections.emptyList();
        }

        List<String> ids = new ArrayList<>(dependencies.getAddOns().size());
        for (AddOnDep dep : dependencies.getAddOns()) {
            ids.add(dep.getId());
        }
        return ids;
    }

    public boolean dependsOn(AddOn addOn) {
        if (dependencies == null || dependencies.getAddOns().isEmpty()) {
            return false;
        }

        return dependsOn(dependencies.getAddOns(), addOn);
    }

    public boolean dependsOn(Collection<AddOn> addOns) {
        if (dependencies == null || dependencies.getAddOns().isEmpty()) {
            return false;
        }

        for (AddOn addOn : addOns) {
            if (dependsOn(addOn)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder strBuilder = new StringBuilder();
        strBuilder.append("[id=").append(id);
        strBuilder.append(", version=").append(version);
        strBuilder.append(']');

        return strBuilder.toString();
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((id == null) ? 0 : id.hashCode());
        result = prime * result + version.hashCode();
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        AddOn other = (AddOn) obj;
        if (id == null) {
            if (other.id != null) {
                return false;
            }
        } else if (!id.equals(other.id)) {
            return false;
        }
        return version.equals(other.version);
    }

    static class Lib {
        private final String jarPath;
        private final String name;
        private URL fileSystemUrl;

        Lib(String path) {
            jarPath = path;
            name = extractName(path);
        }

        String getJarPath() {
            return jarPath;
        }

        String getName() {
            return name;
        }

        URL getFileSystemUrl() {
            return fileSystemUrl;
        }

        void setFileSystemUrl(URL fileSystemUrl) {
            this.fileSystemUrl = fileSystemUrl;
        }

        private static String extractName(String path) {
            int idx = path.lastIndexOf('/');
            if (idx == -1) {
                return path;
            }
            return path.substring(idx + 1);
        }

        @Override
        public int hashCode() {
            return Objects.hash(jarPath);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if (getClass() != obj.getClass()) {
                return false;
            }
            return Objects.equals(jarPath, ((Lib) obj).jarPath);
        }
    }

    public abstract static class BaseRunRequirements {

        public enum DependencyIssue {

            CYCLIC,

            OLDER_VERSION,

            MISSING,

            @Deprecated
            PACKAGE_VERSION_NOT_BEFORE,

            @Deprecated
            PACKAGE_VERSION_NOT_FROM,

            VERSION
        }

        private final AddOn addOn;
        private final DirectedGraph<AddOn, DefaultEdge> dependencyTree;
        private Set<AddOn> dependencies;

        private DependencyIssue depIssue;
        private List<Object> issueDetails;

        private String minimumJavaVersion;
        private AddOn addOnMinimumJavaVersion;
        private AddOn addOnMissingLibs;

        private boolean runnable;

        private BaseRunRequirements(AddOn addOn) {
            this.addOn = addOn;
            dependencyTree = new DefaultDirectedGraph<>(DefaultEdge.class);
            dependencyTree.addVertex(addOn);
            runnable = true;
            issueDetails = Collections.emptyList();
        }

        public AddOn getAddOn() {
            return addOn;
        }

        public boolean hasDependencyIssue() {
            return (depIssue != null);
        }

        public DependencyIssue getDependencyIssue() {
            return depIssue;
        }

        public List<Object> getDependencyIssueDetails() {
            return issueDetails;
        }

        public boolean isRunnable() {
            return runnable;
        }

        protected void setRunnable(boolean runnable) {
            this.runnable = runnable;
        }

        public Set<AddOn> getDependencies() {
            if (dependencies == null) {
                dependencies = new HashSet<>();
                for (TopologicalOrderIterator<AddOn, DefaultEdge> it =
                                new TopologicalOrderIterator<>(dependencyTree);
                        it.hasNext(); ) {
                    dependencies.add(it.next());
                }
                dependencies.remove(addOn);
            }
            return Collections.unmodifiableSet(dependencies);
        }

        protected void setIssue(DependencyIssue issue, Object... details) {
            runnable = false;
            this.depIssue = issue;
            if (details != null) {
                issueDetails = Arrays.asList(details);
            } else {
                issueDetails = Collections.emptyList();
            }
        }

        protected boolean addDependency(AddOn parent, AddOn addOn) {
            if (parent == null) {
                return true;
            }

            dependencyTree.addVertex(parent);
            dependencyTree.addVertex(addOn);

            dependencyTree.addEdge(parent, addOn);

            CycleDetector<AddOn, DefaultEdge> cycleDetector = new CycleDetector<>(dependencyTree);
            boolean cycle = cycleDetector.detectCycles();
            if (cycle) {
                dependencies = cycleDetector.findCycles();

                return false;
            }
            return true;
        }

        public boolean isNewerJavaVersionRequired() {
            return (minimumJavaVersion != null);
        }

        public String getMinimumJavaVersion() {
            return minimumJavaVersion;
        }

        public AddOn getAddOnMinimumJavaVersion() {
            return addOnMinimumJavaVersion;
        }

        protected void setMinimumJavaVersionIssue(AddOn srcAddOn, String requiredVersion) {
            setRunnable(false);

            if (minimumJavaVersion == null) {
                setMinimumJavaVersion(srcAddOn, requiredVersion);
            } else if (getJavaVersion(requiredVersion) > getJavaVersion(minimumJavaVersion)) {
                setMinimumJavaVersion(srcAddOn, requiredVersion);
            }
        }

        private void setMinimumJavaVersion(AddOn srcAddOn, String requiredVersion) {
            addOnMinimumJavaVersion = srcAddOn;
            minimumJavaVersion = requiredVersion;
        }

        public boolean hasMissingLibs() {
            return addOnMissingLibs != null;
        }

        public AddOn getAddOnMissingLibs() {
            return addOnMissingLibs;
        }

        protected void setMissingLibsIssue(AddOn srcAddOn) {
            setRunnable(false);
            addOnMissingLibs = srcAddOn;
        }
    }

    public static class AddOnRunRequirements extends BaseRunRequirements {

        private List<ExtensionRunRequirements> addExtensionsRequirements;

        private AddOnRunRequirements(AddOn addOn) {
            super(addOn);
        }

        public List<ExtensionRunRequirements> getExtensionRequirements() {
            if (addExtensionsRequirements == null) {
                addExtensionsRequirements = Collections.emptyList();
            }
            return addExtensionsRequirements;
        }

        public boolean hasExtensionsWithRunningIssues() {
            for (ExtensionRunRequirements reqs : getExtensionRequirements()) {
                if (!reqs.isRunnable()) {
                    return true;
                }
            }
            return false;
        }

        protected void addExtensionRequirements(ExtensionRunRequirements extension) {
            if (addExtensionsRequirements == null) {
                addExtensionsRequirements = new ArrayList<>(5);
            }
            addExtensionsRequirements.add(extension);
        }
    }

    public static class ExtensionRunRequirements extends BaseRunRequirements {

        private final String classname;

        private ExtensionRunRequirements(AddOn addOn, String classname) {
            super(addOn);
            this.classname = classname;
        }

        public String getClassname() {
            return classname;
        }
    }

    public static final class BundleData {

        private static final BundleData EMPTY_BUNDLE = new BundleData();

        private final String baseName;
        private final String prefix;

        private BundleData() {
            this("", "");
        }

        private BundleData(String baseName, String prefix) {
            this.baseName = baseName;
            this.prefix = prefix;
        }

        public boolean isEmpty() {
            return this == EMPTY_BUNDLE;
        }

        public String getBaseName() {
            return baseName;
        }

        public String getPrefix() {
            return prefix;
        }
    }

    public static final class HelpSetData {

        private static final HelpSetData EMPTY_HELP_SET = new HelpSetData();

        private final String baseName;
        private final String localeToken;

        private HelpSetData() {
            this("", "");
        }

        private HelpSetData(String baseName, String localeToken) {
            this.baseName = baseName;
            this.localeToken = localeToken;
        }

        public boolean isEmpty() {
            return this == EMPTY_HELP_SET;
        }

        public String getBaseName() {
            return baseName;
        }

        public String getLocaleToken() {
            return localeToken;
        }
    }

    @SuppressWarnings("serial")
    public static class InvalidAddOnException extends IOException {

        private static final long serialVersionUID = 1L;

        private final ValidationResult validationResult;

        private InvalidAddOnException(ValidationResult validationResult) {
            super(getRootCauseMessage(validationResult), validationResult.getException());
            this.validationResult = validationResult;
        }

        public ValidationResult getValidationResult() {
            return validationResult;
        }
    }

    private static String getRootCauseMessage(ValidationResult validationResult) {
        Exception exception = validationResult.getException();
        if (exception == null) {
            return validationResult.getValidity().toString();
        }
        Throwable root = ExceptionUtils.getRootCause(exception);
        return root == null ? exception.getLocalizedMessage() : root.getLocalizedMessage();
    }

    private static int getJavaVersion(String javaVersion) {
        return toVersionInt(toJavaVersionIntArray(javaVersion, 2));
    }

    private static int[] toJavaVersionIntArray(String version, int limit) {
        if (version == null) {
            return ArrayUtils.EMPTY_INT_ARRAY;
        }
        String[] strings = StringUtils.split(version, "._- ");
        int[] ints = new int[Math.min(limit, strings.length)];
        int j = 0;
        for (int i = 0; i < strings.length && j < limit; i++) {
            String s = strings[i];
            if (s.length() > 0) {
                try {
                    ints[j] = Integer.parseInt(s);
                    j++;
                } catch (Exception e) {
                }
            }
        }
        if (ints.length > j) {
            int[] newInts = new int[j];
            System.arraycopy(ints, 0, newInts, 0, j);
            ints = newInts;
        }
        return ints;
    }

    private static int toVersionInt(int[] javaVersions) {
        if (javaVersions == null) {
            return 0;
        }
        int intVersion = 0;
        int len = javaVersions.length;
        if (len >= 1) {
            intVersion = javaVersions[0] * 100;
        }
        if (len >= 2) {
            intVersion += javaVersions[1] * 10;
        }
        if (len >= 3) {
            intVersion += javaVersions[2];
        }
        return intVersion;
    }

    public String getSbom() {
        if (file != null && file.exists()) {

            try (ZipFile zip = new ZipFile(file)) {
                ZipEntry zapAddOnEntry = zip.getEntry(BOM_FILE_NAME);
                if (zapAddOnEntry == null) {
                    return null;
                }

                try (InputStream zis = zip.getInputStream(zapAddOnEntry)) {
                    return IOUtils.toString(zis, StandardCharsets.UTF_8);
                }
            } catch (Exception e) {

            }
        }
        return null;
    }
}
