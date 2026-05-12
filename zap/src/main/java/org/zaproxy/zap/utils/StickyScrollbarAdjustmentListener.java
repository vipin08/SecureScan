package org.zaproxy.zap.utils;

import java.awt.Adjustable;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;

public class StickyScrollbarAdjustmentListener implements AdjustmentListener {
    private int previousMaximum;

    @Override
    public void adjustmentValueChanged(AdjustmentEvent e) {
        Adjustable source = (Adjustable) e.getSource();

        if (source.getValue() + source.getVisibleAmount() == previousMaximum
                && source.getMaximum() > previousMaximum) {

            source.setValue(source.getMaximum());
        }

        previousMaximum = source.getMaximum();
    }
}
