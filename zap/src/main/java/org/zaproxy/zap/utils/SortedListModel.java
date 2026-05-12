package org.zaproxy.zap.utils;

import javax.swing.DefaultListModel;

public class SortedListModel<E extends Comparable<E>> extends DefaultListModel<E> {

    private static final long serialVersionUID = 1L;

    public SortedListModel() {
        super();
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
}
