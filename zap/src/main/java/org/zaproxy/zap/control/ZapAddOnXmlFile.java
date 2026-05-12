package org.zaproxy.zap.control;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.apache.commons.configuration.HierarchicalConfiguration;

public class ZapAddOnXmlFile extends BaseZapAddOnXmlData {

    private static final String ASCANRULE_ELEMENT = "ascanrule";
    private static final String ASCANRULES_ALL_ELEMENTS = "ascanrules." + ASCANRULE_ELEMENT;
    private static final String PSCANRULE_ELEMENT = "pscanrule";
    private static final String PSCANRULES_ALL_ELEMENTS = "pscanrules." + PSCANRULE_ELEMENT;
    private static final String FILE_ELEMENT = "file";
    private static final String FILES_ALL_ELEMENTS = "files." + FILE_ELEMENT;
    private static final String LIB_ELEMENT = "lib";
    private static final String LIBS_ALL_ELEMENTS = "libs." + LIB_ELEMENT;
    private static final String BUNDLE_ELEMENT = "bundle";
    private static final String BUNDLE_PREFIX_ATT = "bundle[@prefix]";
    private static final String HELPSET_ELEMENT = "helpset";
    private static final String HELPSET_LOCALE_TOKEN_ATT = "helpset[@localetoken]";

    private List<String> ascanrules;
    private List<String> pscanrules;
    private List<String> files;
    private List<String> libs;

    private String bundleBaseName;
    private String bundlePrefix;
    private String helpSetBaseName;
    private String helpSetLocaleToken;

    public ZapAddOnXmlFile(InputStream is) throws IOException {
        super(is);
    }

    @Override
    protected void readAdditionalData(HierarchicalConfiguration zapAddOnXml) {
        ascanrules = getStrings(zapAddOnXml, ASCANRULES_ALL_ELEMENTS, ASCANRULE_ELEMENT);
        pscanrules = getStrings(zapAddOnXml, PSCANRULES_ALL_ELEMENTS, PSCANRULE_ELEMENT);
        files = getStrings(zapAddOnXml, FILES_ALL_ELEMENTS, FILE_ELEMENT);
        libs = getStrings(zapAddOnXml, LIBS_ALL_ELEMENTS, LIB_ELEMENT);

        bundleBaseName = zapAddOnXml.getString(BUNDLE_ELEMENT, "");
        bundlePrefix = zapAddOnXml.getString(BUNDLE_PREFIX_ATT, "");
        helpSetBaseName = zapAddOnXml.getString(HELPSET_ELEMENT, "");
        helpSetLocaleToken = zapAddOnXml.getString(HELPSET_LOCALE_TOKEN_ATT, "");
    }

    public List<String> getAscanrules() {
        return ascanrules;
    }

    public List<String> getPscanrules() {
        return pscanrules;
    }

    public List<String> getFiles() {
        return files;
    }

    public List<String> getLibs() {
        return libs;
    }

    public String getBundleBaseName() {
        return bundleBaseName;
    }

    public String getBundlePrefix() {
        return bundlePrefix;
    }

    public String getHelpSetBaseName() {
        return helpSetBaseName;
    }

    public String getHelpSetLocaleToken() {
        return helpSetLocaleToken;
    }
}
