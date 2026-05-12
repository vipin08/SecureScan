package org.zaproxy.zap.view;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.ComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileFilter;
import javax.swing.text.JTextComponent;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.AbstractDialog;
import org.parosproxy.paros.model.SiteNode;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.extension.help.ExtensionHelp;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.Target;
import org.zaproxy.zap.utils.ZapLabel;
import org.zaproxy.zap.utils.ZapNumberSpinner;
import org.zaproxy.zap.utils.ZapTextArea;
import org.zaproxy.zap.utils.ZapTextField;
import org.zaproxy.zap.view.widgets.ContextSelectComboBox;

@SuppressWarnings("serial")
public abstract class StandardFieldsDialog extends AbstractDialog {

    private static final Logger LOGGER = LogManager.getLogger(StandardFieldsDialog.class);

    private static final long serialVersionUID = 1L;
    private static final EmptyBorder FULL_BORDER = new EmptyBorder(8, 8, 8, 8);
    private static final EmptyBorder TOP_BOTTOM_BORDER = new EmptyBorder(8, 0, 8, 0);

    private static JPopupMenu mainPopupMenu;

    private JPanel mainPanel = null;
    private List<JPanel> tabPanels = null;
    private List<Integer> tabOffsets = null;

    private JTabbedPane tabbedPane = null;

    private Map<JPanel, JScrollPane> panelToScrollPaneMap;

    private double labelWeight = 0;
    private double fieldWeight = 1.0D;

    private JButton helpButton = null;
    private JButton cancelButton = null;
    private JButton saveButton = null;

    private List<Component> fieldList = new ArrayList<>();
    private Map<String, Component> fieldMap = new HashMap<>();
    private Map<String, JPanel> tabNameMap = new HashMap<>();

    private boolean hideOnSave;

    public StandardFieldsDialog(Frame owner, String titleLabel, Dimension dim) {
        this((Window) owner, titleLabel, dim);
    }

    public StandardFieldsDialog(Window owner, String titleLabel, Dimension dim, boolean modal) {
        this(owner, titleLabel, dim, null, modal);
    }

    public StandardFieldsDialog(Window owner, String titleLabel, Dimension dim) {
        this(owner, titleLabel, dim, null);
    }

    public StandardFieldsDialog(Frame owner, String titleLabel, Dimension dim, String[] tabLabels) {
        this((Window) owner, titleLabel, dim, tabLabels);
    }

    public StandardFieldsDialog(
            Window owner, String titleLabel, Dimension dim, String[] tabLabels) {
        this(owner, titleLabel, dim, tabLabels, false);
    }

    public StandardFieldsDialog(
            Window owner, String titleLabel, Dimension dim, String[] tabLabels, boolean modal) {
        super(owner, modal);
        if (modal) {
            setModalityType(ModalityType.DOCUMENT_MODAL);
        }
        this.setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        this.setTitle(Constant.messages.getString(titleLabel));
        this.initialize(dim, tabLabels);
        this.hideOnSave = true;
    }

    protected boolean isHideOnSave() {
        return hideOnSave;
    }

    protected void setHideOnSave(boolean hideOnSave) {
        this.hideOnSave = hideOnSave;
    }

    private boolean isTabbed() {
        return tabPanels != null;
    }

    private void initialize(Dimension dim, String[] tabLabels) {
        this.setLayout(new GridBagLayout());
        this.setSize(dim);

        if (tabLabels == null) {
            this.initializeSinglePane(dim);
        } else {
            this.initializeTabbed(dim, tabLabels);
        }

        addWindowListener(
                new WindowAdapter() {

                    @Override
                    public void windowClosing(WindowEvent e) {
                        handleCloseAction();
                    }
                });

        KeyStroke escape = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        AbstractAction escapeAction =
                new AbstractAction() {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public void actionPerformed(ActionEvent e) {
                        handleCloseAction();
                    }
                };
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escape, "ESCAPE");
        getRootPane().getActionMap().put("ESCAPE", escapeAction);
    }

    private void handleCloseAction() {
        if (hasCancelSaveButtons()) {
            cancelPressed();
            return;
        }

        savePressed();
    }

    public void setXWeights(double labelWeight, double fieldWeight) {
        this.labelWeight = labelWeight;
        this.fieldWeight = fieldWeight;
    }

    private void initializeTabbed(Dimension dim, String[] tabLabels) {

        this.tabPanels = new ArrayList<>();
        this.tabOffsets = new ArrayList<>();

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setBorder(TOP_BOTTOM_BORDER);
        contentPanel.setPreferredSize(dim);
        this.setContentPane(contentPanel);

        tabbedPane = new JTabbedPane();
        panelToScrollPaneMap = new HashMap<>();

        initContentPanel(contentPanel, tabbedPane, getExtraButtons(), getHelpIndex());

        for (String label : tabLabels) {
            JPanel tabPanel = new JPanel();
            tabPanel.setLayout(new GridBagLayout());
            tabPanel.setBorder(FULL_BORDER);
            tabbedPane.addTab(Constant.messages.getString(label), tabPanel);
            this.tabNameMap.put(label, tabPanel);
            this.tabPanels.add(tabPanel);
            this.tabOffsets.add(0);
        }
    }

    private void initContentPanel(
            JPanel contentPanel, JComponent component, JButton[] extraButtons, String helpIndex) {
        if (extraButtons == null) {
            contentPanel.add(component, LayoutHelper.getGBC(0, 0, 4, 1.0D, 1.0D));
            if (helpIndex != null) {
                contentPanel.add(getHelpButton(helpIndex), LayoutHelper.getGBC(0, 1, 1, 0.0D));
            }
            contentPanel.add(new JLabel(), LayoutHelper.getGBC(1, 1, 1, 1.0D)); 
            contentPanel.add(getSaveButton(), LayoutHelper.getGBC(2, 1, 1, 0.0D));
            if (hasCancelSaveButtons()) {
                contentPanel.add(getCancelButton(), LayoutHelper.getGBC(3, 1, 1, 0.0D));
            }
        } else {
            contentPanel.add(
                    component, LayoutHelper.getGBC(0, 0, 4 + extraButtons.length, 1.0D, 1.0D));
            if (helpIndex != null) {
                contentPanel.add(getHelpButton(helpIndex), LayoutHelper.getGBC(0, 1, 1, 0.0D));
            }
            contentPanel.add(new JLabel(), LayoutHelper.getGBC(1, 1, 1, 1.0D)); 
            contentPanel.add(getSaveButton(), LayoutHelper.getGBC(2, 1, 1, 0.0D));
            int x = 3;
            for (JButton button : extraButtons) {
                contentPanel.add(button, LayoutHelper.getGBC(x, 1, 1, 0.0D));
                x++;
            }
            if (hasCancelSaveButtons()) {
                contentPanel.add(getCancelButton(), LayoutHelper.getGBC(x, 1, 1, 0.0D));
            }
        }
    }

    public boolean hasCancelSaveButtons() {
        return true;
    }

    public String getHelpIndex() {
        return null;
    }

    private void initializeSinglePane(Dimension dim) {

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setBorder(FULL_BORDER);
        contentPanel.setPreferredSize(dim);
        this.setContentPane(contentPanel);

        initContentPanel(contentPanel, getMainPanel(), getExtraButtons(), getHelpIndex());
    }

    public String getSaveButtonText() {
        if (hasCancelSaveButtons()) {
            return Constant.messages.getString("all.button.save");
        }
        return Constant.messages.getString("all.button.close");
    }

    public JButton[] getExtraButtons() {
        return null;
    }

    private JButton getSaveButton() {
        if (saveButton == null) {
            saveButton = new JButton();
            saveButton.setText(this.getSaveButtonText());
            saveButton.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            savePressed();
                        }
                    });
        }
        return saveButton;
    }

    private void savePressed() {
        if (!validateFieldsCustomMessage()) {
            return;
        }

        String errorMsg = validateFields();
        if (errorMsg != null) {
            View.getSingleton().showWarningDialog(this, errorMsg);
            return;
        }
        save();

        if (isHideOnSave()) {
            setVisible(false);
        }
    }

    protected boolean validateFieldsCustomMessage() {
        return true;
    }

    public String getCancelButtonText() {
        return Constant.messages.getString("all.button.cancel");
    }

    public void cancelPressed() {
        setVisible(false);
    }

    private JButton getCancelButton() {
        if (cancelButton == null) {
            cancelButton = new JButton();
            cancelButton.setText(this.getCancelButtonText());

            cancelButton.addActionListener(
                    new java.awt.event.ActionListener() {

                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            cancelPressed();
                        }
                    });
        }
        return cancelButton;
    }

    private JButton getHelpButton(final String helpIndex) {
        if (helpButton == null) {
            helpButton = new JButton();
            helpButton.setIcon(ExtensionHelp.getHelpIcon());
            helpButton.setToolTipText(Constant.messages.getString("help.dialog.button.tooltip"));

            helpButton.addActionListener(
                    new java.awt.event.ActionListener() {

                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            ExtensionHelp.showHelp(helpIndex);
                        }
                    });
        }
        return helpButton;
    }

    private JPanel getMainPanel() {
        if (mainPanel == null) {
            mainPanel = new JPanel();
            mainPanel.setLayout(new GridBagLayout());
        }
        return mainPanel;
    }

    private void addPadding(JPanel panel, int indexy) {
        panel.add(
                new JLabel(""),
                LayoutHelper.getGBC(
                        0, indexy, 1, 0.0D, 1.0D, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4)));
    }

    public void addPadding() {
        validateNotTabbed();
        this.addPadding(this.getMainPanel(), this.fieldList.size());
    }

    private void validateNotTabbed() {
        if (isTabbed()) {
            throw new IllegalArgumentException(
                    "Initialised as a tabbed dialog - must use method with tab parameters");
        }
    }

    private void incTabOffset(int tabIndex) {
        this.tabOffsets.set(tabIndex, tabOffsets.get(tabIndex) + 1);
    }

    public void addPadding(int tabIndex) {
        validateTabbed(tabIndex);
        this.addPadding(this.tabPanels.get(tabIndex), this.tabOffsets.get(tabIndex));
        incTabOffset(tabIndex);
    }

    private void validateTabbed(int tabIndex) {
        if (!isTabbed()) {
            throw new IllegalArgumentException(
                    "Not initialised as a tabbed dialog - must use method without tab parameters");
        }
        if (tabIndex < 0 || tabIndex >= this.tabPanels.size()) {
            throw new IllegalArgumentException("Invalid tab index: " + tabIndex);
        }
    }

    private void addField(
            JPanel panel,
            int indexy,
            String fieldLabel,
            Component field,
            Component wrapper,
            double weighty) {
        if (this.fieldList.contains(field)) {
            throw new IllegalArgumentException("Field already added: " + field);
        }
        JLabel label = new JLabel(Constant.messages.getString(fieldLabel));
        label.setLabelFor(field);
        label.setVerticalAlignment(JLabel.TOP);
        panel.add(
                label,
                LayoutHelper.getGBC(
                        0,
                        indexy,
                        1,
                        labelWeight,
                        weighty,
                        GridBagConstraints.BOTH,
                        new Insets(4, 4, 4, 4)));
        panel.add(
                wrapper,
                LayoutHelper.getGBC(
                        1,
                        indexy,
                        1,
                        fieldWeight,
                        weighty,
                        GridBagConstraints.BOTH,
                        new Insets(4, 4, 4, 4)));
        this.fieldList.add(field);
        this.fieldMap.put(fieldLabel, field);

        if (indexy == 0 && panel.equals(this.getMainPanel())) {

            field.requestFocusInWindow();
        }
    }

    private void addField(String fieldLabel, Component field, Component wrapper, double weighty) {
        validateNotTabbed();
        this.addField(
                this.getMainPanel(), this.fieldList.size(), fieldLabel, field, wrapper, weighty);
    }

    public void addTextField(String fieldLabel, String value) {
        addTextComponent(new ZapTextField(), fieldLabel, value);
    }

    private void addTextComponent(JTextComponent field, String fieldLabel, String value) {
        validateNotTabbed();
        setTextAndDiscardEdits(field, value);
        this.addField(fieldLabel, field, field, 0.0D);
    }

    public void addTextField(int tabIndex, String fieldLabel, String value) {
        addTextComponent(tabIndex, new ZapTextField(), fieldLabel, value);
    }

    private void addTextComponent(
            int tabIndex, JTextComponent field, String fieldLabel, String value) {
        validateTabbed(tabIndex);
        setTextAndDiscardEdits(field, value);

        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                fieldLabel,
                field,
                field,
                0.0D);
        incTabOffset(tabIndex);
    }

    private static void setTextAndDiscardEdits(JTextComponent field, String value) {
        if (value == null) {
            return;
        }

        field.setText(value);
        if (field instanceof ZapTextField) {
            ((ZapTextField) field).discardAllEdits();
        } else if (field instanceof ZapTextArea) {
            ((ZapTextArea) field).discardAllEdits();
        }
    }

    public void addTextFieldReadOnly(String fieldLabel, String value) {
        addTextComponent(new ZapLabel(), fieldLabel, value);
    }

    public void addTextFieldReadOnly(int tabIndex, String fieldLabel, String value) {
        addTextComponent(tabIndex, new ZapLabel(), fieldLabel, value);
    }

    public void addPasswordField(String fieldLabel, String value) {
        addTextComponent(new JPasswordField(), fieldLabel, value);
    }

    public void addPasswordField(int tabIndex, String fieldLabel, String value) {
        addTextComponent(tabIndex, new JPasswordField(), fieldLabel, value);
    }

    public void addMultilineField(String fieldLabel, String value) {
        validateNotTabbed();
        ZapTextArea field = new ZapTextArea();
        field.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setViewportView(field);
        setTextAndDiscardEdits(field, value);
        this.addField(fieldLabel, field, scrollPane, 1.0D);
    }

    public void addMultilineField(int tabIndex, String fieldLabel, String value) {
        validateTabbed(tabIndex);
        ZapTextArea field = new ZapTextArea();
        field.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setViewportView(field);
        setTextAndDiscardEdits(field, value);
        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                fieldLabel,
                field,
                scrollPane,
                1.0D);
        this.incTabOffset(tabIndex);
    }

    public void addComboField(String fieldLabel, String[] choices, String value) {
        this.addComboField(fieldLabel, choices, value, false);
    }

    public void addComboField(String fieldLabel, String[] choices, String value, boolean editable) {
        validateNotTabbed();
        JComboBox<String> field = new JComboBox<>();
        field.setEditable(editable);
        for (String label : choices) {
            field.addItem(label);
        }
        if (value != null) {
            field.setSelectedItem(value);
        }
        this.addField(fieldLabel, field, field, 0.0D);
    }

    public void addComboField(String fieldLabel, List<String> choices, String value) {
        this.addComboField(fieldLabel, choices, value, false);
    }

    public void addComboField(
            String fieldLabel, List<String> choices, String value, boolean editable) {
        validateNotTabbed();
        JComboBox<String> field = new JComboBox<>();
        field.setEditable(editable);
        for (String label : choices) {
            field.addItem(label);
        }
        if (value != null) {
            field.setSelectedItem(value);
        }
        this.addField(fieldLabel, field, field, 0.0D);
    }

    public void addComboField(int tabIndex, String fieldLabel, String[] choices, String value) {
        this.addComboField(tabIndex, fieldLabel, choices, value, false);
    }

    public void addComboField(
            int tabIndex, String fieldLabel, String[] choices, String value, boolean editable) {
        validateTabbed(tabIndex);
        JComboBox<String> field = new JComboBox<>();
        field.setEditable(editable);
        for (String label : choices) {
            field.addItem(label);
        }
        if (value != null) {
            field.setSelectedItem(value);
        }
        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                fieldLabel,
                field,
                field,
                0.0D);
        this.incTabOffset(tabIndex);
    }

    public void addComboField(int tabIndex, String fieldLabel, List<String> choices, String value) {
        this.addComboField(tabIndex, fieldLabel, choices, value, false);
    }

    public void addComboField(
            int tabIndex, String fieldLabel, List<String> choices, String value, boolean editable) {
        validateTabbed(tabIndex);
        JComboBox<String> field = new JComboBox<>();
        field.setEditable(editable);
        for (String label : choices) {
            field.addItem(label);
        }
        if (value != null) {
            field.setSelectedItem(value);
        }
        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                fieldLabel,
                field,
                field,
                0.0D);
        this.incTabOffset(tabIndex);
    }

    public void addComboField(String fieldLabel, int[] choices, int value) {
        validateNotTabbed();
        JComboBox<Integer> field = new JComboBox<>();
        for (int label : choices) {
            field.addItem(label);
        }
        if (value >= 0) {
            field.setSelectedItem(value);
        }
        this.addField(fieldLabel, field, field, 0.0D);
    }

    public <E> void addComboField(int tabIndex, String fieldLabel, ComboBoxModel<E> comboBoxModel) {
        addComboField(tabIndex, fieldLabel, comboBoxModel, false);
    }

    public <E> void addComboField(
            int tabIndex, String fieldLabel, ComboBoxModel<E> comboBoxModel, boolean editable) {
        validateTabbed(tabIndex);
        JComboBox<E> field = new JComboBox<>(comboBoxModel);
        field.setEditable(editable);
        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                fieldLabel,
                field,
                field,
                0.0D);
        this.incTabOffset(tabIndex);
    }

    public <E> void addComboField(String fieldLabel, ComboBoxModel<E> comboBoxModel) {
        addComboField(fieldLabel, comboBoxModel, false);
    }

    public <E> void addComboField(
            String fieldLabel, ComboBoxModel<E> comboBoxModel, boolean editable) {
        validateNotTabbed();
        JComboBox<E> field = new JComboBox<>(comboBoxModel);
        field.setEditable(editable);
        this.addField(fieldLabel, field, field, 0.0D);
    }

    public void addTableField(String fieldLabel, JTable field) {
        this.addTableField(fieldLabel, field, null);
    }

    public void addTableField(JTable field, List<JButton> buttons) {
        this.addTableField(null, field, buttons);
    }

    public void addTableField(String fieldLabel, JTable field, List<JButton> buttons) {
        validateNotTabbed();
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setViewportView(field);
        field.setFillsViewportHeight(true);

        if (this.fieldList.contains(field)) {
            throw new IllegalArgumentException("Field already added: " + field);
        }

        if (buttons == null || buttons.isEmpty()) {
            if (fieldLabel == null) {
                this.getMainPanel()
                        .add(
                                scrollPane,
                                LayoutHelper.getGBC(
                                        1,
                                        this.fieldList.size(),
                                        1,
                                        fieldWeight,
                                        1.0D,
                                        GridBagConstraints.BOTH,
                                        new Insets(4, 4, 4, 4)));
            } else {
                this.addField(fieldLabel, field, scrollPane, 1.0D);
            }
        } else {
            JPanel tablePanel = new JPanel();
            tablePanel.setLayout(new GridBagLayout());
            tablePanel.add(
                    scrollPane,
                    LayoutHelper.getGBC(
                            0, 0, 1, 1.0D, 1.0D, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4)));

            JPanel buttonPanel = new JPanel();
            buttonPanel.setLayout(new GridBagLayout());
            int buttonId = 0;
            for (JButton button : buttons) {
                buttonPanel.add(
                        button,
                        LayoutHelper.getGBC(
                                0,
                                buttonId++,
                                1,
                                0D,
                                0D,
                                GridBagConstraints.BOTH,
                                new Insets(2, 2, 2, 2)));
            }

            buttonPanel.add(
                    new JLabel(),
                    LayoutHelper.getGBC(
                            0,
                            buttonId++,
                            1,
                            0D,
                            1.0D,
                            GridBagConstraints.BOTH,
                            new Insets(2, 2, 2, 2)));

            tablePanel.add(
                    buttonPanel,
                    LayoutHelper.getGBC(
                            1, 0, 1, 0D, 0D, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2)));

            if (fieldLabel == null) {
                this.getMainPanel()
                        .add(
                                tablePanel,
                                LayoutHelper.getGBC(
                                        1,
                                        this.fieldList.size(),
                                        1,
                                        fieldWeight,
                                        1.0D,
                                        GridBagConstraints.BOTH,
                                        new Insets(4, 4, 4, 4)));
            } else {
                this.addField(fieldLabel, field, tablePanel, 1.0D);
            }
        }
        this.fieldList.add(field);
    }

    public void addTableField(int tabIndex, JTable field) {
        this.addTableField(tabIndex, field, null);
    }

    public void addTableField(int tabIndex, JTable field, List<JButton> buttons) {
        validateTabbed(tabIndex);
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setViewportView(field);
        field.setFillsViewportHeight(true);

        if (this.fieldList.contains(field)) {
            throw new IllegalArgumentException("Field already added: " + field);
        }
        if (buttons == null || buttons.isEmpty()) {
            this.tabPanels
                    .get(tabIndex)
                    .add(
                            scrollPane,
                            LayoutHelper.getGBC(
                                    1,
                                    this.tabOffsets.get(tabIndex),
                                    1,
                                    1.0D,
                                    1.0D,
                                    GridBagConstraints.BOTH,
                                    new Insets(4, 4, 4, 4)));
        } else {
            JPanel tablePanel = new JPanel();
            tablePanel.setLayout(new GridBagLayout());
            tablePanel.add(
                    scrollPane,
                    LayoutHelper.getGBC(
                            0, 0, 1, 1.0D, 1.0D, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4)));

            JPanel buttonPanel = new JPanel();
            buttonPanel.setLayout(new GridBagLayout());
            int buttonId = 0;
            for (JButton button : buttons) {
                buttonPanel.add(
                        button,
                        LayoutHelper.getGBC(
                                0,
                                buttonId++,
                                1,
                                0D,
                                0D,
                                GridBagConstraints.BOTH,
                                new Insets(2, 2, 2, 2)));
            }

            buttonPanel.add(
                    new JLabel(),
                    LayoutHelper.getGBC(
                            0,
                            buttonId++,
                            1,
                            0D,
                            1.0D,
                            GridBagConstraints.BOTH,
                            new Insets(2, 2, 2, 2)));

            tablePanel.add(
                    buttonPanel,
                    LayoutHelper.getGBC(
                            1, 0, 1, 0D, 0D, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2)));

            this.tabPanels
                    .get(tabIndex)
                    .add(
                            tablePanel,
                            LayoutHelper.getGBC(
                                    1,
                                    this.tabOffsets.get(tabIndex),
                                    1,
                                    1.0D,
                                    1.0D,
                                    GridBagConstraints.BOTH,
                                    new Insets(4, 4, 4, 4)));
        }
        this.fieldList.add(field);
        this.incTabOffset(tabIndex);
    }

    public void setComboFields(String fieldLabel, String[] choices, String value) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c instanceof JComboBox) {
            @SuppressWarnings("unchecked")
            JComboBox<String> comboBox = (JComboBox<String>) c;
            comboBox.removeAllItems();
            for (String str : choices) {
                comboBox.addItem(str);
            }
            if (value != null) {
                comboBox.setSelectedItem(value);
            }
        } else if (c == null) {

            LOGGER.debug("No field for {}", fieldLabel);
        } else {
            handleUnexpectedFieldClass(fieldLabel, c);
        }
    }

    private static void handleUnexpectedFieldClass(String fieldLabel, Component component) {
        LOGGER.error(
                "Unexpected field class {}: {}\n\t{}",
                fieldLabel,
                component.getClass().getCanonicalName(),
                StringUtils.join(Thread.currentThread().getStackTrace(), "\n\t"));
    }

    public void setComboFields(String fieldLabel, List<String> choices, String value) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c instanceof JComboBox) {
            @SuppressWarnings("unchecked")
            JComboBox<String> comboBox = (JComboBox<String>) c;
            comboBox.removeAllItems();
            for (String str : choices) {
                comboBox.addItem(str);
            }
            if (value != null) {
                comboBox.setSelectedItem(value);
            }
        } else if (c == null) {

            LOGGER.debug("No field for {}", fieldLabel);
        } else {
            handleUnexpectedFieldClass(fieldLabel, c);
        }
    }

    public <E> void setComboBoxModel(String fieldLabel, ComboBoxModel<E> comboBoxModel) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c instanceof JComboBox) {
            @SuppressWarnings("unchecked")
            JComboBox<E> comboBox = (JComboBox<E>) c;
            comboBox.setModel(comboBoxModel);
        } else if (c == null) {

            LOGGER.debug("No field for {}", fieldLabel);
        } else {
            handleUnexpectedFieldClass(fieldLabel, c);
        }
    }

    public void addNumberField(String fieldLabel, Integer min, Integer max, int value) {
        validateNotTabbed();
        ZapNumberSpinner field = new ZapNumberSpinner(min, value, max);
        this.addField(fieldLabel, field, field, 0.0D);
    }

    public void addNumberField(
            int tabIndex, String fieldLabel, Integer min, Integer max, int value) {
        validateTabbed(tabIndex);
        ZapNumberSpinner field = new ZapNumberSpinner(min, value, max);
        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                fieldLabel,
                field,
                field,
                0.0D);
        this.incTabOffset(tabIndex);
    }

    public void addCheckBoxField(String fieldLabel, boolean value) {
        validateNotTabbed();
        JCheckBox field = new JCheckBox();
        field.setSelected(value);
        this.addField(fieldLabel, field, field, 0.0D);
    }

    public void addCheckBoxField(int tabIndex, String fieldLabel, boolean value) {
        validateTabbed(tabIndex);
        JCheckBox field = new JCheckBox();
        field.setSelected(value);
        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                fieldLabel,
                field,
                field,
                0.0D);
        this.incTabOffset(tabIndex);
    }

    protected static JPanel getSideBySidePanel(Component c1, Component c2) {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.add(
                c1,
                LayoutHelper.getGBC(
                        0, 0, 1, 1.0D, 0.0D, GridBagConstraints.BOTH, new Insets(0, 0, 0, 2)));
        panel.add(
                c2,
                LayoutHelper.getGBC(
                        1, 0, 1, 0.0D, 0.0D, GridBagConstraints.BOTH, new Insets(0, 2, 0, 0)));
        return panel;
    }

    public void addNodeSelectField(
            final String fieldLabel,
            final SiteNode value,
            final boolean editable,
            final boolean allowRoot) {
        validateNotTabbed();
        final ZapTextField text = new ZapTextField();
        text.setEditable(editable);
        if (value != null) {
            text.setText(getNodeText(value));
        }
        JButton selectButton = new JButton(Constant.messages.getString("all.button.select"));
        selectButton.setIcon(
                new ImageIcon(View.class.getResource("/resource/icon/16/094.png"))); 
        selectButton.addActionListener(
                new java.awt.event.ActionListener() {

                    SiteNode node = value;

                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        NodeSelectDialog nsd = new NodeSelectDialog(StandardFieldsDialog.this);
                        nsd.setAllowRoot(allowRoot);
                        SiteNode node = nsd.showDialog(this.node);
                        if (node != null) {
                            text.setText(getNodeText(node));
                            this.node = node;
                            siteNodeSelected(fieldLabel, node);
                        }
                    }
                });
        this.addField(fieldLabel, text, getSideBySidePanel(text, selectButton), 0.0D);
    }

    public void addNodeSelectField(
            int tabIndex,
            final String fieldLabel,
            final SiteNode value,
            final boolean editable,
            final boolean allowRoot) {
        validateTabbed(tabIndex);
        final ZapTextField text = new ZapTextField();
        text.setEditable(editable);
        if (value != null) {
            text.setText(getNodeText(value));
        }
        JButton selectButton = new JButton(Constant.messages.getString("all.button.select"));
        selectButton.setIcon(
                new ImageIcon(View.class.getResource("/resource/icon/16/094.png"))); 
        selectButton.addActionListener(
                new java.awt.event.ActionListener() {

                    SiteNode node = value;

                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        NodeSelectDialog nsd = new NodeSelectDialog(StandardFieldsDialog.this);
                        nsd.setAllowRoot(allowRoot);
                        SiteNode node = nsd.showDialog(this.node);
                        if (node != null) {
                            text.setText(getNodeText(node));
                            this.node = node;
                            siteNodeSelected(fieldLabel, node);
                        }
                    }
                });
        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                fieldLabel,
                text,
                getSideBySidePanel(text, selectButton),
                0.0D);
        this.incTabOffset(tabIndex);
    }

    public void addTargetSelectField(
            final String fieldLabel,
            final Target value,
            final boolean editable,
            final boolean allowRoot) {
        validateNotTabbed();
        final ZapTextField text = new ZapTextField();
        text.setEditable(editable);
        this.setTextTarget(text, value);

        JButton selectButton = new JButton(Constant.messages.getString("all.button.select"));
        selectButton.setIcon(
                new ImageIcon(View.class.getResource("/resource/icon/16/094.png"))); 
        selectButton.addActionListener(
                new java.awt.event.ActionListener() {

                    Target target = value;

                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        NodeSelectDialog nsd = new NodeSelectDialog(StandardFieldsDialog.this);
                        nsd.setAllowRoot(allowRoot);
                        target = nsd.showDialog(target);
                        setTextTarget(text, target);
                        targetSelected(fieldLabel, target);
                    }
                });
        this.addField(fieldLabel, text, getSideBySidePanel(text, selectButton), 0.0D);
    }

    public void addTargetSelectField(
            int tabIndex,
            final String fieldLabel,
            final Target value,
            final boolean editable,
            final boolean allowRoot) {
        validateTabbed(tabIndex);
        final ZapTextField text = new ZapTextField();
        text.setEditable(editable);
        this.setTextTarget(text, value);

        JButton selectButton = new JButton(Constant.messages.getString("all.button.select"));
        selectButton.setIcon(
                new ImageIcon(View.class.getResource("/resource/icon/16/094.png"))); 
        selectButton.addActionListener(
                new java.awt.event.ActionListener() {

                    Target target = value;

                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        NodeSelectDialog nsd = new NodeSelectDialog(StandardFieldsDialog.this);
                        nsd.setAllowRoot(allowRoot);
                        target = nsd.showDialog(target);
                        setTextTarget(text, target);
                        targetSelected(fieldLabel, target);
                    }
                });
        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                fieldLabel,
                text,
                getSideBySidePanel(text, selectButton),
                0.0D);
        this.incTabOffset(tabIndex);
    }

    private void setTextTarget(ZapTextField field, Target target) {
        String text = getTargetText(target);
        if (text != null) {
            field.setText(text);
        }
    }

    protected static String getTargetText(Target target) {
        if (target != null) {
            if (target.getStartNode() != null) {
                return getNodeText(target.getStartNode());
            } else if (target.getContext() != null) {
                return Constant.messages.getString(
                        "context.prefixName", target.getContext().getName());
            } else if (target.isInScopeOnly()) {
                return Constant.messages.getString("context.allInScope");
            }
        }
        return null;
    }

    private static String getNodeText(SiteNode node) {
        if (node != null && node.getHistoryReference() != null) {
            String url = node.getHistoryReference().getURI().toString();
            if (!node.isLeaf() && url.endsWith("/")) {

                url = url.substring(0, url.length() - 1);
            }
            return url;
        }
        return "";
    }

    public void addContextSelectField(String fieldLabel, Context selectedContext) {
        validateNotTabbed();
        ContextSelectComboBox field = new ContextSelectComboBox();
        if (selectedContext != null) {
            field.setSelectedItem(selectedContext);
        }
        this.addField(fieldLabel, field, field, 0.0D);
    }

    public void addContextSelectField(int tabIndex, String fieldLabel, Context selectedContext) {
        validateTabbed(tabIndex);
        ContextSelectComboBox field = new ContextSelectComboBox();
        if (selectedContext != null) {
            field.setSelectedItem(selectedContext);
        }

        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                fieldLabel,
                field,
                field,
                0.0D);
        incTabOffset(tabIndex);
    }

    private static JButton createFileChooserButton(
            StandardFieldsDialog sfd, ZapTextField field, int mode, FileFilter filter) {
        JButton selectButton = new JButton("...");
        selectButton.addActionListener(
                new java.awt.event.ActionListener() {
                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        File f = new File(field.getText());
                        if (!f.exists()) {
                            f = f.getParentFile();
                        }
                        JFileChooser chooser = new JFileChooser(f);
                        chooser.setFileSelectionMode(mode);
                        if (filter != null) {
                            chooser.setFileFilter(filter);
                        }

                        int rc = chooser.showSaveDialog(sfd);
                        if (rc == JFileChooser.APPROVE_OPTION) {
                            File file = chooser.getSelectedFile();
                            if (file == null) {
                                return;
                            }
                            field.setText(file.getAbsolutePath());
                        }
                    }
                });
        return selectButton;
    }

    public void addFileSelectField(
            String fieldLabel, final File dir, final int mode, final FileFilter filter) {
        validateNotTabbed();
        final ZapTextField text = new ZapTextField();
        if (dir != null) {
            text.setText(dir.getAbsolutePath());
        }
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.add(
                text,
                LayoutHelper.getGBC(
                        0, 0, 1, 1.0D, 0.0D, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4)));
        panel.add(
                createFileChooserButton(this, text, mode, filter),
                LayoutHelper.getGBC(
                        1, 0, 1, 0.0D, 0.0D, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4)));

        this.addField(fieldLabel, text, panel, 0.0D);
    }

    public void addFileSelectField(
            int tabIndex,
            final String fieldLabel,
            final File dir,
            final int mode,
            final FileFilter filter) {
        validateTabbed(tabIndex);
        final ZapTextField text = new ZapTextField();
        if (dir != null) {
            text.setText(dir.getAbsolutePath());
        }
        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                fieldLabel,
                text,
                getSideBySidePanel(text, createFileChooserButton(this, text, mode, filter)),
                0.0D);
        this.incTabOffset(tabIndex);
    }

    public void addCustomComponent(int tabIndex, Component component) {
        validateTabbed(tabIndex);
        if (this.fieldList.contains(component)) {
            throw new IllegalArgumentException("Component already added: " + component);
        }
        this.tabPanels
                .get(tabIndex)
                .add(
                        component,
                        LayoutHelper.getGBC(
                                0,
                                this.tabOffsets.get(tabIndex),
                                2,
                                fieldWeight,
                                0.0D,
                                GridBagConstraints.BOTH,
                                new Insets(4, 4, 4, 4)));

        if (this.fieldList.isEmpty()) {

            component.requestFocusInWindow();
        }
        this.fieldList.add(component);
        this.incTabOffset(tabIndex);
    }

    public void addCustomComponent(Component component) {
        validateNotTabbed();
        if (this.fieldList.contains(component)) {
            throw new IllegalArgumentException("Component already added: " + component);
        }
        this.getMainPanel()
                .add(
                        component,
                        LayoutHelper.getGBC(
                                0,
                                this.fieldList.size(),
                                2,
                                fieldWeight,
                                0.0D,
                                GridBagConstraints.BOTH,
                                new Insets(4, 4, 4, 4)));
        if (this.fieldList.isEmpty()) {

            component.requestFocusInWindow();
        }
        this.fieldList.add(component);
    }

    public void addCustomComponent(int tabIndex, String componentLabel, Component component) {
        addCustomComponent(tabIndex, componentLabel, component, 0.0D);
    }

    public void addCustomComponent(
            int tabIndex, String componentLabel, Component component, double weighty) {
        validateTabbed(tabIndex);
        this.addField(
                this.tabPanels.get(tabIndex),
                this.tabOffsets.get(tabIndex),
                componentLabel,
                component,
                component,
                weighty);
        this.incTabOffset(tabIndex);
    }

    public void addCustomComponent(String componentLabel, Component component) {
        addCustomComponent(componentLabel, component, 0.0D);
    }

    public void addCustomComponent(String componentLabel, Component component, double weighty) {
        validateNotTabbed();
        this.addField(componentLabel, component, component, weighty);
    }

    public void siteNodeSelected(String field, SiteNode node) {}

    public void targetSelected(String field, Target target) {}

    public Component getField(String fieldLabel) {
        return this.fieldMap.get(fieldLabel);
    }

    public String getStringValue(String fieldLabel) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c != null) {
            if (c instanceof JTextComponent) {
                return ((JTextComponent) c).getText();
            } else if (c instanceof JComboBox) {
                return (String) ((JComboBox<?>) c).getSelectedItem();
            } else {
                handleUnexpectedFieldClass(fieldLabel, c);
            }
        }
        return null;
    }

    public char[] getPasswordValue(String fieldLabel) {
        Component c = this.fieldMap.get(fieldLabel);
        if (!(c instanceof JPasswordField)) {
            return null;
        }

        return ((JPasswordField) c).getPassword();
    }

    public Context getContextValue(String fieldLabel) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c != null) {
            if (c instanceof ContextSelectComboBox) {
                return ((ContextSelectComboBox) c).getSelectedContext();
            } else {
                handleUnexpectedFieldClass(fieldLabel, c);
            }
        }
        return null;
    }

    public void setContextValue(String fieldLabel, Context context) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c != null) {
            if (c instanceof ContextSelectComboBox) {
                ((ContextSelectComboBox) c).setSelectedItem(context);
            } else {
                handleUnexpectedFieldClass(fieldLabel, c);
            }
        }
    }

    public void setFieldValue(String fieldLabel, String value) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c != null) {
            if (c instanceof JTextComponent) {
                ((JTextComponent) c).setText(value);
            } else if (c instanceof JComboBox) {
                ((JComboBox<?>) c).setSelectedItem(value);
            } else if (c instanceof JLabel) {
                ((JLabel) c).setText(value);
            } else {
                handleUnexpectedFieldClass(fieldLabel, c);
            }
        }
    }

    public void setFieldValue(String fieldLabel, boolean value) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c != null) {
            if (c instanceof JCheckBox) {
                ((JCheckBox) c).setSelected(value);
            } else {
                handleUnexpectedFieldClass(fieldLabel, c);
            }
        }
    }

    public boolean isEmptyField(String fieldLabel) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c != null) {
            Object value = null;
            if (c instanceof JTextComponent) {
                return ((JTextComponent) c).getDocument().getLength() == 0;
            } else if (c instanceof JComboBox) {
                value = ((JComboBox<?>) c).getSelectedItem();
            } else if (c instanceof ZapNumberSpinner) {
                value = ((ZapNumberSpinner) c).getValue();
                if ((Integer) value < 0) {
                    value = null;
                }
            } else {
                handleUnexpectedFieldClass(fieldLabel, c);
            }
            return value == null || value.toString().length() == 0;
        }
        return true;
    }

    public int getIntValue(String fieldLabel) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c != null) {
            if (c instanceof ZapNumberSpinner) {
                return ((ZapNumberSpinner) c).getValue();
            } else if (c instanceof JComboBox) {
                return (Integer) ((JComboBox<?>) c).getSelectedItem();
            } else {
                handleUnexpectedFieldClass(fieldLabel, c);
            }
        }
        return -1;
    }

    public void setFieldValue(String fieldLabel, int value) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c != null) {
            if (c instanceof ZapNumberSpinner) {
                ((ZapNumberSpinner) c).setValue(value);
            } else if (c instanceof JComboBox) {
                ((JComboBox<?>) c).setSelectedItem(value);
            } else {
                handleUnexpectedFieldClass(fieldLabel, c);
            }
        }
    }

    public void addReadOnlyField(String fieldLabel, String value, boolean doubleWidth) {
        validateNotTabbed();
        JLabel field = new JLabel();
        if (value != null) {
            field.setText(value);
        }
        if (doubleWidth) {
            this.getMainPanel()
                    .add(
                            field,
                            LayoutHelper.getGBC(
                                    0,
                                    this.fieldList.size(),
                                    2,
                                    0.0D,
                                    0.0D,
                                    GridBagConstraints.BOTH,
                                    new Insets(4, 4, 4, 4)));
            this.fieldList.add(field);
            this.fieldMap.put(fieldLabel, field);
        } else {
            this.addField(fieldLabel, field, field, 0.0D);
        }
    }

    public void addReadOnlyField(
            int tabIndex, String fieldLabel, String value, boolean doubleWidth) {
        validateTabbed(tabIndex);
        JLabel field = new JLabel();
        if (value != null) {
            field.setText(value);
        }

        if (doubleWidth) {
            JPanel panel = this.tabPanels.get(tabIndex);
            panel.add(
                    field,
                    LayoutHelper.getGBC(
                            0,
                            this.tabOffsets.get(tabIndex),
                            2,
                            1.0D,
                            0.0D,
                            GridBagConstraints.BOTH,
                            new Insets(4, 4, 4, 4)));
            this.fieldList.add(field);
            this.fieldMap.put(fieldLabel, field);
            incTabOffset(tabIndex);

        } else {
            this.addField(
                    this.tabPanels.get(tabIndex),
                    this.tabOffsets.get(tabIndex),
                    fieldLabel,
                    field,
                    field,
                    0.0D);
        }
        incTabOffset(tabIndex);
    }

    public void setCustomTabPanel(int i, JComponent panel) {
        validateTabbed(i);
        this.tabPanels
                .get(i)
                .add(panel, LayoutHelper.getGBC(0, 0, 1, 1.0D, 1.0D, GridBagConstraints.BOTH));
    }

    public Boolean getBoolValue(String fieldLabel) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c != null) {
            if (c instanceof JCheckBox) {
                return ((JCheckBox) c).isSelected();
            } else {
                handleUnexpectedFieldClass(fieldLabel, c);
            }
        }
        return null;
    }

    public void addFieldListener(String fieldLabel, ActionListener listener) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c != null) {
            if (c instanceof JTextField) {
                ((JTextField) c).addActionListener(listener);
            } else if (c instanceof JComboBox) {
                ((JComboBox<?>) c).addActionListener(listener);
            } else if (c instanceof JCheckBox) {
                ((JCheckBox) c).addActionListener(listener);
            } else {
                handleUnexpectedFieldClass(fieldLabel, c);
            }
        }
    }

    public void addFieldListener(String fieldLabel, MouseAdapter listener) {
        this.fieldMap.computeIfPresent(
                fieldLabel,
                (k, c) -> {
                    c.addMouseListener(listener);
                    return c;
                });
    }

    public void setFieldPopupMenu(String fieldLabel, JPopupMenu popup) {
        Component c = this.fieldMap.get(fieldLabel);
        if (c != null) {
            if (c instanceof JComponent) {
                ((JComponent) c).setComponentPopupMenu(popup);
            } else {
                handleUnexpectedFieldClass(fieldLabel, c);
            }
        }
    }

    public void setFieldMainPopupMenu(String fieldLabel) {
        setFieldPopupMenu(fieldLabel, getMainPopupMenu());
    }

    private static JPopupMenu getMainPopupMenu() {
        if (mainPopupMenu == null) {
            mainPopupMenu =
                    new JPopupMenu() {

                        private static final long serialVersionUID = 1L;

                        @Override
                        public void show(Component invoker, int x, int y) {
                            View.getSingleton().getPopupMenu().show(invoker, x, y);
                        }
                    };
        }
        return mainPopupMenu;
    }

    public void removeAllFields() {
        if (this.isTabbed()) {
            for (JPanel panel : this.tabPanels) {
                panel.removeAll();
            }
            Collections.fill(tabOffsets, 0);
        } else {
            this.getMainPanel().removeAll();
        }
        this.fieldList.clear();
        this.fieldMap.clear();
    }

    public void requestTabFocus(int tabIndex) {
        validateTabbed(tabIndex);
        tabbedPane.setSelectedComponent(getTabComponent(this.tabPanels.get(tabIndex)));
    }

    private JComponent getTabComponent(JPanel panel) {
        JScrollPane scrollPane = panelToScrollPaneMap.get(panel);
        if (scrollPane != null) {
            return scrollPane;
        }
        return panel;
    }

    public void setTabsVisible(String[] tabLabels, boolean visible) {
        if (visible) {
            for (String label : tabLabels) {
                String name = Constant.messages.getString(label);
                JPanel tabPanel = this.tabNameMap.get(label);
                tabbedPane.addTab(name, getTabComponent(tabPanel));
            }
        } else {
            for (String label : tabLabels) {
                JPanel tabPanel = this.tabNameMap.get(label);
                this.tabbedPane.remove(getTabComponent(tabPanel));
            }
        }
    }

    protected void setTabScrollable(String tabLabel, boolean scrollable) {
        JPanel tabPanel = this.tabNameMap.get(tabLabel);
        if (tabPanel == null) {
            return;
        }

        if (scrollable) {
            if (isTabScrollable(tabPanel)) {
                return;
            }

            String title = Constant.messages.getString(tabLabel);
            int tabIndex = tabbedPane.indexOfTab(title);
            boolean selected = tabbedPane.getSelectedIndex() == tabIndex;

            JScrollPane scrollPane = createTabScrollable(tabLabel, tabPanel);
            if (scrollPane == null) {
                return;
            }
            panelToScrollPaneMap.put(tabPanel, scrollPane);

            if (tabIndex == -1) {
                return;
            }

            tabbedPane.insertTab(title, null, scrollPane, null, tabIndex);
            if (selected) {
                tabbedPane.setSelectedIndex(tabIndex);
            }
            return;
        }

        if (!isTabScrollable(tabPanel)) {
            return;
        }

        String title = Constant.messages.getString(tabLabel);
        int tabIndex = tabbedPane.indexOfTab(title);
        tabbedPane.insertTab(title, null, tabPanel, null, tabIndex);
        tabbedPane.removeTabAt(tabIndex + 1);
        panelToScrollPaneMap.remove(tabPanel);
    }

    private boolean isTabScrollable(JPanel tabPanel) {
        return panelToScrollPaneMap.containsKey(tabPanel);
    }

    protected boolean isTabScrollable(String tabLabel) {
        JPanel tabPanel = this.tabNameMap.get(tabLabel);
        if (tabPanel == null) {
            return false;
        }
        return isTabScrollable(tabPanel);
    }

    protected JScrollPane createTabScrollable(String tabLabel, JPanel tabPanel) {
        return new JScrollPane(
                tabPanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    }

    public abstract void save();

    public abstract String validateFields();
}
