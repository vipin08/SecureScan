package org.zaproxy.zap.view;

import org.zaproxy.zap.control.AddOn;

public class StatusUI implements Comparable<StatusUI> {

    private final AddOn.Status status;
    private final String stringRepresentation;

    public StatusUI(AddOn.Status status, String stringRepresentation) {
        if (status == null) {
            this.status = AddOn.Status.unknown;
        } else {
            this.status = status;
        }

        if (stringRepresentation == null || stringRepresentation.isEmpty()) {
            this.stringRepresentation = this.status.toString();
        } else {
            this.stringRepresentation = stringRepresentation;
        }
    }

    @Override
    public int compareTo(StatusUI o) {
        if (o == null) {
            return 1;
        }
        return status.compareTo(o.status);
    }

    @Override
    public String toString() {
        return stringRepresentation;
    }
}
