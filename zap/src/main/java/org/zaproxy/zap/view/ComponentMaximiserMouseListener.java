package org.zaproxy.zap.view;

import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JOptionPane;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.option.OptionsParamView;
import org.parosproxy.paros.view.View;

public class ComponentMaximiserMouseListener extends MouseAdapter {

    private static final Logger LOGGER =
            LogManager.getLogger(ComponentMaximiserMouseListener.class);

    private static final String DOUBLE_CLICK_WARN_MESSAGE =
            Constant.messages.getString("tab.doubleClick.warning");

    private final OptionsParamView viewOptions;

    private ComponentMaximiser componentMaximiser;

    public ComponentMaximiserMouseListener(OptionsParamView viewOptions) {
        this(viewOptions, null);
    }

    public ComponentMaximiserMouseListener(
            OptionsParamView viewOptions, ComponentMaximiser componentMaximiser) {
        if (viewOptions == null) {
            throw new IllegalArgumentException("Parameter viewOptions must not be null.");
        }
        this.viewOptions = viewOptions;
        setComponentMaximiser(componentMaximiser);
    }

    public void setComponentMaximiser(ComponentMaximiser componentMaximiser) {
        this.componentMaximiser = componentMaximiser;
    }

    public ComponentMaximiser getComponentMaximiser() {
        return componentMaximiser;
    }

    @Override
    public void mouseClicked(MouseEvent evt) {
        if (evt.getClickCount() == 2) {
            triggerMaximisation((Component) evt.getSource());
        }
    }

    public void triggerMaximisation(Component component) {
        if (componentMaximiser == null) {
            return;
        }

        if (componentMaximiser.isComponentMaximised()) {
            componentMaximiser.unmaximiseComponent();
        } else if (confirmMaximisation()) {
            componentMaximiser.maximiseComponent(component);
        }
    }

    private boolean confirmMaximisation() {
        if (!viewOptions.getWarnOnTabDoubleClick()) {
            return true;
        }

        if (View.getSingleton().showConfirmDialog(DOUBLE_CLICK_WARN_MESSAGE)
                != JOptionPane.OK_OPTION) {
            return false;
        }

        viewOptions.setWarnOnTabDoubleClick(false);
        try {
            viewOptions.getConfig().save();
        } catch (ConfigurationException e) {
            LOGGER.error(e.getMessage(), e);
        }
        return true;
    }
}
