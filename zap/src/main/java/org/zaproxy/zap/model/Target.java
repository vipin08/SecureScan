package org.zaproxy.zap.model;

import java.util.ArrayList;
import java.util.List;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.SiteNode;

public class Target {

    private List<StructuralNode> startNodes;
    private Context context;
    private boolean inScopeOnly = false;
    private int maxChildren = -1;
    private int maxDepth = -1;
    private boolean recurse = false;

    public Target() {
        super();
    }

    public Target(boolean inScopeOnly) {
        super();
        this.inScopeOnly = inScopeOnly;
    }

    public Target(StructuralNode startNode) {
        super();
        this.startNodes = new ArrayList<>();
        this.startNodes.add(startNode);
    }

    public Target(List<StructuralNode> startNodes) {
        super();
        this.startNodes = startNodes;
    }

    public Target(SiteNode startNode) {
        super();
        this.setStartNode(startNode);
    }

    public Target(SiteNode startNode, boolean recurse) {
        this(startNode);
        this.setRecurse(recurse);
    }

    public Target(Context context) {
        super();
        this.context = context;
    }

    public Target(
            SiteNode startNode,
            Context context,
            boolean inScopeOnly,
            int maxChildren,
            int maxDepth) {
        this(startNode);
        this.context = context;
        this.inScopeOnly = inScopeOnly;
        this.maxChildren = maxChildren;
        this.maxDepth = maxDepth;
    }

    public Target(SiteNode startNode, Context context, boolean inScopeOnly, boolean recurse) {
        this(startNode);
        this.context = context;
        this.inScopeOnly = inScopeOnly;
        this.recurse = recurse;
    }

    public boolean isValid() {
        return (this.startNodes != null && this.startNodes.size() > 0)
                || this.context != null
                || this.inScopeOnly;
    }

    public SiteNode getStartNode() {
        if (startNodes != null
                && startNodes.size() > 0
                && startNodes.get(0) instanceof StructuralSiteNode) {
            return ((StructuralSiteNode) startNodes.get(0)).getSiteNode();
        }
        return null;
    }

    public Context getContext() {
        return context;
    }

    public boolean isInScopeOnly() {
        return inScopeOnly;
    }

    public int getMaxChildren() {
        return maxChildren;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public void setStartNode(SiteNode startNode) {
        if (startNode != null) {
            setStartNode(new StructuralSiteNode(startNode));
        }
    }

    public void setStartNode(StructuralNode startNode) {
        this.startNodes = new ArrayList<>();
        this.startNodes.add(startNode);
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public List<StructuralNode> getStartNodes() {
        return startNodes;
    }

    public void setInScopeOnly(boolean inScopeOnly) {
        this.inScopeOnly = inScopeOnly;
    }

    public void setMaxChildren(int maxChildren) {
        this.maxChildren = maxChildren;
    }

    public void setMaxDepth(int maxDepth) {
        this.maxDepth = maxDepth;
    }

    public boolean isRecurse() {
        return recurse;
    }

    public void setRecurse(boolean recurse) {
        this.recurse = recurse;
    }

    public String getDisplayName() {
        if (this.getStartNode() == null) {
            if (context != null) {
                return Constant.messages.getString("context.prefixName", context.getName());
            } else if (this.inScopeOnly) {
                return Constant.messages.getString("target.allInScope");
            } else {
                return Constant.messages.getString("target.empty");
            }
        } else {
            String name = this.getStartNode().getHierarchicNodeName(false);
            if (name.length() < 30) {
                return name;
            }

            return name.substring(0, 14) + ".." + name.substring(name.length() - 15, name.length());
        }
    }
}
