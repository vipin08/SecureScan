package org.zaproxy.zap.view.messagelocation;

import org.zaproxy.zap.model.MessageLocation;

public class MessageLocationTableEntry {

    private final LocationUI locationUI;
    private MessageLocationHighlight highlight;
    private MessageLocationHighlight highlightReference;

    public MessageLocationTableEntry(MessageLocation location) {
        this(location, null, null);
    }

    public MessageLocationTableEntry(
            MessageLocation location,
            MessageLocationHighlight highlight,
            MessageLocationHighlight highlightReference) {
        if (location == null) {
            throw new IllegalArgumentException("Parameter location must not be null.");
        }
        this.locationUI = new LocationUI(location);
        this.highlight = highlight;
        this.highlightReference = highlightReference;
    }

    public MessageLocationHighlight getHighlight() {
        return highlight;
    }

    public void setHighlight(MessageLocationHighlight highlight) {
        this.highlight = highlight;
    }

    public MessageLocationHighlight getHighlightReference() {
        return highlightReference;
    }

    public void setHighlightReference(MessageLocationHighlight highlightReference) {
        this.highlightReference = highlightReference;
    }

    public LocationUI getLocationUI() {
        return locationUI;
    }

    public MessageLocation getLocation() {
        return locationUI.getLocation();
    }

    public static class LocationUI implements Comparable<LocationUI> {

        private final MessageLocation location;

        private LocationUI(MessageLocation location) {
            this.location = location;
        }

        public MessageLocation getLocation() {
            return location;
        }

        @Override
        public int compareTo(LocationUI other) {
            return location.compareTo(other.location);
        }

        @Override
        public String toString() {
            return location.getDescription();
        }
    }
}
