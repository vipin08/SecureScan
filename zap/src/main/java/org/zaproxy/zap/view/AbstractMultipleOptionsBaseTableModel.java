package org.zaproxy.zap.view;

import java.util.List;
import javax.swing.table.AbstractTableModel;

public abstract class AbstractMultipleOptionsBaseTableModel<E> extends AbstractTableModel {

    protected static final long serialVersionUID = 3210877546875314579L;

    public AbstractMultipleOptionsBaseTableModel() {
        super();
    }

    public abstract List<E> getElements();

    public E getElement(int row) {
        return getElements().get(row);
    }

    public void addElement(E e) {
        final int idx = getElements().size();
        getElements().add(e);
        fireTableRowsInserted(idx, idx);
    }

    public void modifyElement(int row, E e) {
        getElements().set(row, e);
        fireTableRowsUpdated(row, row);
    }

    public void removeElement(int row) {
        getElements().remove(row);
        fireTableRowsDeleted(row, row);
    }

    public void clear() {
        getElements().clear();
        fireTableDataChanged();
    }
}
