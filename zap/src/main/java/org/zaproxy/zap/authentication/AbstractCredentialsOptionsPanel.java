package org.zaproxy.zap.authentication;

import javax.swing.JPanel;

@SuppressWarnings("serial")
public abstract class AbstractCredentialsOptionsPanel<T extends AuthenticationCredentials>
        extends JPanel {

    private static final long serialVersionUID = -199406099430582188L;

    protected T credentials;

    public AbstractCredentialsOptionsPanel(T credentials) {
        super();
        this.credentials = credentials;
    }

    public abstract boolean validateFields();

    public abstract void saveCredentials();

    public T getCredentials() {
        return credentials;
    }
}
