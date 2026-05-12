package org.zaproxy.zap.control;

import java.awt.EventQueue;
import java.io.File;
import java.io.FileFilter;
import java.io.FilenameFilter;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import org.apache.commons.collections.iterators.EnumerationIterator;
import org.apache.commons.collections.iterators.IteratorChain;
import org.apache.commons.collections.iterators.IteratorEnumeration;
import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.FileConfiguration;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.core.scanner.AbstractPlugin;
import org.parosproxy.paros.extension.Extension;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.Version;
import org.zaproxy.zap.control.AddOn.AddOnRunRequirements;
import org.zaproxy.zap.control.AddOn.ExtensionRunRequirements;
import org.zaproxy.zap.extension.AddOnInstallationStatusListener;
import org.zaproxy.zap.extension.AddOnInstallationStatusListener.StatusUpdate.Status;
import org.zaproxy.zap.extension.pscan.PluginPassiveScanner;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

public class AddOnLoader extends URLClassLoader {

    public static final String ADDONS_BLOCK_LIST = "addons.block";

    private static final String ADDONS_RUNNABLE_BASE_KEY = "runnableAddOns";
    private static final String ADDONS_RUNNABLE_KEY = ADDONS_RUNNABLE_BASE_KEY + ".addon";
    private static final String ADDON_RUNNABLE_ID_KEY = "id";
    private static final String ADDON_RUNNABLE_VERSION_KEY = "version";
    private static final String ADDON_RUNNABLE_FULL_VERSION_KEY = "fullversion";
    private static final String ADDON_RUNNABLE_ALL_EXTENSIONS_KEY = "extensions.extension";

    static final AddOnUninstallationProgressCallback NULL_CALLBACK =
            NullUninstallationProgressCallBack.getSingleton();

    private static final Logger LOGGER = LogManager.getLogger(AddOnLoader.class);

    static {
        ClassLoader.registerAsParallelCapable();
    }

    private Lock installationLock = new ReentrantLock();
    private AddOnCollection aoc = null;
    private List<File> jars = new ArrayList<>();

    private List<String> blockList = new ArrayList<>();

    private Map<AddOn, List<String>> runnableAddOns;

    private List<String> idsAddOnsWithRunningIssuesSinceLastRun;

    private Map<String, AddOnClassLoader> addOnLoaders = new HashMap<>();

    private ZapXmlConfiguration addOnsStateConfig;

    private PostponedTasksRunner postponedTasks;

    public AddOnLoader(File[] dirs) {
        super(new URL[0], AddOnLoader.class.getClassLoader());

        addOnsStateConfig = new ZapXmlConfiguration();
        addOnsStateConfig.setRootElementName("addonsstate");
        File configFile = new File(Constant.getZapHome(), "add-ons-state.xml");
        addOnsStateConfig.setFile(configFile);
        if (!migrateOldAddOnsState(addOnsStateConfig) && configFile.exists()) {
            try {
                addOnsStateConfig.load();
            } catch (ConfigurationException e) {
                LOGGER.warn("Failed to read add-ons' state file:", e);
            }
        }

        this.loadBlockList();

        this.aoc = new AddOnCollection(dirs);
        postponedTasks = new PostponedTasksRunner(addOnsStateConfig, aoc);
        postponedTasks.run();
        loadAllAddOns();

        if (dirs != null) {
            for (File dir : dirs) {
                try {
                    this.addDirectory(dir);
                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }

        for (File jar : jars) {
            try {
                this.addURL(jar.toURI().toURL());
            } catch (MalformedURLException e) {
                LOGGER.error(e.getMessage(), e);
            }
        }

        for (Entry<String, AddOnClassLoader> entry : addOnLoaders.entrySet()) {
            AddOnInstaller.installMissingAddOnFiles(
                    entry.getValue(), getAddOnCollection().getAddOn(entry.getKey()));
        }
    }

    public List<String> getIdsAddOnsWithRunningIssuesSinceLastRun() {
        return Collections.unmodifiableList(idsAddOnsWithRunningIssuesSinceLastRun);
    }

    private void loadAllAddOns() {
        AddOnInstaller.deleteLegacyAddOnLibsDir(aoc.getAddOns());

        for (Iterator<AddOn> iterator = aoc.getAddOns().iterator(); iterator.hasNext(); ) {
            AddOn addOn = iterator.next();
            if (canLoadAddOn(addOn)) {
                AddOnInstaller.installMissingAddOnLibs(addOn);
            } else {
                iterator.remove();
            }
        }

        runnableAddOns = new HashMap<>();
        idsAddOnsWithRunningIssuesSinceLastRun = new ArrayList<>();
        Map<AddOn, AddOnRunState> oldRunnableAddOns = loadAddOnsRunState(addOnsStateConfig, aoc);
        List<AddOn> runAddons = new ArrayList<>();
        Set<AddOn> updatedAddOns = new HashSet<>();
        Set<AddOn> nonRunnableAddOns = new HashSet<>();
        for (Iterator<AddOn> iterator = aoc.getAddOns().iterator(); iterator.hasNext(); ) {
            AddOn addOn = iterator.next();
            AddOnRunRequirements reqs = calculateRunRequirements(addOn, aoc.getAddOns());
            if (reqs.isRunnable()) {
                AddOnRunState runState = oldRunnableAddOns.get(addOn);
                List<String> runnableExtensions;
                if (addOn.hasExtensionsWithDeps()) {
                    runnableExtensions = getRunnableExtensionsWithDeps(reqs);
                    List<String> oldRunnableExtensions =
                            runState != null ? runState.getExtensions() : Collections.emptyList();
                    if (!oldRunnableExtensions.isEmpty()) {
                        oldRunnableExtensions.removeAll(runnableExtensions);
                        if (!oldRunnableExtensions.isEmpty()) {
                            idsAddOnsWithRunningIssuesSinceLastRun.add(addOn.getId());
                        }
                    }
                } else {
                    runnableExtensions = Collections.emptyList();
                }

                runnableAddOns.put(addOn, runnableExtensions);
                runAddons.add(addOn);
                if (runState != null && runState.hasNewerVersion()) {
                    updatedAddOns.add(addOn);
                }
            } else {
                nonRunnableAddOns.add(addOn);
            }
        }

        nonRunnableAddOns.stream()
                .filter(oldRunnableAddOns::containsKey)
                .map(AddOn::getId)
                .forEach(idsAddOnsWithRunningIssuesSinceLastRun::add);

        saveAddOnsRunState(runnableAddOns);

        for (AddOn addOn : runAddons) {
            addOn.setInstallationStatus(AddOn.InstallationStatus.INSTALLED);
            AddOnClassLoader addOnClassLoader = createAndAddAddOnClassLoader(addOn);
            if (updatedAddOns.contains(addOn)) {
                AddOnInstaller.updateAddOnFiles(addOnClassLoader, addOn);
            }
            AddOnInstaller.installResourceBundle(addOnClassLoader, addOn);
        }
    }

    private static List<String> getRunnableExtensionsWithDeps(
            AddOnRunRequirements runRequirements) {
        List<String> runnableExtensions = new ArrayList<>();
        for (ExtensionRunRequirements extReqs : runRequirements.getExtensionRequirements()) {
            if (extReqs.isRunnable()) {
                runnableExtensions.add(extReqs.getClassname());
            }
        }
        return runnableExtensions;
    }

    private boolean canLoadAddOn(AddOn ao) {
        if (blockList.contains(ao.getId())) {
            LOGGER.debug(
                    "Can't load add-on {} it is on the block list (add-on uninstalled but the file couldn't be removed).",
                    ao.getName());
            return false;
        }

        if (!ao.canLoadInCurrentVersion()) {
            LOGGER.debug(
                    "Can't load add-on {} because of ZAP version constraints; Not before={} Not from={} Current Version={}",
                    ao.getName(),
                    ao.getNotBeforeVersion(),
                    ao.getNotFromVersion(),
                    Constant.PROGRAM_VERSION);

            return false;
        }
        return true;
    }

    private static AddOnRunRequirements calculateRunRequirements(
            AddOn ao, Collection<AddOn> availableAddOns) {
        AddOnRunRequirements reqs = ao.calculateRunRequirements(availableAddOns);
        if (!reqs.isRunnable()) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug(
                        "Can't run add-on {} because of missing requirements: {}",
                        ao.getId(),
                        AddOnRunIssuesUtils.getRunningIssues(reqs));
            }
        }
        return reqs;
    }

    private AddOnClassLoader createAndAddAddOnClassLoader(AddOn ao) {
        try {
            AddOnClassLoader addOnClassLoader = addOnLoaders.get(ao.getId());
            if (addOnClassLoader != null) {
                return addOnClassLoader;
            }

            List<String> idsAddOnDependencies = ao.getIdsAddOnDependencies();
            if (idsAddOnDependencies.isEmpty()) {
                addOnClassLoader =
                        new AddOnClassLoader(
                                ao.getFile().toURI().toURL(), this, ao.getAddOnClassnames());
                putAddOnClassLoader(ao, addOnClassLoader);
                return addOnClassLoader;
            }

            List<AddOnClassLoader> dependencies = new ArrayList<>(idsAddOnDependencies.size());
            for (String addOnId : idsAddOnDependencies) {
                addOnClassLoader = addOnLoaders.get(addOnId);
                if (addOnClassLoader == null) {
                    addOnClassLoader = createAndAddAddOnClassLoader(aoc.getAddOn(addOnId));
                }
                dependencies.add(addOnClassLoader);
            }

            addOnClassLoader =
                    new AddOnClassLoader(
                            ao.getFile().toURI().toURL(),
                            this,
                            dependencies,
                            ao.getAddOnClassnames());
            putAddOnClassLoader(ao, addOnClassLoader);
            return addOnClassLoader;
        } catch (MalformedURLException e) {
            LOGGER.error(e.getMessage(), e);
            throw new RuntimeException(
                    "Failed to convert URL for AddOnClassLoader " + ao.getFile().toURI(), e);
        }
    }

    private void putAddOnClassLoader(AddOn ao, AddOnClassLoader addOnClassLoader) {
        if (!ao.getLibs().isEmpty()) {
            addOnClassLoader.addUrls(
                    ao.getLibs().stream()
                            .map(AddOn.Lib::getFileSystemUrl)
                            .collect(Collectors.toList()));
        }
        ao.setClassLoader(addOnClassLoader);
        addOnLoaders.put(ao.getId(), addOnClassLoader);
    }

    Class<?> loadClassNoAddOns(String name, boolean resolve) throws ClassNotFoundException {
        return super.loadClass(name, resolve);
    }

    @Override
    public Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            try {
                return super.loadClass(name, resolve);
            } catch (ClassNotFoundException e) {

            }
            for (AddOnClassLoader loader : addOnLoaders.values()) {
                try {
                    return loader.loadClass(name);
                } catch (ClassNotFoundException e) {

                }
                for (AddOnClassLoader childLoader : loader.getChildClassLoaders()) {
                    try {
                        return childLoader.loadClass(name);
                    } catch (ClassNotFoundException e) {

                    }
                }
            }
            throw new ClassNotFoundException(name);
        }
    }

    @Override
    protected Object getClassLoadingLock(String className) {

        return super.getClassLoadingLock(className);
    }

    @Override
    public URL getResource(String name) {
        URL url = super.getResource(name);
        if (url != null) {
            return url;
        }
        for (AddOnClassLoader loader : addOnLoaders.values()) {
            url = loader.findResourceInAddOn(name);
            if (url != null) {
                return url;
            }
        }
        return url;
    }

    @Override
    public Enumeration<URL> getResources(String name) throws IOException {
        IteratorChain urls = new IteratorChain();
        urls.addIterator(new EnumerationIterator(super.getResources(name)));
        for (AddOnClassLoader loader : addOnLoaders.values()) {
            urls.addIterator(new EnumerationIterator(loader.getResources(name)));
        }
        @SuppressWarnings("unchecked")
        Enumeration<URL> result = new IteratorEnumeration(urls);
        return result;
    }

    public AddOnCollection getAddOnCollection() {
        return this.aoc;
    }

    private void addDirectory(File dir) {
        if (dir == null) {
            LOGGER.error("Null directory supplied");
            return;
        }
        if (!dir.exists()) {
            LOGGER.debug("No such directory: {}", dir.getAbsolutePath());
            return;
        }
        if (!dir.isDirectory()) {
            LOGGER.warn("Not a directory: {}", dir.getAbsolutePath());
            return;
        }

        File[] listJars = dir.listFiles(new JarFilenameFilter());
        if (listJars != null) {
            for (File jar : listJars) {
                this.jars.add(jar);
            }
        }
    }

    public void addAddon(AddOn ao) {
        if (!ao.canLoadInCurrentVersion()) {
            throw new IllegalArgumentException(
                    "Cant load add-on "
                            + ao.getName()
                            + " Not before="
                            + ao.getNotBeforeVersion()
                            + " Not from="
                            + ao.getNotFromVersion()
                            + " Version="
                            + Constant.PROGRAM_VERSION);
        }

        installationLock.lock();
        try {
            if (!this.aoc.addAddOn(ao)) {
                return;
            }

            addAddOnImpl(ao);
        } finally {
            installationLock.unlock();
        }
    }

    private void addAddOnImpl(AddOn ao) {
        if (AddOn.InstallationStatus.INSTALLED == ao.getInstallationStatus()) {
            return;
        }

        if (this.blockList.contains(ao.getId())) {

            this.blockList.remove(ao.getId());
            this.saveBlockList();
        }

        if (!isDynamicallyInstallable(ao)) {
            return;
        }

        if (!AddOnInstaller.installAddOnLibs(ao)) {
            ao.setInstallationStatus(AddOn.InstallationStatus.NOT_INSTALLED);
            return;
        }

        AddOnRunRequirements reqs = calculateRunRequirements(ao, aoc.getInstalledAddOns());
        if (!reqs.isRunnable()) {
            ao.setInstallationStatus(AddOn.InstallationStatus.NOT_INSTALLED);
            return;
        }

        Control.getSingleton()
                .getExtensionLoader()
                .addOnStatusUpdate(new AddOnStatusUpdate(ao, Status.INSTALL, true));
        AddOnInstaller.install(createAndAddAddOnClassLoader(ao), ao);
        ao.setInstallationStatus(AddOn.InstallationStatus.INSTALLED);
        Control.getSingleton()
                .getExtensionLoader()
                .addOnStatusUpdate(new AddOnStatusUpdate(ao, Status.INSTALLED, true));

        if (runnableAddOns.get(ao) == null) {
            runnableAddOns.put(ao, getRunnableExtensionsWithDeps(reqs));
            saveAddOnsRunState(runnableAddOns);
        }

        checkAndLoadDependentExtensions();
        checkAndInstallAddOnsNotInstalled();

        if (View.isInitialised()) {
            EventQueue.invokeLater(
                    new Runnable() {

                        @Override
                        public void run() {
                            View.getSingleton().refreshTabViewMenus();
                        }
                    });
        }
    }

    private void checkAndInstallAddOnsNotInstalled() {
        List<AddOn> runnableAddOns = new ArrayList<>();
        for (AddOn addOn : aoc.getAddOns()) {
            if (AddOn.InstallationStatus.NOT_INSTALLED == addOn.getInstallationStatus()
                    && addOnLoaders.get(addOn.getId()) == null) {
                AddOnRunRequirements reqs =
                        addOn.calculateRunRequirements(aoc.getInstalledAddOns());
                if (reqs.isRunnable()) {
                    runnableAddOns.add(addOn);
                }
            }
        }

        for (AddOn addOn : runnableAddOns) {
            addAddOnImpl(addOn);
        }
    }

    private void checkAndLoadDependentExtensions() {
        boolean changed = false;
        for (Entry<String, AddOnClassLoader> entry : new HashMap<>(addOnLoaders).entrySet()) {
            AddOn runningAddOn = aoc.getAddOn(entry.getKey());
            if (runningAddOn.getInstallationStatus()
                    == AddOn.InstallationStatus.UNINSTALLATION_FAILED) {
                continue;
            }
            for (String extClassName : runningAddOn.getExtensionsWithDeps()) {
                if (!runningAddOn.isExtensionLoaded(extClassName)) {
                    AddOn.AddOnRunRequirements reqs =
                            runningAddOn.calculateExtensionRunRequirements(
                                    extClassName, aoc.getInstalledAddOns());
                    ExtensionRunRequirements extReqs = reqs.getExtensionRequirements().get(0);
                    if (extReqs.isRunnable()) {
                        List<AddOnClassLoader> dependencies =
                                new ArrayList<>(extReqs.getDependencies().size());
                        for (AddOn addOnDep : extReqs.getDependencies()) {
                            dependencies.add(addOnLoaders.get(addOnDep.getId()));
                        }
                        AddOnClassLoader extAddOnClassLoader =
                                new AddOnClassLoader(
                                        entry.getValue(),
                                        dependencies,
                                        runningAddOn.getExtensionAddOnClassnames(extClassName));
                        Extension ext =
                                loadAddOnExtension(
                                        runningAddOn, extReqs.getClassname(), extAddOnClassLoader);
                        if (ext != null) {
                            AddOnInstaller.installAddOnExtension(runningAddOn, ext);
                            runnableAddOns.get(runningAddOn).add(extReqs.getClassname());
                            changed = true;
                        }
                    }
                }
            }
        }

        if (changed) {
            saveAddOnsRunState(runnableAddOns);
        }
    }

    private static boolean isDynamicallyInstallable(AddOn addOn) {
        return addOn.hasZapAddOnEntry();
    }

    public boolean removeAddOn(
            AddOn ao, boolean upgrading, AddOnUninstallationProgressCallback progressCallback) {
        installationLock.lock();
        try {
            AddOnUninstallationProgressCallback callback =
                    (progressCallback == null) ? NULL_CALLBACK : progressCallback;

            callback.uninstallingAddOn(ao, upgrading);
            boolean removed = removeAddOnImpl(ao, upgrading, callback);
            callback.addOnUninstalled(removed);

            return removed;
        } finally {
            installationLock.unlock();
        }
    }

    private boolean removeAddOnImpl(
            AddOn ao, boolean upgrading, AddOnUninstallationProgressCallback callback) {
        if (!isDynamicallyInstallable(ao)) {
            return false;
        }

        if (AddOn.InstallationStatus.SOFT_UNINSTALLATION_FAILED == ao.getInstallationStatus()) {
            if (runnableAddOns.remove(ao) != null) {
                saveAddOnsRunState(runnableAddOns);
            }
            AddOnInstaller.uninstallAddOnFiles(
                    ao, NULL_CALLBACK, runnableAddOns.keySet(), postponedTasks);
            removeAddOnClassLoader(ao);
            deleteAddOn(ao, upgrading);
            ao.setInstallationStatus(AddOn.InstallationStatus.UNINSTALLATION_FAILED);
            Control.getSingleton()
                    .getExtensionLoader()
                    .addOnStatusUpdate(new AddOnStatusUpdate(ao, Status.UNINSTALLED, false));
            return false;
        }

        if (!this.aoc.includesAddOn(ao.getId())) {
            LOGGER.warn("Trying to uninstall an add-on that is not installed: {}", ao.getId());
            return false;
        }

        if (AddOn.InstallationStatus.NOT_INSTALLED == ao.getInstallationStatus()) {
            if (runnableAddOns.remove(ao) != null) {
                saveAddOnsRunState(runnableAddOns);
            }

            deleteAddOn(ao, upgrading);

            return this.aoc.removeAddOn(ao);
        }

        if (!canUnloadAllExtensions(ao)) {
            LOGGER.debug("Can't dynamically unload all the extensions of: {}", ao);
            ao.setInstallationStatus(AddOn.InstallationStatus.UNINSTALLATION_FAILED);
            postponedTasks.addUninstallAddOnTask(ao);
            return false;
        }

        Control.getSingleton()
                .getExtensionLoader()
                .addOnStatusUpdate(new AddOnStatusUpdate(ao, Status.UNINSTALL, true));

        unloadDependentExtensions(ao);
        softUninstallDependentAddOns(ao);

        boolean uninstalledWithoutErrors =
                AddOnInstaller.uninstall(ao, callback, runnableAddOns.keySet(), postponedTasks);

        if (uninstalledWithoutErrors && !this.aoc.removeAddOn(ao)) {
            uninstalledWithoutErrors = false;
        }

        if (uninstalledWithoutErrors) {
            removeAddOnClassLoader(ao);
        }

        deleteAddOn(ao, upgrading);

        if (runnableAddOns.remove(ao) != null) {
            saveAddOnsRunState(runnableAddOns);
        }

        ao.setInstallationStatus(
                uninstalledWithoutErrors
                        ? AddOn.InstallationStatus.AVAILABLE
                        : AddOn.InstallationStatus.UNINSTALLATION_FAILED);

        Control.getSingleton()
                .getExtensionLoader()
                .addOnStatusUpdate(
                        new AddOnStatusUpdate(ao, Status.UNINSTALLED, uninstalledWithoutErrors));
        return uninstalledWithoutErrors;
    }

    private static boolean canUnloadAllExtensions(AddOn ao) {
        for (Extension e : ao.getLoadedExtensions()) {
            if (e.isEnabled() && !e.canUnload()) {
                return false;
            }
        }
        return true;
    }

    private void deleteAddOn(AddOn addOn, boolean upgrading) {
        AddOnInstaller.uninstallAddOnLibs(addOn);

        File addOnFile = addOn.getFile();
        if (addOnFile == null || !addOnFile.exists()) {
            return;
        }

        if (isInstallationAddOn(addOnFile.toPath())) {
            LOGGER.debug(
                    "Not removing add-on in the installation directory: {}",
                    addOnFile.getAbsolutePath());
            if (!upgrading) {
                saveBlockedAddOn(addOn);
            }
            return;
        }

        if (addOn.getFile() != null && addOn.getFile().exists()) {
            if (!addOn.getFile().delete() && !upgrading) {
                LOGGER.debug("Can't delete {}", addOn.getFile().getAbsolutePath());
                saveBlockedAddOn(addOn);
            }
        }
    }

    private void saveBlockedAddOn(AddOn addOn) {
        if (addOn.isMandatory()) {
            return;
        }

        blockList.add(addOn.getId());
        saveBlockList();
    }

    List<String> getBlockList() {
        return blockList;
    }

    private static boolean isInstallationAddOn(Path file) {
        Path installDir = Paths.get(Constant.getZapInstall()).resolve(Constant.FOLDER_PLUGIN);
        if (Files.notExists(installDir)) {
            return false;
        }

        try {
            return Files.isSameFile(installDir, file.getParent());
        } catch (IOException e) {
            LOGGER.warn("An error occurred while checking the add-on's dir:", e);
            return false;
        }
    }

    private void removeAddOnClassLoader(AddOn addOn) {
        if (this.addOnLoaders.containsKey(addOn.getId())) {
            try (AddOnClassLoader addOnClassLoader = this.addOnLoaders.remove(addOn.getId())) {
                if (!addOn.getIdsAddOnDependencies().isEmpty()) {
                    addOnClassLoader.clearDependencies();
                }
                ResourceBundle.clearCache(addOnClassLoader);
            } catch (Exception e) {
                LOGGER.error("Failure while closing class loader of {} add-on:", addOn.getId(), e);
            }
            addOn.setClassLoader(null);
        }
    }

    private void unloadDependentExtensions(AddOn ao) {
        boolean changed = false;
        for (Entry<String, AddOnClassLoader> entry : new HashMap<>(addOnLoaders).entrySet()) {
            AddOn runningAddOn = aoc.getAddOn(entry.getKey());
            for (Extension ext : runningAddOn.getLoadedExtensionsWithDeps()) {
                if (runningAddOn.dependsOn(ext, ao)) {
                    String classname = ext.getClass().getCanonicalName();
                    AddOnInstaller.uninstallAddOnExtension(runningAddOn, ext, NULL_CALLBACK);
                    try (AddOnClassLoader extensionClassLoader =
                            (AddOnClassLoader) ext.getClass().getClassLoader()) {
                        ext = null;
                        entry.getValue().removeChildClassLoader(extensionClassLoader);
                        extensionClassLoader.clearDependencies();
                        ResourceBundle.clearCache(extensionClassLoader);
                    } catch (Exception e) {
                        LOGGER.error(
                                "Failure while closing class loader of extension '{}':",
                                classname,
                                e);
                    }
                    runnableAddOns.get(runningAddOn).remove(classname);
                    changed = true;
                }
            }
        }

        if (changed) {
            saveAddOnsRunState(runnableAddOns);
        }
    }

    private void softUninstallDependentAddOns(AddOn ao) {
        for (Entry<String, AddOnClassLoader> entry : new HashMap<>(addOnLoaders).entrySet()) {
            AddOn runningAddOn = aoc.getAddOn(entry.getKey());
            if (runningAddOn.dependsOn(ao)) {
                softUninstallDependentAddOns(runningAddOn);

                unloadDependentExtensions(runningAddOn);
                softUninstall(runningAddOn);
            }
        }
    }

    private void softUninstall(AddOn addOn) {
        if (AddOn.InstallationStatus.INSTALLED != addOn.getInstallationStatus()) {
            return;
        }

        Control.getSingleton()
                .getExtensionLoader()
                .addOnStatusUpdate(new AddOnStatusUpdate(addOn, Status.SOFT_UNINSTALL, true));
        AddOn.InstallationStatus status;
        if (isDynamicallyInstallable(addOn) && AddOnInstaller.softUninstall(addOn, NULL_CALLBACK)) {
            removeAddOnClassLoader(addOn);
            status = AddOn.InstallationStatus.NOT_INSTALLED;
        } else {
            status = AddOn.InstallationStatus.SOFT_UNINSTALLATION_FAILED;
        }

        addOn.setInstallationStatus(status);

        Control.getSingleton()
                .getExtensionLoader()
                .addOnStatusUpdate(
                        new AddOnStatusUpdate(
                                addOn,
                                Status.SOFT_UNINSTALLED,
                                status == AddOn.InstallationStatus.NOT_INSTALLED));
    }

    private void loadBlockList() {
        blockList = loadList(addOnsStateConfig, ADDONS_BLOCK_LIST);
    }

    private void saveBlockList() {
        saveList(addOnsStateConfig, ADDONS_BLOCK_LIST, this.blockList);
    }

    private <T> List<ClassNameWrapper> getClassNames(String packageName, Class<T> classType) {
        List<ClassNameWrapper> listClassName = new ArrayList<>();

        listClassName.addAll(this.getLocalClassNames(packageName));
        for (String addOnId : this.addOnLoaders.keySet()) {
            listClassName.addAll(this.getJarClassNames(aoc.getAddOn(addOnId), packageName));
        }
        for (File jar : jars) {
            listClassName.addAll(
                    this.getJarClassNames(this.getClass().getClassLoader(), jar, packageName));
        }
        return listClassName;
    }

    public List<Extension> getExtensions() {
        List<Extension> list = new ArrayList<>();
        for (AddOn addOn : getAddOnCollection().getAddOns()) {
            list.addAll(getExtensions(addOn));
        }

        return list;
    }

    public List<Extension> getExtensions(AddOn addOn) {
        AddOnClassLoader addOnClassLoader = this.addOnLoaders.get(addOn.getId());
        if (addOnClassLoader == null) {
            return Collections.emptyList();
        }

        List<Extension> extensions = new ArrayList<>();
        extensions.addAll(loadAddOnExtensions(addOn, addOn.getExtensions(), addOnClassLoader));

        if (addOn.hasExtensionsWithDeps()) {
            AddOn.AddOnRunRequirements reqs =
                    addOn.calculateRunRequirements(aoc.getInstalledAddOns());
            for (ExtensionRunRequirements extReqs : reqs.getExtensionRequirements()) {
                if (extReqs.isRunnable()) {
                    List<AddOnClassLoader> dependencies =
                            new ArrayList<>(extReqs.getDependencies().size());
                    for (AddOn addOnDep : extReqs.getDependencies()) {
                        dependencies.add(addOnLoaders.get(addOnDep.getId()));
                    }
                    AddOnClassLoader extAddOnClassLoader =
                            new AddOnClassLoader(
                                    addOnClassLoader,
                                    dependencies,
                                    addOn.getExtensionAddOnClassnames(extReqs.getClassname()));
                    Extension ext =
                            loadAddOnExtension(addOn, extReqs.getClassname(), extAddOnClassLoader);
                    if (ext != null) {
                        extensions.add(ext);
                    }
                } else if (LOGGER.isDebugEnabled()) {
                    LOGGER.debug(
                            "Can't run extension '{}' of add-on '{}' because of missing requirements: {}",
                            extReqs.getClassname(),
                            addOn.getId(),
                            AddOnRunIssuesUtils.getRunningIssues(extReqs));
                }
            }
        }
        return extensions;
    }

    private List<Extension> loadAddOnExtensions(
            AddOn addOn, List<String> extensions, AddOnClassLoader addOnClassLoader) {
        if (extensions == null || extensions.isEmpty()) {
            return Collections.emptyList();
        }

        List<Extension> list = new ArrayList<>(extensions.size());
        for (String extName : extensions) {
            Extension ext = loadAddOnExtension(addOn, extName, addOnClassLoader);
            if (ext != null) {
                list.add(ext);
            }
        }
        return list;
    }

    private static Extension loadAddOnExtension(
            AddOn addOn, String classname, AddOnClassLoader addOnClassLoader) {
        Extension extension =
                AddOnLoaderUtils.loadAndInstantiateClass(
                        addOnClassLoader, classname, Extension.class, "extension");
        if (extension != null) {
            addOn.addLoadedExtension(extension);
        }
        return extension;
    }

    public List<AbstractPlugin> getActiveScanRules() {
        ArrayList<AbstractPlugin> list = new ArrayList<>();
        for (AddOn addOn : getAddOnCollection().getAddOns()) {
            AddOnClassLoader addOnClassLoader = this.addOnLoaders.get(addOn.getId());
            if (addOnClassLoader != null) {
                list.addAll(AddOnLoaderUtils.getActiveScanRules(addOn, addOnClassLoader));
            }
        }
        list.trimToSize();
        validateNames(list);
        return Collections.unmodifiableList(list);
    }

    private static void validateNames(List<AbstractPlugin> scanRules) {
        scanRules.forEach(
                rule -> {
                    if (StringUtils.isBlank(rule.getName())) {
                        LOGGER.log(
                                Constant.isDevBuild() ? Level.ERROR : Level.WARN,
                                "Scan rule {} does not have a name.",
                                rule.getClass().getCanonicalName());
                    }
                });
    }

    @Deprecated(since = "2.15.0", forRemoval = true)
    public List<PluginPassiveScanner> getPassiveScanRules() {
        return List.of();
    }

    @Deprecated
    public <T> List<T> getImplementors(String packageName, Class<T> classType) {
        return this.getImplementors(null, packageName, classType);
    }

    @Deprecated
    public <T> List<T> getImplementors(AddOn ao, String packageName, Class<T> classType) {
        Class<?> cls = null;
        List<T> listClass = new ArrayList<>();

        List<ClassNameWrapper> classNames;
        if (ao != null) {
            classNames = this.getJarClassNames(ao, packageName);
        } else {
            classNames = this.getClassNames(packageName, classType);
        }
        for (ClassNameWrapper classWrapper : classNames) {
            try {
                cls = classWrapper.getCl().loadClass(classWrapper.getClassName());

                if (Modifier.isAbstract(cls.getModifiers())
                        || Modifier.isInterface(cls.getModifiers())) {
                    continue;
                }
                if (classType.isAssignableFrom(cls)) {
                    @SuppressWarnings("unchecked")
                    Constructor<T> c = (Constructor<T>) cls.getConstructor();
                    listClass.add(c.newInstance());
                }
            } catch (Throwable e) {

                LOGGER.debug(e.getMessage(), e);
            }
        }
        return listClass;
    }

    private List<ClassNameWrapper> getLocalClassNames(String packageName) {

        if (packageName == null || packageName.equals("")) {
            return Collections.emptyList();
        }

        String folder = packageName.replace('.', '/');
        URL local = AddOnLoader.class.getClassLoader().getResource(folder);
        if (local == null) {
            return Collections.emptyList();
        }
        String jarFile = null;
        if (local.getProtocol().equals("jar")) {
            jarFile = local.toString().substring("jar:".length());
            int pos = jarFile.indexOf("!");
            jarFile = jarFile.substring(0, pos);

            try {

                return getJarClassNames(
                        this.getClass().getClassLoader(), new File(new URI(jarFile)), packageName);
            } catch (URISyntaxException e) {
                LOGGER.error(e.getMessage(), e);
            }
        } else {
            try {

                return parseClassDir(
                        this.getClass().getClassLoader(),
                        new File(new URI(local.toString())),
                        packageName.replace('.', File.separatorChar),
                        new ClassRecurseDirFileFilter(true));
            } catch (URISyntaxException e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
        return Collections.emptyList();
    }

    private List<ClassNameWrapper> parseClassDir(
            ClassLoader cl, File file, String packageName, FileFilter fileFilter) {
        List<ClassNameWrapper> classNames = new ArrayList<>();
        File[] listFile = file.listFiles(fileFilter);

        for (File entry : listFile) {
            if (entry.isDirectory()) {
                classNames.addAll(parseClassDir(cl, entry, packageName, fileFilter));
                continue;
            }
            String fileName = entry.toString();
            int pos = fileName.indexOf(packageName);
            if (pos > 0) {
                String className =
                        fileName.substring(pos)
                                .replaceAll("\\.class$", "")
                                .replace(File.separatorChar, '.');
                classNames.add(new ClassNameWrapper(cl, className));
            }
        }
        return classNames;
    }

    private List<ClassNameWrapper> getJarClassNames(ClassLoader cl, File file, String packageName) {
        List<ClassNameWrapper> classNames = new ArrayList<>();
        ZipEntry entry = null;
        String className = "";
        try (JarFile jarFile = new JarFile(file)) {
            Enumeration<JarEntry> entries = jarFile.entries();
            while (entries.hasMoreElements()) {
                entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().endsWith(".class")) {
                    continue;
                }
                className = entry.toString().replaceAll("\\.class$", "").replaceAll("/", ".");
                if (className.indexOf(packageName) >= 0) {
                    classNames.add(new ClassNameWrapper(cl, className));
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to open file: {}", file.getAbsolutePath(), e);
        }
        return classNames;
    }

    private List<ClassNameWrapper> getJarClassNames(AddOn ao, String packageName) {
        List<ClassNameWrapper> classNames = new ArrayList<>();
        ZipEntry entry = null;
        String className = "";
        try (JarFile jarFile = new JarFile(ao.getFile())) {
            Enumeration<JarEntry> entries = jarFile.entries();
            while (entries.hasMoreElements()) {
                entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().endsWith(".class")) {
                    continue;
                }
                className = entry.toString().replaceAll("\\.class$", "").replaceAll("/", ".");
                if (className.indexOf(packageName) >= 0) {
                    classNames.add(
                            new ClassNameWrapper(this.addOnLoaders.get(ao.getId()), className));
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to open file: {}", ao.getFile().getAbsolutePath(), e);
        }
        return classNames;
    }

    private static final class JarFilenameFilter implements FilenameFilter {
        @Override
        public boolean accept(File dir, String fileName) {
            if (fileName.endsWith(".jar")) {
                return true;
            }
            return false;
        }
    }

    private static final class ClassRecurseDirFileFilter implements FileFilter {

        private boolean recurse;

        public ClassRecurseDirFileFilter(boolean recurse) {
            this.recurse = recurse;
        }

        @Override
        public boolean accept(File file) {
            if (recurse && file.isDirectory() && !file.getName().startsWith(".")) {
                return true;
            } else if (file.isFile() && file.getName().endsWith(".class")) {
                return true;
            }

            return false;
        }
    }

    private class ClassNameWrapper {
        private ClassLoader cl;
        private String className;

        public ClassNameWrapper(ClassLoader cl, String className) {
            super();
            this.cl = cl;
            this.className = className;
        }

        public ClassLoader getCl() {
            return cl;
        }

        public String getClassName() {
            return className;
        }
    }

    private static List<String> loadList(Configuration config, String key) {
        List<String> data = new ArrayList<>();
        String blockStr = config.getString(key, null);
        if (blockStr != null && blockStr.length() > 0) {
            for (String str : blockStr.split(",")) {
                data.add(str);
            }
        }
        return data;
    }

    private static void saveList(FileConfiguration config, String key, List<String> list) {
        StringBuilder sb = new StringBuilder();

        for (String id : list) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(id);
        }

        config.setProperty(key, sb.toString());
        try {
            config.save();
        } catch (ConfigurationException e) {
            LOGGER.error("Failed to save list [{}]: {}", key, sb, e);
        }
    }

    private static Map<AddOn, AddOnRunState> loadAddOnsRunState(
            HierarchicalConfiguration config, AddOnCollection addOnCollection) {
        List<HierarchicalConfiguration> savedAddOns = config.configurationsAt(ADDONS_RUNNABLE_KEY);

        Map<AddOn, AddOnRunState> runnableAddOns = new HashMap<>();
        for (HierarchicalConfiguration savedAddOn : savedAddOns) {
            AddOn addOn = addOnCollection.getAddOn(savedAddOn.getString(ADDON_RUNNABLE_ID_KEY, ""));
            if (addOn == null) {

                continue;
            }
            String version = savedAddOn.getString(ADDON_RUNNABLE_FULL_VERSION_KEY, "");
            if (version.isEmpty()) {

                version = savedAddOn.getString(ADDON_RUNNABLE_VERSION_KEY, "");
            }
            if (version.isEmpty()) {

                continue;
            }

            int result =
                    addOn.getVersion().compareTo(createLegacyVersion(version, addOn.getName()));
            if (result != 0) {
                if (result > 1) {
                    runnableAddOns.put(addOn, new AddOnRunState());
                }

                continue;
            }

            List<String> runnableExtensions = new ArrayList<>();
            List<String> currentExtensions = addOn.getExtensionsWithDeps();
            for (String savedExtension :
                    savedAddOn.getStringArray(ADDON_RUNNABLE_ALL_EXTENSIONS_KEY)) {
                if (currentExtensions.contains(savedExtension)) {
                    runnableExtensions.add(savedExtension);
                }
            }
            runnableAddOns.put(addOn, new AddOnRunState(runnableExtensions));
        }

        return runnableAddOns;
    }

    private static Version createLegacyVersion(String version, String addOnName) {
        try {
            return new Version(version);
        } catch (IllegalArgumentException e) {
            LOGGER.debug(
                    "Failed to create (legacy?) version with [{}] for runnable add-on [{}]",
                    version,
                    addOnName,
                    e);
        }

        try {
            return new Version(version + ".0.0");
        } catch (IllegalArgumentException e) {
            LOGGER.debug(
                    "Failed to create legacy version with [{}.0.0] for runnable add-on [{}]",
                    version,
                    addOnName,
                    e);
        }

        return null;
    }

    private void saveAddOnsRunState(Map<AddOn, List<String>> runnableAddOns) {
        addOnsStateConfig.clearTree(ADDONS_RUNNABLE_BASE_KEY);

        int i = 0;
        for (Map.Entry<AddOn, List<String>> runnableAddOnEntry : runnableAddOns.entrySet()) {
            String elementBaseKey = ADDONS_RUNNABLE_KEY + "(" + i + ").";
            AddOn addOn = runnableAddOnEntry.getKey();

            addOnsStateConfig.setProperty(elementBaseKey + ADDON_RUNNABLE_ID_KEY, addOn.getId());
            addOnsStateConfig.setProperty(
                    elementBaseKey + ADDON_RUNNABLE_FULL_VERSION_KEY, addOn.getVersion());

            addOnsStateConfig.setProperty(
                    elementBaseKey + ADDON_RUNNABLE_VERSION_KEY,
                    addOn.getVersion().getMajorVersion());

            String extensionBaseKey = elementBaseKey + ADDON_RUNNABLE_ALL_EXTENSIONS_KEY;
            for (String extension : runnableAddOnEntry.getValue()) {
                addOnsStateConfig.addProperty(extensionBaseKey, extension);
            }

            i++;
        }

        try {
            addOnsStateConfig.save();
        } catch (ConfigurationException e) {
            LOGGER.error("Failed to save state of runnable add-ons:", e);
        }
    }

    private static boolean migrateOldAddOnsState(ZapXmlConfiguration newConfig) {
        boolean dataMigrated = false;
        HierarchicalConfiguration oldConfig =
                (HierarchicalConfiguration) Model.getSingleton().getOptionsParam().getConfig();

        if (oldConfig.containsKey(ADDONS_BLOCK_LIST)) {
            List<String> blockList = loadList(oldConfig, ADDONS_BLOCK_LIST);
            oldConfig.clearProperty(ADDONS_BLOCK_LIST);
            saveList(newConfig, ADDONS_BLOCK_LIST, blockList);
            dataMigrated = true;
        }

        List<HierarchicalConfiguration> oldAddOnsState =
                oldConfig.configurationsAt(ADDONS_RUNNABLE_KEY);
        if (!oldAddOnsState.isEmpty()) {
            int i = 0;
            for (HierarchicalConfiguration savedAddOn : oldAddOnsState) {
                String elementBaseKey = ADDONS_RUNNABLE_KEY + "(" + i + ").";
                newConfig.setProperty(
                        elementBaseKey + ADDON_RUNNABLE_ID_KEY,
                        savedAddOn.getString(ADDON_RUNNABLE_ID_KEY, ""));
                String version = savedAddOn.getString(ADDON_RUNNABLE_FULL_VERSION_KEY, "");
                if (version.isEmpty()) {
                    newConfig.setProperty(
                            elementBaseKey + ADDON_RUNNABLE_VERSION_KEY,
                            savedAddOn.getString(ADDON_RUNNABLE_VERSION_KEY, ""));
                } else {
                    newConfig.setProperty(
                            elementBaseKey + ADDON_RUNNABLE_FULL_VERSION_KEY, version);
                }

                String extensionBaseKey = elementBaseKey + ADDON_RUNNABLE_ALL_EXTENSIONS_KEY;
                for (String extension :
                        savedAddOn.getStringArray(ADDON_RUNNABLE_ALL_EXTENSIONS_KEY)) {
                    newConfig.addProperty(extensionBaseKey, extension);
                }
            }
            oldConfig.clearTree(ADDONS_RUNNABLE_KEY);
            dataMigrated = true;
        }
        return dataMigrated;
    }

    private static class AddOnRunState {

        private final boolean newerVersion;
        private final List<String> extensions;

        public AddOnRunState() {
            this.newerVersion = true;
            this.extensions = Collections.emptyList();
        }

        public AddOnRunState(List<String> extensions) {
            this.newerVersion = false;
            this.extensions = extensions;
        }

        public boolean hasNewerVersion() {
            return newerVersion;
        }

        public List<String> getExtensions() {
            return extensions;
        }
    }

    private static class AddOnStatusUpdate implements AddOnInstallationStatusListener.StatusUpdate {

        private final AddOn addOn;
        private final Status status;
        private final boolean successful;

        private AddOnStatusUpdate(AddOn addOn, Status status, boolean successful) {
            this.addOn = addOn;
            this.status = status;
            this.successful = successful;
        }

        @Override
        public boolean isSuccessful() {
            return successful;
        }

        @Override
        public Status getStatus() {
            return status;
        }

        @Override
        public AddOn getAddOn() {
            return addOn;
        }
    }
}
