package org.zaproxy.zap.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import javax.swing.JPanel;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.model.Context;

public class ContextTechnologyPanel extends AbstractContextPropertiesPanel {

    private static final String PANEL_NAME =
            Constant.messages.getString("context.technology.title");
    private static final long serialVersionUID = -8337361808959321380L;

    private JPanel panelSession = null;
    private TechnologyTreePanel techPanel;

    public static String getPanelName(int contextId) {

        return contextId + ": " + PANEL_NAME;
    }

    public ContextTechnologyPanel(Context context) {
        super(context.getId());
        initialize();
    }

    private void initialize() {
        this.setLayout(new CardLayout());
        this.setName(getPanelName(getContextId()));
        this.add(getPanelSession(), getPanelSession().getName());
    }

    private JPanel getPanelSession() {
        if (panelSession == null) {

            panelSession = new JPanel();
            panelSession.setLayout(new BorderLayout());
            panelSession.setName("SessionTech");
            panelSession.add(getTechTree(), BorderLayout.CENTER);
        }
        return panelSession;
    }

    private TechnologyTreePanel getTechTree() {
        if (techPanel == null) {
            techPanel =
                    new TechnologyTreePanel(
                            Constant.messages.getString("context.technology.tree.root"));
        }
        return techPanel;
    }

    @Override
    public String getHelpIndex() {
        return "ui.dialogs.contexts";
    }

    @Override
    public void initContextData(Session session, Context uiContext) {
        getTechTree().refresh();
        getTechTree().setTechSet(uiContext.getTechSet());
    }

    @Override
    public void validateContextData(Session session) throws Exception {

    }

    @Override
    public void saveContextData(Session session) throws Exception {

        session.getContext(getContextId()).setTechSet(getTechTree().getTechSet());
    }

    @Override
    public void saveTemporaryContextData(Context uiSharedContext) {
        uiSharedContext.setTechSet(getTechTree().getTechSet());
    }
}
