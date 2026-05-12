package org.zaproxy.zap.extension.httppanel.view;

import javax.swing.JComponent;
import org.apache.commons.configuration.FileConfiguration;
import org.zaproxy.zap.extension.httppanel.InvalidMessageDataException;
import org.zaproxy.zap.extension.httppanel.Message;

public interface HttpPanelView {

    String getName();

    String getCaptionName();

    String getTargetViewName();

    int getPosition();

    JComponent getPane();

    void setSelected(boolean selected);

    void save();

    HttpPanelViewModel getModel();

    boolean isEnabled(Message aMessage);

    boolean hasChanged();

    boolean isEditable();

    void setEditable(boolean editable);

    void setParentConfigurationKey(String configurationKey);

    void loadConfiguration(FileConfiguration configuration);

    void saveConfiguration(FileConfiguration configuration);
}
