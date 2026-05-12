package org.parosproxy.paros.view;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.HeadlessException;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Collection;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.AbstractDialog;
import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.view.LayoutHelper;

public class AbstractParamDialog extends AbstractDialog {

    private static final long serialVersionUID = -5223178126156052670L;
    private static final Logger LOGGER = LogManager.getLogger(AbstractParamDialog.class);

    private int exitResult = JOptionPane.CANCEL_OPTION;

    private JPanel jContentPane = null;
    private JButton btnOK = null;
    private JButton btnCancel = null;
    private AbstractParamContainerPanel jSplitPane;

    private JLabel footer = null;
    private String rootName = null;

    public AbstractParamDialog() {
        super();
        initialize();
    }

    public AbstractParamDialog(Window parent, boolean modal, String title, String rootName) {
        super(parent, modal);
        this.rootName = rootName;
        initialize();
        this.setTitle(title);
    }

    private void initialize() {

        this.setModalityType(ModalityType.DOCUMENT_MODAL);

        if (Model.getSingleton().getOptionsParam().getViewParam().getWmUiHandlingOption() == 0) {
            this.setSize(500, 375);
        }

        this.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        this.setContentPane(getJContentPane());
    }

    private javax.swing.JPanel getJContentPane() {
        if (jContentPane == null) {

            jContentPane = new JPanel();
            jContentPane.setLayout(new GridBagLayout());
            jContentPane.add(getJSplitPane(), LayoutHelper.getGBC(0, 0, 1, 1.0, 1.0));

            JPanel footerPane = new JPanel();
            footerPane.setLayout(new GridBagLayout());
            footer = new JLabel();

            int x = 0;
            JButton[] extraButtons = this.getExtraButtons();
            if (extraButtons != null) {
                for (JButton button : extraButtons) {
                    footerPane.add(
                            button,
                            LayoutHelper.getGBC(
                                    x++,
                                    0,
                                    1,
                                    0.0,
                                    0.0,
                                    GridBagConstraints.NONE,
                                    GridBagConstraints.WEST,
                                    new Insets(2, 2, 2, 2)));
                }
            }

            footerPane.add(footer, LayoutHelper.getGBC(x++, 0, 1, 1.0, new Insets(2, 2, 2, 2)));
            footerPane.add(
                    getBtnCancel(),
                    LayoutHelper.getGBC(
                            x++,
                            0,
                            1,
                            0.0,
                            0.0,
                            GridBagConstraints.NONE,
                            GridBagConstraints.EAST,
                            new Insets(2, 2, 2, 2)));
            footerPane.add(
                    getBtnOK(),
                    LayoutHelper.getGBC(
                            x++,
                            0,
                            1,
                            0.0,
                            0.0,
                            GridBagConstraints.NONE,
                            GridBagConstraints.EAST,
                            new Insets(2, 2, 2, 2)));

            jContentPane.add(footerPane, LayoutHelper.getGBC(0, 1, 1, 1.0, 0.0));
        }

        return jContentPane;
    }

    public void setFooter(String text) {
        footer.setText(text);
    }

    public JButton[] getExtraButtons() {
        return null;
    }

    private JButton getBtnOK() {
        if (btnOK == null) {
            btnOK = new JButton();
            btnOK.setName("btnOK");
            btnOK.setText(Constant.messages.getString("all.button.ok"));
            btnOK.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {

                            try {
                                validateParam();
                                saveParam();
                                exitResult = JOptionPane.OK_OPTION;

                                AbstractParamDialog.this.setVisible(false);

                            } catch (Exception ex) {
                                LOGGER.debug("Failed to validate or save the panels: ", ex);
                                View.getSingleton()
                                        .showWarningDialog(
                                                AbstractParamDialog.this,
                                                Constant.messages.getString(
                                                        "options.dialog.save.error",
                                                        ex.getMessage()));
                            }
                        }
                    });
        }
        return btnOK;
    }

    protected JButton getBtnCancel() {
        if (btnCancel == null) {
            btnCancel = new JButton();
            btnCancel.setName("btnCancel");
            btnCancel.setText(Constant.messages.getString("all.button.cancel"));
            btnCancel.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {

                            exitResult = JOptionPane.CANCEL_OPTION;
                            AbstractParamDialog.this.setVisible(false);
                        }
                    });
        }
        return btnCancel;
    }

    private AbstractParamContainerPanel getJSplitPane() {
        if (jSplitPane == null) {
            jSplitPane = new AbstractParamContainerPanel();
            jSplitPane.setVisible(true);
            if (this.rootName != null) {
                jSplitPane.getRootNode().setUserObject(rootName);
            }
        }

        return jSplitPane;
    }

    public void addParamPanel(
            String[] parentParams, String name, AbstractParamPanel panel, boolean sort) {
        this.getJSplitPane().addParamPanel(parentParams, name, panel, sort);
    }

    public void addParamPanel(String[] parentParams, AbstractParamPanel panel, boolean sort) {
        addParamPanel(parentParams, panel.getName(), panel, sort);
    }

    public void removeParamPanel(AbstractParamPanel panel) {
        this.getJSplitPane().removeParamPanel(panel);
    }

    public void showParamPanel(String parent, String child) {
        this.getJSplitPane().showParamPanel(parent, child);
    }

    public void showParamPanel(String name) {
        this.getJSplitPane().showParamPanel(name);
    }

    public void showParamPanel(AbstractParamPanel panel, String name) {
        this.getJSplitPane().showParamPanel(panel, name);
    }

    public void initParam(Object obj) {
        this.getJSplitPane().initParam(obj);
    }

    public void validateParam() throws Exception {
        this.getJSplitPane().validateParam();
    }

    public void saveParam() throws Exception {
        this.getJSplitPane().saveParam();
    }

    protected void expandRoot() {
        this.getJSplitPane().expandRoot();
    }

    protected void expandParamPanelNode(String panelName) {
        getJSplitPane().expandParamPanelNode(panelName);
    }

    protected boolean isParamPanelSelected(String panelName) {
        return getJSplitPane().isParamPanelSelected(panelName);
    }

    protected boolean isParamPanelOrChildSelected(String panelName) {
        return getJSplitPane().isParamPanelOrChildSelected(panelName);
    }

    public int showDialog(boolean showRoot) {
        return showDialog(showRoot, null);
    }

    public int showDialog(boolean showRoot, String panel) {
        this.getJSplitPane().showDialog(showRoot, panel);
        this.setVisible(true);
        return this.exitResult;
    }

    protected Collection<AbstractParamPanel> getPanels() {
        return this.getJSplitPane().getPanels();
    }

    public void printTree() {
        this.getJSplitPane().printTree();
    }

    public void renamePanel(AbstractParamPanel panel, String newPanelName) {
        this.getJSplitPane().renamePanel(panel, newPanelName);
    }
}
