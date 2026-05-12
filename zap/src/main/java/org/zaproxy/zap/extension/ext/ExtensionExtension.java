package org.zaproxy.zap.extension.ext;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.extension.CommandLineArgument;
import org.parosproxy.paros.extension.CommandLineListener;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;

public class ExtensionExtension extends ExtensionAdaptor implements CommandLineListener {

    public static final String NAME = "ExtensionExtension";

    private OptionsExtensionPanel optionsExceptionsPanel = null;

    public ExtensionExtension() {
        super();
        initialize();
    }

    private void initialize() {
        this.setName(NAME);

    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("ext.name");
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);

        if (getView() != null) {
            extensionHook.getHookView().addOptionPanel(getOptionsExtensionPanel());
        }
    }

    private OptionsExtensionPanel getOptionsExtensionPanel() {
        if (optionsExceptionsPanel == null) {
            optionsExceptionsPanel = new OptionsExtensionPanel(this);
        }
        return optionsExceptionsPanel;
    }

    public void enableExtension(String name, boolean enable) {
        ExtensionParam extParam = getModel().getOptionsParam().getExtensionParam();
        Map<String, Boolean> extensionsState = extParam.getExtensionsState();
        extensionsState.put(name, enable);
        extParam.setExtensionsState(extensionsState);
    }

    @Override
    public boolean isCore() {
        return true;
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public String getDescription() {
        return Constant.messages.getString("ext.desc");
    }

    @Override
    public void execute(CommandLineArgument[] args) {

    }

    @Override
    public boolean handleFile(File file) {

        Control.getSingleton().openSession(file, null);
        return true;
    }

    @Override
    public List<String> getHandledExtensions() {

        List<String> exts = new ArrayList<>();
        exts.add("session");
        return exts;
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }
}
