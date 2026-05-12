package org.zaproxy.zap.view;

import javax.swing.ButtonGroup;
import javax.swing.ButtonModel;

public class DeselectableButtonGroup extends ButtonGroup {

    private static final long serialVersionUID = 1L;

    @Override
    public void setSelected(ButtonModel m, boolean selected) {
        if (!selected && m == getSelection()) {
            clearSelection();
        } else {
            super.setSelected(m, selected);
        }
    }
}
