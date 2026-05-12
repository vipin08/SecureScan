package org.zaproxy.zap.utils;

import java.awt.Component;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.MenuElement;
import javax.swing.MenuSelectionManager;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.TableColumnModelEvent;
import javax.swing.event.TableColumnModelListener;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public class TableColumnManager
        implements MouseListener, ActionListener, TableColumnModelListener, PropertyChangeListener {
    private JTable table;
    private TableColumnModel columnModel;
    private boolean menuPopup;

    private List<TableColumn> allColumns;

    public TableColumnManager(JTable table) {
        this(table, true);
    }

    public TableColumnManager(JTable table, boolean menuPopup) {
        this.table = table;
        setMenuPopup(menuPopup);

        table.addPropertyChangeListener(this);
        reset();
    }

    public void reset() {
        table.getColumnModel().removeColumnModelListener(this);
        columnModel = table.getColumnModel();
        columnModel.addColumnModelListener(this);

        int count = columnModel.getColumnCount();
        allColumns = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            allColumns.add(columnModel.getColumn(i));
        }
    }

    public boolean isMenuPopup() {
        return menuPopup;
    }

    public void setMenuPopup(boolean menuPopup) {
        table.getTableHeader().removeMouseListener(this);

        if (menuPopup) {
            table.getTableHeader().addMouseListener(this);
        }

        this.menuPopup = menuPopup;
    }

    public void hideColumn(int modelColumn) {
        int viewColumn = table.convertColumnIndexToView(modelColumn);

        if (viewColumn != -1) {
            TableColumn column = columnModel.getColumn(viewColumn);
            hideColumn(column);
        }
    }

    public void hideColumn(Object columnName) {
        if (columnName == null) {
            return;
        }

        for (int i = 0; i < columnModel.getColumnCount(); i++) {
            TableColumn column = columnModel.getColumn(i);

            if (columnName.equals(column.getHeaderValue())) {
                hideColumn(column);
                break;
            }
        }
    }

    public void hideColumn(TableColumn column) {
        if (columnModel.getColumnCount() == 1) {
            return;
        }

        columnModel.removeColumnModelListener(this);
        columnModel.removeColumn(column);
        columnModel.addColumnModelListener(this);
    }

    public void showColumn(int modelColumn) {
        for (TableColumn column : allColumns) {
            if (column.getModelIndex() == modelColumn) {
                showColumn(column);
                break;
            }
        }
    }

    public void showColumn(Object columnName) {
        for (TableColumn column : allColumns) {
            if (column.getHeaderValue().equals(columnName)) {
                showColumn(column);
                break;
            }
        }
    }

    private void showColumn(TableColumn column) {

        columnModel.removeColumnModelListener(this);

        columnModel.addColumn(column);

        int position = allColumns.indexOf(column);
        int from = columnModel.getColumnCount() - 1;
        int to = 0;

        for (int i = position - 1; i > -1; i--) {
            try {
                TableColumn visibleColumn = allColumns.get(i);
                to = columnModel.getColumnIndex(visibleColumn.getHeaderValue()) + 1;
                break;
            } catch (IllegalArgumentException e) {
            }
        }

        columnModel.moveColumn(from, to);

        columnModel.addColumnModelListener(this);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        checkForPopup(e);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        checkForPopup(e);
    }

    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}

    private void checkForPopup(MouseEvent e) {
        if (e.isPopupTrigger()) {
            JTableHeader header = (JTableHeader) e.getComponent();
            int column = header.columnAtPoint(e.getPoint());
            showPopup(column);
        }
    }

    private void showPopup(int index) {
        Object headerValue = columnModel.getColumn(index).getHeaderValue();
        int columnCount = columnModel.getColumnCount();
        JPopupMenu popup = new SelectPopupMenu();

        for (TableColumn tableColumn : allColumns) {
            Object value = tableColumn.getHeaderValue();
            JCheckBoxMenuItem item = new JCheckBoxMenuItem(value.toString());
            item.addActionListener(this);

            try {
                columnModel.getColumnIndex(value);
                item.setSelected(true);

                if (columnCount == 1) {
                    item.setEnabled(false);
                }
            } catch (IllegalArgumentException e) {
                item.setSelected(false);
            }

            popup.add(item);

            if (value == headerValue) {
                popup.setSelected(item);
            }
        }

        JTableHeader header = table.getTableHeader();
        Rectangle r = header.getHeaderRect(index);
        popup.show(header, r.x, r.height);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        JMenuItem item = (JMenuItem) event.getSource();

        if (item.isSelected()) {
            showColumn(item.getText());
        } else {
            hideColumn(item.getText());
        }
    }

    @Override
    public void columnAdded(TableColumnModelEvent e) {

        TableColumn column = columnModel.getColumn(e.getToIndex());

        if (!allColumns.contains(column)) {
            allColumns.add(column);
        }
    }

    @Override
    public void columnMoved(TableColumnModelEvent e) {
        if (e.getFromIndex() == e.getToIndex()) {
            return;
        }

        int index = e.getToIndex();
        TableColumn column = columnModel.getColumn(index);
        allColumns.remove(column);

        if (index == 0) {
            allColumns.add(0, column);
        } else {
            index--;
            TableColumn visibleColumn = columnModel.getColumn(index);
            int insertionColumn = allColumns.indexOf(visibleColumn);
            allColumns.add(insertionColumn + 1, column);
        }
    }

    @Override
    public void columnMarginChanged(ChangeEvent e) {}

    @Override
    public void columnRemoved(TableColumnModelEvent e) {}

    @Override
    public void columnSelectionChanged(ListSelectionEvent e) {}

    @Override
    public void propertyChange(PropertyChangeEvent e) {
        if ("model".equals(e.getPropertyName())) {
            if (table.getAutoCreateColumnsFromModel()) {
                reset();
            }
        }
    }

    class SelectPopupMenu extends JPopupMenu {

        private static final long serialVersionUID = 918018121618942657L;

        @Override
        public void setSelected(Component sel) {
            int index = getComponentIndex(sel);
            getSelectionModel().setSelectedIndex(index);
            final MenuElement[] me = new MenuElement[2];
            me[0] = this;
            me[1] = getSubElements()[index];

            SwingUtilities.invokeLater(
                    new Runnable() {
                        @Override
                        public void run() {
                            MenuSelectionManager.defaultManager().setSelectedPath(me);
                        }
                    });
        }
    }
}
