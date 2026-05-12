package org.zaproxy.zap.control;

import java.io.File;
import java.net.URI;
import java.net.URL;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

public class AddOnCollection {

    public enum Platform {
        daily,
        windows,
        linux,
        mac
    }

    private static final Logger LOGGER = LogManager.getLogger(AddOnCollection.class);
    private ZapRelease zapRelease = null;
    private List<AddOn> addOns = new ArrayList<>();
    private List<String> mandatoryAddOns = List.of();
    private File downloadDir = new File(Constant.FOLDER_LOCAL_PLUGIN);
    private Platform platform;

    public AddOnCollection(ZapXmlConfiguration config, Platform platform) {
        this(config, platform, true);
    }

    public AddOnCollection(
            ZapXmlConfiguration config,
            Platform platform,
            boolean allowAddOnsWithDependencyIssues) {
        this.platform = platform;
        this.load(config);

        if (!allowAddOnsWithDependencyIssues) {
            List<AddOn> checkedAddOns = new ArrayList<>(addOns);
            List<AddOn> runnableAddOns = new ArrayList<>(addOns.size());
            while (!checkedAddOns.isEmpty()) {
                AddOn addOn = checkedAddOns.remove(0);

                AddOn.AddOnRunRequirements requirements =
                        addOn.calculateInstallRequirements(addOns);
                if (requirements.hasDependencyIssue()) {
                    if (LOGGER.isDebugEnabled()) {
                        LOGGER.debug(
                                "Ignoring add-on {} because of dependency issue: {}",
                                addOn.getName(),
                                AddOnRunIssuesUtils.getDependencyIssue(requirements));
                    }
                    if (AddOn.AddOnRunRequirements.DependencyIssue.CYCLIC
                            == requirements.getDependencyIssue()) {
                        @SuppressWarnings("unchecked")
                        Set<AddOn> cyclicChain =
                                (Set<AddOn>) requirements.getDependencyIssueDetails().get(0);
                        checkedAddOns.removeAll(cyclicChain);
                    }
                } else if (requirements.hasExtensionsWithRunningIssues()) {
                    if (LOGGER.isDebugEnabled()) {
                        LOGGER.debug(
                                "Ignoring add-on {} because of dependency issue in an extension: {}",
                                addOn.getName(),
                                AddOnRunIssuesUtils.getDependencyIssue(requirements));
                    }
                } else {
                    runnableAddOns.add(addOn);
                }
            }
            addOns = runnableAddOns;
        }
    }

    private void load(ZapXmlConfiguration config) {
        try {

            String version = config.getString("core.version");
            if (Platform.daily.equals(platform)) {

                version = config.getString("core.daily-version", version);
            } else if (Constant.isKali()) {
                version = config.getString("core.kali-version", version);
            }
            if (version != null && version.length() > 0) {
                String relUrlStr = config.getString("core.relnotes-url", null);
                URL relUrl = null;
                if (relUrlStr != null) {
                    relUrl = new URI(relUrlStr).toURL();
                }

                String platformPrefix = "core." + platform.name() + ".";
                this.zapRelease =
                        new ZapRelease(
                                version,
                                new URI(config.getString(platformPrefix + "url")).toURL(),
                                config.getString(platformPrefix + "file"),
                                config.getLong(platformPrefix + "size"),
                                config.getString("core.relnotes"),
                                relUrl,
                                config.getString(platformPrefix + "hash"));
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }

        try {

            String[] addOnIds = config.getStringArray("addon");
            for (String id : addOnIds) {
                LOGGER.debug("Found add-on {}", id);

                AddOn ao;
                try {
                    ao = new AddOn(id, downloadDir, config.configurationAt("addon_" + id));
                    ao.setInstallationStatus(AddOn.InstallationStatus.AVAILABLE);
                } catch (Exception e) {
                    LOGGER.warn("Failed to create add-on for {}", id, e);
                    continue;
                }
                if (ao.canLoadInCurrentVersion()) {
                    addAddOnImpl(ao);
                } else {
                    LOGGER.debug("Ignoring add-on {} can't load in this version", ao.getName());
                }
            }

        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public AddOnCollection(File[] dirs) {
        if (dirs != null) {
            for (File dir : dirs) {
                try {
                    this.addDirectory(dir);
                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }
    }

    private void addDirectory(File dir) throws Exception {
        if (dir == null) {
            LOGGER.error("Null directory supplied");
            return;
        }
        if (!dir.exists()) {
            LOGGER.warn(
                    "Skipping enumeration of add-ons, the directory does not exist: {}",
                    dir.getAbsolutePath());
            return;
        }
        if (!dir.isDirectory()) {
            LOGGER.warn("Not a directory: {}", dir.getAbsolutePath());
            return;
        }

        try (DirectoryStream<Path> addOnFiles =
                Files.newDirectoryStream(dir.toPath(), "*" + AddOn.FILE_EXTENSION)) {
            for (Path addOnFile : addOnFiles) {
                AddOn.createAddOn(addOnFile)
                        .ifPresent(
                                ao -> {
                                    boolean add = true;
                                    for (AddOn addOn : addOns) {
                                        if (ao.isSameAddOn(addOn)) {
                                            if (ao.isUpdateTo(addOn)) {
                                                if (ao.canLoadInCurrentVersion()) {

                                                    LOGGER.debug(
                                                            "Add-on {} version {} superseded by {}",
                                                            addOn.getId(),
                                                            addOn.getVersion(),
                                                            ao.getVersion());
                                                    addOns.remove(addOn);
                                                } else {
                                                    LOGGER.debug(
                                                            "Ignoring newer add-on {} version {} because of ZAP version constraints; Not before={} Not from={} Current Version={}",
                                                            ao.getId(),
                                                            ao.getVersion(),
                                                            ao.getNotBeforeVersion(),
                                                            ao.getNotFromVersion(),
                                                            Constant.PROGRAM_VERSION);
                                                    add = false;
                                                }
                                            } else {

                                                LOGGER.debug(
                                                        "Add-on {} version {} not latest.",
                                                        ao.getId(),
                                                        ao.getVersion());
                                                add = false;
                                            }
                                            break;
                                        }
                                    }
                                    if (add) {
                                        LOGGER.debug(
                                                "Found add-on {} version {}",
                                                ao.getId(),
                                                ao.getVersion());
                                        addAddOnImpl(ao);
                                    }
                                });
            }
        }
    }

    public List<AddOn> getAddOns() {
        return this.addOns;
    }

    public List<AddOn> getInstalledAddOns() {
        List<AddOn> installedAddOns = new ArrayList<>(addOns.size());
        for (AddOn addOn : addOns) {
            if (AddOn.InstallationStatus.INSTALLED == addOn.getInstallationStatus()) {
                installedAddOns.add(addOn);
            }
        }
        return installedAddOns;
    }

    public AddOn getAddOn(String id) {
        for (AddOn addOn : addOns) {
            if (addOn.getId().equals(id)) {
                return addOn;
            }
        }
        return null;
    }

    public List<AddOn> getUpdatedAddOns(AddOnCollection aoc) {
        List<AddOn> updatedAddOns = new ArrayList<>();

        for (AddOn ao : aoc.getAddOns()) {
            for (AddOn addOn : addOns) {
                try {
                    if (ao.isSameAddOn(addOn) && ao.isUpdateTo(addOn)) {

                        updatedAddOns.add(ao);
                    }
                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }
        return updatedAddOns;
    }

    public List<AddOn> getNewAddOns(AddOnCollection aoc) {
        List<AddOn> newAddOns = new ArrayList<>();

        for (AddOn ao : aoc.getAddOns()) {
            boolean isNew = true;
            for (AddOn addOn : addOns) {
                try {
                    if (ao.isSameAddOn(addOn)) {
                        isNew = false;
                        break;
                    }
                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
            if (isNew) {
                newAddOns.add(ao);
            }
        }
        return newAddOns;
    }

    public ZapRelease getZapRelease() {
        return zapRelease;
    }

    public boolean includesAddOn(String id) {
        boolean inc = false;
        for (AddOn addOn : addOns) {
            if (addOn.getId().equals(id)) {
                return true;
            }
        }
        return inc;
    }

    public boolean addAddOn(AddOn ao) {
        if (this.includesAddOn(ao.getId())) {
            return false;
        }
        addAddOnImpl(ao);
        return true;
    }

    private void addAddOnImpl(AddOn ao) {
        ao.setMandatory(mandatoryAddOns.contains(ao.getId()));
        addOns.add(ao);
    }

    public boolean removeAddOn(AddOn ao) {
        for (AddOn addOn : addOns) {
            if (addOn.getId().equals(ao.getId())) {
                addOns.remove(addOn);
                return true;
            }
        }
        return false;
    }

    public void setMandatoryAddOns(List<String> mandatoryAddOns) {
        this.mandatoryAddOns = Objects.requireNonNull(mandatoryAddOns);

        mandatoryAddOns.forEach(
                id -> {
                    AddOn addOn = getAddOn(id);
                    if (addOn == null) {
                        String message =
                                "The mandatory add-on was not found: "
                                        + id
                                        + "\nRefer to https:
                        LOGGER.error(message);
                        throw new IllegalStateException(message);
                    }
                    addOn.setMandatory(true);
                });
    }
}
