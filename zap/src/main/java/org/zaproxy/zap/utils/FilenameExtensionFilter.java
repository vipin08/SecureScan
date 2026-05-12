package org.zaproxy.zap.utils;

import java.io.File;
import java.io.FilenameFilter;
import java.util.Locale;

public class FilenameExtensionFilter implements FilenameFilter {

    String ext;
    boolean ignoreCase = false;

    public FilenameExtensionFilter(String ext, boolean ignoreCase) {
        this.ignoreCase = ignoreCase;
        this.ext = ignoreCase ? ext.toLowerCase(Locale.ROOT) : ext;
    }

    @Override
    public boolean accept(File dir, String name) {
        if (ignoreCase) {
            return name.toLowerCase(Locale.ROOT).endsWith(ext);
        }
        return name.endsWith(ext);
    }
}
