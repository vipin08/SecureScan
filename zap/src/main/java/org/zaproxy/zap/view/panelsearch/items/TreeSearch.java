package org.zaproxy.zap.view.panelsearch.items;

import javax.swing.JTree;

public class TreeSearch extends AbstractComponentSearch<JTree> {

    @Override
    protected Object[] getComponentsInternal(JTree component) {
        return TreeUtils.getTreeNodeElement(component).toArray();
    }
}
