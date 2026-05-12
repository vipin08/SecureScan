package org.zaproxy.zap.view;

import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.JToggleButton;

@SuppressWarnings("serial")
public class ZapToggleButton extends JToggleButton {

    private static final long serialVersionUID = 1L;

    private String defaultToolTipText;

    private String selectedToolTipText;

    private String disabledToolTipText;

    private String disabledSelectedToolTipText;

    private ToolTipTextUpdaterOnSelectionStateChange toolTipTextUpdaterOnSelectionStateChange;

    public ZapToggleButton() {
        super(null, null, false);
    }

    public ZapToggleButton(Icon icon) {
        super(null, icon, false);
    }

    public ZapToggleButton(Icon icon, boolean selected) {
        super(null, icon, selected);
    }

    public ZapToggleButton(String text) {
        super(text, null, false);
    }

    public ZapToggleButton(String text, boolean selected) {
        super(text, null, selected);
    }

    public ZapToggleButton(Action action) {
        super(action);
    }

    public ZapToggleButton(String text, Icon icon) {
        super(text, icon, false);
    }

    public ZapToggleButton(String text, Icon icon, boolean selected) {
        super(text, icon, selected);
    }

    @Override
    public void setEnabled(boolean b) {
        super.setEnabled(b);
        updateCurrentToolTipText();
    }

    private void updateCurrentToolTipText() {
        String toolTipText;
        final boolean disabled = !isEnabled();
        final boolean selected = isSelected();

        if (disabled && selected && disabledSelectedToolTipText != null) {
            toolTipText = disabledSelectedToolTipText;
        } else if (disabled && disabledToolTipText != null) {
            toolTipText = disabledToolTipText;
        } else if (selected && selectedToolTipText != null) {
            toolTipText = selectedToolTipText;
        } else {
            toolTipText = defaultToolTipText;
        }

        super.setToolTipText(toolTipText);
    }

    @Override
    public void setToolTipText(String text) {
        defaultToolTipText = text;
        updateCurrentToolTipText();
    }

    @Override
    public String getToolTipText() {
        return super.getToolTipText();
    }

    public String getDefaultToolTipText() {
        return defaultToolTipText;
    }

    public void setSelectedToolTipText(String text) {
        selectedToolTipText = text;
        addRemoveToolTipTextUpdaterOnSelectionStateChangeAsNeeded();
        updateCurrentToolTipText();
    }

    private void addRemoveToolTipTextUpdaterOnSelectionStateChangeAsNeeded() {
        if (selectedToolTipText == null && disabledSelectedToolTipText == null) {
            if (toolTipTextUpdaterOnSelectionStateChange != null) {
                removeItemListener(toolTipTextUpdaterOnSelectionStateChange);
                toolTipTextUpdaterOnSelectionStateChange = null;
            }
        } else if (toolTipTextUpdaterOnSelectionStateChange == null) {
            toolTipTextUpdaterOnSelectionStateChange =
                    new ToolTipTextUpdaterOnSelectionStateChange();
            addItemListener(toolTipTextUpdaterOnSelectionStateChange);
        }
    }

    public String getSelectedToolTipText() {
        return selectedToolTipText;
    }

    public void setDisabledToolTipText(String text) {
        disabledToolTipText = text;
        updateCurrentToolTipText();
    }

    public String getDisabledToolTipText() {
        return disabledToolTipText;
    }

    public void setDisabledSelectedToolTipText(String text) {
        disabledSelectedToolTipText = text;
        addRemoveToolTipTextUpdaterOnSelectionStateChangeAsNeeded();
        updateCurrentToolTipText();
    }

    public String getDisabledSelectedToolTipText() {
        return disabledSelectedToolTipText;
    }

    private class ToolTipTextUpdaterOnSelectionStateChange implements ItemListener {

        @Override
        public void itemStateChanged(ItemEvent evt) {
            if (ItemEvent.ITEM_STATE_CHANGED == evt.getID()) {
                updateCurrentToolTipText();
            }
        }
    }
}
