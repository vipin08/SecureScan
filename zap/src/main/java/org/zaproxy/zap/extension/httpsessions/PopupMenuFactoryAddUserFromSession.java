package org.zaproxy.zap.extension.httpsessions;

import java.awt.Component;
import java.awt.Dialog;
import javax.swing.JOptionPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.view.SessionDialog;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.authentication.ManualAuthenticationMethodType;
import org.zaproxy.zap.authentication.ManualAuthenticationMethodType.ManualAuthenticationMethod;
import org.zaproxy.zap.extension.authentication.ExtensionAuthentication;
import org.zaproxy.zap.extension.stdmenus.PopupContextMenuItemFactory;
import org.zaproxy.zap.extension.users.ContextUsersPanel;
import org.zaproxy.zap.extension.users.DialogAddUser;
import org.zaproxy.zap.extension.users.ExtensionUserManagement;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.users.User;

@SuppressWarnings("serial")
public class PopupMenuFactoryAddUserFromSession extends PopupContextMenuItemFactory {

    private static final Logger LOGGER =
            LogManager.getLogger(PopupMenuFactoryAddUserFromSession.class);

    private static final long serialVersionUID = 2453839120088204122L;

    private ExtensionHttpSessions extension;

    private ExtensionAuthentication extensionAuth;

    private ExtensionUserManagement extensionUsers;

    public PopupMenuFactoryAddUserFromSession(ExtensionHttpSessions extension) {
        super(Constant.messages.getString("httpsessions.popup.session.addUser"));
        this.extension = extension;
    }

    @Override
    public ExtensionPopupMenuItem getContextMenu(Context context, String parentMenu) {
        return new PopupMenuAddUserFromSession(context);
    }

    private ExtensionAuthentication getExtensionAuthentication() {
        if (extensionAuth == null) {
            extensionAuth =
                    Control.getSingleton()
                            .getExtensionLoader()
                            .getExtension(ExtensionAuthentication.class);
        }
        return extensionAuth;
    }

    private ExtensionUserManagement getExtensionUserManagement() {
        if (extensionUsers == null) {
            extensionUsers =
                    Control.getSingleton()
                            .getExtensionLoader()
                            .getExtension(ExtensionUserManagement.class);
        }
        return extensionUsers;
    }

    @SuppressWarnings("serial")
    protected class PopupMenuAddUserFromSession extends ExtensionPopupMenuItem {

        private static final long serialVersionUID = 301409585294663964L;

        @Override
        public boolean isSubMenu() {
            return true;
        }

        @Override
        public String getParentMenuName() {
            return Constant.messages.getString("httpsessions.popup.session.addUser");
        }

        private Context context;
        private boolean pendingUsersClearing;
        private User newUser;

        public PopupMenuAddUserFromSession(Context context) {
            super(context.getName());
            this.context = context;
            this.addActionListener(
                    new java.awt.event.ActionListener() {

                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            performAction();
                        }
                    });
        }

        @Override
        public boolean isEnableForComponent(Component invoker) {

            if (getExtensionAuthentication() == null) {
                return false;
            }
            if (getExtensionUserManagement() == null) {
                return false;
            }

            if (invoker.getName() != null
                    && invoker.getName().equals(HttpSessionsPanel.PANEL_NAME)) {
                return true;
            }

            return false;
        }

        private boolean confirmUsersDeletion(Context uiSharedContext) {
            if (getExtensionUserManagement() != null) {
                if (getExtensionUserManagement().getSharedContextUsers(uiSharedContext).size()
                        > 0) {
                    int choice =
                            JOptionPane.showConfirmDialog(
                                    this,
                                    Constant.messages.getString(
                                            "authentication.dialog.confirmChange.label"),
                                    Constant.messages.getString(
                                            "authentication.dialog.confirmChange.title"),
                                    JOptionPane.OK_CANCEL_OPTION);
                    if (choice == JOptionPane.CANCEL_OPTION) {
                        return false;
                    }
                }
            }
            return true;
        }

        private class DialogAddUserBasedOnSession extends DialogAddUser {

            private static final long serialVersionUID = 2269873123657767822L;

            private HttpSession session;

            public DialogAddUserBasedOnSession(
                    Dialog owner, ExtensionUserManagement extension, HttpSession session) {
                super(owner, extension);
                this.session = session;
            }

            @Override
            protected void init() {
                if (this.workingContext == null)
                    throw new IllegalStateException(
                            "A working Context should be set before setting the 'Add Dialog' visible.");

                configuredCredentials =
                        ManualAuthenticationMethodType.createAuthenticationCredentials(session);

                getNameTextField().setText(session.getName());
                getEnabledCheckBox().setSelected(true);
                initializeCredentialsConfigPanel();
            }
        }

        private User showAddUserDialogue(Context uiSharedContext, HttpSession session) {
            DialogAddUserBasedOnSession addDialog = null;

            if (addDialog == null) {
                addDialog =
                        new DialogAddUserBasedOnSession(
                                View.getSingleton().getOptionsDialog(null),
                                getExtensionUserManagement(),
                                session);
                addDialog.pack();
            }
            addDialog.setWorkingContext(uiSharedContext);
            addDialog.setVisible(true);

            User user = addDialog.getUser();
            addDialog.clear();
            addDialog.dispose();

            return user;
        }

        public void performAction() {

            SessionDialog sessionDialog = View.getSingleton().getSessionDialog();
            sessionDialog.recreateUISharedContexts(Model.getSingleton().getSession());
            final Context uiSharedContext = sessionDialog.getUISharedContext(this.context.getId());

            HttpSessionsPanel panel = extension.getHttpSessionsPanel();
            HttpSession session = panel.getSelectedSession();
            LOGGER.info(
                    "Creating user from HttpSession {} for Context {}",
                    session.getName(),
                    uiSharedContext.getName());

            pendingUsersClearing = false;

            if (!(uiSharedContext.getAuthenticationMethod()
                    instanceof ManualAuthenticationMethod)) {
                LOGGER.info(
                        "Creating new Manual Authentication instance for Context {}",
                        uiSharedContext.getName());
                ManualAuthenticationMethod method =
                        new ManualAuthenticationMethodType()
                                .createAuthenticationMethod(context.getId());

                if (!confirmUsersDeletion(uiSharedContext)) {
                    LOGGER.debug("Cancelled change of authentication type.");
                    return;
                }

                uiSharedContext.setAuthenticationMethod(method);

                pendingUsersClearing = true;
            }

            newUser = showAddUserDialogue(uiSharedContext, session);
            if (newUser == null) {
                LOGGER.debug("Cancelled creation of user from HttpSession.");
                return;
            }
            LOGGER.info("Created user: {}", newUser);

            View.getSingleton()
                    .showSessionDialog(
                            Model.getSingleton().getSession(),
                            ContextUsersPanel.getPanelName(context.getId()),
                            false,
                            new Runnable() {

                                @Override
                                public void run() {

                                    if (getExtensionUserManagement() != null) {
                                        if (pendingUsersClearing)
                                            getExtensionUserManagement()
                                                    .removeSharedContextUsers(uiSharedContext);
                                        getExtensionUserManagement()
                                                .addSharedContextUser(uiSharedContext, newUser);
                                    }
                                }
                            });
        }
    }
}
