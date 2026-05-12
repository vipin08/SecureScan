package org.zaproxy.zap.view;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class AbstractMultipleOptionsBaseTableModelUnitTest extends TableModelTestUtils {

    @Test
    void shouldFailToGetNonExistingElement() {

        AbstractMultipleOptionsBaseTableModel<Object> tableModel =
                new MultipleOptionsBaseTableModelImpl();

        assertThrows(IndexOutOfBoundsException.class, () -> tableModel.getElement(1));
    }

    @Test
    void shouldAddElement() {

        TestTableModelListener listener = createTestTableModelListener();
        AbstractMultipleOptionsBaseTableModel<Object> tableModel =
                new MultipleOptionsBaseTableModelImpl();
        tableModel.addTableModelListener(listener);
        Object element = new Object();

        tableModel.addElement(element);

        assertThat(tableModel.getElements().size(), is(equalTo(1)));
        assertThat(tableModel.getElements().get(0), is(equalTo(element)));
        assertThat(tableModel.getElement(0), is(equalTo(element)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isRowInserted(0), is(equalTo(true)));
    }

    @Test
    void shouldFailToModifyNonExistingElement() {

        AbstractMultipleOptionsBaseTableModel<Object> tableModel =
                new MultipleOptionsBaseTableModelImpl();

        assertThrows(
                IndexOutOfBoundsException.class, () -> tableModel.modifyElement(1, new Object()));
    }

    @Test
    void shouldModifyElement() {

        List<Object> elements = new ArrayList<>();
        elements.add(new Object());
        AbstractMultipleOptionsBaseTableModel<Object> tableModel =
                new MultipleOptionsBaseTableModelImpl(elements);
        TestTableModelListener listener = createTestTableModelListener();
        tableModel.addTableModelListener(listener);
        Object element = new Object();

        tableModel.modifyElement(0, element);

        assertThat(tableModel.getElements().size(), is(equalTo(1)));
        assertThat(tableModel.getElements().get(0), is(equalTo(element)));
        assertThat(tableModel.getElement(0), is(equalTo(element)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isRowUpdated(0), is(equalTo(true)));
    }

    @Test
    void shouldFailToRemoveNonExistingElement() {

        AbstractMultipleOptionsBaseTableModel<Object> tableModel =
                new MultipleOptionsBaseTableModelImpl();

        assertThrows(IndexOutOfBoundsException.class, () -> tableModel.removeElement(1));
    }

    @Test
    void shouldRemoveElement() {

        List<Object> elements = new ArrayList<>();
        Object element = new Object();
        elements.add(element);
        elements.add(new Object());
        AbstractMultipleOptionsBaseTableModel<Object> tableModel =
                new MultipleOptionsBaseTableModelImpl(elements);
        TestTableModelListener listener = createTestTableModelListener();
        tableModel.addTableModelListener(listener);

        tableModel.removeElement(1);

        assertThat(tableModel.getElements().size(), is(equalTo(1)));
        assertThat(tableModel.getElements().get(0), is(equalTo(element)));
        assertThat(tableModel.getElement(0), is(equalTo(element)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isRowRemoved(1), is(equalTo(true)));
    }

    @Test
    void shouldClearElements() {

        List<Object> elements = new ArrayList<>();
        elements.add(new Object());
        AbstractMultipleOptionsBaseTableModel<Object> tableModel =
                new MultipleOptionsBaseTableModelImpl(elements);
        TestTableModelListener listener = createTestTableModelListener();
        tableModel.addTableModelListener(listener);

        tableModel.clear();

        assertThat(tableModel.getElements(), is(empty()));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isDataChanged(), is(equalTo(true)));
    }

    @SuppressWarnings("serial")
    private static class MultipleOptionsBaseTableModelImpl
            extends AbstractMultipleOptionsBaseTableModel<Object> {

        private static final long serialVersionUID = -7940238455706609659L;

        private List<Object> elements;

        MultipleOptionsBaseTableModelImpl() {
            elements = new ArrayList<>();
        }

        MultipleOptionsBaseTableModelImpl(List<Object> elements) {
            this.elements = elements;
        }

        @Override
        public List<Object> getElements() {
            return elements;
        }

        @Override
        public int getRowCount() {
            return 0;
        }

        @Override
        public int getColumnCount() {
            return 0;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            return null;
        }
    }
}
