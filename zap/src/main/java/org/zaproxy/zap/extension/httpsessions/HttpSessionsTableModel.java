package org.zaproxy.zap.extension.httpsessions;

import java.awt.EventQueue;
import java.util.ArrayList;
import javax.swing.table.AbstractTableModel;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.view.View;

@SuppressWarnings("serial")
public class HttpSessionsTableModel extends AbstractTableModel {

    private static final long serialVersionUID = -6380136823410869457L;

    private static final String[] COLUMN_NAMES = {
        Constant.messages.getString("httpsessions.table.header.active"),
        Constant.messages.getString("httpsessions.table.header.name"),
        Constant.messages.getString("httpsessions.table.header.tokens"),
        Constant.messages.getString("httpsessions.table.header.matched")
    };

    private static final int COLUMN_COUNT = COLUMN_NAMES.length;

    private ArrayList<HttpSession> sessions;

    private HttpSessionsSite site;

    public HttpSessionsTableModel(HttpSessionsSite site) {
        super();

        this.site = site;
        sessions = new ArrayList<>(2);
    }

    @Override
    public int getColumnCount() {
        return COLUMN_COUNT;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    @Override
    public int getRowCount() {
        return sessions.size();
    }

    @Override
    public Object getValueAt(int row, int col) {

        if (row >= sessions.size()) {
            return null;
        }

        HttpSession session = sessions.get(row);
        switch (col) {
            case 0:
                return session.isActive();
            case 1:
                return session.getName();
            case 2:
                return session.getTokenValuesString();
            case 3:
                return session.getMessagesMatched();
            default:
                return null;
        }
    }

    public void removeAllElements() {
        if (View.isInitialised() && !EventQueue.isDispatchThread()) {
            EventQueue.invokeLater(
                    new Runnable() {

                        @Override
                        public void run() {
                            removeAllElements();
                        }
                    });

            return;
        }

        sessions.clear();
        sessions.trimToSize();
        fireTableDataChanged();
    }

    public void addHttpSession(final HttpSession session) {
        if (View.isInitialised() && !EventQueue.isDispatchThread()) {
            EventQueue.invokeLater(
                    new Runnable() {

                        @Override
                        public void run() {
                            addHttpSession(session);
                        }
                    });

            return;
        }

        if (sessions.contains(session)) return;
        sessions.add(session);
        final int affectedRow = sessions.size() - 1;
        fireTableRowsInserted(affectedRow, affectedRow);
    }

    @Override
    public boolean isCellEditable(int row, int col) {
        if (col == 1) return true;
        else return false;
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {

        if (columnIndex == 1) {
            site.renameHttpSession(sessions.get(rowIndex).getName(), (String) aValue);
        }
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 0:
                return Boolean.class;
            case 1:
                return String.class;
            case 2:
                return String.class;
            case 3:
                return Integer.class;
        }
        return null;
    }

    protected HttpSession getHttpSessionAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= sessions.size()) return null;
        return sessions.get(rowIndex);
    }

    public void removeHttpSession(final HttpSession session) {
        if (View.isInitialised() && !EventQueue.isDispatchThread()) {
            EventQueue.invokeLater(
                    new Runnable() {

                        @Override
                        public void run() {
                            removeHttpSession(session);
                        }
                    });

            return;
        }

        int index = sessions.indexOf(session);
        sessions.remove(index);
        fireTableRowsDeleted(index, index);
    }

    public void fireHttpSessionUpdated(final HttpSession session) {
        if (View.isInitialised() && !EventQueue.isDispatchThread()) {
            EventQueue.invokeLater(
                    new Runnable() {

                        @Override
                        public void run() {
                            fireHttpSessionUpdated(session);
                        }
                    });

            return;
        }

        int index = sessions.indexOf(session);
        fireTableRowsUpdated(index, index);
    }
}
