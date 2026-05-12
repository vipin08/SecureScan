package org.zaproxy.zap.session;

import javax.swing.JPanel;
import org.zaproxy.zap.session.SessionManagementMethodType.UnsupportedSessionManagementMethodException;

public abstract class AbstractSessionManagementMethodOptionsPanel extends JPanel {

    private static final long serialVersionUID = 9003182467823059637L;

    public AbstractSessionManagementMethodOptionsPanel() {
        super();
    }

    public abstract void bindMethod(SessionManagementMethod method)
            throws UnsupportedSessionManagementMethodException;

    public abstract void validateFields() throws IllegalStateException;

    public abstract void saveMethod();

    public abstract SessionManagementMethod getMethod();
}
