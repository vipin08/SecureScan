package org.zaproxy.zap.control;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.core.scanner.AbstractPlugin;
import org.parosproxy.paros.core.scanner.PluginFactory;
import org.parosproxy.paros.extension.Extension;
import org.parosproxy.paros.extension.ExtensionLoader;
import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.utils.ZapResourceBundleControl;

public final class AddOnInstaller {

    private static final Logger LOGGER = LogManager.getLogger(AddOnInstaller.class);

    private static final String ADD_ON_DATA_DIR = "addOnData";

    private static final String ADD_ON_DATA_LIBS_DIR = "libs";

    private AddOnInstaller() {}

    public static void install(AddOnClassLoader addOnClassLoader, AddOn addOn) {
        installResourceBundle(addOnClassLoader, addOn);
        installAddOnFiles(addOnClassLoader, addOn, true);
        List<Extension> listExts = installAddOnExtensions(addOn);
        installAddOnActiveScanRules(addOn, addOnClassLoader);

        for (Extension ext : listExts) {
            if (!ext.isEnabled()) {
                continue;
            }

            try {
                ext.postInstall();
            } catch (Exception e) {
                LOGGER.error(
                        "Post install method failed for add-on {} extension {}",
                        addOn.getId(),
                        ext.getName(),
                        e);
            }
        }
    }

    @Deprecated
    public static boolean uninstall(AddOn addOn, AddOnUninstallationProgressCallback callback) {
        return uninstall(addOn, callback, null);
    }

    @Deprecated
    public static boolean uninstall(
            AddOn addOn, AddOnUninstallationProgressCallback callback, Set<AddOn> installedAddOns) {
        return uninstall(addOn, callback, installedAddOns, null);
    }

    public static boolean uninstall(
            AddOn addOn,
            AddOnUninstallationProgressCallback callback,
            Set<AddOn> installedAddOns,
            PostponedTasksRunner postponedTasks) {
        Validate.notNull(addOn, "Parameter addOn must not be null.");
        validateCallbackNotNull(callback);

        boolean uninstalledWithoutErrors = softUninstall(addOn, callback);
        uninstalledWithoutErrors &=
                uninstallAddOnFiles(addOn, callback, installedAddOns, postponedTasks);
        return uninstalledWithoutErrors;
    }

    public static boolean softUninstall(AddOn addOn, AddOnUninstallationProgressCallback callback) {
        Validate.notNull(addOn, "Parameter addOn must not be null.");
        validateCallbackNotNull(callback);

        try {
            boolean uninstalledWithoutErrors = true;
            uninstalledWithoutErrors &= uninstallAddOnActiveScanRules(addOn, callback);
            uninstalledWithoutErrors &= uninstallAddOnExtensions(addOn, callback);
            uninstallResourceBundle(addOn);

            return uninstalledWithoutErrors;
        } catch (Throwable e) {
            LOGGER.error("An error occurred while uninstalling the add-on: {}", addOn.getId(), e);
            return false;
        }
    }

    static void installResourceBundle(AddOnClassLoader addOnClassLoader, AddOn addOn) {
        AddOn.BundleData bundleData = addOn.getBundleData();
        if (bundleData.isEmpty()) {
            return;
        }

        try {
            ResourceBundle resourceBundle =
                    ResourceBundle.getBundle(
                            bundleData.getBaseName(),
                            Constant.getLocale(),
                            addOnClassLoader,
                            new ZapResourceBundleControl());
            addOn.setResourceBundle(resourceBundle);
            String bundlePrefix = bundleData.getPrefix();
            if (!bundlePrefix.isEmpty()) {
                Constant.messages.addMessageBundle(bundlePrefix, resourceBundle);
            }
        } catch (MissingResourceException e) {
            LOGGER.error("Declared bundle not found in {} add-on:", addOn.getId(), e);
        }
    }

    private static void uninstallResourceBundle(AddOn addOn) {
        String bundlePrefix = addOn.getBundleData().getPrefix();
        if (!bundlePrefix.isEmpty()) {
            Constant.messages.removeMessageBundle(bundlePrefix);
        }
    }

    private static List<Extension> installAddOnExtensions(AddOn addOn) {
        ExtensionLoader extensionLoader = Control.getSingleton().getExtensionLoader();
        List<Extension> listExts =
                ExtensionFactory.loadAddOnExtensions(
                        extensionLoader, Model.getSingleton().getOptionsParam().getConfig(), addOn);

        for (Extension ext : listExts) {
            installAddOnExtensionImpl(addOn, ext, extensionLoader);
        }

        return listExts;
    }

    public static void installAddOnExtension(AddOn addOn, Extension ext) {
        ExtensionLoader extensionLoader = Control.getSingleton().getExtensionLoader();
        ExtensionFactory.addAddOnExtension(
                extensionLoader, Model.getSingleton().getOptionsParam().getConfig(), ext);

        installAddOnExtensionImpl(addOn, ext, extensionLoader);
    }

    private static void installAddOnExtensionImpl(
            AddOn addOn, Extension ext, ExtensionLoader extensionLoader) {
        if (ext.isEnabled()) {
            LOGGER.debug("Starting extension {}", ext.getName());
            try {
                extensionLoader.startLifeCycle(ext);
            } catch (Throwable e) {

                LOGGER.error("An error occurred while installing the add-on: {}", addOn.getId(), e);
            }
        }
    }

    private static boolean uninstallAddOnExtensions(
            AddOn addOn, AddOnUninstallationProgressCallback callback) {
        boolean uninstalledWithoutErrors = true;

        callback.extensionsWillBeRemoved(addOn.getLoadedExtensions().size());
        List<Extension> extensions = new ArrayList<>(addOn.getLoadedExtensions());
        Collections.reverse(extensions);
        for (Extension ext : extensions) {
            uninstalledWithoutErrors &= uninstallAddOnExtension(addOn, ext, callback);
        }
        return uninstalledWithoutErrors;
    }

    protected static boolean uninstallAddOnExtension(
            AddOn addOn, Extension extension, AddOnUninstallationProgressCallback callback) {
        boolean uninstalledWithoutErrors = true;
        if (extension.isEnabled()) {
            String extUiName = extension.getUIName();
            if (extension.canUnload()) {
                LOGGER.debug("Unloading extension: {}", extension.getName());
                try {
                    extension.unload();
                    Control.getSingleton().getExtensionLoader().removeExtension(extension);
                    ExtensionFactory.unloadAddOnExtension(extension);
                } catch (Exception e) {
                    LOGGER.error(
                            "An error occurred while uninstalling the extension \"{}\" bundled in the add-on \"{}\":",
                            extension.getName(),
                            addOn.getId(),
                            e);
                    uninstalledWithoutErrors = false;
                }
            } else {
                LOGGER.debug("Can't dynamically unload extension: {}", extension.getName());
                uninstalledWithoutErrors = false;
            }
            callback.extensionRemoved(extUiName);
        } else {
            ExtensionFactory.unloadAddOnExtension(extension);
        }
        addOn.removeLoadedExtension(extension);

        return uninstalledWithoutErrors;
    }

    private static void installAddOnActiveScanRules(
            AddOn addOn, AddOnClassLoader addOnClassLoader) {
        List<AbstractPlugin> ascanrules =
                AddOnLoaderUtils.getActiveScanRules(addOn, addOnClassLoader);
        if (!ascanrules.isEmpty()) {
            for (AbstractPlugin ascanrule : ascanrules) {
                String name = ascanrule.getClass().getCanonicalName();
                LOGGER.debug("Install ascanrule: {}", name);
                PluginFactory.loadedPlugin(ascanrule);
                if (!PluginFactory.isPluginLoaded(ascanrule)) {
                    LOGGER.error("Failed to install ascanrule: {}", name);
                }
            }
        }
    }

    private static boolean uninstallAddOnActiveScanRules(
            AddOn addOn, AddOnUninstallationProgressCallback callback) {
        boolean uninstalledWithoutErrors = true;

        List<AbstractPlugin> loadedAscanrules = addOn.getLoadedAscanrules();
        if (!loadedAscanrules.isEmpty()) {
            LOGGER.debug("Uninstall ascanrules: {}", addOn.getAscanrules());
            callback.activeScanRulesWillBeRemoved(loadedAscanrules.size());
            for (AbstractPlugin ascanrule : loadedAscanrules) {
                String name = ascanrule.getClass().getCanonicalName();
                LOGGER.debug("Uninstall ascanrule: {}", name);
                PluginFactory.unloadedPlugin(ascanrule);
                if (PluginFactory.isPluginLoaded(ascanrule)) {
                    LOGGER.error("Failed to uninstall ascanrule: {}", name);
                    uninstalledWithoutErrors = false;
                }
                callback.activeScanRuleRemoved(name);
            }
            addOn.setLoadedAscanrules(Collections.<AbstractPlugin>emptyList());
            addOn.setLoadedAscanrulesSet(false);
        }

        return uninstalledWithoutErrors;
    }

    static boolean installAddOnLibs(AddOn addOn) {
        return installAddOnLibs(addOn, true);
    }

    private static boolean installAddOnLibs(AddOn addOn, boolean overwrite) {
        List<AddOn.Lib> libs = addOn.getLibs();
        if (libs.isEmpty()) {
            return true;
        }

        Path targetDir = getAddOnLibsDir(addOn);
        try {
            Files.createDirectories(targetDir);
        } catch (IOException e) {
            LOGGER.warn("Failed to create libs directory for {}", addOn.getId(), e);
            return false;
        }

        try (ZipFile zip = new ZipFile(addOn.getFile())) {
            for (AddOn.Lib lib : libs) {
                String name = lib.getName();
                LOGGER.debug("Installing library for {}: {}", addOn, name);

                Path targetFile = targetDir.resolve(name);
                try {
                    lib.setFileSystemUrl(targetFile.toUri().toURL());
                } catch (MalformedURLException e) {
                    LOGGER.warn(
                            "Failed to convert lib's filesystem path to URL for {}",
                            addOn.getId(),
                            e);
                    return false;
                }

                if (!overwrite && Files.exists(targetFile)) {
                    continue;
                }

                ZipEntry libZipEntry = zip.getEntry(lib.getJarPath());
                if (libZipEntry == null) {
                    LOGGER.warn("Library not found in {} add-on: {}", addOn, lib);
                    return false;
                }

                try (InputStream in = zip.getInputStream(libZipEntry)) {
                    Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    LOGGER.warn("Failed to copy the library for {}: {}", addOn, targetFile, e);
                    return false;
                }
            }
        } catch (IOException e) {
            LOGGER.error("An error occurred while installing libraries for {}", addOn, e);
            return false;
        }

        return true;
    }

    static Path getAddOnDataDir(AddOn addOn) {
        return Paths.get(
                Constant.getZapHome(),
                ADD_ON_DATA_DIR,
                addOn.getId(),
                addOn.getVersion().toString());
    }

    static void deleteLegacyAddOnLibsDir(List<AddOn> addOns) {
        for (AddOn addOn : addOns) {
            Path libsDir =
                    Paths.get(
                            Constant.getZapHome(),
                            ADD_ON_DATA_DIR,
                            addOn.getId(),
                            ADD_ON_DATA_LIBS_DIR);
            try {
                deleteDir(libsDir);
            } catch (IOException e) {
                LOGGER.warn(
                        "An error occurred while removing legacy add-on libs directory {}",
                        libsDir,
                        e);
            }
        }
    }

    static Path getAddOnLibsDir(AddOn addOn) {
        return getAddOnDataDir(addOn).resolve(ADD_ON_DATA_LIBS_DIR);
    }

    static boolean installMissingAddOnLibs(AddOn addOn) {
        return installAddOnLibs(addOn, false);
    }

    static boolean uninstallAddOnLibs(AddOn addOn) {
        List<AddOn.Lib> libs = addOn.getLibs();
        if (libs.isEmpty()) {
            return true;
        }

        Path addOnLibsDir = getAddOnLibsDir(addOn);
        try {
            deleteDir(addOnLibsDir);
        } catch (IOException e) {
            LOGGER.error("An error occurred while uninstalling libraries for {}", addOn, e);
            return false;
        }

        Path addOnDataDir = addOnLibsDir.getParent();
        try (Stream<Path> entries = Files.list(addOnDataDir)) {
            if (!entries.findAny().isPresent()) {
                Files.delete(addOnDataDir);
            }
        } catch (IOException e) {
            LOGGER.warn("An error occurred while removing the directory {}", addOnDataDir, e);
            return false;
        }

        return true;
    }

    private static void deleteDir(Path dir) throws IOException {
        if (Files.notExists(dir)) {
            return;
        }

        Files.walkFileTree(
                dir,
                new SimpleFileVisitor<Path>() {

                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                            throws IOException {
                        Files.delete(file);
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult postVisitDirectory(Path dir, IOException e)
                            throws IOException {
                        if (e != null) {
                            throw e;
                        }
                        Files.delete(dir);
                        return FileVisitResult.CONTINUE;
                    }
                });
    }

    public static void installMissingAddOnFiles(AddOnClassLoader addOnClassLoader, AddOn addOn) {
        installAddOnFiles(addOnClassLoader, addOn, false);
    }

    public static void updateAddOnFiles(AddOnClassLoader addOnClassLoader, AddOn addOn) {
        installAddOnFiles(addOnClassLoader, addOn, true);
    }

    private static void installAddOnFiles(
            AddOnClassLoader addOnClassLoader, AddOn addOn, boolean overwrite) {
        List<String> fileNames = addOn.getFiles();

        if (fileNames == null || fileNames.isEmpty()) {
            return;
        }
        for (String name : fileNames) {
            File outfile = new File(Constant.getZapHome(), name);

            if (!overwrite && outfile.exists()) {

                continue;
            }
            if (!outfile.getParentFile().exists() && !outfile.getParentFile().mkdirs()) {
                LOGGER.error(
                        "Failed to create directories for add-on {}: {}",
                        addOn,
                        outfile.getAbsolutePath());
                continue;
            }

            LOGGER.debug("Installing file: {}", name);
            URL fileURL = addOnClassLoader.findResource(name);
            if (fileURL == null) {
                LOGGER.error("File not found in add-on {}: {}", addOn, name);
                continue;
            }
            try (InputStream in = fileURL.openStream();
                    OutputStream out = new FileOutputStream(outfile)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            } catch (IOException e) {
                LOGGER.error(
                        "Failed to install a file from add-on {}: {}",
                        addOn,
                        outfile.getAbsolutePath(),
                        e);
            }
        }
        Control.getSingleton().getExtensionLoader().addonFilesAdded();
    }

    private static void validateCallbackNotNull(AddOnUninstallationProgressCallback callback) {
        Validate.notNull(callback, "Parameter callback must not be null.");
    }

    @Deprecated
    public static boolean uninstallAddOnFiles(
            AddOn addOn, AddOnUninstallationProgressCallback callback) {
        return uninstallAddOnFiles(addOn, callback, null);
    }

    @Deprecated
    public static boolean uninstallAddOnFiles(
            AddOn addOn, AddOnUninstallationProgressCallback callback, Set<AddOn> installedAddOns) {
        return uninstallAddOnFiles(addOn, callback, installedAddOns, null);
    }

    public static boolean uninstallAddOnFiles(
            AddOn addOn,
            AddOnUninstallationProgressCallback callback,
            Set<AddOn> installedAddOns,
            PostponedTasksRunner postponedTasks) {
        Validate.notNull(addOn, "Parameter addOn must not be null.");
        validateCallbackNotNull(callback);

        List<String> fileNames =
                getFilesSafeForUninstall(
                        addOn, installedAddOns == null ? Collections.emptySet() : installedAddOns);
        if (fileNames.isEmpty()) {
            return true;
        }

        callback.filesWillBeRemoved(fileNames.size());
        boolean uninstalledWithoutErrors = true;
        for (String name : fileNames) {
            if (name == null) {
                continue;
            }
            LOGGER.debug("Uninstall file: {}", name);
            File file = new File(Constant.getZapHome(), name);
            try {
                File parent = file.getParentFile();
                if (file.exists() && !file.delete()) {
                    LOGGER.error("Failed to delete: {}", file.getAbsolutePath());
                    uninstalledWithoutErrors = false;
                    if (postponedTasks != null) {
                        postponedTasks.addDeleteFileTask(file.toPath());
                    }
                }
                callback.fileRemoved();
                if (parent.isDirectory() && parent.list().length == 0) {
                    LOGGER.debug("Deleting: {}", parent.getAbsolutePath());
                    if (!parent.delete()) {

                        LOGGER.debug("Failed to delete: {}", parent.getAbsolutePath());
                    }
                }
                deleteEmptyDirsCreatedForAddOnFiles(file);
            } catch (Exception e) {
                LOGGER.error("Failed to uninstall file {}", file.getAbsolutePath(), e);
            }
        }

        Control.getSingleton().getExtensionLoader().addonFilesRemoved();

        return uninstalledWithoutErrors;
    }

    private static List<String> getFilesSafeForUninstall(AddOn addOn, Set<AddOn> installedAddOns) {
        if (addOn.getFiles() == null || addOn.getFiles().isEmpty()) {
            return Collections.emptyList();
        }

        List<String> files = new ArrayList<>(addOn.getFiles());
        installedAddOns.forEach(
                installedAddOn -> {
                    if (installedAddOn == addOn) {
                        return;
                    }

                    List<String> addOnFiles = installedAddOn.getFiles();
                    if (addOnFiles == null || addOnFiles.isEmpty()) {
                        return;
                    }

                    files.removeAll(addOnFiles);
                });
        return files;
    }

    private static void deleteEmptyDirsCreatedForAddOnFiles(File file) {
        if (file == null) {
            return;
        }
        File currentFile = file;

        while (currentFile != null && !currentFile.exists()) {
            currentFile = currentFile.getParentFile();
        }
        String root = new File(Constant.getZapHome()).getAbsolutePath();
        while (currentFile != null && currentFile.exists()) {
            if (currentFile.getAbsolutePath().startsWith(root)
                    && currentFile.getAbsolutePath().length() > root.length()) {
                deleteEmptyDirs(currentFile);
                currentFile = currentFile.getParentFile();
            } else {

                break;
            }
        }
    }

    private static void deleteEmptyDirs(File dir) {
        LOGGER.debug("Deleting dir {}", dir.getAbsolutePath());
        for (File d : dir.listFiles()) {
            if (d.isDirectory()) {
                deleteEmptyDirs(d);
            }
        }
        if (!dir.delete()) {
            LOGGER.debug("Failed to delete: {}", dir.getAbsolutePath());
        }
    }
}
