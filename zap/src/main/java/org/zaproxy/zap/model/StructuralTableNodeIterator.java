package org.zaproxy.zap.model;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.RecordStructure;
import org.parosproxy.paros.model.Model;

public class StructuralTableNodeIterator implements Iterator<StructuralNode> {

    @SuppressWarnings("unused")
    private StructuralNode parent;

    private List<RecordStructure> children;
    private int index = 0;

    public StructuralTableNodeIterator(StructuralTableNode parent) {
        this.parent = parent;

        try {
            children =
                    Model.getSingleton()
                            .getDb()
                            .getTableStructure()
                            .getChildren(
                                    parent.getRecordStructure().getSessionId(),
                                    parent.getRecordStructure().getStructureId());
        } catch (DatabaseException e) {

        }
    }

    @Override
    public boolean hasNext() {
        return children != null && index < children.size();
    }

    @Override
    public StructuralTableNode next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        RecordStructure childRs = children.get(index);
        index++;
        return new StructuralTableNode(childRs);
    }

    @Override
    public void remove() {

    }
}
