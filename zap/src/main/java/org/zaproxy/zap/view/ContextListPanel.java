package org.zaproxy.zap.view;

import java.awt.CardLayout;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.view.AbstractParamPanel;
import org.zaproxy.zap.model.Context;

public class ContextListPanel extends AbstractParamPanel {

    private static final long serialVersionUID = -8337361808959321380L;

    private JPanel panelContext = null;
    private JTable tableExt = null;
    private JScrollPane jScrollPane = null;
    private ContextListTableModel model = new ContextListTableModel();

    public ContextListPanel() {
        super();
        initialize();
    }

    private void initialize() {
        this.setLayout(new CardLayout());
        this.setName(Constant.messages.getString("context.list"));
        this.add(getPanelSession(), getPanelSession().getName());
    }

    private JPanel getPanelSession() {
        if (panelContext == null) {
            panelContext = new JPanel();
            panelContext.setLayout(new GridBagLayout());
            panelContext.setName(Constant.messages.getString("context.list"));
            if (Model.getSingleton().getOptionsParam().getViewParam().getWmUiHandlingOption()
                    == 0) {
                panelContext.setSize(180, 101);
            }
            panelContext.add(getJScrollPane(), LayoutHelper.getGBC(0, 0, 4, 1.0D, 1.0D));
        }
        return panelContext;
    }

    private JScrollPane getJScrollPane() {
        if (jScrollPane == null) {
            jScrollPane = new JScrollPane();
            jScrollPane.setViewportView(getTableExtension());
            jScrollPane.setBorder(
                    javax.swing.BorderFactory.createEtchedBorder(
                            javax.swing.border.EtchedBorder.RAISED));
        }
        return jScrollPane;
    }

    private JTable getTableExtension() {
        if (tableExt == null) {
            tableExt = new JTable();
            tableExt.setModel(this.model);
            tableExt.getColumnModel().getColumn(0).setPreferredWidth(30);
            tableExt.getColumnModel().getColumn(1).setPreferredWidth(320);
            tableExt.getColumnModel().getColumn(2).setPreferredWidth(50);

            tableExt.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        }
        return tableExt;
    }

    @Override
    public void initParam(Object obj) {
        Session session = (Session) obj;

        List<Object[]> values = new ArrayList<>();
        List<Context> contexts = session.getContexts();
        for (Context context : contexts) {
            values.add(new Object[] {context.getId(), context.getName(), context.isInScope()});
        }
        this.model.setValues(values);
    }

    @Override
    public void saveParam(Object obj) throws Exception {

    }

    @Override
    public String getHelpIndex() {
        return "ui.dialogs.contexts";
    }
}
