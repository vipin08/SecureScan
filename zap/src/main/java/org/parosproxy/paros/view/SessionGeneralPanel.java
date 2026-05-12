package org.parosproxy.paros.view;

import java.awt.CardLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.utils.ZapTextArea;
import org.zaproxy.zap.utils.ZapTextField;
import org.zaproxy.zap.view.LayoutHelper;

public class SessionGeneralPanel extends AbstractParamPanel {

    private static final long serialVersionUID = -8337361808959321380L;

    private static final Logger LOGGER = LogManager.getLogger(SessionGeneralPanel.class);

    private JPanel panelSession = null; 
    private ZapTextField txtSessionName = null;
    private ZapTextArea txtDescription = null;
    private ZapTextArea location = null;

    public SessionGeneralPanel() {
        super();
        initialize();
    }

    private void initialize() {
        this.setLayout(new CardLayout());
        this.setName(Constant.messages.getString("session.general"));
        this.add(getPanelSession(), getPanelSession().getName());
    }

    private JPanel getPanelSession() {
        if (panelSession == null) {
            panelSession = new JPanel();
            panelSession.setLayout(new GridBagLayout());
            panelSession.setName(Constant.messages.getString("session.general"));
            if (Model.getSingleton().getOptionsParam().getViewParam().getWmUiHandlingOption()
                    == 0) {
                panelSession.setSize(180, 101);
            }
            panelSession.add(
                    new JLabel(Constant.messages.getString("session.label.name")),
                    LayoutHelper.getGBC(0, 0, 1, 1.0D));
            panelSession.add(
                    getTxtSessionName(),
                    LayoutHelper.getGBC(0, 1, 1, 1.0D, new Insets(2, 0, 2, 0)));
            panelSession.add(
                    new JLabel(Constant.messages.getString("session.label.loc")),
                    LayoutHelper.getGBC(0, 2, 1, 1.0D));
            panelSession.add(getSessionLocation(), LayoutHelper.getGBC(0, 3, 1, 1.0D));
            panelSession.add(
                    new JLabel(Constant.messages.getString("session.label.desc")),
                    LayoutHelper.getGBC(0, 4, 1, 1.0D, new Insets(2, 0, 2, 0)));
            panelSession.add(
                    getTxtDescription(),
                    LayoutHelper.getGBC(
                            0, 5, 1, 1.0D, 1.0D, GridBagConstraints.BOTH, new Insets(2, 0, 2, 0)));
        }
        return panelSession;
    }

    private ZapTextField getTxtSessionName() {
        if (txtSessionName == null) {
            txtSessionName = new ZapTextField();
        }
        return txtSessionName;
    }

    private ZapTextArea getTxtDescription() {
        if (txtDescription == null) {
            txtDescription = new ZapTextArea();
            txtDescription.setBorder(
                    javax.swing.BorderFactory.createBevelBorder(
                            javax.swing.border.BevelBorder.LOWERED));
            txtDescription.setLineWrap(true);
        }
        return txtDescription;
    }

    private ZapTextArea getSessionLocation() {
        if (location == null) {
            location = new ZapTextArea();
            location.setEditable(false);
        }
        return location;
    }

    @Override
    public void initParam(Object obj) {
        Session session = (Session) obj;
        getTxtSessionName().setText(session.getSessionName());
        getTxtSessionName().discardAllEdits();
        getTxtDescription().setText(session.getSessionDesc());
        getTxtDescription().discardAllEdits();
        if (session.getFileName() != null) {
            getSessionLocation().setText(session.getFileName());
            getSessionLocation().setToolTipText(session.getFileName()); 
        }
    }

    @Override
    public void saveParam(Object obj) throws Exception {
        Session session = (Session) obj;
        boolean changed = false;
        if (!getTxtSessionName().getText().equals(session.getSessionName())) {
            session.setSessionName(getTxtSessionName().getText());
            changed = true;
        }
        if (!getTxtDescription().getText().equals(session.getSessionDesc())) {
            session.setSessionDesc(getTxtDescription().getText());
            changed = true;
        }
        if (changed) {
            try {
                Control.getSingleton().persistSessionProperties();
            } catch (Exception e) {
                LOGGER.error("Failed to persist the session properties:", e);
                throw new Exception(
                        Constant.messages.getString("session.general.error.persist.session.props"));
            }
        }
    }

    @Override
    public String getHelpIndex() {

        return "ui.dialogs.sessprop";
    }
}
