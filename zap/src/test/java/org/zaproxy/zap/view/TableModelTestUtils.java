package org.zaproxy.zap.view;

import java.util.ArrayList;
import java.util.List;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;

public class TableModelTestUtils {

    public static TestTableModelListener createTestTableModelListener() {
        return new TestTableModelListener();
    }

    public static class TestTableModelListener implements TableModelListener {

        private final List<TableModelEvent> events;

        private TestTableModelListener() {
            events = new ArrayList<>();
        }

        @Override
        public void tableChanged(TableModelEvent e) {
            events.add(e);
        }

        public int getNumberOfEvents() {
            return events.size();
        }

        public boolean isCellChanged(int row, int column) {
            for (TableModelEvent event : events) {
                if (TableModelEvent.UPDATE == event.getType()) {
                    if (row >= event.getFirstRow()
                            && row <= event.getLastRow()
                            && event.getColumn() == column) {
                        return true;
                    }
                }
            }
            return false;
        }

        public boolean isRowInserted(int row) {
            for (TableModelEvent event : events) {
                if (TableModelEvent.INSERT == event.getType()) {
                    if (event.getFirstRow() == row && event.getLastRow() == row) {
                        return true;
                    }
                }
            }
            return false;
        }

        public boolean isRowUpdated(int row) {
            for (TableModelEvent event : events) {
                if (TableModelEvent.UPDATE == event.getType()) {
                    if (event.getFirstRow() == row && event.getLastRow() == row) {
                        return true;
                    }
                }
            }
            return false;
        }

        public boolean isRowRemoved(int row) {
            for (TableModelEvent event : events) {
                if (TableModelEvent.DELETE == event.getType()) {
                    if (event.getFirstRow() == row && event.getLastRow() == row) {
                        return true;
                    }
                }
            }
            return false;
        }

        public boolean isDataChanged() {
            for (TableModelEvent event : events) {
                if (TableModelEvent.UPDATE == event.getType()) {
                    if (event.getFirstRow() == 0
                            && event.getLastRow() == Integer.MAX_VALUE
                            && event.getColumn() == TableModelEvent.ALL_COLUMNS) {
                        return true;
                    }
                }
            }
            return false;
        }
    }
}
