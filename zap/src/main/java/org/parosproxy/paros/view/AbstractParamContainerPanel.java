package org.parosproxy.paros.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JToolBar;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jdesktop.swingx.JXErrorPane;
import org.jdesktop.swingx.error.ErrorInfo;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.extension.help.ExtensionHelp;
import org.zaproxy.zap.utils.DisplayUtils;
import org.zaproxy.zap.utils.FontUtils;
import org.zaproxy.zap.utils.ZapTextField;
import org.zaproxy.zap.view.panelsearch.ComponentHighlighterProvider;
import org.zaproxy.zap.view.panelsearch.ComponentSearchProvider;
import org.zaproxy.zap.view.panelsearch.SearchAndHighlight;
import org.zaproxy.zap.view.panelsearch.items.AbstractComponentSearch;
import org.zaproxy.zap.view.panelsearch.items.TreeNodeElement;
import org.zaproxy.zap.view.panelsearch.items.TreeUtils;

@SuppressWarnings("serial")
public class AbstractParamContainerPanel extends JSplitPane {

    public static final String DEFAULT_ROOT_NODE_NAME = "Root";

    private static final long serialVersionUID = -5223178126156052670L;
    protected Object paramObject = null;

    private int panelIdCounter;
    private List<AbstractParamPanel> panels = new ArrayList<>();
    private Map<AbstractParamPanel, ParamTreeNode> panelsToTreeNodes = new HashMap<>();

    private JButton btnHelp = null;
    private JPanel jPanel = null;
    private JTree treeParam = null;
    private JPanel jPanel1 = null;
    private JPanel panelParam = null;
    private JPanel panelHeadline = null;
    private ZapTextField txtHeadline = null;
    private DefaultTreeModel treeModel = null; 
    private ParamTreeNode rootNode;
    private JScrollPane jScrollPane = null;
    private JScrollPane jScrollPane1 = null;

    private JPanel leftPanel;
    private ZapTextField searchTextField;
    private JButton btnSearch;
    private JButton btnClearSearch;
    private JToolBar searchToolBar;
    private SearchAndHighlight searchAndHighlight;

    private ParamTreeNode nodeLastSelectedPanel;
    private AbstractParamPanel currentShownPanel;
    private ShowHelpAction showHelpAction = null;

    private static final Logger LOGGER = LogManager.getLogger(AbstractParamContainerPanel.class);

    public AbstractParamContainerPanel() {
        super();
        initialize();
    }

    public AbstractParamContainerPanel(String rootName) {
        initialize();
        getRootNode().setUserObject(rootName);
    }

    private void initialize() {
        this.setContinuousLayout(true);
        this.setRightComponent(getJPanel1());

        this.setDividerLocation(DisplayUtils.getScaledSize(200));
        this.setDividerSize(DisplayUtils.getScaledSize(3));
        this.setResizeWeight(0.3D);
        this.setBorder(
                javax.swing.BorderFactory.createEtchedBorder(
                        javax.swing.border.EtchedBorder.LOWERED));
        this.setLeftComponent(getLeftPanel());
        searchAndHighlight = new SearchAndHighlight(this);
        searchAndHighlight.registerComponentSearch(
                new AbstractParamContainerPanelComponentSearch());
        searchAndHighlight.registerComponentHighlighter(
                new AbstractParamContainerPanelComponentSearch());
    }

    private JPanel getJPanel() {
        if (jPanel == null) {
            java.awt.GridBagConstraints gridBagConstraints7 = new GridBagConstraints();

            java.awt.GridBagConstraints gridBagConstraints5 = new GridBagConstraints();
            gridBagConstraints5.gridwidth = 2;

            java.awt.GridBagConstraints gridBagConstraints2 = new GridBagConstraints();

            jPanel = new JPanel();
            jPanel.setLayout(new GridBagLayout());
            jPanel.setName("jPanel");
            gridBagConstraints2.weightx = 1.0;
            gridBagConstraints2.weighty = 1.0;
            gridBagConstraints2.fill = java.awt.GridBagConstraints.BOTH;
            gridBagConstraints5.gridx = 0;
            gridBagConstraints5.gridy = 1;
            gridBagConstraints5.ipadx = 0;
            gridBagConstraints5.ipady = 0;
            gridBagConstraints5.fill = java.awt.GridBagConstraints.BOTH;
            gridBagConstraints5.weightx = 1.0D;
            gridBagConstraints5.weighty = 1.0D;
            gridBagConstraints5.insets = new Insets(2, 5, 5, 0);
            gridBagConstraints5.anchor = java.awt.GridBagConstraints.NORTHWEST;
            gridBagConstraints7.weightx = 1.0;
            gridBagConstraints7.fill = java.awt.GridBagConstraints.HORIZONTAL;
            gridBagConstraints7.gridx = 0;
            gridBagConstraints7.gridy = 0;
            gridBagConstraints7.insets = new Insets(2, 5, 5, 0);
            jPanel.add(getPanelHeadline(), gridBagConstraints7);
            jPanel.add(getPanelParam(), gridBagConstraints5);
            GridBagConstraints gbc_button = new GridBagConstraints();
            gbc_button.insets = new Insets(0, 5, 0, 5);
            gbc_button.gridx = 1;
            gbc_button.gridy = 0;
            jPanel.add(getHelpButton(), gbc_button);
        }

        return jPanel;
    }

    private JTree getTreeParam() {
        if (treeParam == null) {
            treeParam = new JTree();
            treeParam.setModel(getTreeModel());
            treeParam.setShowsRootHandles(true);
            treeParam.setRootVisible(true);
            treeParam.addTreeSelectionListener(
                    new javax.swing.event.TreeSelectionListener() {
                        @Override
                        public void valueChanged(javax.swing.event.TreeSelectionEvent e) {

                            ParamTreeNode node =
                                    (ParamTreeNode) getTreeParam().getLastSelectedPathComponent();
                            if (node == null) {
                                return;
                            }
                            if (node.getParamPanel() == null) {
                                if (node.getChildCount() == 0) {
                                    return;
                                }
                                node = (ParamTreeNode) node.getFirstChild();
                            }
                            showParamPanel(node);
                        }
                    });

            DefaultTreeCellRenderer renderer = new DefaultTreeCellRenderer();
            renderer.setLeafIcon(null);
            renderer.setOpenIcon(null);
            renderer.setClosedIcon(null);
            treeParam.setCellRenderer(renderer);

            treeParam.setRowHeight(DisplayUtils.getScaledSize(18));
            treeParam.addMouseListener(
                    new MouseAdapter() {

                        @Override
                        public void mousePressed(MouseEvent e) {
                            TreePath path = treeParam.getClosestPathForLocation(e.getX(), e.getY());
                            if (path != null && !treeParam.isPathSelected(path)) {
                                treeParam.setSelectionPath(path);
                            }
                        }
                    });
        }

        return treeParam;
    }

    private JPanel getJPanel1() {
        if (jPanel1 == null) {
            jPanel1 = new JPanel();
            jPanel1.setLayout(new CardLayout());
            jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
            jPanel1.add(getJScrollPane1(), getJScrollPane1().getName());
        }

        return jPanel1;
    }

    private JPanel getPanelParam() {
        if (panelParam == null) {
            panelParam = new JPanel();
            panelParam.setLayout(new CardLayout());
            panelParam.setPreferredSize(new java.awt.Dimension(300, 300));
            panelParam.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        }

        return panelParam;
    }

    private JPanel getPanelHeadline() {
        if (panelHeadline == null) {
            panelHeadline = new JPanel();
            panelHeadline.setLayout(new BorderLayout(0, 0));

            txtHeadline = getTxtHeadline();
            panelHeadline.add(txtHeadline, BorderLayout.CENTER);

            JButton button = getHelpButton();
            panelHeadline.add(button, BorderLayout.EAST);
        }

        return panelHeadline;
    }

    private ZapTextField getTxtHeadline() {
        if (txtHeadline == null) {
            txtHeadline = new ZapTextField();
            txtHeadline.setBorder(
                    javax.swing.BorderFactory.createEtchedBorder(
                            javax.swing.border.EtchedBorder.RAISED));
            txtHeadline.setEditable(false);
            txtHeadline.setEnabled(false);
            txtHeadline.setFont(FontUtils.getFont(Font.BOLD));
        }

        return txtHeadline;
    }

    private DefaultTreeModel getTreeModel() {
        if (treeModel == null) {
            treeModel = new DefaultTreeModel(getRootNode());
            treeModel.setRoot(getRootNode());
        }

        return treeModel;
    }

    protected DefaultMutableTreeNode getRootNode() {
        if (rootNode == null) {
            rootNode = new ParamTreeNode(panelIdCounter++, DEFAULT_ROOT_NODE_NAME);
        }

        return rootNode;
    }

    private ParamTreeNode addParamNode(String[] paramSeq, boolean sort) {
        String param = null;
        ParamTreeNode parent = (ParamTreeNode) getRootNode();
        ParamTreeNode child = null;
        ParamTreeNode result = null;

        for (int i = 0; i < paramSeq.length; i++) {
            param = paramSeq[i];
            result = null;
            for (int j = 0; j < parent.getChildCount(); j++) {
                child = (ParamTreeNode) parent.getChildAt(j);
                if (child.toString().equalsIgnoreCase(param)) {
                    result = child;
                    break;
                }
            }

            if (result == null) {
                result = new ParamTreeNode(panelIdCounter++, param);
                addNewNode(parent, result, sort);
            }

            parent = result;
        }

        return parent;
    }

    private void addNewNode(ParamTreeNode parent, ParamTreeNode node, boolean sort) {
        if (!sort) {
            getTreeModel().insertNodeInto(node, parent, parent.getChildCount());
            return;
        }

        String name = node.toString();
        int pos = 0;
        for (; pos < parent.getChildCount(); pos++) {
            if (name.compareToIgnoreCase(parent.getChildAt(pos).toString()) < 0) {
                break;
            }
        }
        getTreeModel().insertNodeInto(node, parent, pos);
    }

    public void addParamPanel(
            String[] parentParams, String name, AbstractParamPanel panel, boolean sort) {
        ParamTreeNode node;
        if (parentParams != null) {
            node = new ParamTreeNode(panelIdCounter++, name, panel);
            addNewNode(addParamNode(parentParams, sort), node, sort);

        } else {
            node = (ParamTreeNode) getRootNode();
            node.setParamPanel(panel);
        }

        panel.setName(name);
        getPanelParam().add(panel, node.getPanelId());
        panels.add(panel);
        panelsToTreeNodes.put(node.getParamPanel(), node);
        registerSearchAndHighlightComponents(panel);
    }

    private void registerSearchAndHighlightComponents(AbstractParamPanel panel) {
        if (panel instanceof ComponentSearchProvider) {
            searchAndHighlight.registerComponentSearch((ComponentSearchProvider) panel);
        }

        if (panel instanceof ComponentHighlighterProvider) {
            searchAndHighlight.registerComponentHighlighter((ComponentHighlighterProvider) panel);
        }
        searchAndHighlight.clearHighlight();
    }

    public void addParamPanel(String[] parentParams, AbstractParamPanel panel, boolean sort) {
        addParamPanel(parentParams, panel.getName(), panel, sort);
    }

    public void removeParamPanel(AbstractParamPanel panel) {
        if (currentShownPanel == panel) {
            currentShownPanel = null;
            nodeLastSelectedPanel = null;
            if (isShowing()) {
                if (panels.isEmpty()) {
                    getTxtHeadline().setText("");
                    getHelpButton().setVisible(false);
                } else {
                    getTreeParam()
                            .setSelectionPath(new TreePath(getFirstAvailableNode().getPath()));
                }
            }
        }

        ParamTreeNode node = panelsToTreeNodes.remove(panel);
        if (node != null) {
            removeNode(node);
        }

        removeSearchAndHighlightComponents(panel);
        getPanelParam().remove(panel);
        panels.remove(panel);
    }

    private void removeNode(ParamTreeNode node) {
        ParamTreeNode parent = (ParamTreeNode) node.getParent();
        getTreeModel().removeNodeFromParent(node);
        if (!parent.isRoot()
                && parent.getChildCount() == 0
                && getParamPanel((String) parent.getUserObject()) == null) {
            removeNode(parent);
        }
    }

    private void removeSearchAndHighlightComponents(AbstractParamPanel panel) {
        if (panel instanceof ComponentSearchProvider) {
            searchAndHighlight.removeComponentSearch((ComponentSearchProvider) panel);
        }

        if (panel instanceof ComponentHighlighterProvider) {
            searchAndHighlight.removeComponentHighlighter((ComponentHighlighterProvider) panel);
        }
        searchAndHighlight.clearHighlight();
    }

    private ParamTreeNode getFirstAvailableNode() {
        if (((ParamTreeNode) getTreeModel().getRoot()).getChildCount() > 0) {
            return (ParamTreeNode) ((ParamTreeNode) getTreeModel().getRoot()).getChildAt(0);
        }
        return panelsToTreeNodes.get(panels.get(0));
    }

    public void showParamPanel(String parent, String child) {
        if (parent == null || child == null) {
            return;
        }

        AbstractParamPanel panel = getParamPanel(parent);
        if (panel == null) {
            return;
        }

        showParamPanel(panel);
    }

    public void showParamPanel(String name) {
        if (name == null || name.equals("")) {
            return;
        }

        AbstractParamPanel panel = getParamPanel(name);
        if (panel == null) {
            return;
        }

        showParamPanel(panel);
    }

    private AbstractParamPanel getParamPanel(String name) {
        return panels.stream().filter(e -> name.equals(e.getName())).findFirst().orElse(null);
    }

    public void showParamPanel(AbstractParamPanel panel, String name) {
        showParamPanel(panel);
    }

    private void showParamPanel(AbstractParamPanel panel) {
        showParamPanel(panelsToTreeNodes.get(panel));
    }

    private void showParamPanel(ParamTreeNode node) {
        if (node == null) {
            return;
        }

        AbstractParamPanel panel = node.getParamPanel();
        if (currentShownPanel == panel) {
            return;
        }

        if (currentShownPanel != null) {
            currentShownPanel.onHide();
        }

        nodeLastSelectedPanel = node;
        currentShownPanel = panel;

        TreePath nodePath = new TreePath(node.getPath());
        getTreeParam().setSelectionPath(nodePath);
        ensureNodeVisible(nodePath);

        getPanelHeadline();
        getTxtHeadline().setText(panel.getName());
        getHelpButton().setVisible(panel.getHelpIndex() != null);
        getShowHelpAction().setHelpIndex(panel.getHelpIndex());

        CardLayout card = (CardLayout) getPanelParam().getLayout();
        card.show(getPanelParam(), node.getPanelId());

        panel.onShow();
    }

    private void ensureNodeVisible(TreePath nodePath) {
        Rectangle bounds = getTreeParam().getPathBounds(nodePath);
        if (!getTreeParam().getVisibleRect().contains(bounds)) {

            bounds.x = 0;
            getTreeParam().scrollRectToVisible(bounds);
        }
    }

    public void initParam(Object obj) {
        paramObject = obj;
        panels.forEach(
                e -> {
                    try {
                        e.initParam(obj);
                    } catch (Exception ex) {
                        LOGGER.error("Failed to init the panel: ", ex);
                    }
                });
    }

    public void validateParam() throws Exception {
        for (AbstractParamPanel panel : panels) {
            try {
                panel.validateParam(paramObject);
            } catch (NullPointerException e) {
                LOGGER.error("Failed to validate the panel: ", e);
                showInternalError(e);
            } catch (Exception e) {
                showParamPanel(panel);
                throw e;
            }
        }
    }

    private static void showInternalError(Exception e) {
        ErrorInfo errorInfo =
                new ErrorInfo(
                        Constant.messages.getString("generic.error.internal.title"),
                        Constant.messages.getString("generic.error.internal.msg"),
                        null,
                        null,
                        e,
                        null,
                        null);
        JXErrorPane.showDialog(null, errorInfo);
    }

    public void saveParam() throws Exception {
        for (AbstractParamPanel panel : panels) {
            try {
                panel.saveParam(paramObject);
            } catch (NullPointerException e) {
                LOGGER.error("Failed to save the panel: ", e);
                showInternalError(e);
            }
        }
    }

    public void expandRoot() {
        getTreeParam().expandPath(new TreePath(getRootNode()));
    }

    public void expandParamPanelNode(String panelName) {
        ParamTreeNode node = getTreeNodeFromPanelName(panelName);
        if (node != null) {
            getTreeParam().expandPath(new TreePath(node.getPath()));
        }
    }

    public boolean isParamPanelSelected(String panelName) {
        ParamTreeNode node = getTreeNodeFromPanelName(panelName);
        if (node != null) {
            return getTreeParam().isPathSelected(new TreePath(node.getPath()));
        }
        return false;
    }

    public boolean isParamPanelOrChildSelected(String panelName) {
        ParamTreeNode node = getTreeNodeFromPanelName(panelName);
        if (node != null) {
            TreePath panelPath = new TreePath(node.getPath());
            if (getTreeParam().isPathSelected(panelPath)) {
                return true;
            }
            TreePath selectedPath = getTreeParam().getSelectionPath();
            return selectedPath != null && panelPath.equals(selectedPath.getParentPath());
        }
        return false;
    }

    public void showDialog(boolean showRoot) {
        showDialog(showRoot, null);
    }

    public void showDialog(boolean showRoot, String panel) {
        expandRoot();

        try {
            ParamTreeNode node = null;
            if (panel != null) {
                node = getTreeNodeFromPanelName(panel);
            }

            if (node == null) {
                if (nodeLastSelectedPanel != null) {
                    node = nodeLastSelectedPanel;

                } else if (showRoot) {
                    node = (ParamTreeNode) getRootNode();

                } else if (((ParamTreeNode) getRootNode()).getChildCount() > 0) {
                    node = (ParamTreeNode) ((ParamTreeNode) getRootNode()).getChildAt(0);
                }
            }

            if (node != null) {
                showParamPanel(node);
            }

        } catch (Exception e) {

            LOGGER.error(e.getMessage(), e);
        }
    }

    protected Collection<AbstractParamPanel> getPanels() {
        return panels;
    }

    private ParamTreeNode getTreeNodeFromPanelName(String panel) {
        return getTreeNodeFromPanelName(((ParamTreeNode) getTreeModel().getRoot()), panel);
    }

    private ParamTreeNode getTreeNodeFromPanelName(ParamTreeNode parent, String panel) {
        if (panel.equals(parent.toString())) {
            return parent;
        }

        ParamTreeNode node = null;

        @SuppressWarnings("unchecked")
        Enumeration<TreeNode> children = parent.children();
        while (children.hasMoreElements()) {
            ParamTreeNode child = (ParamTreeNode) children.nextElement();
            if (panel.equals(child.toString())) {
                node = child;
                break;
            }

            node = this.getTreeNodeFromPanelName(child, panel);
            if (node != null) {
                break;
            }
        }

        return node;
    }

    public void printTree() {
        this.printTree(((ParamTreeNode) getTreeModel().getRoot()), 0);
    }

    private void printTree(ParamTreeNode parent, int level) {
        for (int i = 0; i < level; i++) {
            System.out.print(" ");
        }

        System.out.print(parent.toString());

        AbstractParamPanel panel = parent.getParamPanel();
        if (panel != null) {
            System.out.print(" (" + panel.hashCode() + ")");
        }

        System.out.println();

        @SuppressWarnings("unchecked")
        Enumeration<TreeNode> children = parent.children();
        while (children.hasMoreElements()) {
            ParamTreeNode child = (ParamTreeNode) children.nextElement();
            this.printTree(child, level + 1);
        }
    }

    public void renamePanel(AbstractParamPanel panel, String newPanelName) {
        ParamTreeNode node = panelsToTreeNodes.get(panel);
        ParamTreeNode newNode = getTreeNodeFromPanelName(newPanelName);
        if (node != null && newNode == null) {
            node.setUserObject(newPanelName);
            panel.setName(newPanelName);

            getTreeModel().nodeChanged(node);
        }
    }

    private JPanel getLeftPanel() {

        if (leftPanel == null) {
            leftPanel = new JPanel();
            leftPanel.setLayout(new BorderLayout());
            leftPanel.add(getSearchToolbar(), BorderLayout.PAGE_START);
            leftPanel.add(getJScrollPane(), BorderLayout.CENTER);
        }
        return leftPanel;
    }

    private JToolBar getSearchToolbar() {
        if (searchToolBar == null) {
            searchToolBar = new JToolBar();
            searchToolBar.setLayout(new GridBagLayout());
            searchToolBar.setEnabled(true);
            searchToolBar.setFloatable(false);
            searchToolBar.setRollover(true);
            searchToolBar.setName("SearchToolbar");

            GridBagConstraints cons = new GridBagConstraints();
            cons.fill = GridBagConstraints.HORIZONTAL;
            cons.insets = new java.awt.Insets(0, 0, 0, 0);
            cons.weightx = 1;
            cons.gridx = 0;
            searchToolBar.add(getSearchTextField(), cons);

            cons.weightx = 0;
            cons.gridx = 1;
            searchToolBar.add(getSearchButton(), cons);

            cons.weightx = 0;
            cons.gridx = 2;
            searchToolBar.add(getClearSearchButton(), cons);
        }
        return searchToolBar;
    }

    private ZapTextField getSearchTextField() {
        if (searchTextField == null) {
            searchTextField = new ZapTextField();

            searchTextField.setPrompt(
                    Constant.messages.getString("paramcontainer.panel.searchbar.prompt"));
            searchTextField.setToolTipText(
                    Constant.messages.getString("paramcontainer.panel.searchbar.tooltip"));
            searchTextField.addKeyListener(
                    new KeyAdapter() {

                        @Override
                        public void keyPressed(KeyEvent e) {
                            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                                searchAndHighlight.searchAndHighlight(searchTextField.getText());
                            }
                        }
                    });
        }
        return searchTextField;
    }

    private JButton getSearchButton() {
        if (btnSearch == null) {
            btnSearch = new JButton();

            btnSearch.setIcon(getScaledIcon("/resource/icon/16/049.png"));
            btnSearch.setToolTipText(
                    Constant.messages.getString("paramcontainer.panel.search.tooltip"));

            btnSearch.addActionListener(
                    new java.awt.event.ActionListener() {

                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            searchAndHighlight.searchAndHighlight(searchTextField.getText());
                        }
                    });
        }
        return btnSearch;
    }

    private static Icon getScaledIcon(String path) {
        return DisplayUtils.getScaledIcon(AbstractParamContainerPanel.class.getResource(path));
    }

    private JButton getClearSearchButton() {
        if (btnClearSearch == null) {
            btnClearSearch = new JButton();

            btnClearSearch.setIcon(getScaledIcon("/resource/icon/16/101.png"));
            btnClearSearch.setToolTipText(
                    Constant.messages.getString("paramcontainer.panel.clear.tooltip"));

            btnClearSearch.addActionListener(
                    new java.awt.event.ActionListener() {

                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            searchTextField.setText("");
                            searchAndHighlight.clearHighlight();
                        }
                    });
        }
        return btnClearSearch;
    }

    private JScrollPane getJScrollPane() {
        if (jScrollPane == null) {
            jScrollPane = new JScrollPane();
            jScrollPane.setViewportView(getTreeParam());
            jScrollPane.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        }

        return jScrollPane;
    }

    private JScrollPane getJScrollPane1() {
        if (jScrollPane1 == null) {
            jScrollPane1 = new JScrollPane();
            jScrollPane1.setName("jScrollPane1");
            jScrollPane1.setViewportView(getJPanel());
            jScrollPane1.setHorizontalScrollBarPolicy(
                    javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            jScrollPane1.setVerticalScrollBarPolicy(
                    javax.swing.JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        }

        return jScrollPane1;
    }

    private JButton getHelpButton() {
        if (btnHelp == null) {
            btnHelp = new JButton();
            btnHelp.setBorder(BorderFactory.createEmptyBorder());
            btnHelp.setIcon(ExtensionHelp.getHelpIcon());
            btnHelp.addActionListener(getShowHelpAction());
            btnHelp.setToolTipText(Constant.messages.getString("menu.help"));
        }

        return btnHelp;
    }

    private ShowHelpAction getShowHelpAction() {
        if (showHelpAction == null) {
            showHelpAction = new ShowHelpAction();
        }

        return showHelpAction;
    }

    private static final class ShowHelpAction implements ActionListener {

        private String helpIndex = null;

        @Override
        public void actionPerformed(ActionEvent e) {
            if (helpIndex != null) {
                ExtensionHelp.showHelp(helpIndex);
            }
        }

        public void setHelpIndex(String helpIndex) {
            this.helpIndex = helpIndex;
        }
    }

    private static class ParamTreeNode extends DefaultMutableTreeNode {

        private static final long serialVersionUID = 1L;

        private final String panelId;
        private AbstractParamPanel paramPanel;

        ParamTreeNode(int panelId, String name) {
            this(panelId, name, null);
        }

        ParamTreeNode(int panelId, String name, AbstractParamPanel paramPanel) {
            this.panelId = String.valueOf(panelId);
            setUserObject(name);
            setParamPanel(paramPanel);
        }

        void setParamPanel(AbstractParamPanel paramPanel) {
            this.paramPanel = paramPanel;
        }

        String getPanelId() {
            return panelId;
        }

        AbstractParamPanel getParamPanel() {
            return paramPanel;
        }
    }

    static class AbstractParamContainerPanelComponentSearch
            extends AbstractComponentSearch<AbstractParamContainerPanel> {

        @Override
        protected Object[] getComponentsInternal(AbstractParamContainerPanel component) {

            ArrayList<TreeNodeElement> treeNodeElements =
                    TreeUtils.getTreeNodeElement(component.getTreeParam());
            for (TreeNodeElement treeNodeElement : treeNodeElements) {
                AbstractParamPanel panel =
                        component.getParamPanel(treeNodeElement.getNode().toString());
                treeNodeElement.addFakeObjectModelChildren(panel);
            }
            return treeNodeElements.toArray();
        }
    }
}
