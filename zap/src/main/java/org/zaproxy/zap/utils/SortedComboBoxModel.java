package org.zaproxy.zap.utils;

import java.util.Vector;
import javax.swing.DefaultComboBoxModel;

public class SortedComboBoxModel<E extends Comparable<E>> extends DefaultComboBoxModel<E> {

    private static final long serialVersionUID = 1L;

    public SortedComboBoxModel() {
        super();
    }

    public SortedComboBoxModel(E[] items) {
        super(items);
    }

    public SortedComboBoxModel(Vector<E> items) {
        super(items);
    }

    @Override
    public void addElement(E element) {
        int size = getSize();

        if (size == 0) {
            super.addElement(element);
            return;
        }

        int index = 0;
        for (; index < size; index++) {
            if (getElementAt(index).compareTo(element) > 0) {
                break;
            }
        }

        super.insertElementAt(element, index);
    }

    @Override
    public void insertElementAt(E element, int index) {
        addElement(element);
    }

    public void elementChanged(E element) {
        int idx = getIndexOf(element);
        if (idx < 0) {
            return;
        }
        super.fireContentsChanged(this, idx, idx);
    }
}
