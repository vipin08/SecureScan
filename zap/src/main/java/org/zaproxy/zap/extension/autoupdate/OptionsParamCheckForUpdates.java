package org.zaproxy.zap.extension.autoupdate;

import java.io.File;
import java.security.InvalidParameterException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.common.AbstractParam;
import org.zaproxy.zap.extension.api.ZapApiIgnore;

public class OptionsParamCheckForUpdates extends AbstractParam {

    public static final String CHECK_ON_START = "start.checkForUpdates";
    public static final String DAY_LAST_CHECKED = "start.dayLastChecked";
    public static final String DAY_LAST_INSTALL_WARNED = "start.dayLastInstallWarned";
    public static final String DAY_LAST_UPDATE_WARNED = "start.dayLastUpdateWarned";
    public static final String DOWNLOAD_NEW_RELEASE = "start.downloadNewRelease";
    public static final String CHECK_ADDON_UPDATES = "start.checkAddonUpdates";
    public static final String INSTALL_ADDON_UPDATES = "start.installAddonUpdates";
    public static final String INSTALL_SCANNER_RULES = "start.installScannerRules";
    public static final String REPORT_RELEASE_ADDON = "start.reportReleaseAddons";
    public static final String REPORT_BETA_ADDON = "start.reportBetaAddons";
    public static final String REPORT_ALPHA_ADDON = "start.reportAlphaAddons";
    public static final String ADDON_DIRS = "start.addonDirs";
    public static final String DOWNLOAD_DIR = "start.downloadDir";

    private static String SDF_FORMAT = "yyyy-MM-dd";

    private boolean checkOnStart = true;
    private boolean downloadNewRelease = false;
    private boolean checkAddonUpdates = true;
    private boolean installAddonUpdates = false;
    private boolean installScannerRules = false;
    private boolean reportReleaseAddons = false;
    private boolean reportBetaAddons = false;
    private boolean reportAlphaAddons = false;
    private List<File> addonDirectories = new ArrayList<>();
    private File downloadDirectory = new File(Constant.FOLDER_LOCAL_PLUGIN);

    private String dayLastChecked = null;
    private String dayLastInstallWarned = null;
    private String dayLastUpdateWarned = null;
    private static final Logger LOGGER = LogManager.getLogger(OptionsParamCheckForUpdates.class);

    public OptionsParamCheckForUpdates() {}

    @Override
    protected void parse() {
        checkOnStart = getBoolean(CHECK_ON_START, true);
        dayLastChecked = getString(DAY_LAST_CHECKED, "");
        dayLastInstallWarned = getString(DAY_LAST_INSTALL_WARNED, "");
        dayLastUpdateWarned = getString(DAY_LAST_UPDATE_WARNED, "");

        downloadNewRelease = getBoolean(DOWNLOAD_NEW_RELEASE, false);
        checkAddonUpdates = getBoolean(CHECK_ADDON_UPDATES, true);
        installAddonUpdates = getBoolean(INSTALL_ADDON_UPDATES, false);
        installScannerRules = getBoolean(INSTALL_SCANNER_RULES, false);
        reportReleaseAddons = getBoolean(REPORT_RELEASE_ADDON, false);
        reportBetaAddons = getBoolean(REPORT_BETA_ADDON, false);
        reportAlphaAddons = getBoolean(REPORT_ALPHA_ADDON, false);
        for (Object dir : getConfig().getList(ADDON_DIRS)) {
            File f = new File(dir.toString());
            if (!f.exists()) {
                LOGGER.error("Add-on directory does not exist: {}", f.getAbsolutePath());
            } else if (!f.isDirectory()) {
                LOGGER.error("Add-on directory is not a directory: {}", f.getAbsolutePath());
            } else if (!f.canRead()) {
                LOGGER.error("Add-on directory not readable: {}", f.getAbsolutePath());
            } else {
                this.addonDirectories.add(f);
            }
        }
        setDownloadDirectory(
                new File(getString(DOWNLOAD_DIR, Constant.FOLDER_LOCAL_PLUGIN)), false);
    }

    public void setCheckOnStart(boolean checkOnStart) {
        this.checkOnStart = checkOnStart;
        getConfig().setProperty(CHECK_ON_START, checkOnStart);
        if (dayLastChecked.length() == 0) {
            dayLastChecked = "Never";
            getConfig().setProperty(DAY_LAST_CHECKED, dayLastChecked);
        }
    }

    public boolean isCheckOnStart() {
        return checkOnStart;
    }

    private SimpleDateFormat getSdf() {
        return new SimpleDateFormat(SDF_FORMAT);
    }

    @ZapApiIgnore
    public boolean checkOnStart() {
        if (!checkOnStart) {
            LOGGER.debug("isCheckForStart - false");
            return false;
        }
        String today = getSdf().format(new Date());
        if (today.equals(dayLastChecked)) {
            LOGGER.debug("isCheckForStart - already checked today");
            return false;
        }
        getConfig().setProperty(DAY_LAST_CHECKED, today);
        try {
            getConfig().save();
        } catch (ConfigurationException e) {
            LOGGER.error(e.getMessage(), e);
        }

        return true;
    }

    public Date getDayLastChecked() {
        try {
            return getSdf().parse(dayLastChecked);
        } catch (ParseException e) {

            return null;
        }
    }

    public Date getDayLastInstallWarned() {
        try {
            return getSdf().parse(dayLastInstallWarned);
        } catch (ParseException e) {

            return null;
        }
    }

    public Date getDayLastUpdateWarned() {
        try {
            return getSdf().parse(dayLastUpdateWarned);
        } catch (ParseException e) {

            return null;
        }
    }

    public void setDayLastInstallWarned() {
        getConfig().setProperty(DAY_LAST_INSTALL_WARNED, getSdf().format(new Date()));
        try {
            getConfig().save();
        } catch (ConfigurationException e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public void setDayLastUpdateWarned() {
        getConfig().setProperty(DAY_LAST_UPDATE_WARNED, getSdf().format(new Date()));
        try {
            getConfig().save();
        } catch (ConfigurationException e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public boolean isDownloadNewRelease() {
        return downloadNewRelease;
    }

    public void setDownloadNewRelease(boolean downloadNewRelease) {
        this.downloadNewRelease = downloadNewRelease;
        getConfig().setProperty(DOWNLOAD_NEW_RELEASE, this.downloadNewRelease);
    }

    public boolean isCheckAddonUpdates() {
        return checkAddonUpdates;
    }

    public void setCheckAddonUpdates(boolean checkAddonUpdates) {
        this.checkAddonUpdates = checkAddonUpdates;
        getConfig().setProperty(CHECK_ADDON_UPDATES, checkAddonUpdates);
    }

    public boolean isInstallAddonUpdates() {
        return installAddonUpdates;
    }

    public void setInstallAddonUpdates(boolean installAddonUpdates) {
        this.installAddonUpdates = installAddonUpdates;
        getConfig().setProperty(INSTALL_ADDON_UPDATES, installAddonUpdates);
    }

    public boolean isInstallScannerRules() {
        return installScannerRules;
    }

    public void setInstallScannerRules(boolean installScannerRules) {
        this.installScannerRules = installScannerRules;
        getConfig().setProperty(INSTALL_SCANNER_RULES, installScannerRules);
    }

    public boolean isReportReleaseAddons() {
        return reportReleaseAddons;
    }

    public void setReportReleaseAddons(boolean reportReleaseAddons) {
        this.reportReleaseAddons = reportReleaseAddons;
        getConfig().setProperty(REPORT_RELEASE_ADDON, reportReleaseAddons);
    }

    public boolean isReportBetaAddons() {
        return reportBetaAddons;
    }

    public void setReportBetaAddons(boolean reportBetaAddons) {
        this.reportBetaAddons = reportBetaAddons;
        getConfig().setProperty(REPORT_BETA_ADDON, reportBetaAddons);
    }

    public boolean isReportAlphaAddons() {
        return reportAlphaAddons;
    }

    public void setReportAlphaAddons(boolean reportAlphaAddons) {
        this.reportAlphaAddons = reportAlphaAddons;
        getConfig().setProperty(REPORT_ALPHA_ADDON, reportAlphaAddons);
    }

    public List<File> getAddonDirectories() {
        return addonDirectories;
    }

    public void setAddonDirectories(List<File> addonDirectories) {
        this.addonDirectories = addonDirectories;
        getConfig().setProperty(ADDON_DIRS, addonDirectories);
    }

    public File getDownloadDirectory() {
        return downloadDirectory;
    }

    public void setDownloadDirectory(File downloadDirectory) throws InvalidParameterException {
        setDownloadDirectory(downloadDirectory, true);
    }

    private void setDownloadDirectory(File downloadDirectory, boolean save)
            throws InvalidParameterException {
        if (!Constant.FOLDER_LOCAL_PLUGIN.equals(downloadDirectory.getAbsolutePath())) {

            boolean found = false;
            for (File f : this.addonDirectories) {
                if (f.equals(downloadDirectory)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                throw new InvalidParameterException(
                        "Directory must be the default one or one of the addonDirectories "
                                + downloadDirectory.getAbsolutePath());
            }
        }
        if (!downloadDirectory.canWrite()) {
            throw new InvalidParameterException(
                    "No write access to directory " + downloadDirectory.getAbsolutePath());
        }

        this.downloadDirectory = downloadDirectory;
        if (save) {
            getConfig().setProperty(DOWNLOAD_DIR, downloadDirectory.getAbsolutePath());
        }
    }
}
