package org.zaproxy.zap.view;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.arrayContaining;
import static org.hamcrest.Matchers.arrayContainingInAnyOrder;
import static org.hamcrest.Matchers.emptyArray;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import org.junit.jupiter.api.Test;

class JCheckBoxTreeUnitTest {

    @Test
    void shouldNotFailToSetAnUndefinedTreeModel() {

        TreeModel undefinedTreeModel = null;
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();

        assertDoesNotThrow(() -> checkBoxTree.setModel(undefinedTreeModel));
    }

    @Test
    void shouldFailToSetATreeModelWithRootNonDefaultMutableTreeNode() {

        TreeModel treeModel = new DefaultTreeModel(new TreeNodeImpl());
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();

        assertThrows(ClassCastException.class, () -> checkBoxTree.setModel(treeModel));
    }

    @Test
    void shouldFailToSetATreeModelWithChildNonDefaultMutableTreeNodes() {

        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode();
        rootNode.add(new MutableTreeNodeImpl());
        TreeModel treeModel = new DefaultTreeModel(rootNode);
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();

        assertThrows(ClassCastException.class, () -> checkBoxTree.setModel(treeModel));
    }

    @Test
    void shouldSetATreeModelWithUndefinedRoot() {

        TreeModel treeModel = new DefaultTreeModel(null);
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();

        checkBoxTree.setModel(treeModel);

        assertThat(checkBoxTree.getModel(), is(equalTo(treeModel)));
    }

    @Test
    void shouldSetATreeModelWithRootDefaultMutableTreeNode() {

        TreeModelTest treeModel = TreeModelTest.create("A");
        DefaultMutableTreeNode rootNode = treeModel.getNode("A");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();

        checkBoxTree.setModel(treeModel);

        assertThat(checkBoxTree.getModel(), is(equalTo((TreeModel) treeModel)));
        assertThat(checkBoxTree.getModel().getRoot(), is(equalTo((Object) rootNode)));
    }

    @Test
    void shouldSetATreeModelWithChildDefaultMutableTreeNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B");
        DefaultMutableTreeNode rootNode = treeModel.getNode("A");
        DefaultMutableTreeNode childNode = treeModel.getNode("A/B");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();

        checkBoxTree.setModel(treeModel);

        assertThat(checkBoxTree.getModel(), is(equalTo((TreeModel) treeModel)));
        assertThat(checkBoxTree.getModel().getRoot(), is(equalTo((Object) rootNode)));
        assertThat(
                ((DefaultMutableTreeNode) checkBoxTree.getModel().getRoot()).getChildAt(0),
                is(equalTo((Object) childNode)));
    }

    @Test
    void shouldHaveAllNodesUncheckedByDefault() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B", "A/B/C", "A/B/D", "A/E");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodeBPath = treeModel.createPath("A/B");
        TreePath childCChildNodeBPath = treeModel.createPath("A/B/C");
        TreePath childDChildNodeBPath = treeModel.createPath("A/B/D");
        TreePath childNodeEPath = treeModel.createPath("A/E");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();

        checkBoxTree.setModel(treeModel);

        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childCChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childCChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childCChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childDChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childDChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childDChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodeEPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeEPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeEPath), is(equalTo(false)));
        assertThat(checkBoxTree.getCheckedPaths(), is(emptyArray()));
    }

    @Test
    void shouldCheckRootNodeWithoutChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A");
        TreePath rootNodePath = treeModel.createPath("A");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);

        checkBoxTree.check(rootNodePath, true);

        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.getCheckedPaths(), is(arrayContaining(rootNodePath)));
    }

    @Test
    void shouldCheckRootNodeWithChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B1");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B1");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);

        checkBoxTree.check(rootNodePath, true);

        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.getCheckedPaths(), is(arrayContaining(rootNodePath)));
    }

    @Test
    void shouldCheckChildNodeWithoutChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);

        checkBoxTree.check(childNodePath, true);

        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.getCheckedPaths(), is(arrayContaining(childNodePath)));
    }

    @Test
    void shouldCheckChildNodeWithChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B", "A/B/C", "A/B/D");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B");
        TreePath childNodeCPath = treeModel.createPath("A/B/C");
        TreePath childNodeDPath = treeModel.createPath("A/B/D");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);

        checkBoxTree.check(childNodePath, true);

        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.getCheckedPaths(), is(arrayContaining(childNodePath)));
    }

    @Test
    void shouldCheckRootNodeSubTreeWithoutChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A");
        TreePath rootNodePath = treeModel.createPath("A");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);

        checkBoxTree.checkSubTree(rootNodePath, true);

        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.getCheckedPaths(), is(arrayContaining(rootNodePath)));
    }

    @Test
    void shouldCheckRootNodeSubTreeWithChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B", "A/B/C", "A/B/D");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B");
        TreePath childNodeCPath = treeModel.createPath("A/B/C");
        TreePath childNodeDPath = treeModel.createPath("A/B/D");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);

        checkBoxTree.checkSubTree(rootNodePath, true);

        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isChecked(childNodeCPath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeCPath), is(equalTo(true)));
        assertThat(checkBoxTree.isChecked(childNodeDPath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeDPath), is(equalTo(true)));
        assertThat(
                checkBoxTree.getCheckedPaths(),
                is(
                        arrayContainingInAnyOrder(
                                rootNodePath, childNodePath, childNodeCPath, childNodeDPath)));
    }

    @Test
    void shouldCheckSubTreeChildNodeWithoutChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);

        checkBoxTree.checkSubTree(childNodePath, true);

        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.getCheckedPaths(), is(arrayContaining(childNodePath)));
    }

    @Test
    void shouldCheckSubTreeChildNodeWithChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B", "A/B/C", "A/B/D");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B");
        TreePath childNodeCPath = treeModel.createPath("A/B/C");
        TreePath childNodeDPath = treeModel.createPath("A/B/D");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);

        checkBoxTree.checkSubTree(childNodePath, true);

        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isChecked(childNodeCPath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeCPath), is(equalTo(true)));
        assertThat(checkBoxTree.isChecked(childNodeDPath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeDPath), is(equalTo(true)));
        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(
                checkBoxTree.getCheckedPaths(),
                is(arrayContainingInAnyOrder(childNodePath, childNodeCPath, childNodeDPath)));
    }

    @Test
    void shouldUncheckRootNodeWithoutChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A");
        TreePath rootNodePath = treeModel.createPath("A");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);
        checkBoxTree.check(rootNodePath, true);

        checkBoxTree.check(rootNodePath, false);

        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.getCheckedPaths(), is(emptyArray()));
    }

    @Test
    void shouldUncheckRootNodeWithChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B1");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B1");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);
        checkBoxTree.checkSubTree(rootNodePath, true);

        checkBoxTree.check(rootNodePath, false);

        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.getCheckedPaths(), is(arrayContaining(childNodePath)));
    }

    @Test
    void shouldUncheckChildNodeWithoutChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);
        checkBoxTree.checkSubTree(rootNodePath, true);

        checkBoxTree.check(childNodePath, false);

        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.getCheckedPaths(), is(arrayContaining(rootNodePath)));
    }

    @Test
    void shouldUncheckChildNodeWithChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B", "A/B/C", "A/B/D");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B");
        TreePath childNodeCPath = treeModel.createPath("A/B/C");
        TreePath childNodeDPath = treeModel.createPath("A/B/D");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);
        checkBoxTree.checkSubTree(rootNodePath, true);

        checkBoxTree.check(childNodePath, false);

        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodeCPath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeCPath), is(equalTo(true)));
        assertThat(checkBoxTree.isChecked(childNodeDPath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeDPath), is(equalTo(true)));
        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(
                checkBoxTree.getCheckedPaths(),
                is(arrayContainingInAnyOrder(rootNodePath, childNodeCPath, childNodeDPath)));
    }

    @Test
    void shouldUncheckRootNodeSubTreeWithoutChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A");
        TreePath rootNodePath = treeModel.createPath("A");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);
        checkBoxTree.checkSubTree(rootNodePath, true);

        checkBoxTree.checkSubTree(rootNodePath, false);

        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.getCheckedPaths(), is(emptyArray()));
    }

    @Test
    void shouldUncheckRootNodeSubTreeWithChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B", "A/B/C", "A/B/D");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B");
        TreePath childNodeCPath = treeModel.createPath("A/B/C");
        TreePath childNodeDPath = treeModel.createPath("A/B/D");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);
        checkBoxTree.checkSubTree(rootNodePath, true);

        checkBoxTree.checkSubTree(rootNodePath, false);

        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.getCheckedPaths(), is(emptyArray()));
    }

    @Test
    void shouldUncheckSubTreeChildNodeWithoutChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);
        checkBoxTree.checkSubTree(rootNodePath, true);

        checkBoxTree.checkSubTree(childNodePath, false);

        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.getCheckedPaths(), is(arrayContaining(rootNodePath)));
    }

    @Test
    void shouldUncheckSubTreeChildNodeWithChildNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B", "A/B/C", "A/B/D");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodePath = treeModel.createPath("A/B");
        TreePath childNodeCPath = treeModel.createPath("A/B/C");
        TreePath childNodeDPath = treeModel.createPath("A/B/D");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);
        checkBoxTree.checkSubTree(rootNodePath, true);

        checkBoxTree.checkSubTree(childNodePath, false);

        assertThat(checkBoxTree.isChecked(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeCPath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedPartially(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.isSelectedFully(childNodeDPath), is(equalTo(false)));
        assertThat(checkBoxTree.isChecked(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedPartially(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isSelectedFully(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.getCheckedPaths(), is(arrayContaining(rootNodePath)));
    }

    @Test
    void shouldHaveOnlyRootNodeExpandedByDefault() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B", "A/B/C", "A/B/D", "A/E");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodeBPath = treeModel.createPath("A/B");
        TreePath childCChildNodeBPath = treeModel.createPath("A/B/C");
        TreePath childDChildNodeBPath = treeModel.createPath("A/B/D");
        TreePath childNodeEPath = treeModel.createPath("A/E");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();

        checkBoxTree.setModel(treeModel);

        assertThat(checkBoxTree.isExpanded(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isCollapsed(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isExpanded(childNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(childNodeBPath), is(equalTo(true)));
        assertThat(checkBoxTree.isExpanded(childCChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(childCChildNodeBPath), is(equalTo(true)));
        assertThat(checkBoxTree.isExpanded(childDChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(childDChildNodeBPath), is(equalTo(true)));
        assertThat(checkBoxTree.isExpanded(childNodeEPath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(childNodeEPath), is(equalTo(true)));
    }

    @Test
    void shouldExpandAllNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B", "A/B/C", "A/B/D", "A/E");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodeBPath = treeModel.createPath("A/B");
        TreePath childCChildNodeBPath = treeModel.createPath("A/B/C");
        TreePath childDChildNodeBPath = treeModel.createPath("A/B/D");
        TreePath childNodeEPath = treeModel.createPath("A/E");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);

        checkBoxTree.expandAll();

        assertThat(checkBoxTree.isExpanded(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isCollapsed(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isExpanded(childNodeBPath), is(equalTo(true)));
        assertThat(checkBoxTree.isCollapsed(childNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isExpanded(childCChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(childCChildNodeBPath), is(equalTo(true)));
        assertThat(checkBoxTree.isExpanded(childDChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(childDChildNodeBPath), is(equalTo(true)));
        assertThat(checkBoxTree.isExpanded(childNodeEPath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(childNodeEPath), is(equalTo(true)));
    }

    @Test
    void shouldCollapseAllNodes() {

        TreeModelTest treeModel = TreeModelTest.create("A", "A/B", "A/B/C", "A/B/D", "A/E");
        TreePath rootNodePath = treeModel.createPath("A");
        TreePath childNodeBPath = treeModel.createPath("A/B");
        TreePath childCChildNodeBPath = treeModel.createPath("A/B/C");
        TreePath childDChildNodeBPath = treeModel.createPath("A/B/D");
        TreePath childNodeEPath = treeModel.createPath("A/E");
        JCheckBoxTree checkBoxTree = new JCheckBoxTree();
        checkBoxTree.setModel(treeModel);
        checkBoxTree.expandAll();

        checkBoxTree.collapseAll();

        assertThat(checkBoxTree.isExpanded(rootNodePath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(rootNodePath), is(equalTo(true)));
        assertThat(checkBoxTree.isExpanded(childNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(childNodeBPath), is(equalTo(true)));
        assertThat(checkBoxTree.isExpanded(childCChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(childCChildNodeBPath), is(equalTo(true)));
        assertThat(checkBoxTree.isExpanded(childDChildNodeBPath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(childDChildNodeBPath), is(equalTo(true)));
        assertThat(checkBoxTree.isExpanded(childNodeEPath), is(equalTo(false)));
        assertThat(checkBoxTree.isCollapsed(childNodeEPath), is(equalTo(true)));
    }

    private static class TreeNodeImpl implements TreeNode {

        @Override
        public TreeNode getChildAt(int childIndex) {
            return null;
        }

        @Override
        public int getChildCount() {
            return 0;
        }

        @Override
        public TreeNode getParent() {
            return null;
        }

        @Override
        public int getIndex(TreeNode node) {
            return 0;
        }

        @Override
        public boolean getAllowsChildren() {
            return false;
        }

        @Override
        public boolean isLeaf() {
            return false;
        }

        @Override
        public Enumeration<? extends TreeNode> children() {
            return null;
        }
    }

    private static class MutableTreeNodeImpl implements MutableTreeNode {

        @Override
        public boolean isLeaf() {
            return false;
        }

        @Override
        public TreeNode getParent() {
            return null;
        }

        @Override
        public int getIndex(TreeNode node) {
            return 0;
        }

        @Override
        public int getChildCount() {
            return 0;
        }

        @Override
        public TreeNode getChildAt(int childIndex) {
            return null;
        }

        @Override
        public boolean getAllowsChildren() {
            return false;
        }

        @Override
        public Enumeration<? extends TreeNode> children() {
            return null;
        }

        @Override
        public void setUserObject(Object object) {}

        @Override
        public void setParent(MutableTreeNode newParent) {}

        @Override
        public void removeFromParent() {}

        @Override
        public void remove(MutableTreeNode node) {}

        @Override
        public void remove(int index) {}

        @Override
        public void insert(MutableTreeNode child, int index) {}
    }

    private static class TreeModelTest extends DefaultTreeModel {

        private static final long serialVersionUID = -7604697346101531566L;

        private TreeModelTest(TreeNode root) {
            super(root);
        }

        DefaultMutableTreeNode getNode(String path) {
            return (DefaultMutableTreeNode) createPath(path).getLastPathComponent();
        }

        TreePath createPath(String path) {
            if (path == null || path.isEmpty()) {
                throw new IllegalArgumentException("TreeModelTest: malformed node path, empty.");
            }
            String[] nodes = path.split("/");
            DefaultMutableTreeNode rootNode = (DefaultMutableTreeNode) getRoot();
            if (!rootNode.getUserObject().equals(nodes[0])) {
                throw new IllegalArgumentException(
                        "TreeModelTest: malformed node path, root mismatch.");
            }

            List<DefaultMutableTreeNode> nodePath = new ArrayList<>(nodes.length);
            addNodes(rootNode, nodePath, nodes, 1);
            return new TreePath(nodePath.toArray(new DefaultMutableTreeNode[nodePath.size()]));
        }

        private static void addNodes(
                DefaultMutableTreeNode currentNode,
                List<DefaultMutableTreeNode> nodes,
                String[] path,
                int level) {
            nodes.add(currentNode);

            if (level >= path.length) {
                return;
            }

            String nextNodeName = path[level];

            @SuppressWarnings("unchecked")
            Enumeration<TreeNode> children = currentNode.children();
            while (children.hasMoreElements()) {
                DefaultMutableTreeNode childNode = (DefaultMutableTreeNode) children.nextElement();
                if (childNode.getUserObject().equals(nextNodeName)) {
                    addNodes(childNode, nodes, path, level + 1);
                    return;
                }
            }
            throw new IllegalArgumentException(
                    "TreeModelTest: malformed node path, nodes mismatch.");
        }

        static TreeModelTest create(String... paths) {
            if (paths == null || paths.length == 0) {
                return new TreeModelTest(new DefaultMutableTreeNode());
            }
            return new TreeModelTest(buildNodeTree(paths));
        }

        private static DefaultMutableTreeNode buildNodeTree(String[] paths) {
            DefaultMutableTreeNode rootNode = null;
            for (String nodePath : paths) {
                String[] nodes = nodePath.split("/");
                if (rootNode == null) {
                    rootNode = new DefaultMutableTreeNode(nodes[0]);
                } else if (!rootNode.getUserObject().equals(nodes[0])) {
                    throw new IllegalArgumentException(
                            "TreeModelTest: must have only one root node: "
                                    + rootNode.getUserObject()
                                    + " != "
                                    + nodes[0]);
                }

                addNodes(rootNode, nodes, 1);
            }
            return rootNode;
        }

        private static void addNodes(DefaultMutableTreeNode node, String[] nodes, int level) {
            if (level >= nodes.length) {
                return;
            }

            DefaultMutableTreeNode nextNode = null;
            String nextNodeName = nodes[level];

            @SuppressWarnings("unchecked")
            Enumeration<TreeNode> children = node.children();
            while (children.hasMoreElements()) {
                DefaultMutableTreeNode childNode = (DefaultMutableTreeNode) children.nextElement();
                if (childNode.getUserObject().equals(nextNodeName)) {
                    nextNode = childNode;
                    break;
                }
            }

            if (nextNode == null) {
                nextNode = new DefaultMutableTreeNode(nextNodeName);
                node.add(nextNode);
            }
            addNodes(nextNode, nodes, level + 1);
        }
    }
}
