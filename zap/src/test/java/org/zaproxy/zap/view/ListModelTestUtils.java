package org.zaproxy.zap.view;

import java.util.ArrayList;
import java.util.List;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;

public class ListModelTestUtils {

    public static TestListDataListener createTestListDataListener() {
        return new TestListDataListener();
    }

    public static class TestListDataListener implements ListDataListener {

        private final List<ListDataEvent> events;

        private TestListDataListener() {
            events = new ArrayList<>();
        }

        @Override
        public void intervalAdded(ListDataEvent e) {
            events.add(e);
        }

        @Override
        public void intervalRemoved(ListDataEvent e) {
            events.add(e);
        }

        @Override
        public void contentsChanged(ListDataEvent e) {
            events.add(e);
        }

        public int getNumberOfEvents() {
            return events.size();
        }

        public boolean isListItemAdded(int index) {
            for (ListDataEvent event : events) {
                if (ListDataEvent.INTERVAL_ADDED == event.getType()) {
                    if (index >= event.getIndex0() && index <= event.getIndex1()) {
                        return true;
                    }
                }
            }
            return false;
        }

        public boolean isListItemChanged(int index) {
            for (ListDataEvent event : events) {
                if (ListDataEvent.CONTENTS_CHANGED == event.getType()) {
                    if (index >= event.getIndex0() && index <= event.getIndex1()) {
                        return true;
                    }
                }
            }
            return false;
        }

        public boolean isListItemRemoved(int index) {
            for (ListDataEvent event : events) {
                if (ListDataEvent.INTERVAL_REMOVED == event.getType()) {
                    if (index >= event.getIndex0() && index <= event.getIndex1()) {
                        return true;
                    }
                }
            }
            return false;
        }
    }
}
