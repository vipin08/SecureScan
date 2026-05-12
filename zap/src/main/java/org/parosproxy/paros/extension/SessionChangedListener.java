package org.parosproxy.paros.extension;

import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.model.Session;

public interface SessionChangedListener {

    void sessionChanged(Session session);

    void sessionAboutToChange(Session session);

    void sessionScopeChanged(Session session);

    void sessionModeChanged(Mode mode);

    default void sessionPropertiesChanged(Session session) {}
}
