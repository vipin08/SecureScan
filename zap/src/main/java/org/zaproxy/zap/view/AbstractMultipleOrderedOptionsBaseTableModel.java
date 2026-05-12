package org.zaproxy.zap.view;

import org.zaproxy.zap.utils.Orderable;

public abstract class AbstractMultipleOrderedOptionsBaseTableModel<E extends Orderable>
        extends AbstractMultipleOptionsBaseTableModel<E> {

    private static final long serialVersionUID = 8139923613612787185L;

    @Override
    public void removeElement(int row) {
        boolean updateOrders = row != getElements().size() - 1;

        getElements().remove(row);
        fireTableRowsDeleted(row, row);

        if (updateOrders) {
            updateOrdersAndFireNotification(row);
        }
    }

    public void moveTop(int row) {
        E entry = getElement(row);
        getElements().add(0, entry);
        getElements().remove(row + 1);

        updateOrdersAndFireNotification(0);
    }

    public void moveUp(int row) {
        E entry = getElement(row);

        int firstRow = row - 1;
        getElements().add(firstRow, entry);
        getElements().remove(row + 1);

        entry.setOrder(row);
        getElements().get(row).setOrder(row + 1);

        fireTableRowsUpdated(firstRow, row);
    }

    public void moveDown(int row) {
        moveUp(row + 1);
    }

    public void moveBottom(int row) {
        E entry = getElement(row);
        getElements().remove(row);
        getElements().add(entry);

        updateOrdersAndFireNotification(row);
    }

    protected void updateOrdersAndFireNotification(int startingRow) {
        for (int i = startingRow; i < getElements().size(); i++) {
            getElement(i).setOrder(i + 1);
        }

        fireTableDataChanged();
    }
}
