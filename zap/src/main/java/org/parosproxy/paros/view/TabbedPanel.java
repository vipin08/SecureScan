package org.parosproxy.paros.view;

import javax.swing.JTabbedPane;
import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.view.ComponentMaximiser;
import org.zaproxy.zap.view.ComponentMaximiserMouseListener;

@SuppressWarnings("serial")
public class TabbedPanel extends JTabbedPane {

    private static final long serialVersionUID = 8927990541854169615L;

    private ComponentMaximiserMouseListener componentMaximiserML;

    public TabbedPanel() {
        super();
        componentMaximiserML =
                new ComponentMaximiserMouseListener(
                        Model.getSingleton().getOptionsParam().getViewParam());
        initialize();
    }

    private void initialize() {
        if (Model.getSingleton().getOptionsParam().getViewParam().getWmUiHandlingOption() == 0) {
            this.setSize(225, 145);
        }
        this.addMouseListener(componentMaximiserML);
    }

    public void setAlternativeParent(java.awt.Container alternativeParent) {
        ComponentMaximiser maximiser =
                alternativeParent != null ? new ComponentMaximiser(alternativeParent) : null;
        componentMaximiserML.setComponentMaximiser(maximiser);
    }

    public boolean isInAlternativeParent() {
        ComponentMaximiser maximiser = componentMaximiserML.getComponentMaximiser();
        if (maximiser == null) {
            return false;
        }
        return maximiser.isComponentMaximised();
    }

    public void alternateParent() {
        componentMaximiserML.triggerMaximisation(this);
    }
}
