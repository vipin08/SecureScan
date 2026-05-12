package org.zaproxy.zap.view.panels;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JToolBar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.extension.AbstractPanel;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session.OnContextsChangedListener;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.view.LayoutHelper;
import org.zaproxy.zap.view.ScanPanel;
import org.zaproxy.zap.view.widgets.ContextSelectComboBox;

public abstract class AbstractContextSelectToolbarStatusPanel extends AbstractPanel
        implements OnContextsChangedListener {

    private static final long serialVersionUID = 7164298579345445108L;
    private static final Logger LOGGER =
            LogManager.getLogger(AbstractContextSelectToolbarStatusPanel.class);

    protected static final short TOOLBAR_LOCATION_START = 0;

    protected static final short TOOLBAR_LOCATION_AFTER_CONTEXTS_SELECT = 1;

    protected static final short TOOLBAR_LOCATION_END = 99;

    protected String panelPrefix;

    private JToolBar panelToolbar = null;
    private JButton optionsButton = null;
    private ContextSelectComboBox contextSelectBox;

    public AbstractContextSelectToolbarStatusPanel(String prefix, ImageIcon icon) {
        super();
        this.panelPrefix = prefix;
        initialize(icon);
    }

    private void initialize(ImageIcon icon) {
        if (Model.getSingleton().getOptionsParam().getViewParam().getWmUiHandlingOption() == 0) {
            this.setSize(474, 251);
        }
        this.setName(Constant.messages.getString(panelPrefix + ".panel.title"));
        this.setIcon(icon);

        this.setLayout(new GridBagLayout());
        this.add(
                getPanelToolbar(),
                LayoutHelper.getGBC(0, 0, 1, 1.0d, 0.0d, GridBagConstraints.HORIZONTAL));
        this.add(getWorkPanel(), LayoutHelper.getGBC(0, 1, 1, 1.0d, 1.0d, GridBagConstraints.BOTH));

        Model.getSingleton().getSession().addOnContextsChangedListener(this);
    }

    private JToolBar getPanelToolbar() {
        if (panelToolbar == null) {

            panelToolbar = new javax.swing.JToolBar();
            panelToolbar.setLayout(new GridBagLayout());
            panelToolbar.setEnabled(true);
            panelToolbar.setFloatable(false);
            panelToolbar.setRollover(true);
            panelToolbar.setPreferredSize(new java.awt.Dimension(800, 30));
            panelToolbar.setName(panelPrefix + ".toolbar");

            setupToolbarElements(panelToolbar);
        }
        return panelToolbar;
    }

    protected void setupToolbarElements(JToolBar toolbar) {
        int x = 0;
        Insets insets = new Insets(0, 4, 0, 2);

        x = this.addToolBarElements(toolbar, TOOLBAR_LOCATION_START, x);

        toolbar.add(
                new JLabel(Constant.messages.getString(panelPrefix + ".toolbar.context.label")),
                LayoutHelper.getGBC(x++, 0, 1, 0, insets));
        toolbar.add(getContextSelectComboBox(), LayoutHelper.getGBC(x++, 0, 1, 0, insets));

        x = this.addToolBarElements(toolbar, TOOLBAR_LOCATION_AFTER_CONTEXTS_SELECT, x);

        toolbar.add(new JLabel(), LayoutHelper.getGBC(x++, 0, 1, 1.0)); 
        if (hasOptions()) {
            toolbar.add(getOptionsButton(), LayoutHelper.getGBC(x++, 0, 1, 0, insets));
        }

        this.addToolBarElements(toolbar, TOOLBAR_LOCATION_END, x);
    }

    protected JButton getOptionsButton() {
        if (optionsButton == null) {
            optionsButton = new JButton();
            optionsButton.setToolTipText(
                    Constant.messages.getString(panelPrefix + ".toolbar.button.options"));
            optionsButton.setIcon(
                    new ImageIcon(ScanPanel.class.getResource("/resource/icon/16/041.png")));
            optionsButton.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            Control.getSingleton()
                                    .getMenuToolsControl()
                                    .options(
                                            Constant.messages.getString(
                                                    panelPrefix + ".options.title"));
                        }
                    });
        }
        return optionsButton;
    }

    protected ContextSelectComboBox getContextSelectComboBox() {
        if (contextSelectBox == null) {
            contextSelectBox = new ContextSelectComboBox();
            contextSelectBox.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            contextSelected((Context) contextSelectBox.getSelectedItem());
                        }
                    });
        }
        return contextSelectBox;
    }

    protected int addToolBarElements(JToolBar toolBar, short location, int gridX) {
        return gridX;
    }

    protected void contextSelected(Context context) {
        LOGGER.debug("Selected new context: {}", context);
        switchViewForContext(context);
    }

    public Context getSelectedContext() {
        return contextSelectBox.getSelectedContext();
    }

    @Override
    public void contextAdded(Context context) {
        LOGGER.debug("Context added...");
        contextSelectBox.reloadContexts(true);
    }

    @Override
    public void contextDeleted(Context context) {
        LOGGER.debug("Context deleted...");
        contextSelectBox.reloadContexts(false);
        contextSelectBox.setSelectedIndex(-1);
    }

    @Override
    public void contextsChanged() {
        LOGGER.debug("Contexts changed...");
        contextSelectBox.reloadContexts(false);
        contextSelectBox.setSelectedIndex(-1);
    }

    public void unload() {
        Model.getSingleton().getSession().removeOnContextsChangedListener(this);
    }

    protected boolean hasOptions() {
        return true;
    }

    protected abstract Component getWorkPanel();

    protected abstract void switchViewForContext(Context context);
}
