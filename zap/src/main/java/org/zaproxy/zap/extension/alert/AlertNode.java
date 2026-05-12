package org.zaproxy.zap.extension.alert;

import java.util.Collections;
import java.util.Comparator;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeNode;
import org.parosproxy.paros.core.scanner.Alert;

@SuppressWarnings("serial")
public class AlertNode extends DefaultMutableTreeNode {
    private static final long serialVersionUID = 1L;

    private final Comparator<TreeNode> childComparator;
    private String nodeName = null;
    private String alertRef;
    private int risk = -1;
    private Alert alert;
    private boolean systemic;

    public AlertNode(int risk, String nodeName) {
        this(risk, nodeName, null, null);
    }

    public AlertNode(int risk, String nodeName, Comparator<AlertNode> childComparator) {
        this(risk, nodeName, null, childComparator);
    }

    AlertNode(int risk, String nodeName, String alertRef, Comparator<AlertNode> childComparator) {
        super();
        this.nodeName = nodeName;
        this.alertRef = alertRef;
        this.setRisk(risk);
        this.childComparator = new AlertNodeComparatorWrapper(childComparator);
    }

    String getAlertRef() {
        return alertRef;
    }

    @Override
    public void setUserObject(Object userObject) {
        if (userObject instanceof Alert alert) {
            this.setAlert(alert);
        } else {
            throw new IllegalArgumentException("Parameter userObject must be an Alert.");
        }
    }

    public void setAlert(Alert alert) {
        this.alert = alert;
    }

    @Override
    public Alert getUserObject() {
        return this.getAlert();
    }

    public Alert getAlert() {
        return alert;
    }

    @Override
    public AlertNode getChildAt(int index) {
        return (AlertNode) super.getChildAt(index);
    }

    @Override
    public AlertNode getParent() {
        return (AlertNode) super.getParent();
    }

    @Override
    public void add(MutableTreeNode newChild) {
        if (!(newChild instanceof AlertNode)) {
            throw new IllegalArgumentException("Parameter newChild must be an AlertNode.");
        }
        super.add(newChild);
    }

    @Override
    public void insert(MutableTreeNode newChild, int childIndex) {
        if (!(newChild instanceof AlertNode)) {
            throw new IllegalArgumentException("Parameter newChild must be an AlertNode.");
        }
        super.insert(newChild, childIndex);
    }

    @Override
    public int getIndex(TreeNode aChild) {
        if (aChild == null) {
            throw new IllegalArgumentException("argument is null");
        }
        if (!(aChild instanceof AlertNode)) {
            return -1;
        }

        if (!isNodeChild(aChild)) {
            return -1;
        }

        int idx = findIndex((AlertNode) aChild);
        if (idx < 0) {
            return -1;
        }
        return idx;
    }

    public int findIndex(AlertNode aChild) {
        if (children == null) {
            return -1;
        }

        @SuppressWarnings("unchecked")
        int idx = Collections.binarySearch(children, aChild, childComparator);
        return idx;
    }

    @Override
    public String toString() {
        return nodeName;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setRisk(int risk) {
        this.risk = risk;
    }

    public int getRisk() {
        return risk;
    }

    public boolean isSystemic() {
        return systemic;
    }

    public void setSystemic(boolean systemic) {
        this.systemic = systemic;
    }

    private static class AlertNodeComparatorWrapper implements Comparator<TreeNode> {

        private final Comparator<AlertNode> comparator;

        public AlertNodeComparatorWrapper(Comparator<AlertNode> comparator) {
            this.comparator = comparator;
        }

        @Override
        public int compare(TreeNode o1, TreeNode o2) {
            return comparator.compare((AlertNode) o1, (AlertNode) o2);
        }
    }
}
