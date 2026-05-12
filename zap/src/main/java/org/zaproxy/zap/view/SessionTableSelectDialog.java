package org.zaproxy.zap.view;

import java.awt.Frame;
import java.util.List;
import org.zaproxy.zap.utils.DisplayUtils;

public class SessionTableSelectDialog extends StandardFieldsDialog {

    private static final long serialVersionUID = 1L;

    private static final String NAME_FIELD = "session.select.session";

    private String selectedSession = null;

    public SessionTableSelectDialog(Frame owner, List<String> sessions) {
        super(owner, "session.select.title", DisplayUtils.getScaledDimension(400, 200));

        this.setModalityType(ModalityType.APPLICATION_MODAL);
        this.addComboField(NAME_FIELD, sessions, null);
    }

    @Override
    public void save() {
        this.selectedSession = this.getStringValue(NAME_FIELD);
    }

    public String getSelectedSession() {
        return this.selectedSession;
    }

    @Override
    public String validateFields() {
        return null;
    }
}
