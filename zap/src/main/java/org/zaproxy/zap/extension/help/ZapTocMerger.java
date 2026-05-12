package org.zaproxy.zap.extension.help;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.help.MergeHelpUtilities;
import javax.help.NavigatorView;
import javax.help.SortMerge;
import javax.help.TreeItem;
import javax.help.UniteAppendMerge;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeNode;

public class ZapTocMerger extends UniteAppendMerge {

    private static final String DEFAULT_MERGE_TYPE = ZapTocMerger.class.getCanonicalName();

    private static final String ADDONS_TOC_ID = "addons";

    public static final Map<String, ForceMergeRequirement> TOC_IDS_FORCE_MERGE_MAP;

    static {
        Map<String, ForceMergeRequirement> tempMap = new HashMap<>();

        tempMap.put("toplevelitem", new ForceMergeRequirement(1, "ZAP User Guide"));
        tempMap.put(ADDONS_TOC_ID, new ForceMergeRequirement(2, "Add Ons"));
        TOC_IDS_FORCE_MERGE_MAP = Collections.unmodifiableMap(tempMap);
    }

    public ZapTocMerger(NavigatorView master, NavigatorView slave) {
        super(master, slave);
    }

    @Override
    public TreeNode processMerge(TreeNode node) {

        DefaultMutableTreeNode masterNode = (DefaultMutableTreeNode) node;

        if (masterNode.equals(slaveTopNode)) {
            return masterNode;
        }

        if (slaveTopNode.getChildCount() == 0) {
            return masterNode;
        }

        mergeNodes(masterNode, slaveTopNode);
        return masterNode;
    }

    public static void mergeNodes(TreeNode master, TreeNode slave) {
        DefaultMutableTreeNode masterNode = (DefaultMutableTreeNode) master;
        DefaultMutableTreeNode slaveNode = (DefaultMutableTreeNode) slave;

        int masterCnt = masterNode.getChildCount();

        while (slaveNode.getChildCount() > 0) {
            DefaultMutableTreeNode slaveNodeChild =
                    (DefaultMutableTreeNode) slaveNode.getFirstChild();

            for (int m = 0; m < masterCnt; m++) {
                DefaultMutableTreeNode masterAtM =
                        (DefaultMutableTreeNode) masterNode.getChildAt(m);

                if (doCustomMerge(slaveNodeChild, masterAtM)) {
                    slaveNodeChild = null;
                    break;
                }

                if (MergeHelpUtilities.compareNames(masterAtM, slaveNodeChild) == 0) {
                    if (MergeHelpUtilities.haveEqualID(masterAtM, slaveNodeChild)) {

                        MergeHelpUtilities.mergeNodes(
                                DEFAULT_MERGE_TYPE, masterAtM, slaveNodeChild);

                        slaveNodeChild.removeFromParent();
                        slaveNodeChild = null;
                        break;
                    }

                    MergeHelpUtilities.markNodes(masterAtM, slaveNodeChild);
                    masterNode.add(slaveNodeChild);
                    MergeHelpUtilities.mergeNodeChildren(DEFAULT_MERGE_TYPE, slaveNodeChild);
                    slaveNodeChild = null;
                    break;
                }
            }
            if (slaveNodeChild != null) {
                masterNode.add(slaveNodeChild);
                MergeHelpUtilities.mergeNodeChildren(DEFAULT_MERGE_TYPE, slaveNodeChild);
            }
        }

        slaveNode.removeFromParent();
        slaveNode = null;
    }

    private static boolean doCustomMerge(
            DefaultMutableTreeNode slaveNodeChild, DefaultMutableTreeNode masterAtM) {
        if (isSameTOCID(masterAtM, slaveNodeChild) || isForceMerge(masterAtM, slaveNodeChild)) {
            MergeHelpUtilities.mergeNodes(DEFAULT_MERGE_TYPE, masterAtM, slaveNodeChild);
            slaveNodeChild.removeFromParent();
            if (ADDONS_TOC_ID.equals(getTOCID(masterAtM))) {
                SortMerge.sortNode(masterAtM, MergeHelpUtilities.getLocale(masterAtM));
            }
            return true;
        }
        return false;
    }

    private static boolean isSameTOCID(
            DefaultMutableTreeNode masterAtM, DefaultMutableTreeNode slaveNodeChild) {
        String slaveTocId = getTOCID(slaveNodeChild);
        if (slaveTocId == null) {
            return false;
        }
        return slaveTocId.equals(getTOCID(masterAtM));
    }

    private static String getTOCID(DefaultMutableTreeNode node) {
        TreeItem treeItem = (TreeItem) node.getUserObject();
        if (treeItem != null && (treeItem instanceof ZapTocItem)) {
            return ((ZapTocItem) treeItem).getTocId();
        }
        return null;
    }

    private static boolean isForceMerge(
            DefaultMutableTreeNode masterAtM, DefaultMutableTreeNode slaveNodeChild) {
        TreeItem slaveNodeChildTreeItem = (TreeItem) slaveNodeChild.getUserObject();
        String slaveName = slaveNodeChildTreeItem.getName();
        if (slaveName == null) {
            return false;
        }

        String tocId = getTOCID(masterAtM);
        if (tocId != null) {
            ForceMergeRequirement forceMergeRequirement = TOC_IDS_FORCE_MERGE_MAP.get(tocId);
            if (forceMergeRequirement != null
                    && forceMergeRequirement.isSameMasterLevel(masterAtM.getLevel())
                    && forceMergeRequirement.isSameSlaveName(slaveName)) {
                return true;
            }
        }
        return false;
    }

    public static void mergeNodeChildren(TreeNode node) {
        DefaultMutableTreeNode masterNode = (DefaultMutableTreeNode) node;

        for (int i = 0; i < masterNode.getChildCount(); i++) {
            DefaultMutableTreeNode child = (DefaultMutableTreeNode) masterNode.getChildAt(i);

            if (!child.isLeaf()) {
                MergeHelpUtilities.mergeNodeChildren(DEFAULT_MERGE_TYPE, child);
            }
        }
    }

    public static final class ForceMergeRequirement {

        private final int masterNodeLevel;
        private final String slaveNodeName;

        public ForceMergeRequirement(int masterNodeLevel, String slaveNodeName) {
            if (masterNodeLevel < 0) {
                throw new IllegalArgumentException(
                        "Parameter masterNodeLevel must not be negative.");
            }
            if (slaveNodeName == null || slaveNodeName.isEmpty()) {
                throw new IllegalArgumentException("Parameter slaveNodeName must not be null.");
            }
            this.masterNodeLevel = masterNodeLevel;
            this.slaveNodeName = slaveNodeName;
        }

        public boolean isSameMasterLevel(int level) {
            return (masterNodeLevel == level);
        }

        public boolean isSameSlaveName(String name) {
            return slaveNodeName.equals(name);
        }
    }
}
