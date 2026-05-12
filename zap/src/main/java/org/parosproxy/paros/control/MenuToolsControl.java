package org.parosproxy.paros.control;

import javax.swing.JOptionPane;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.view.OptionsDialog;
import org.parosproxy.paros.view.View;

public class MenuToolsControl {

    private static final Logger LOGGER = LogManager.getLogger(MenuToolsControl.class);

    private View view = null;
    private Model model = null;
    private Control control = null;

    public MenuToolsControl() {

        view = View.getSingleton();
        model = Model.getSingleton();
        control = Control.getSingleton();
    }

    public MenuToolsControl(Model model, View view, Control control) {

        this.model = model;
        this.view = view;
        this.control = control;
    }

    public void options() {
        this.options(null);
    }

    public void options(String panel) {
        OptionsDialog dialog =
                view.getOptionsDialog(Constant.messages.getString("options.dialog.title"));
        dialog.initParam(model.getOptionsParam());

        int result = dialog.showDialog(false, panel);
        if (result == JOptionPane.OK_OPTION) {
            try {
                model.getOptionsParam().getConfig().save();
            } catch (ConfigurationException e) {
                LOGGER.error(e.getMessage(), e);
                view.showWarningDialog(
                        Constant.messages.getString("menu.tools.options.errorSavingOptions"));
                return;
            }

            control.getExtensionLoader().optionsChangedAllPlugin(model.getOptionsParam());

            view.getMainFrame().applyViewOptions();
        }
    }
}
