package org.zaproxy.zap.extension.brk;

import java.awt.CardLayout;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.option.OptionsViewPanel;
import org.parosproxy.paros.model.OptionsParam;
import org.parosproxy.paros.view.AbstractParamPanel;
import org.zaproxy.zap.utils.ZapTextField;
import org.zaproxy.zap.view.LayoutHelper;

public class BreakpointsOptionsPanel extends AbstractParamPanel {

    private static final long serialVersionUID = 7483614036849207715L;

    private JCheckBox checkBoxConfirmDropMessage = null;
    private JCheckBox checkBoxAlwaysOnTop = null;
    private JCheckBox checkBoxInScopeOnly = null;
    private JCheckBox checkBoxShowIgnoreFilesButtons = null;
    private ZapTextField javascriptUrlRegexField = null;
    private ZapTextField cssAndFontsUrlRegexField = null;
    private ZapTextField multimediaUrlRegexField = null;
    private JComboBox<String> buttonMode = null;

    public BreakpointsOptionsPanel() {
        super();
        setName(Constant.messages.getString("brk.optionspanel.name"));

        this.setLayout(new CardLayout());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(2, 2, 2, 2));

        int row = 0;
        panel.add(
                getCheckBoxConfirmDropMessage(),
                LayoutHelper.getGBC(0, row++, 2, 1.0, new Insets(2, 2, 2, 2)));
        panel.add(
                getCheckBoxInScopeOnly(),
                LayoutHelper.getGBC(0, row++, 2, 1.0, new Insets(2, 2, 2, 2)));
        panel.add(
                getCheckBoxAlwaysOnTop(),
                LayoutHelper.getGBC(0, row++, 2, 1.0, new Insets(2, 2, 2, 2)));
        panel.add(
                getCheckBoxShowIgnoreFilesButtons(),
                LayoutHelper.getGBC(0, row++, 2, 1.0, new Insets(2, 2, 2, 2)));

        JLabel javascriptUrlRegexLabel =
                new JLabel(
                        Constant.messages.getString(
                                "brk.optionspanel.option.javaScriptUrlRegex.label"));
        javascriptUrlRegexLabel.setLabelFor(getJavascriptUrlRegexField());

        panel.add(javascriptUrlRegexLabel, LayoutHelper.getGBC(0, 4, 1, 2.0));
        panel.add(getJavascriptUrlRegexField(), LayoutHelper.getGBC(1, 4, 1, 8.0));

        JLabel cssAndFontsUrlRegexLabel =
                new JLabel(
                        Constant.messages.getString(
                                "brk.optionspanel.option.cssAndFontsUrlRegex.label"));
        cssAndFontsUrlRegexLabel.setLabelFor(getCssAndFontsUrlRegexField());

        panel.add(cssAndFontsUrlRegexLabel, LayoutHelper.getGBC(0, 5, 1, 2.0));
        panel.add(getCssAndFontsUrlRegexField(), LayoutHelper.getGBC(1, 5, 1, 8.0));

        JLabel multimediaUrlRegexLabel =
                new JLabel(
                        Constant.messages.getString(
                                "brk.optionspanel.option.multimediaUrlRegex.label"));
        multimediaUrlRegexLabel.setLabelFor(getMultimediaUrlRegexField());

        panel.add(multimediaUrlRegexLabel, LayoutHelper.getGBC(0, 6, 1, 2.0));
        panel.add(getMultimediaUrlRegexField(), LayoutHelper.getGBC(1, 6, 1, 8.0));

        JLabel modeLabel =
                new JLabel(Constant.messages.getString("brk.optionspanel.option.breakmode.label"));
        modeLabel.setLabelFor(getButtonMode());
        panel.add(modeLabel, LayoutHelper.getGBC(0, 7, 1, 0.5));
        panel.add(getButtonMode(), LayoutHelper.getGBC(1, 7, 1, 0.5));
        panel.add(new JLabel(), LayoutHelper.getGBC(0, 10, 1, 0.5D, 1.0D)); 

        add(panel);
    }

    private JCheckBox getCheckBoxConfirmDropMessage() {
        if (checkBoxConfirmDropMessage == null) {
            checkBoxConfirmDropMessage =
                    new JCheckBox(
                            Constant.messages.getString(
                                    "brk.optionspanel.option.confirmDropMessage.label"));
        }
        return checkBoxConfirmDropMessage;
    }

    private JCheckBox getCheckBoxAlwaysOnTop() {
        if (checkBoxAlwaysOnTop == null) {
            checkBoxAlwaysOnTop =
                    new JCheckBox(
                            Constant.messages.getString(
                                    "brk.optionspanel.option.alwaysOnTop.label"));
        }
        return checkBoxAlwaysOnTop;
    }

    private JCheckBox getCheckBoxInScopeOnly() {
        if (checkBoxInScopeOnly == null) {
            checkBoxInScopeOnly =
                    new JCheckBox(
                            Constant.messages.getString(
                                    "brk.optionspanel.option.inScopeOnly.label"));
        }
        return checkBoxInScopeOnly;
    }

    private JCheckBox getCheckBoxShowIgnoreFilesButtons() {
        if (checkBoxShowIgnoreFilesButtons == null) {
            checkBoxShowIgnoreFilesButtons =
                    new JCheckBox(
                            Constant.messages.getString(
                                    "brk.optionspanel.option.showBreakFilteringButtons.label"));
        }
        return checkBoxShowIgnoreFilesButtons;
    }

    private ZapTextField getJavascriptUrlRegexField() {
        if (javascriptUrlRegexField == null) {
            javascriptUrlRegexField = new ZapTextField();
        }
        return javascriptUrlRegexField;
    }

    private ZapTextField getCssAndFontsUrlRegexField() {
        if (cssAndFontsUrlRegexField == null) {
            cssAndFontsUrlRegexField = new ZapTextField();
        }
        return cssAndFontsUrlRegexField;
    }

    private ZapTextField getMultimediaUrlRegexField() {
        if (multimediaUrlRegexField == null) {
            multimediaUrlRegexField = new ZapTextField();
        }
        return multimediaUrlRegexField;
    }

    private JComboBox<String> getButtonMode() {
        if (buttonMode == null) {
            buttonMode = new JComboBox<>();
            buttonMode.addItem(
                    Constant.messages.getString("brk.optionspanel.option.breakmode.simple.label"));
            buttonMode.addItem(
                    Constant.messages.getString("brk.optionspanel.option.breakmode.dual.label"));
        }
        return buttonMode;
    }

    @Override
    public void initParam(Object obj) {
        final OptionsParam options = (OptionsParam) obj;
        final BreakpointsParam param = options.getParamSet(BreakpointsParam.class);

        getCheckBoxConfirmDropMessage().setSelected(param.isConfirmDropMessage());

        getCheckBoxAlwaysOnTop().setSelected(!Boolean.FALSE.equals(param.getAlwaysOnTop()));
        getCheckBoxInScopeOnly().setSelected(param.isInScopeOnly());
        getCheckBoxShowIgnoreFilesButtons().setSelected(param.isShowIgnoreFilesButtons());
        if (options.getViewParam().getBrkPanelViewOption()
                == OptionsViewPanel.BreakLocation.TOOL_BAR_ONLY.getValue()) {
            checkBoxShowIgnoreFilesButtons.setEnabled(false);
            checkBoxShowIgnoreFilesButtons.setToolTipText(
                    Constant.messages.getString("brk.optionspanel.option.notpossibletoshowtip"));
        } else {
            checkBoxShowIgnoreFilesButtons.setEnabled(true);
            checkBoxShowIgnoreFilesButtons.setToolTipText("");
        }
        getButtonMode().setSelectedIndex(param.getButtonMode() - 1);
        getJavascriptUrlRegexField().setText(param.getJavascriptUrlRegex());
        getJavascriptUrlRegexField().discardAllEdits();
        getCssAndFontsUrlRegexField().setText(param.getCssAndFontsUrlRegex());
        getCssAndFontsUrlRegexField().discardAllEdits();
        getMultimediaUrlRegexField().setText(param.getMultimediaUrlRegex());
        getMultimediaUrlRegexField().discardAllEdits();
    }

    @Override
    public void saveParam(Object obj) throws Exception {
        final OptionsParam options = (OptionsParam) obj;
        final BreakpointsParam param = options.getParamSet(BreakpointsParam.class);

        param.setConfirmDropMessage(getCheckBoxConfirmDropMessage().isSelected());
        if (param.getAlwaysOnTop() != null || !getCheckBoxAlwaysOnTop().isSelected()) {

            param.setAlwaysOnTop(getCheckBoxAlwaysOnTop().isSelected());
        }
        param.setInScopeOnly(getCheckBoxInScopeOnly().isSelected());
        param.setShowIgnoreFilesButtons(getCheckBoxShowIgnoreFilesButtons().isSelected());
        param.setButtonMode(this.getButtonMode().getSelectedIndex() + 1);
        param.setJavascriptUrlRegex(getJavascriptUrlRegexField().getText());
        param.setCssAndFontsUrlRegex(getCssAndFontsUrlRegexField().getText());
        param.setMultimediaUrlRegex(getMultimediaUrlRegexField().getText());
    }

    @Override
    public String getHelpIndex() {
        return "ui.dialogs.options.breakpoints";
    }
}
