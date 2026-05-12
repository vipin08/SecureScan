package org.zaproxy.zap.view;

import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.view.AbstractParamPanel;
import org.parosproxy.paros.view.SessionDialog;
import org.zaproxy.zap.model.Context;

@SuppressWarnings("serial")
public abstract class AbstractContextPropertiesPanel extends AbstractParamPanel {

    private int contextId;

    private SessionDialog sessionDialog;

    public AbstractContextPropertiesPanel(int contextId) {
        super();
        this.contextId = contextId;
    }

    public void setSessionDialog(SessionDialog sessionDialog) {
        this.sessionDialog = sessionDialog;
    }

    protected Context getUISharedContext() {
        return this.sessionDialog.getUISharedContext(this.contextId);
    }

    @Override
    public void initParam(Object obj) {

    }

    @Override
    public void validateParam(Object obj) throws Exception {
        validateContextData((Session) obj);
    }

    @Override
    public void saveParam(Object obj) throws Exception {
        saveContextData((Session) obj);
    }

    public abstract void initContextData(Session session, Context uiSharedContext);

    public abstract void validateContextData(Session session) throws Exception;

    public abstract void saveTemporaryContextData(Context uiSharedContext);

    public abstract void saveContextData(Session session) throws Exception;

    @Deprecated
    public int getContextIndex() {
        return getContextId();
    }

    public int getContextId() {
        return contextId;
    }

    @Override
    public void onHide() {
        super.onHide();
        this.saveTemporaryContextData(getUISharedContext());
    }
}
