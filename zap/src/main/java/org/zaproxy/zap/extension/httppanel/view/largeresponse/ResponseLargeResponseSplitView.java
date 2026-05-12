package org.zaproxy.zap.extension.httppanel.view.largeresponse;

import java.awt.BorderLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.apache.commons.configuration.FileConfiguration;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.extension.httppanel.view.HttpPanelView;
import org.zaproxy.zap.extension.httppanel.view.HttpPanelViewModel;
import org.zaproxy.zap.extension.httppanel.view.HttpPanelViewModelEvent;
import org.zaproxy.zap.extension.httppanel.view.HttpPanelViewModelListener;
import org.zaproxy.zap.extension.httppanel.view.impl.models.http.AbstractHttpStringHttpPanelViewModel;

@Deprecated
public class ResponseLargeResponseSplitView implements HttpPanelView, HttpPanelViewModelListener {

    public static final String NAME = "ResponseLargeResponseSplitView";

    public static final String CAPTION_NAME =
            Constant.messages.getString("http.panel.view.largeresponse.name");

    private JPanel mainPanel;
    private JLabel label;

    private AbstractHttpStringHttpPanelViewModel model;

    public ResponseLargeResponseSplitView() {
        label = new JLabel();
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(label);

        model =
                new AbstractHttpStringHttpPanelViewModel() {

                    @Override
                    public String getData() {
                        return Constant.messages.getString(
                                "http.panel.view.largeresponse.split.warning",
                                httpMessage.getResponseBody().length());
                    }

                    @Override
                    public void setData(String data) {

                    }
                };
        model.addHttpPanelViewModelListener(this);
    }

    @Override
    public void save() {}

    @Override
    public void setSelected(boolean selected) {
        if (selected) {
            mainPanel.requestFocusInWindow();
        }
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getCaptionName() {
        return CAPTION_NAME;
    }

    @Override
    public String getTargetViewName() {
        return "";
    }

    @Override
    public int getPosition() {
        return 1;
    }

    @Override
    public boolean isEnabled(Message message) {
        return LargeResponseUtil.isLargeResponse(message);
    }

    @Override
    public boolean hasChanged() {
        return false;
    }

    @Override
    public JComponent getPane() {
        return mainPanel;
    }

    @Override
    public boolean isEditable() {
        return false;
    }

    @Override
    public void setEditable(boolean editable) {}

    @Override
    public void setParentConfigurationKey(String configurationKey) {}

    @Override
    public void loadConfiguration(FileConfiguration fileConfiguration) {}

    @Override
    public void saveConfiguration(FileConfiguration fileConfiguration) {}

    @Override
    public HttpPanelViewModel getModel() {
        return model;
    }

    @Override
    public void dataChanged(HttpPanelViewModelEvent e) {
        label.setText(model.getData());
    }
}
