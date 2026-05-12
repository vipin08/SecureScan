package org.zaproxy.zap.extension.stdmenus;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import javax.swing.JTree;
import javax.swing.tree.TreePath;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.parosproxy.paros.model.SiteNode;
import org.parosproxy.paros.view.SiteMapPanel;
import org.zaproxy.zap.model.Target;

@SuppressWarnings("serial")
public class PopupContextTreeMenu extends ExtensionPopupMenuItem {
    private static final long serialVersionUID = 1L;

    private List<Integer> contextIds;
    private boolean enabledForMultipleContexts;

    public PopupContextTreeMenu() {
        this(true);
    }

    public PopupContextTreeMenu(boolean isEnabledForMultipleContexts) {
        super();
        contextIds = new ArrayList<>();

        this.enabledForMultipleContexts = isEnabledForMultipleContexts;
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (invoker instanceof JTree
                && SiteMapPanel.CONTEXT_TREE_COMPONENT_NAME.equals(invoker.getName())) {
            JTree contextTree = (JTree) invoker;

            if (!isEnabledForMultipleContexts()) {
                if (contextTree.getSelectionCount() < 2) {
                    this.setEnabled(true);
                } else {
                    this.setEnabled(false);
                    return isEnabledForContext(getContextId());
                }
            }

            SiteNode node = (SiteNode) contextTree.getLastSelectedPathComponent();

            if (node == null || node.isRoot()) {
                return false;
            }

            contextIds.clear();

            TreePath[] paths = contextTree.getSelectionPaths();
            if (paths == null || paths.length == 0) return false;

            SiteNode[] nodes =
                    Arrays.stream(paths)
                            .map(p -> (SiteNode) p.getLastPathComponent())
                            .toArray(SiteNode[]::new);

            if (nodes.length == 1 && nodes[0].isRoot()) return false;

            Stream<Target> targets = Arrays.stream(nodes).map(n -> (Target) n.getUserObject());

            contextIds.addAll(
                    Arrays.asList(
                            targets.map(t -> t.getContext().getId()).toArray(Integer[]::new)));

            return isEnabledForContext(getContextId());
        }
        return false;
    }

    public boolean isEnabledForContext(int contextId) {
        return true;
    }

    protected boolean isEnabledForMultipleContexts() {
        return enabledForMultipleContexts;
    }

    protected int getContextId() {

        return contextIds.isEmpty() ? -1 : contextIds.get(contextIds.size() - 1);
    }

    protected List<Integer> getContextIds() {
        return contextIds;
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
