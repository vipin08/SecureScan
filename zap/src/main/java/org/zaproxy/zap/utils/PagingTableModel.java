package org.zaproxy.zap.utils;

import java.awt.EventQueue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import javax.swing.event.TableModelListener;
import javax.swing.table.AbstractTableModel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@SuppressWarnings("serial")
public abstract class PagingTableModel<T> extends AbstractTableModel {
    private static final long serialVersionUID = -6353414328926478100L;

    private static final Logger LOGGER = LogManager.getLogger(PagingTableModel.class);

    public static final String DEFAULT_SEGMENT_LOADER_THREAD_NAME =
            "ZAP-PagingTableModel-SegmentLoaderThread";

    public static final int DEFAULT_MAX_PAGE_SIZE = 50;

    private int maxPageSize;

    private int dataOffset = 0;
    private List<T> data = Collections.emptyList();
    private SortedSet<Segment> pending = new TreeSet<>();

    private final String segmentLoaderThreadName;

    public PagingTableModel() {
        this(DEFAULT_SEGMENT_LOADER_THREAD_NAME, DEFAULT_MAX_PAGE_SIZE);
    }

    public PagingTableModel(String segmentLoaderThreadName) {
        this(segmentLoaderThreadName, DEFAULT_MAX_PAGE_SIZE);
    }

    public PagingTableModel(final int maxPageSize) {
        this(DEFAULT_SEGMENT_LOADER_THREAD_NAME, maxPageSize);
    }

    public PagingTableModel(String segmentLoaderThreadName, int maxPageSize) {
        this.segmentLoaderThreadName = segmentLoaderThreadName;

        setMaxPageSizeWithoutPageChanges(maxPageSize);
    }

    public int getMaxPageSize() {
        return maxPageSize;
    }

    public void setMaxPageSize(final int maxPageSize) {
        if (maxPageSize <= 0) {
            throw new IllegalArgumentException("Parameter maxPageSize must be greater than zero.");
        }
        if (this.maxPageSize == maxPageSize) {
            return;
        }
        int oldMaxPageSize = this.maxPageSize;
        setMaxPageSizeWithoutPageChanges(maxPageSize);

        int rowCount = getRowCount();
        if (rowCount > 0) {
            if (maxPageSize > oldMaxPageSize) {
                schedule(dataOffset);
            } else if (data.size() > maxPageSize) {
                final List<T> shrunkData = data.subList(0, maxPageSize);

                EventQueue.invokeLater(
                        new Runnable() {

                            @Override
                            public void run() {
                                setData(dataOffset, new ArrayList<>(shrunkData));
                            }
                        });
            }
        }
    }

    public void setMaxPageSizeWithoutPageChanges(final int maxPageSize) {
        if (maxPageSize <= 0) {
            throw new IllegalArgumentException("Parameter maxPageSize must be greater than zero.");
        }
        this.maxPageSize = maxPageSize;
    }

    @Override
    public void fireTableDataChanged() {

        clear();
        super.fireTableDataChanged();
    }

    @Override
    public abstract int getRowCount();

    protected abstract Object getRealValueAt(T rowObject, int columnIndex);

    protected abstract Object getPlaceholderValueAt(int columnIndex);

    protected abstract List<T> loadPage(int offset, int length);

    @Override
    public final Object getValueAt(int rowIndex, int columnIndex) {
        T rowObject = getRowObject(rowIndex);
        if (rowObject == null) {

            schedule(rowIndex);

            return getPlaceholderValueAt(columnIndex);
        }

        return getRealValueAt(rowObject, columnIndex);
    }

    protected T getRowObject(int rowIndex) {
        int pageIndex = rowIndex - dataOffset;
        if (pageIndex >= 0 && pageIndex < data.size()) {
            return data.get(pageIndex);
        }
        return null;
    }

    private void schedule(int offset) {
        if (isPending(offset)) {
            return;
        }

        int startOffset = Math.max(0, offset - maxPageSize / 2);
        int length = offset + maxPageSize / 2 - startOffset;

        load(startOffset, length);
    }

    private boolean isPending(int offset) {
        int pendingCount = pending.size();

        if (pendingCount == 0) {
            return false;
        }

        if (pendingCount == 1) {

            Segment seg = pending.first();
            return seg.contains(offset);
        }

        Segment low = new Segment(offset - maxPageSize, 0);
        Segment high = new Segment(offset + 1, 0);

        for (Segment seg : pending.subSet(low, high)) {
            if (seg.contains(offset)) {
                return true;
            }
        }

        return false;
    }

    private void load(final int startOffset, final int length) {
        Segment seg = new Segment(startOffset, length);
        pending.add(seg);

        SegmentLoaderThread segmentLoader = new SegmentLoaderThread(seg, segmentLoaderThreadName);
        segmentLoader.start();
    }

    private void setData(int offset, List<T> page) {
        int lastRow = offset + page.size() - 1;
        dataOffset = offset;
        data = page;
        fireTableRowsUpdated(offset, lastRow);
    }

    protected void clear() {
        data.clear();
        data = Collections.emptyList();
        pending.clear();
    }

    static final class Segment implements Comparable<Segment> {
        private final int base;
        private final int length;

        public Segment(int base, int length) {
            this.base = base;
            this.length = length;
        }

        public int getBase() {
            return base;
        }

        public int getLength() {
            return length;
        }

        public boolean contains(int pos) {
            return (base <= pos && pos < base + length);
        }

        @Override
        public boolean equals(Object o) {
            if (o != null && o instanceof Segment) {
                Segment s = (Segment) o;

                boolean hasSameBase = (base == s.base);
                boolean hasSameLength = (length == s.length);

                return hasSameBase && hasSameLength;
            }
            return false;
        }

        @Override
        public int hashCode() {
            return (41 * (41 + base) + length);
        }

        @Override
        public int compareTo(Segment other) {

            int d = base - other.base;
            if (d != 0) {
                return d;
            }
            return length - other.length;
        }
    }

    private class SegmentLoaderThread extends Thread {

        private final Segment segment;

        public SegmentLoaderThread(Segment segment, String name) {
            super(name);

            this.segment = segment;
        }

        @Override
        public void run() {
            final List<T> page;

            try {
                page = loadPage(segment.getBase(), segment.getLength());
            } catch (Exception e) {
                LOGGER.warn("error retrieving page at {}: aborting", segment.getBase(), e);
                pending.remove(segment);
                return;
            }

            EventQueue.invokeLater(
                    new Runnable() {

                        @Override
                        public void run() {
                            setData(segment.getBase(), page);
                            pending.remove(segment);
                        }
                    });
        }
    }
}
