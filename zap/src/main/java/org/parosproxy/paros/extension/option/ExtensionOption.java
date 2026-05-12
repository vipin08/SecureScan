package org.parosproxy.paros.extension.option;

import javax.swing.JCheckBoxMenuItem;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.zaproxy.zap.extension.autoupdate.OptionsCheckForUpdatesPanel;
import org.zaproxy.zap.extension.lang.OptionsLangPanel;

public class ExtensionOption extends ExtensionAdaptor {

    private static final String NAME = "ExtensionViewOption";

    private JCheckBoxMenuItem menuViewImage = null;
    private OptionsViewPanel optionsViewPanel = null;
    private OptionsCheckForUpdatesPanel optionsCheckForUpdatesPanel = null;
    private OptionsLangPanel optionsLangPanel = null;

    private OptionsDatabasePanel optionsDatabasePanel = null;

    private OptionsJvmPanel optionsJvmPanel = null;

    public ExtensionOption() {
        super(NAME);
        this.setOrder(2);
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("options.name");
    }

    @SuppressWarnings("deprecation")
    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);
        if (getView() != null) {
            extensionHook.getHookMenu().addViewMenuItem(getMenuViewImage());

            extensionHook.getHookView().addOptionPanel(getOptionsViewPanel());
            extensionHook.getHookView().addOptionPanel(getOptionsCheckForUpdatesPanel());
            extensionHook.getHookView().addOptionPanel(getOptionsLangPanel());

            extensionHook.getHookView().addOptionPanel(getOptionsDatabasePanel());
            extensionHook.getHookView().addOptionPanel(getOptionsJvmPanel());
        }
    }

    private JCheckBoxMenuItem getMenuViewImage() {
        if (menuViewImage == null) {
            menuViewImage = new JCheckBoxMenuItem();
            menuViewImage.setText(
                    Constant.messages.getString("menu.view.enableImage")); 
            menuViewImage.addItemListener(
                    new java.awt.event.ItemListener() {
                        @Override
                        public void itemStateChanged(java.awt.event.ItemEvent e) {
                            getModel()
                                    .getOptionsParam()
                                    .getViewParam()
                                    .setProcessImages(getMenuViewImage().getState() ? 1 : 0);
                        }
                    });
        }
        return menuViewImage;
    }

    private OptionsViewPanel getOptionsViewPanel() {
        if (optionsViewPanel == null) {
            optionsViewPanel = new OptionsViewPanel();
        }
        return optionsViewPanel;
    }

    private OptionsCheckForUpdatesPanel getOptionsCheckForUpdatesPanel() {
        if (optionsCheckForUpdatesPanel == null) {
            optionsCheckForUpdatesPanel = new OptionsCheckForUpdatesPanel();
        }
        return optionsCheckForUpdatesPanel;
    }

    private OptionsLangPanel getOptionsLangPanel() {
        if (optionsLangPanel == null) {
            optionsLangPanel = new OptionsLangPanel();
        }
        return optionsLangPanel;
    }

    private OptionsDatabasePanel getOptionsDatabasePanel() {
        if (optionsDatabasePanel == null) {
            optionsDatabasePanel = new OptionsDatabasePanel();
        }
        return optionsDatabasePanel;
    }

    private OptionsJvmPanel getOptionsJvmPanel() {
        if (optionsJvmPanel == null) {
            optionsJvmPanel = new OptionsJvmPanel();
        }
        return optionsJvmPanel;
    }

    @Override
    public boolean isCore() {

        return true;
    }

    @Override
    public String getAuthor() {
        return Constant.PAROS_TEAM;
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }
}
