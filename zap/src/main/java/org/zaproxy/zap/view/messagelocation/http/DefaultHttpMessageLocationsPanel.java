package org.zaproxy.zap.view.messagelocation.http;

import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import org.zaproxy.zap.model.MessageLocation;
import org.zaproxy.zap.view.messagelocation.AbstractMessageLocationsPanel;
import org.zaproxy.zap.view.messagelocation.MessageLocationHighlight;
import org.zaproxy.zap.view.messagelocation.MessageLocationTableEntry;
import org.zaproxy.zap.view.messagelocation.MessageLocationsTableModel;
import org.zaproxy.zap.view.messagelocation.SelectMessageLocationsPanel;

public class DefaultHttpMessageLocationsPanel
        extends AbstractMessageLocationsPanel<
                MessageLocationTableEntry, MessageLocationsTableModel<MessageLocationTableEntry>> {

    private static final long serialVersionUID = -1897228805775451356L;

    protected DefaultHttpMessageLocationsPanel(
            Component parent, SelectMessageLocationsPanel selectMessageLocationsPanel) {
        super(parent, selectMessageLocationsPanel, new MessageLocationsTableModel<>(), false);
    }

    @Override
    protected MessageLocationTableEntry createMessageLocationTableEntry(
            boolean buttonAddedLocation,
            MessageLocation location,
            MessageLocationHighlight highlight,
            MessageLocationHighlight highlightReference) {
        return new MessageLocationTableEntry(location, highlight, highlightReference);
    }

    public List<MessageLocation> getLocations() {
        List<MessageLocation> locations = new ArrayList<>();
        for (MessageLocationTableEntry entry : getModel().getElements()) {
            locations.add(entry.getLocation());
        }
        return locations;
    }
}
