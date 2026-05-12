package org.zaproxy.zap.extension.globalexcludeurl;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.model.Model;

@SuppressWarnings("removal")
@Deprecated(since = "2.13.0", forRemoval = true)
public class ExtensionGlobalExcludeURL extends ExtensionAdaptor {

    public static final String NAME = "ExtensionGlobalExcludeURL";
    public static final String TAG = "GlobalExcludeURL";

    private OptionsGlobalExcludeURLPanel optionsGlobalExcludeURLPanel = null;

    public ExtensionGlobalExcludeURL() {
        super();
        initialize();
    }

    private void initialize() {
        this.setName(NAME);
        this.setOrder(969); 
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("globalexcludeurl.name");
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);

        if (getView() != null) {
            extensionHook.getHookView().addOptionPanel(getOptionsGlobalExcludeURLPanel());

        }

    }

    private OptionsGlobalExcludeURLPanel getOptionsGlobalExcludeURLPanel() {
        if (optionsGlobalExcludeURLPanel == null) {
            optionsGlobalExcludeURLPanel = new OptionsGlobalExcludeURLPanel();
        }
        return optionsGlobalExcludeURLPanel;
    }

    protected GlobalExcludeURLParam getParam() {
        return Model.getSingleton().getOptionsParam().getGlobalExcludeURLParam();
    }

    @Override
    public void optionsLoaded() {
        GlobalExcludeURLParam geup = getParam();
        geup.parse();
    }

    @Override
    public String getAuthor() {
        return "Jay Ball @ Aspect Security";
    }

    @Override
    public String getDescription() {
        return Constant.messages.getString("globalexcludeurl.desc");
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }
}
