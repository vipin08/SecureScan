package org.parosproxy.paros.view;

import javax.swing.JPanel;
import org.parosproxy.paros.model.Model;

public abstract class AbstractParamPanel extends JPanel {

    private static final long serialVersionUID = 3245127348676340802L;

    public AbstractParamPanel() {
        super();
        initialize();
    }

    private void initialize() {
        if (Model.getSingleton().getOptionsParam().getViewParam().getWmUiHandlingOption() == 0) {
            this.setSize(500, 375);
        }
    }

    public abstract void initParam(Object obj);

    public void validateParam(Object obj) throws Exception {

    }

    public abstract void saveParam(Object obj) throws Exception;

    public String getHelpIndex() {
        return null;
    }

    public void onShow() {}

    public void onHide() {}

    public void reset() {}
}
