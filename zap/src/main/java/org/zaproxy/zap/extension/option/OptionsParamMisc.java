package org.zaproxy.zap.extension.option;

import org.parosproxy.paros.common.AbstractParam;

@Deprecated
public class OptionsParamMisc extends AbstractParam {

    private static final String SAVE_DIR = "misc.saveDir";

    private String saveDirectory = "";

    public OptionsParamMisc() {}

    @Override
    protected void parse() {

        saveDirectory = getConfig().getString(SAVE_DIR);
    }

    public String getSaveDirectory() {
        return saveDirectory;
    }

    public void setSaveDirectory(String saveDirectory) {
        this.saveDirectory = saveDirectory;
        getConfig().setProperty(SAVE_DIR, saveDirectory);
    }
}
