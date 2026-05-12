package org.parosproxy.paros.view;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.AbstractPanel;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.OptionsParam;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.utils.DisplayUtils;
import org.zaproxy.zap.utils.Stats;
import org.zaproxy.zap.view.MainToolbarPanel;
import org.zaproxy.zap.view.ZapToggleButton;
import org.zaproxy.zap.view.widgets.PopupButton;

@SuppressWarnings("serial")
public class MainFrame extends AbstractFrame {

    private static final Logger LOGGER = LogManager.getLogger(MainFrame.class);

    private static final String TABS_VIEW_TOOL_TIP =
            Constant.messages.getString("view.toolbar.messagePanelsPosition.tabs");
    private static final String TAB_SIDE_BY_SIDE_VIEW_TOOL_TIP =
            Constant.messages.getString("view.toolbar.messagePanelsPosition.tabSideBySide");
    private static final String ABOVE_VIEW_TOOL_TIP =
            Constant.messages.getString("view.toolbar.messagePanelsPosition.above");
    private static final String DISABLED_ABOVE_VIEW_TOOL_TIP =
            Constant.messages.getString("view.toolbar.messagePanelsPosition.above.disabled");
    private static final String SIDE_BY_SIDE_VIEW_TOOL_TIP =
            Constant.messages.getString("view.toolbar.messagePanelsPosition.sideBySide");
    private static final String DISABLED_SIDE_BY_SIDE_VIEW_TOOL_TIP =
            Constant.messages.getString("view.toolbar.messagePanelsPosition.sideBySide.disabled");

    private static final long serialVersionUID = -1430550461546083192L;

    private final OptionsParam options;
    private JPanel paneContent = null;

    private final WorkbenchPanel paneStandard;
    private org.parosproxy.paros.view.MainMenuBar mainMenuBar = null;
    private JPanel paneDisplay = null;

    private MainToolbarPanel mainToolbarPanel = null;
    private MainFooterPanel mainFooterPanel = null;

    private ZapToggleButton showTabIconNamesButton;

    private JButton showAllTabsButton;

    private JButton hideAllTabsButton;

    private WorkbenchPanel.Layout workbenchLayout;

    private JToggleButton expandSelectLayoutButton;

    private JToggleButton expandStatusLayoutButton;

    private JToggleButton fullLayoutButton;

    private WorkbenchPanel.ResponsePanelPosition responsePanelPosition;

    private ZapToggleButton tabsResponsePanelPositionButton;

    private ZapToggleButton tabSideBySideResponsePanelPositionButton;

    private ZapToggleButton aboveResponsePanelPositionButton;

    private ZapToggleButton panelsResponsePanelPositionButton;

    private PopupButton lookAndFeelButton;

    public MainFrame(
            OptionsParam options, AbstractPanel requestPanel, AbstractPanel responsePanel) {
        super();

        if (options == null) {
            throw new IllegalArgumentException("Parameter options must not be null");
        }
        if (requestPanel == null) {
            throw new IllegalArgumentException("Parameter requestPanel must not be null");
        }
        if (responsePanel == null) {
            throw new IllegalArgumentException("Parameter responsePanel must not be null");
        }

        this.options = options;
        paneStandard = new WorkbenchPanel(options.getViewParam(), requestPanel, responsePanel);
        paneStandard.setLayout(new CardLayout());
        paneStandard.setName("paneStandard");

        initialize();

        applyViewOptions();
    }

    private void initialize() {
        this.setJMenuBar(getMainMenuBar());
        this.setContentPane(getPaneContent());
        this.setPreferredSize(new Dimension(1000, 800));
        this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        this.addWindowListener(
                new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        getMainMenuBar().getMenuFileControl().exit();
                    }
                });

        this.setVisible(false);
    }

    private JPanel getPaneContent() {
        if (paneContent == null) {

            paneContent = new JPanel();
            paneContent.setLayout(new BoxLayout(getPaneContent(), BoxLayout.Y_AXIS));
            paneContent.setEnabled(true);

            paneContent.add(getMainToolbarPanel(), null);

            paneContent.add(getPaneDisplay(), null);
            paneContent.add(getMainFooterPanel(), null);
        }
        return paneContent;
    }

    public WorkbenchPanel getWorkbench() {
        return paneStandard;
    }

    public org.parosproxy.paros.view.MainMenuBar getMainMenuBar() {
        if (mainMenuBar == null) {
            mainMenuBar = new org.parosproxy.paros.view.MainMenuBar();
        }
        return mainMenuBar;
    }

    public JPanel getPaneDisplay() {
        if (paneDisplay == null) {
            paneDisplay = new JPanel();
            paneDisplay.setLayout(new CardLayout());
            paneDisplay.setName("paneDisplay");
            paneDisplay.add(getWorkbench(), getWorkbench().getName());
        }
        return paneDisplay;
    }

    public MainToolbarPanel getMainToolbarPanel() {
        if (mainToolbarPanel == null) {
            mainToolbarPanel = new MainToolbarPanel();

            mainToolbarPanel.addToolBarComponent(getLookAndFeelButton());
            mainToolbarPanel.addSeparator();

            mainToolbarPanel.addButton(getShowAllTabsButton());
            mainToolbarPanel.addButton(getHideAllTabsButton());
            mainToolbarPanel.addButton(getShowTabIconNamesButton());
            mainToolbarPanel.addSeparator();

            ButtonGroup layoutsButtonGroup = new ButtonGroup();
            mainToolbarPanel.addButton(getExpandSelectLayoutButton());
            layoutsButtonGroup.add(getExpandSelectLayoutButton());
            mainToolbarPanel.addButton(getExpandStatusLayoutButton());
            layoutsButtonGroup.add(getExpandStatusLayoutButton());
            mainToolbarPanel.addButton(getFullLayoutButton());
            layoutsButtonGroup.add(getFullLayoutButton());
            mainToolbarPanel.addSeparator();

            ButtonGroup responsePanelPositionsButtonGroup = new ButtonGroup();
            mainToolbarPanel.addButton(getTabsResponsePanelPositionButton());
            responsePanelPositionsButtonGroup.add(getTabsResponsePanelPositionButton());
            mainToolbarPanel.addButton(getTabSideBySideResponsePanelPositionButton());
            responsePanelPositionsButtonGroup.add(getTabSideBySideResponsePanelPositionButton());
            mainToolbarPanel.addButton(getPanelsResponsePanelPositionButton());
            responsePanelPositionsButtonGroup.add(getPanelsResponsePanelPositionButton());
            mainToolbarPanel.addButton(getAboveResponsePanelPositionButton());
            responsePanelPositionsButtonGroup.add(getAboveResponsePanelPositionButton());
            mainToolbarPanel.addSeparator();
        }
        return mainToolbarPanel;
    }

    private JButton getShowAllTabsButton() {
        if (showAllTabsButton == null) {
            showAllTabsButton = new JButton();
            showAllTabsButton.setIcon(
                    new ImageIcon(
                            WorkbenchPanel.class.getResource(
                                    "/resource/icon/fugue/ui-tab-show.png")));
            showAllTabsButton.setToolTipText(Constant.messages.getString("menu.view.tabs.show"));
            DisplayUtils.scaleIcon(showAllTabsButton);

            showAllTabsButton.addActionListener(
                    new java.awt.event.ActionListener() {

                        @Override
                        public void actionPerformed(ActionEvent e) {
                            View.getSingleton().showAllTabs();
                            Stats.incCounter("stats.ui.maintoolbar.button.tabs.showall");
                        }
                    });
        }
        return showAllTabsButton;
    }

    private JButton getHideAllTabsButton() {
        if (hideAllTabsButton == null) {
            hideAllTabsButton = new JButton();
            hideAllTabsButton.setIcon(
                    new ImageIcon(
                            WorkbenchPanel.class.getResource(
                                    "/resource/icon/fugue/ui-tab-hide.png")));
            hideAllTabsButton.setToolTipText(Constant.messages.getString("menu.view.tabs.hide"));
            DisplayUtils.scaleIcon(hideAllTabsButton);

            hideAllTabsButton.addActionListener(
                    new java.awt.event.ActionListener() {

                        @Override
                        public void actionPerformed(ActionEvent e) {
                            View.getSingleton().hideAllTabs();
                            Stats.incCounter("stats.ui.maintoolbar.button.tabs.hideall");
                        }
                    });
        }
        return hideAllTabsButton;
    }

    private JToggleButton getShowTabIconNamesButton() {
        if (showTabIconNamesButton == null) {
            showTabIconNamesButton = new ZapToggleButton();
            showTabIconNamesButton.setIcon(
                    new ImageIcon(
                            WorkbenchPanel.class.getResource("/resource/icon/ui_tab_icon.png")));
            showTabIconNamesButton.setToolTipText(
                    Constant.messages.getString("view.toolbar.showNames"));
            showTabIconNamesButton.setSelectedIcon(
                    new ImageIcon(
                            WorkbenchPanel.class.getResource("/resource/icon/ui_tab_text.png")));
            showTabIconNamesButton.setSelectedToolTipText(
                    Constant.messages.getString("view.toolbar.showIcons"));
            showTabIconNamesButton.setSelected(
                    Model.getSingleton().getOptionsParam().getViewParam().getShowTabNames());
            DisplayUtils.scaleIcon(showTabIconNamesButton);

            showTabIconNamesButton.addActionListener(
                    new java.awt.event.ActionListener() {

                        @Override
                        public void actionPerformed(ActionEvent evt) {
                            boolean showTabNames = getShowTabIconNamesButton().isSelected();
                            setShowTabNames(showTabNames);
                            Model.getSingleton()
                                    .getOptionsParam()
                                    .getViewParam()
                                    .setShowTabNames(showTabNames);
                            Stats.incCounter("stats.ui.maintoolbar.button.tabs.namesicons");
                            try {
                                Model.getSingleton()
                                        .getOptionsParam()
                                        .getViewParam()
                                        .getConfig()
                                        .save();
                            } catch (ConfigurationException e) {
                                LOGGER.error(e.getMessage(), e);
                            }
                        }
                    });
        }
        return showTabIconNamesButton;
    }

    private JToggleButton getExpandSelectLayoutButton() {
        if (expandSelectLayoutButton == null) {
            expandSelectLayoutButton =
                    new JToggleButton(
                            new ChangeWorkbenchLayoutAction(
                                    WorkbenchPanel.class.getResource(
                                            "/resource/icon/expand_sites.png"),
                                    WorkbenchPanel.Layout.EXPAND_SELECT));
            expandSelectLayoutButton.setToolTipText(
                    Constant.messages.getString("view.toolbar.expandSites"));
        }
        return expandSelectLayoutButton;
    }

    private JToggleButton getExpandStatusLayoutButton() {
        if (expandStatusLayoutButton == null) {
            expandStatusLayoutButton =
                    new JToggleButton(
                            new ChangeWorkbenchLayoutAction(
                                    WorkbenchPanel.class.getResource(
                                            "/resource/icon/expand_info.png"),
                                    WorkbenchPanel.Layout.EXPAND_STATUS));
            expandStatusLayoutButton.setToolTipText(
                    Constant.messages.getString("view.toolbar.expandInfo"));
        }
        return expandStatusLayoutButton;
    }

    private JToggleButton getFullLayoutButton() {
        if (fullLayoutButton == null) {
            fullLayoutButton =
                    new JToggleButton(
                            new ChangeWorkbenchLayoutAction(
                                    WorkbenchPanel.class.getResource(
                                            "/resource/icon/expand_full.png"),
                                    WorkbenchPanel.Layout.FULL));
            fullLayoutButton.setToolTipText(Constant.messages.getString("view.toolbar.expandFull"));
        }
        return fullLayoutButton;
    }

    private ZapToggleButton getTabsResponsePanelPositionButton() {
        if (tabsResponsePanelPositionButton == null) {
            tabsResponsePanelPositionButton =
                    new ZapToggleButton(
                            new SetResponsePanelPositionAction(
                                    WorkbenchPanel.class.getResource(
                                            "/resource/icon/layout_tabbed.png"),
                                    WorkbenchPanel.ResponsePanelPosition.TABS_SIDE_BY_SIDE));
            tabsResponsePanelPositionButton.setToolTipText(TABS_VIEW_TOOL_TIP);
        }
        return tabsResponsePanelPositionButton;
    }

    private ZapToggleButton getTabSideBySideResponsePanelPositionButton() {
        if (tabSideBySideResponsePanelPositionButton == null) {
            tabSideBySideResponsePanelPositionButton =
                    new ZapToggleButton(
                            new SetResponsePanelPositionAction(
                                    WorkbenchPanel.class.getResource(
                                            "/resource/icon/layout_tabbed_split.png"),
                                    WorkbenchPanel.ResponsePanelPosition.TAB_SIDE_BY_SIDE));
            tabSideBySideResponsePanelPositionButton.setToolTipText(TAB_SIDE_BY_SIDE_VIEW_TOOL_TIP);
        }
        return tabSideBySideResponsePanelPositionButton;
    }

    private ZapToggleButton getPanelsResponsePanelPositionButton() {
        if (panelsResponsePanelPositionButton == null) {
            panelsResponsePanelPositionButton =
                    new ZapToggleButton(
                            new SetResponsePanelPositionAction(
                                    WorkbenchPanel.class.getResource(
                                            "/resource/icon/layout_horizontal_split.png"),
                                    WorkbenchPanel.ResponsePanelPosition.PANELS_SIDE_BY_SIDE));
            panelsResponsePanelPositionButton.setToolTipText(SIDE_BY_SIDE_VIEW_TOOL_TIP);
            panelsResponsePanelPositionButton.setDisabledToolTipText(
                    DISABLED_SIDE_BY_SIDE_VIEW_TOOL_TIP);
        }
        return panelsResponsePanelPositionButton;
    }

    private ZapToggleButton getAboveResponsePanelPositionButton() {
        if (aboveResponsePanelPositionButton == null) {
            aboveResponsePanelPositionButton =
                    new ZapToggleButton(
                            new SetResponsePanelPositionAction(
                                    WorkbenchPanel.class.getResource(
                                            "/resource/icon/layout_vertical_split.png"),
                                    WorkbenchPanel.ResponsePanelPosition.PANEL_ABOVE));
            aboveResponsePanelPositionButton.setToolTipText(ABOVE_VIEW_TOOL_TIP);
            aboveResponsePanelPositionButton.setDisabledToolTipText(DISABLED_ABOVE_VIEW_TOOL_TIP);
        }
        return aboveResponsePanelPositionButton;
    }

    private PopupButton getLookAndFeelButton() {
        if (lookAndFeelButton == null) {
            lookAndFeelButton =
                    new PopupButton() {
                        private static final long serialVersionUID = 1L;

                        @Override
                        public List<String> getMenuItemNames() {
                            List<String> list = new ArrayList<>();
                            UIManager.LookAndFeelInfo[] looks =
                                    UIManager.getInstalledLookAndFeels();
                            for (UIManager.LookAndFeelInfo look : looks) {
                                list.add(look.getName());
                            }
                            return list;
                        }

                        @Override
                        public void menuItemSelected(String option) {
                            UIManager.LookAndFeelInfo[] looks =
                                    UIManager.getInstalledLookAndFeels();
                            for (UIManager.LookAndFeelInfo look : looks) {
                                if (look.getName().equals(option)) {
                                    options.getViewParam().setLookAndFeelInfo(look);
                                    Stats.incCounter(
                                            "stats.ui.toolbar.laf." + option.replace(" ", ""));
                                }
                            }
                        }

                        @Override
                        public String getSelectedMenuItem() {
                            return options.getViewParam().getLookAndFeel();
                        }
                    };
            lookAndFeelButton.setIcon(
                    new ImageIcon(
                            WorkbenchPanel.class.getResource(
                                    "/resource/icon/fugue/ui-color-picker-switch.png")));
            lookAndFeelButton.setToolTipText(
                    Constant.messages.getString("view.toolbar.switchLookAndFeel"));
        }
        return lookAndFeelButton;
    }

    public MainFooterPanel getMainFooterPanel() {
        if (mainFooterPanel == null) {
            mainFooterPanel = new MainFooterPanel();
        }
        return mainFooterPanel;
    }

    public void applyViewOptions() {
        setMainToolbarVisible(options.getViewParam().isShowMainToolbar());

        setWorkbenchLayout(
                WorkbenchPanel.Layout.getLayout(options.getViewParam().getDisplayOption()));

        WorkbenchPanel.ResponsePanelPosition position =
                WorkbenchPanel.ResponsePanelPosition.TABS_SIDE_BY_SIDE;
        try {
            position =
                    WorkbenchPanel.ResponsePanelPosition.valueOf(
                            options.getViewParam().getResponsePanelPosition());
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Failed to restore the position of response panel: ", e);
        }
        setResponsePanelPosition(position);

        setShowTabNames(options.getViewParam().getShowTabNames());
    }

    public void setWorkbenchLayout(WorkbenchPanel.Layout layout) {
        if (layout == null) {
            throw new IllegalArgumentException("Parameter layout must not be null.");
        }

        if (workbenchLayout == layout) {
            return;
        }

        workbenchLayout = layout;

        switch (workbenchLayout) {
            case EXPAND_STATUS:
                getExpandStatusLayoutButton().setSelected(true);
                setResponsePanelPositionButtonsEnabled(true);
                break;
            case FULL:
                getFullLayoutButton().setSelected(true);
                setResponsePanelPositionButtonsEnabled(false);
                break;
            case EXPAND_SELECT:
            default:
                getExpandSelectLayoutButton().setSelected(true);
                setResponsePanelPositionButtonsEnabled(true);
                break;
        }

        getWorkbench().setWorkbenchLayout(workbenchLayout);
        options.getViewParam().setDisplayOption(workbenchLayout.getId());
    }

    private void setResponsePanelPositionButtonsEnabled(boolean enabled) {
        panelsResponsePanelPositionButton.setEnabled(enabled);
        aboveResponsePanelPositionButton.setEnabled(enabled);
    }

    public WorkbenchPanel.Layout getWorkbenchLayout() {
        return workbenchLayout;
    }

    public void setResponsePanelPosition(WorkbenchPanel.ResponsePanelPosition position) {
        if (position == null) {
            throw new IllegalArgumentException("Parameter position must not be null.");
        }

        if (responsePanelPosition == position) {
            return;
        }

        if (getWorkbench().hasAnyDetachedRequestResponseTabs()
                && View.getSingleton()
                                .showConfirmDialog(
                                        Constant.messages.getString(
                                                "view.toolbar.messagePanelsPosition.confirmCloseDetached"))
                        != JOptionPane.OK_OPTION) {
            setResponsePanelPositionButtonSelected(responsePanelPosition);
            return;
        }

        responsePanelPosition = position;
        setResponsePanelPositionButtonSelected(position);

        getWorkbench().closeAllDetachedRequestResponseTabs();
        getWorkbench().setResponsePanelPosition(responsePanelPosition);
        options.getViewParam().setResponsePanelPosition(responsePanelPosition.toString());
    }

    private void setResponsePanelPositionButtonSelected(
            WorkbenchPanel.ResponsePanelPosition position) {
        switch (position) {
            case PANEL_ABOVE:
                aboveResponsePanelPositionButton.setSelected(true);
                break;
            case PANELS_SIDE_BY_SIDE:
                panelsResponsePanelPositionButton.setSelected(true);
                break;
            case TAB_SIDE_BY_SIDE:
                tabSideBySideResponsePanelPositionButton.setSelected(true);
                break;
            case TABS_SIDE_BY_SIDE:
            default:
                tabsResponsePanelPositionButton.setSelected(true);
        }
    }

    public WorkbenchPanel.ResponsePanelPosition getResponsePanelPosition() {
        return responsePanelPosition;
    }

    public void setShowTabNames(boolean showTabNames) {
        getWorkbench().toggleTabNames(showTabNames);
        getShowTabIconNamesButton().setSelected(showTabNames);
    }

    public void setTitle(Session session) {
        StringBuilder strBuilder = new StringBuilder();
        if (session != null) {
            strBuilder.append(session.getSessionName()).append(" - ");
            if (!session.isNewState()) {
                File file = new File(session.getFileName());
                strBuilder.append(file.getName().replaceAll(".session\\z", "")).append(" - ");
            }
        }
        strBuilder.append(Constant.PROGRAM_NAME).append(' ').append(Constant.PROGRAM_VERSION);
        super.setTitle(strBuilder.toString());
    }

    @Override
    @Deprecated
    public void setTitle(String title) {
        StringBuilder strBuilder = new StringBuilder();
        if (title != null && !title.isEmpty()) {
            strBuilder.append(title);
            strBuilder.append(" - ");
        }
        strBuilder.append(Constant.PROGRAM_NAME).append(' ').append(Constant.PROGRAM_VERSION);
        super.setTitle(strBuilder.toString());
    }

    public void setMainToolbarVisible(boolean visible) {
        getMainToolbarPanel().setVisible(visible);
    }

    private class ChangeWorkbenchLayoutAction extends AbstractAction {

        private static final long serialVersionUID = 8323387638733162321L;

        private final WorkbenchPanel.Layout layout;

        public ChangeWorkbenchLayoutAction(URL iconURL, WorkbenchPanel.Layout layout) {
            super("", DisplayUtils.getScaledIcon(new ImageIcon(iconURL)));

            this.layout = layout;
        }

        @Override
        public void actionPerformed(ActionEvent evt) {
            setWorkbenchLayout(layout);
            Stats.incCounter("stats.ui.maintoolbar.button.layout." + layout.name());
        }
    }

    private class SetResponsePanelPositionAction extends AbstractAction {

        private static final long serialVersionUID = 756133292459364854L;

        private final WorkbenchPanel.ResponsePanelPosition position;

        public SetResponsePanelPositionAction(
                URL iconLocation, WorkbenchPanel.ResponsePanelPosition position) {
            super("", new ImageIcon(iconLocation));

            this.position = position;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            setResponsePanelPosition(position);
            Stats.incCounter("stats.ui.maintoolbar.button.response." + position.name());
        }
    }
}
