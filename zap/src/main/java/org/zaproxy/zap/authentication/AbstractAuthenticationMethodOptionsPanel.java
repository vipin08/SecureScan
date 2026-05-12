package org.zaproxy.zap.authentication;

import javax.swing.JPanel;
import org.zaproxy.zap.authentication.AuthenticationMethodType.UnsupportedAuthenticationMethodException;

public abstract class AbstractAuthenticationMethodOptionsPanel extends JPanel {

    private static final long serialVersionUID = 9003182467823059637L;

    public abstract void validateFields() throws IllegalStateException;

    public abstract void saveMethod();

    public abstract void bindMethod(AuthenticationMethod method)
            throws UnsupportedAuthenticationMethodException;

    public void bindMethod(
            AuthenticationMethod method, AuthenticationIndicatorsPanel indicatorsPanel)
            throws UnsupportedAuthenticationMethodException {
        bindMethod(method);
    }

    public abstract AuthenticationMethod getMethod();
}
