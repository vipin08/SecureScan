package org.zaproxy.zap.extension.search;

import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.OptionsParam;
import org.parosproxy.paros.view.AbstractParamPanel;
import org.zaproxy.zap.utils.ZapNumberSpinner;

public class OptionsSearchPanel extends AbstractParamPanel {

    private static final long serialVersionUID = -7541236934312940852L;

    private static final String NAME = Constant.messages.getString("search.optionspanel.name");

    private static final String MAX_SEARCH_RESULTS_GUI_LABEL =
            Constant.messages.getString("search.optionspanel.option.max.results.gui");

    private ZapNumberSpinner numberSpinnerMaxSearchResultsGUI = null;

    public OptionsSearchPanel() {
        super();
        setName(NAME);

        setLayout(new FlowLayout(FlowLayout.LEADING, 0, 0));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(2, 2, 2, 2));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new java.awt.Insets(2, 2, 2, 2);
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(MAX_SEARCH_RESULTS_GUI_LABEL), gbc);
        gbc.gridx = 1;
        panel.add(getNumberSpinnerMaxSearchResultsGUI(), gbc);

        add(panel);
    }

    private ZapNumberSpinner getNumberSpinnerMaxSearchResultsGUI() {
        if (numberSpinnerMaxSearchResultsGUI == null) {
            numberSpinnerMaxSearchResultsGUI = new ZapNumberSpinner();
        }
        return numberSpinnerMaxSearchResultsGUI;
    }

    @Override
    public void initParam(Object obj) {
        final OptionsParam options = (OptionsParam) obj;
        final SearchParam param = options.getParamSet(SearchParam.class);

        numberSpinnerMaxSearchResultsGUI.setValue(
                Integer.valueOf(param.getMaximumSearchResultsGUI()));
    }

    @Override
    public void saveParam(Object obj) throws Exception {
        final OptionsParam options = (OptionsParam) obj;
        final SearchParam param = options.getParamSet(SearchParam.class);

        param.setMaximumSearchResultsGUI(numberSpinnerMaxSearchResultsGUI.getValue());
    }

    @Override
    public String getHelpIndex() {
        return "ui.dialogs.options.search";
    }
}
