package org.zaproxy.zap.extension.alert;

import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import javax.swing.AbstractAction;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.extension.AbstractPanel;
import org.parosproxy.paros.extension.ViewDelegate;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.SiteNode;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.view.View;
import org.parosproxy.paros.view.WorkbenchPanel.Layout;
import org.zaproxy.zap.extension.httppanel.HttpPanel;
import org.zaproxy.zap.extension.search.SearchMatch;
import org.zaproxy.zap.utils.DisplayUtils;
import org.zaproxy.zap.view.DeselectableButtonGroup;
import org.zaproxy.zap.view.LayoutHelper;
import org.zaproxy.zap.view.ZapToggleButton;
import org.zaproxy.zap.view.messagecontainer.http.DefaultSelectableHistoryReferencesContainer;
import org.zaproxy.zap.view.messagecontainer.http.SelectableHistoryReferencesContainer;

@SuppressWarnings("serial")
public class AlertPanel extends AbstractPanel {

    public static final String ALERT_TREE_PANEL_NAME = "treeAlert";

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LogManager.getLogger(AlertPanel.class);

    private ViewDelegate view = null;
    private JTree treeAlert = null;

    private JScrollPane paneScroll = null;

    private JPanel panelCommand = null;
    private JToolBar panelToolbar = null;
    private JSplitPane splitPane = null;
    private AlertViewPanel alertViewPanel = null;
    private ZapToggleButton scopeButton = null;

    private AlertTreeModel linkWithSitesTreeModel;

    private LinkWithSitesTreeSelectionListener linkWithSitesTreeSelectionListener;

    private ZapToggleButton linkWithSitesTreeButton;

    private DeselectableButtonGroup alertsTreeFiltersButtonGroup;

    private JButton editButton = null;

    private ExtensionAlert extension = null;

    private JButton deleteAllButton;

    public AlertPanel(ExtensionAlert extension) {
        super();
        this.extension = extension;
        this.view = extension.getView();
        alertsTreeFiltersButtonGroup = new DeselectableButtonGroup();
        initialize();
    }

    private void initialize() {
        this.setLayout(new CardLayout());
        this.setSize(274, 251);
        this.setName(Constant.messages.getString("alerts.panel.title"));
        this.setIcon(
                new ImageIcon(
                        AlertPanel.class.getResource("/resource/icon/16/071.png"))); 

        this.add(getPanelCommand(), getPanelCommand().getName());

        this.setDefaultAccelerator(
                view.getMenuShortcutKeyStroke(KeyEvent.VK_A, KeyEvent.SHIFT_DOWN_MASK, false));
        this.setMnemonic(Constant.messages.getChar("alerts.panel.mnemonic"));
        this.setShowByDefault(true);
    }

    private javax.swing.JPanel getPanelCommand() {
        if (panelCommand == null) {

            panelCommand = new javax.swing.JPanel();
            panelCommand.setLayout(new java.awt.GridBagLayout());
            panelCommand.setName("AlertPanel");

            GridBagConstraints gridBagConstraints1 = new GridBagConstraints();
            GridBagConstraints gridBagConstraints2 = new GridBagConstraints();

            gridBagConstraints1.gridx = 0;
            gridBagConstraints1.gridy = 0;
            gridBagConstraints1.weightx = 1.0D;
            gridBagConstraints1.insets = new java.awt.Insets(2, 2, 2, 2);
            gridBagConstraints1.fill = java.awt.GridBagConstraints.HORIZONTAL;
            gridBagConstraints1.anchor = java.awt.GridBagConstraints.NORTHWEST;

            gridBagConstraints2.gridx = 0;
            gridBagConstraints2.gridy = 1;
            gridBagConstraints2.weightx = 1.0;
            gridBagConstraints2.weighty = 1.0;
            gridBagConstraints2.insets = new java.awt.Insets(0, 0, 0, 0);
            gridBagConstraints2.fill = java.awt.GridBagConstraints.BOTH;
            gridBagConstraints2.anchor = java.awt.GridBagConstraints.NORTHWEST;

            panelCommand.add(getSplitPane(), gridBagConstraints2);
        }
        return panelCommand;
    }

    private javax.swing.JToolBar getPanelToolbar() {
        if (panelToolbar == null) {

            panelToolbar = new javax.swing.JToolBar();
            panelToolbar.setEnabled(true);
            panelToolbar.setFloatable(false);
            panelToolbar.setRollover(true);
            panelToolbar.setPreferredSize(new java.awt.Dimension(800, 30));
            panelToolbar.setName("AlertToolbar");

            panelToolbar.add(getScopeButton());
            panelToolbar.add(getLinkWithSitesTreeButton());
            panelToolbar.addSeparator();
            panelToolbar.add(getEditButton());
            panelToolbar.addSeparator();
            panelToolbar.add(getDeleteAllButton());
        }
        return panelToolbar;
    }

    private JSplitPane getSplitPane() {
        if (splitPane == null) {
            splitPane = new JSplitPane();
            splitPane.setName("AlertPanels");
            splitPane.setDividerSize(3);
            splitPane.setDividerLocation(400);
            splitPane.setOrientation(JSplitPane.HORIZONTAL_SPLIT);

            JPanel panel = new JPanel();
            panel.setLayout(new GridBagLayout());
            panel.add(this.getPanelToolbar(), LayoutHelper.getGBC(0, 0, 1, 0.0D));
            panel.add(getPaneScroll(), LayoutHelper.getGBC(0, 1, 1, 1.0D, 1.0D));

            splitPane.setLeftComponent(panel);

            splitPane.setRightComponent(getAlertViewPanel());
            splitPane.setPreferredSize(new Dimension(100, 200));
        }
        return splitPane;
    }

    public AlertViewPanel getAlertViewPanel() {
        if (alertViewPanel == null) {
            alertViewPanel = new AlertViewPanel();
        }
        return alertViewPanel;
    }

    private JToggleButton getScopeButton() {
        if (scopeButton == null) {
            scopeButton = new ZapToggleButton();
            scopeButton.setIcon(
                    new ImageIcon(
                            AlertPanel.class.getResource("/resource/icon/fugue/target-grey.png")));
            scopeButton.setToolTipText(
                    Constant.messages.getString("history.scope.button.unselected"));
            scopeButton.setSelectedIcon(
                    new ImageIcon(AlertPanel.class.getResource("/resource/icon/fugue/target.png")));
            scopeButton.setSelectedToolTipText(
                    Constant.messages.getString("history.scope.button.selected"));
            DisplayUtils.scaleIcon(scopeButton);

            scopeButton.addActionListener(
                    new java.awt.event.ActionListener() {

                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            extension.setShowJustInScope(scopeButton.isSelected());
                        }
                    });
            alertsTreeFiltersButtonGroup.add(scopeButton);
        }
        return scopeButton;
    }

    private JToggleButton getLinkWithSitesTreeButton() {
        if (linkWithSitesTreeButton == null) {
            linkWithSitesTreeButton = new ZapToggleButton();
            linkWithSitesTreeButton.setIcon(
                    new ImageIcon(
                            AlertPanel.class.getResource("/resource/icon/16/earth-grey.png")));
            linkWithSitesTreeButton.setToolTipText(
                    Constant.messages.getString(
                            "alerts.panel.linkWithSitesSelection.unselected.button.tooltip"));
            linkWithSitesTreeButton.setSelectedIcon(
                    new ImageIcon(AlertPanel.class.getResource("/resource/icon/16/094.png")));
            linkWithSitesTreeButton.setSelectedToolTipText(
                    Constant.messages.getString(
                            "alerts.panel.linkWithSitesSelection.selected.button.tooltip"));
            DisplayUtils.scaleIcon(linkWithSitesTreeButton);

            linkWithSitesTreeButton.addActionListener(
                    new java.awt.event.ActionListener() {

                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            setLinkWithSitesTreeSelection(linkWithSitesTreeButton.isSelected());
                        }
                    });
            alertsTreeFiltersButtonGroup.add(linkWithSitesTreeButton);
        }
        return linkWithSitesTreeButton;
    }

    public void setLinkWithSitesTreeSelection(boolean enabled) {
        linkWithSitesTreeButton.setSelected(enabled);
        if (enabled) {
            extension.setShowJustInScope(false);
            final JTree sitesTree = view.getSiteTreePanel().getTreeSite();
            final TreePath selectionPath = sitesTree.getSelectionPath();
            getTreeAlert().setModel(getLinkWithSitesTreeModel());
            if (selectionPath != null) {
                recreateLinkWithSitesTreeModel((SiteNode) selectionPath.getLastPathComponent());
            }
            sitesTree.addTreeSelectionListener(getLinkWithSitesTreeSelectionListener());
        } else {
            extension.setMainTreeModel();
            getLinkWithSitesTreeModel().getRoot().removeAllChildren();
            view.getSiteTreePanel()
                    .getTreeSite()
                    .removeTreeSelectionListener(getLinkWithSitesTreeSelectionListener());
        }
    }

    private AlertTreeModel getLinkWithSitesTreeModel() {
        if (linkWithSitesTreeModel == null) {
            linkWithSitesTreeModel = new AlertTreeModel(this.extension);
        }
        return linkWithSitesTreeModel;
    }

    private void recreateLinkWithSitesTreeModel(SiteNode siteNode) {
        if (siteNode == null) {
            throw new IllegalArgumentException("Parameter siteNode must not be null.");
        }
        getLinkWithSitesTreeModel().getRoot().removeAllChildren();
        if (siteNode.isRoot()) {
            getLinkWithSitesTreeModel().reload();
            extension.recalcAlerts();
            return;
        }
        String uri = null;
        HistoryReference historyReference = siteNode.getHistoryReference();
        if (historyReference != null) {
            uri = historyReference.getURI().toString();
        }
        for (Alert alert : siteNode.getAlerts()) {

            if (uri != null && !alert.getUri().equals(uri)) {
                continue;
            }
            getLinkWithSitesTreeModel().addPath(alert);
        }

        getLinkWithSitesTreeModel().reload();
        expandRootChildNodes();
        extension.recalcAlerts();
    }

    private LinkWithSitesTreeSelectionListener getLinkWithSitesTreeSelectionListener() {
        if (linkWithSitesTreeSelectionListener == null) {
            linkWithSitesTreeSelectionListener = new LinkWithSitesTreeSelectionListener();
        }
        return linkWithSitesTreeSelectionListener;
    }

    JTree getTreeAlert() {
        if (treeAlert == null) {
            treeAlert =
                    new JTree() {

                        private static final long serialVersionUID = 1L;

                        @Override
                        public Point getPopupLocation(final MouseEvent event) {
                            if (event != null) {

                                TreePath tp =
                                        treeAlert.getPathForLocation(event.getX(), event.getY());
                                if (tp != null) {

                                    if (!treeAlert.getSelectionModel().isPathSelected(tp)) {
                                        treeAlert.getSelectionModel().setSelectionPath(tp);
                                    }
                                }
                            }
                            return super.getPopupLocation(event);
                        }
                    };
            treeAlert.setName(ALERT_TREE_PANEL_NAME);
            treeAlert.setShowsRootHandles(true);
            treeAlert.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
            treeAlert.setComponentPopupMenu(
                    new JPopupMenu() {

                        private static final long serialVersionUID = 1L;

                        @Override
                        public void show(Component invoker, int x, int y) {
                            final int countSelectedNodes = treeAlert.getSelectionCount();
                            final ArrayList<HistoryReference> uniqueHistoryReferences =
                                    new ArrayList<>(countSelectedNodes);
                            if (countSelectedNodes > 0) {
                                SortedSet<Integer> historyReferenceIdsAdded = new TreeSet<>();
                                for (TreePath path : treeAlert.getSelectionPaths()) {
                                    final AlertNode node = (AlertNode) path.getLastPathComponent();
                                    final Alert alert = node.getAlert();
                                    if (alert != null) {
                                        HistoryReference historyReference = alert.getHistoryRef();
                                        if (historyReference != null
                                                && !historyReferenceIdsAdded.contains(
                                                        historyReference.getHistoryId())) {
                                            historyReferenceIdsAdded.add(
                                                    historyReference.getHistoryId());
                                            uniqueHistoryReferences.add(historyReference);
                                        }
                                    }
                                }
                                uniqueHistoryReferences.trimToSize();
                            }
                            SelectableHistoryReferencesContainer messageContainer =
                                    new DefaultSelectableHistoryReferencesContainer(
                                            treeAlert.getName(),
                                            treeAlert,
                                            Collections.<HistoryReference>emptyList(),
                                            uniqueHistoryReferences);
                            view.getPopupMenu().show(messageContainer, x, y);
                        }
                    });

            treeAlert.addMouseListener(
                    new java.awt.event.MouseAdapter() {

                        @Override
                        public void mouseClicked(java.awt.event.MouseEvent e) {
                            if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() > 1) {

                                editSelectedAlert();
                            }
                        }
                    });
            treeAlert.addTreeSelectionListener(
                    new javax.swing.event.TreeSelectionListener() {
                        @Override
                        public void valueChanged(javax.swing.event.TreeSelectionEvent e) {
                            AlertNode node = (AlertNode) treeAlert.getLastSelectedPathComponent();
                            if (node != null && node.getAlert() != null) {
                                Alert alert = node.getAlert();
                                setMessage(alert.getMessage(), alert.getEvidence());
                                treeAlert.requestFocusInWindow();
                                getAlertViewPanel().displayAlert(alert);
                            } else {
                                getAlertViewPanel().clearAlert();
                            }
                        }
                    });
            treeAlert.setCellRenderer(new AlertTreeCellRenderer());
            treeAlert.setExpandsSelectedPaths(true);

            String deleteAlertKey = "zap.delete.alert";
            treeAlert.getInputMap().put(view.getDefaultDeleteKeyStroke(), deleteAlertKey);
            treeAlert
                    .getActionMap()
                    .put(
                            deleteAlertKey,
                            new AbstractAction() {

                                private static final long serialVersionUID = 1L;

                                @Override
                                public void actionPerformed(ActionEvent e) {
                                    Set<Alert> alerts = getSelectedAlerts();
                                    if (alerts.size() > 1
                                            && View.getSingleton()
                                                            .showConfirmDialog(
                                                                    Constant.messages.getString(
                                                                            "scanner.delete.confirm"))
                                                    != JOptionPane.OK_OPTION) {
                                        return;
                                    }

                                    for (Alert alert : alerts) {
                                        extension.deleteAlert(alert);
                                    }
                                }
                            });
        }
        return treeAlert;
    }

    Set<Alert> getSelectedAlerts() {
        return getSelectedAlertsImpl(true);
    }

    private Set<Alert> getSelectedAlertsImpl(boolean allAlerts) {
        TreePath[] paths = getTreeAlert().getSelectionPaths();
        if (paths == null || paths.length == 0) {
            return Collections.emptySet();
        }

        Set<Alert> alerts = new HashSet<>();
        if (!allAlerts) {
            AlertNode alertNode = (AlertNode) paths[0].getLastPathComponent();
            alerts.add(alertNode.getAlert());
            return alerts;
        }

        for (TreePath path : paths) {
            AlertNode alertNode = (AlertNode) path.getLastPathComponent();
            if (alertNode.getChildCount() == 0) {
                alerts.add(alertNode.getAlert());
                continue;
            }
            for (int j = 0; j < alertNode.getChildCount(); j++) {
                AlertNode node = alertNode.getChildAt(j);
                alerts.add(node.getAlert());
            }
        }
        return alerts;
    }

    Set<Alert> getSelectedAlert() {
        return getSelectedAlertsImpl(false);
    }

    private JScrollPane getPaneScroll() {
        if (paneScroll == null) {
            paneScroll = new JScrollPane();
            paneScroll.setName("paneScroll");
            paneScroll.setViewportView(getTreeAlert());
        }
        return paneScroll;
    }

    private ViewDelegate getView() {
        return view;
    }

    public void expandRoot() {
        if (EventQueue.isDispatchThread()) {
            getTreeAlert().expandPath(new TreePath(getTreeAlert().getModel().getRoot()));
            return;
        }
        try {
            EventQueue.invokeLater(
                    new Runnable() {
                        @Override
                        public void run() {
                            expandRoot();
                        }
                    });
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public void expandRootChildNodes() {
        TreeNode root = (TreeNode) getTreeAlert().getModel().getRoot();
        if (root == null) {
            return;
        }
        TreePath basePath = new TreePath(root);
        for (int i = 0; i < root.getChildCount(); ++i) {
            getTreeAlert().expandPath(basePath.pathByAddingChild(root.getChildAt(i)));
        }
    }

    private void setMessage(HttpMessage msg, String highlight) {
        getView().displayMessage(msg);
        if (msg == null) {
            return;
        }

        if (!msg.getResponseHeader().isEmpty()) {
            HttpPanel requestPanel = getView().getRequestPanel();
            HttpPanel responsePanel = getView().getResponsePanel();

            SearchMatch sm = null;
            int start;

            HttpPanel focusPanel = null;

            if (highlight == null || highlight.length() == 0) {

            } else if ((start = msg.getResponseHeader().toString().indexOf(highlight)) >= 0) {
                sm =
                        new SearchMatch(
                                msg,
                                SearchMatch.Location.RESPONSE_HEAD,
                                start,
                                start + highlight.length());
                responsePanel.highlightHeader(sm);
                focusPanel = responsePanel;

            } else if ((start = msg.getResponseBody().toString().indexOf(highlight)) >= 0) {
                sm =
                        new SearchMatch(
                                msg,
                                SearchMatch.Location.RESPONSE_BODY,
                                start,
                                start + highlight.length());
                responsePanel.highlightBody(sm);
                focusPanel = responsePanel;

            } else if ((start = msg.getRequestHeader().toString().indexOf(highlight)) >= 0) {
                sm =
                        new SearchMatch(
                                msg,
                                SearchMatch.Location.REQUEST_HEAD,
                                start,
                                start + highlight.length());
                requestPanel.highlightHeader(sm);
                focusPanel = requestPanel;

            } else if ((start = msg.getRequestBody().toString().indexOf(highlight)) >= 0) {
                sm =
                        new SearchMatch(
                                msg,
                                SearchMatch.Location.REQUEST_BODY,
                                start,
                                start + highlight.length());
                requestPanel.highlightBody(sm);
                focusPanel = requestPanel;
            }

            if (focusPanel != null
                    && getView().getMainFrame().getWorkbenchLayout() != Layout.FULL) {
                focusPanel.setTabFocus();
            }
        }
    }

    private class LinkWithSitesTreeSelectionListener implements TreeSelectionListener {

        @Override
        public void valueChanged(TreeSelectionEvent e) {
            recreateLinkWithSitesTreeModel((SiteNode) e.getPath().getLastPathComponent());
        }
    }

    private void editSelectedAlert() {
        AlertNode node = (AlertNode) treeAlert.getLastSelectedPathComponent();
        if (node != null) {
            Alert alert = node.getAlert();
            if (alert != null) {
                extension.showAlertEditDialog(alert);
            }
        }
    }

    private JButton getEditButton() {
        if (editButton == null) {
            editButton = new JButton();
            editButton.setToolTipText(Constant.messages.getString("alert.edit.button.tooltip"));
            editButton.setIcon(getScaledIcon("/resource/icon/16/018.png"));

            editButton.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            editSelectedAlert();
                        }
                    });
        }
        return editButton;
    }

    private JButton getDeleteAllButton() {
        if (deleteAllButton == null) {
            deleteAllButton = new JButton();
            deleteAllButton.setToolTipText(
                    Constant.messages.getString("alert.deleteall.button.tooltip"));
            deleteAllButton.setIcon(getScaledIcon("/resource/icon/fugue/broom-alerts.png"));

            deleteAllButton.addActionListener(
                    e -> {
                        if (View.getSingleton()
                                        .showConfirmDialog(
                                                Constant.messages.getString(
                                                        "alert.deleteall.confirm"))
                                != JOptionPane.OK_OPTION) {
                            return;
                        }
                        extension.deleteAllAlerts();
                    });
        }
        return deleteAllButton;
    }

    private static ImageIcon getScaledIcon(String path) {
        return DisplayUtils.getScaledIcon(AlertPanel.class.getResource(path));
    }
}
