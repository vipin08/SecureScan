package org.zaproxy.zap.extension.sessions;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.Vector;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.session.AbstractSessionManagementMethodOptionsPanel;
import org.zaproxy.zap.session.SessionManagementMethod;
import org.zaproxy.zap.session.SessionManagementMethodType;
import org.zaproxy.zap.utils.FontUtils;
import org.zaproxy.zap.utils.ZapHtmlLabel;
import org.zaproxy.zap.view.AbstractContextPropertiesPanel;
import org.zaproxy.zap.view.LayoutHelper;

@SuppressWarnings("serial")
public class ContextSessionManagementPanel extends AbstractContextPropertiesPanel {

    private static final String PANEL_NAME =
            Constant.messages.getString("sessionmanagement.panel.title");

    private static final String CONFIG_NOT_NEEDED =
            Constant.messages.getString("sessionmanagement.panel.label.noConfigPanel");

    private static final Logger LOGGER = LogManager.getLogger(ContextSessionManagementPanel.class);

    private static final long serialVersionUID = 6125457981814742851L;

    private ExtensionSessionManagement extension;

    private JComboBox<SessionManagementMethodType> sessionManagementMethodsComboBox;

    private SessionManagementMethod selectedMethod;

    private SessionManagementMethodType shownMethodType;

    private AbstractSessionManagementMethodOptionsPanel shownConfigPanel;

    private JPanel configContainerPanel;

    public ContextSessionManagementPanel(ExtensionSessionManagement extension, Context context) {
        super(context.getId());
        this.extension = extension;
        initialize();
    }

    private void initialize() {
        this.setLayout(new CardLayout());
        this.setName(getContextId() + ": " + PANEL_NAME);
        this.setLayout(new GridBagLayout());
        this.setBorder(new EmptyBorder(2, 2, 2, 2));

        this.add(
                new ZapHtmlLabel(
                        Constant.messages.getString("sessionmanagement.panel.label.description")),
                LayoutHelper.getGBC(0, 0, 1, 1.0D));

        this.add(
                new JLabel(Constant.messages.getString("sessionmanagement.panel.label.typeSelect")),
                LayoutHelper.getGBC(0, 1, 1, 1.0D, new Insets(20, 0, 5, 5)));
        this.add(getSessionManagementMethodsComboBox(), LayoutHelper.getGBC(0, 2, 1, 1.0D));

        this.add(
                getConfigContainerPanel(),
                LayoutHelper.getGBC(0, 3, 1, 1.0d, new Insets(10, 0, 10, 0)));

        this.add(new JLabel(), LayoutHelper.getGBC(0, 99, 1, 1.0D, 1.0D));
    }

    private void changeMethodConfigPanel(SessionManagementMethodType newMethodType) {

        if (newMethodType == null) {
            getConfigContainerPanel().removeAll();
            getConfigContainerPanel().setVisible(false);
            this.shownMethodType = null;
            this.shownConfigPanel = null;
            return;
        }

        if (shownMethodType != null
                && newMethodType.getClass().equals(shownMethodType.getClass())) {
            return;
        }

        LOGGER.debug("Creating new panel for configuring: {}", newMethodType.getName());
        this.getConfigContainerPanel().removeAll();

        if (newMethodType.hasOptionsPanel()) {
            this.shownConfigPanel = newMethodType.buildOptionsPanel(getUISharedContext());
            getConfigContainerPanel().add(this.shownConfigPanel, BorderLayout.CENTER);
        } else {
            this.shownConfigPanel = null;
            getConfigContainerPanel()
                    .add(
                            new ZapHtmlLabel("<html><p>" + CONFIG_NOT_NEEDED + "</p></html>"),
                            BorderLayout.CENTER);
        }
        this.shownMethodType = newMethodType;

        this.getConfigContainerPanel().setVisible(true);
        this.getConfigContainerPanel().revalidate();
    }

    protected JComboBox<SessionManagementMethodType> getSessionManagementMethodsComboBox() {
        if (sessionManagementMethodsComboBox == null) {
            Vector<SessionManagementMethodType> methods =
                    new Vector<>(extension.getSessionManagementMethodTypes());
            sessionManagementMethodsComboBox = new JComboBox<>(methods);
            sessionManagementMethodsComboBox.setSelectedItem(null);

            sessionManagementMethodsComboBox.addItemListener(
                    new ItemListener() {

                        @Override
                        public void itemStateChanged(ItemEvent e) {
                            if (e.getStateChange() == ItemEvent.SELECTED) {

                                LOGGER.debug(
                                        "Selected new Session Management type: {}", e.getItem());
                                SessionManagementMethodType type =
                                        ((SessionManagementMethodType) e.getItem());

                                if (selectedMethod == null
                                        || !type.isTypeForMethod(selectedMethod)) {

                                    selectedMethod =
                                            type.createSessionManagementMethod(getContextId());
                                }

                                changeMethodConfigPanel(type);
                                if (type.hasOptionsPanel())
                                    shownConfigPanel.bindMethod(selectedMethod);
                            }
                        }
                    });
        }
        return sessionManagementMethodsComboBox;
    }

    private JPanel getConfigContainerPanel() {
        if (configContainerPanel == null) {
            configContainerPanel = new JPanel(new BorderLayout());
            configContainerPanel.setBorder(
                    javax.swing.BorderFactory.createTitledBorder(
                            null,
                            Constant.messages.getString("sessionmanagement.panel.config.title"),
                            javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                            javax.swing.border.TitledBorder.DEFAULT_POSITION,
                            FontUtils.getFont(FontUtils.Size.standard)));
        }
        return configContainerPanel;
    }

    @Override
    public String getHelpIndex() {
        return "ui.dialogs.contexts";
    }

    @Override
    public void initContextData(Session session, Context uiSharedContext) {
        selectedMethod = uiSharedContext.getSessionManagementMethod();
        LOGGER.debug(
                "Initializing configuration panel for session management method: {}  for context {}",
                selectedMethod,
                uiSharedContext.getName());

        if (selectedMethod != null) {

            if (shownMethodType != null && shownMethodType.isTypeForMethod(selectedMethod)) {
                if (shownMethodType.hasOptionsPanel()) shownConfigPanel.bindMethod(selectedMethod);
                return;
            }

            for (SessionManagementMethodType type : extension.getSessionManagementMethodTypes())
                if (type.isTypeForMethod(selectedMethod)) {

                    getSessionManagementMethodsComboBox().setSelectedItem(type);
                    break;
                }
        }
    }

    @Override
    public void validateContextData(Session session) throws IllegalStateException {
        if (selectedMethod == null)
            throw new IllegalStateException(
                    "A valid session management method has to be selected for Context "
                            + getUISharedContext().getName());
        if (shownConfigPanel != null) shownConfigPanel.validateFields();
    }

    @Override
    public void saveContextData(Session session) throws Exception {
        if (shownConfigPanel != null) shownConfigPanel.saveMethod();
        session.getContext(getContextId()).setSessionManagementMethod(selectedMethod);
    }

    @Override
    public void saveTemporaryContextData(Context uiSharedContext) {
        if (shownConfigPanel != null) shownConfigPanel.saveMethod();
        uiSharedContext.setSessionManagementMethod(selectedMethod);
    }
}
