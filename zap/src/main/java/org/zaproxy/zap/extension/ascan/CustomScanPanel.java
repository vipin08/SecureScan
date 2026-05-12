package org.zaproxy.zap.extension.ascan;

import org.parosproxy.paros.view.AbstractParamPanel;
import org.zaproxy.zap.model.Target;

public interface CustomScanPanel {

    String getLabel();

    AbstractParamPanel getPanel(boolean init);

    Target getTarget();

    String validateFields();

    Object[] getContextSpecificObjects();
}
