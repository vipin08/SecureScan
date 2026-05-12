package org.parosproxy.paros.view;

import java.awt.Frame;
import java.awt.HeadlessException;
import java.util.HashMap;
import java.util.Map;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.view.AbstractContextPropertiesPanel;

@SuppressWarnings("serial")
public class SessionDialog extends AbstractParamDialog {

    private static final long serialVersionUID = 2078860056416521552L;

    private Map<Integer, Context> uiContexts = new HashMap<>();

    private Session session;

    public SessionDialog() {
        super();
        initialize();
    }

    @Deprecated
    public SessionDialog(Frame parent, boolean modal, String title) throws HeadlessException {
        super(parent, modal, title, "Session");
        initialize();
    }

    public SessionDialog(Frame parent, boolean modal, String title, String rootName) {
        super(parent, modal, title, rootName);
        initialize();
    }

    private void initialize() {
        if (Model.getSingleton().getOptionsParam().getViewParam().getWmUiHandlingOption() == 0) {
            this.setSize(650, 550);
        } else {
            pack();
        }
    }

    @Override
    public void addParamPanel(
            String[] parentParams, String name, AbstractParamPanel panel, boolean sort) {
        super.addParamPanel(parentParams, name, panel, sort);

        if (session != null) {
            if (panel instanceof AbstractContextPropertiesPanel) {
                initContextPanel((AbstractContextPropertiesPanel) panel);
            } else {
                panel.initParam(session);
            }
        }
    }

    @Override
    public void initParam(Object session) {
        super.initParam(session);

        this.session = (Session) session;
        for (AbstractParamPanel panel : super.getPanels()) {
            if (panel instanceof AbstractContextPropertiesPanel) {
                initContextPanel((AbstractContextPropertiesPanel) panel);
            }
        }
    }

    private void initContextPanel(AbstractContextPropertiesPanel contextPanel) {
        Context ctx = uiContexts.get(contextPanel.getContextId());
        if (ctx != null) {
            contextPanel.initContextData(session, ctx);
        }
    }

    @Override
    public void saveParam() throws Exception {
        super.saveParam();
        Model.getSingleton().getSession().saveAllContexts();
    }

    @Override
    public void setVisible(boolean show) {
        super.setVisible(show);

        if (!show && session != null) {
            session = null;
            uiContexts.clear();
        }
    }

    public void recreateUISharedContexts(Session session) {
        uiContexts.clear();
        for (Context context : session.getContexts()) {
            Context uiContext = context.duplicate();
            uiContexts.put(context.getId(), uiContext);
        }
    }

    public void createUISharedContext(Context context) {
        if (session != null) {
            uiContexts.put(context.getId(), context.duplicate());
        }
    }

    public Context getUISharedContext(int contextId) {
        return uiContexts.get(contextId);
    }
}
