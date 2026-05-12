package org.zaproxy.zap.utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.text.WordUtils;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.ZAP;
import org.zaproxy.zap.control.AddOn;
import org.zaproxy.zap.control.AddOnLoader;
import org.zaproxy.zap.control.ExtensionFactory;

public final class ZapSupportUtils {

    private static final String NEWLINE = System.lineSeparator();

    private ZapSupportUtils() {}

    public static String getProductName() {
        return Constant.PROGRAM_NAME;
    }

    public static String getVersion() {
        return Constant.messages.getString("support.version.label")
                + " "
                + Constant.PROGRAM_VERSION;
    }

    public static String getZapHomeDirectory() {
        return Constant.messages.getString("support.home.directory.label")
                + " "
                + Constant.getZapHome();
    }

    public static String getZapInstallDirectory() {
        return Constant.messages.getString("support.install.directory.label")
                + " "
                + Constant.getZapInstall();
    }

    public static String getOperatingSystem() {
        return Constant.messages.getString("support.operating.system.label")
                + " "
                + System.getProperty("os.name");
    }

    public static String getArch() {
        return Constant.messages.getString("support.arch.label")
                + " "
                + System.getProperty("os.arch");
    }

    public static String getCpuCores() {
        return Constant.messages.getString("support.cpucores.label")
                + " "
                + Runtime.getRuntime().availableProcessors();
    }

    public static String getMaxMemory() {
        return Constant.messages.getString("support.maxmem.label")
                + " "
                + FileUtils.byteCountToDisplaySize(Runtime.getRuntime().maxMemory());
    }

    public static String getJavaVersionVendor() {
        String javaVersion = System.getProperty("java.version");
        String javaVendor = System.getProperty("java.vendor");
        return Constant.messages.getString("support.java.version.label")
                + " "
                + javaVendor
                + " "
                + javaVersion;
    }

    public static String getLocaleDisplay() {
        return Constant.messages.getString("support.locale.display.label")
                + " "
                + Locale.getDefault(Locale.Category.DISPLAY);
    }

    public static String getLocaleFormat() {
        return Constant.messages.getString("support.locale.format.label")
                + " "
                + Locale.getDefault(Locale.Category.FORMAT);
    }

    public static String getLocaleSystem() {
        return Constant.messages.getString("support.locale.system.label")
                + " "
                + Constant.getSystemsLocale();
    }

    public static String getLookAndFeel() {
        LookAndFeel laf = UIManager.getLookAndFeel();
        String strLaf;
        if (laf != null) {
            strLaf = laf.getName() + " (" + laf.getClass().getCanonicalName() + ")";
        } else {
            strLaf = "[null]";
        }
        return Constant.messages.getString("support.laf.label") + " " + strLaf;
    }

    public static String getInstalledAddons() {
        AddOnLoader addOnLoader = ExtensionFactory.getAddOnLoader();
        List<AddOn> sortedAddOns =
                new ArrayList<>(addOnLoader.getAddOnCollection().getInstalledAddOns());
        Collections.sort(
                sortedAddOns,
                new Comparator<AddOn>() {

                    @Override
                    public int compare(AddOn addOn, AddOn otherAddOn) {
                        return addOn.getId().compareTo(otherAddOn.getId());
                    }
                });
        return Constant.messages.getString("support.installed.addons.label") + " " + sortedAddOns;
    }

    public static String getDefaultCharset() {
        return Constant.messages.getString("support.charset.default.label")
                + " "
                + Charset.defaultCharset();
    }

    public static String getAll(boolean formatted) {
        StringBuilder installedAddons = new StringBuilder(200);
        if (formatted) {
            installedAddons.append(NEWLINE);
            installedAddons.append(WordUtils.wrap(getInstalledAddons(), 60)).append(NEWLINE);
            installedAddons.append(NEWLINE);
        } else {
            installedAddons.append(getInstalledAddons()).append(NEWLINE);
        }

        StringBuilder supportDetailsBuilder = new StringBuilder(300);

        supportDetailsBuilder.append(getProductName()).append(NEWLINE);
        supportDetailsBuilder.append(getVersion()).append(NEWLINE);
        supportDetailsBuilder.append(installedAddons);
        supportDetailsBuilder.append(getOperatingSystem()).append(NEWLINE);
        supportDetailsBuilder.append(getArch()).append(NEWLINE);
        supportDetailsBuilder.append(getCpuCores()).append(NEWLINE);
        supportDetailsBuilder.append(getMaxMemory()).append(NEWLINE);
        supportDetailsBuilder.append(getJavaVersionVendor()).append(NEWLINE);
        supportDetailsBuilder.append(getLocaleSystem()).append(NEWLINE);
        supportDetailsBuilder.append(getLocaleDisplay()).append(NEWLINE);
        supportDetailsBuilder.append(getLocaleFormat()).append(NEWLINE);
        supportDetailsBuilder.append(getDefaultCharset()).append(NEWLINE);
        supportDetailsBuilder.append(getZapHomeDirectory()).append(NEWLINE);
        supportDetailsBuilder.append(getZapInstallDirectory()).append(NEWLINE);
        supportDetailsBuilder.append(getLookAndFeel()).append(NEWLINE);

        return supportDetailsBuilder.toString();
    }

    private static void addFileToZip(ZipOutputStream zipOut, String name, String contents)
            throws IOException {
        ZipEntry zipEntry = new ZipEntry(name);
        zipOut.putNextEntry(zipEntry);
        zipOut.write(contents.getBytes());
    }

    public static int saveSbomZip(File file) throws IOException {
        int count = 0;
        try (FileOutputStream fos = new FileOutputStream(file);
                ZipOutputStream zipOut = new ZipOutputStream(fos)) {

            try (InputStream is = ZAP.class.getResourceAsStream("/bom.json")) {
                if (is != null) {
                    addFileToZip(
                            zipOut,
                            "zap-core-bom.json",
                            IOUtils.toString(is, StandardCharsets.UTF_8));
                    count++;
                }
            }

            List<AddOn> addOns =
                    ExtensionFactory.getAddOnLoader().getAddOnCollection().getInstalledAddOns();
            for (AddOn addOn : addOns) {
                String sbom = addOn.getSbom();
                if (sbom != null) {
                    addFileToZip(zipOut, addOn.getId() + "-bom.json", sbom);
                    count++;
                }
            }
        }
        return count;
    }
}
