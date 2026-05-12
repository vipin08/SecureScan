package org.zaproxy.zap.extension.httppanel.component;

import javax.swing.JPanel;
import javax.swing.JToggleButton;
import org.apache.commons.configuration.FileConfiguration;
import org.zaproxy.zap.extension.httppanel.InvalidMessageDataException;
import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.extension.httppanel.view.HttpPanelDefaultViewSelector;
import org.zaproxy.zap.extension.httppanel.view.HttpPanelView;

public interface HttpPanelComponentInterface {

    String getName();

    int getPosition();

    JToggleButton getButton();

    JPanel getMainPanel();

    JPanel getOptionsPanel();

    JPanel getMoreOptionsPanel();

    void setMessage(Message aMessage);

    void save();

    void addView(HttpPanelView view, Object options, FileConfiguration fileConfiguration);

    void removeView(String viewName, Object options);

    void clearView();

    void clearView(boolean enableViewSelect);

    void setEnableViewSelect(boolean enableViewSelect);

    void addDefaultViewSelector(HttpPanelDefaultViewSelector defaultViewSelector, Object options);

    void removeDefaultViewSelector(String defaultViewSelectorName, Object options);

    void setParentConfigurationKey(String configurationKey);

    void loadConfig(FileConfiguration fileConfiguration);

    void saveConfig(FileConfiguration fileConfiguration);

    void setEditable(boolean editable);

    void setSelected(boolean selected);

    boolean isEnabled(Message aMessage);

    HttpPanelView setSelectedView(String name);
}
