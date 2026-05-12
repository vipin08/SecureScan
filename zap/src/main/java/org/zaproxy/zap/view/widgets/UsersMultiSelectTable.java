package org.zaproxy.zap.view.widgets;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import org.parosproxy.paros.control.Control;
import org.zaproxy.zap.extension.users.ExtensionUserManagement;
import org.zaproxy.zap.users.User;

@SuppressWarnings("serial")
public class UsersMultiSelectTable extends JTable {

    private static final long serialVersionUID = 7473652413044348214L;
    private static ExtensionUserManagement usersExtension;
    private UsersSelectTableModel tableModel;

    public UsersMultiSelectTable(int contextId) {
        super();

        loadUsersManagementExtension();

        this.setTableHeader(null);
        reloadUsers(contextId);

        this.getColumnModel().getColumn(0).setMaxWidth(40);
    }

    private static void loadUsersManagementExtension() {
        if (usersExtension == null) {
            usersExtension =
                    Control.getSingleton()
                            .getExtensionLoader()
                            .getExtension(ExtensionUserManagement.class);
            if (usersExtension == null)
                throw new IllegalStateException(
                        "Trying to create MultiUserSelectBox without the ExtensionUsersManagement"
                                + " being enabled.");
        }
    }

    public void reloadUsers(int contextId) {
        List<User> users =
                new ArrayList<>(usersExtension.getContextUserAuthManager(contextId).getUsers());
        tableModel = new UsersSelectTableModel(users);
        this.setModel(tableModel);
    }

    public List<User> getSelectedUsers() {
        return tableModel.generateSelectedUsers();
    }

    public int getSelectedUsersCount() {
        return tableModel.getSelectedUsersCount();
    }

    public void addCustomUser(User user) {
        tableModel.addUser(user);
    }

    private static class UsersSelectTableModel extends AbstractTableModel {

        private static final long serialVersionUID = -2187948264137599317L;
        private Set<Integer> selectedUsersIds;
        private List<User> users;

        public UsersSelectTableModel(List<User> users) {
            super();
            this.users = users;
            this.selectedUsersIds = new HashSet<>(this.users.size());
        }

        public List<User> generateSelectedUsers() {
            List<User> selectedUsers = new ArrayList<>(selectedUsersIds.size());
            for (User u : users) if (selectedUsersIds.contains(u.getId())) selectedUsers.add(u);
            return selectedUsers;
        }

        public int getSelectedUsersCount() {
            return selectedUsersIds.size();
        }

        public void addUser(User u) {
            this.users.add(u);
            fireTableRowsInserted(this.users.size() - 1, this.users.size() - 1);
        }

        @Override
        public int getRowCount() {
            return users.size();
        }

        @Override
        public int getColumnCount() {
            return 2;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            switch (columnIndex) {
                case 0:
                    return selectedUsersIds.contains(users.get(rowIndex).getId());
                case 1:
                    return users.get(rowIndex).getName();
                default:
                    return null;
            }
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0:
                    return Boolean.class;
                case 1:
                    return String.class;
                default:
                    return super.getColumnClass(columnIndex);
            }
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {

            return (columnIndex == 0);
        }

        @Override
        public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
            if (columnIndex == 0) {
                if (aValue instanceof Boolean) {
                    if ((Boolean) aValue) selectedUsersIds.add(users.get(rowIndex).getId());
                    else selectedUsersIds.remove(users.get(rowIndex).getId());
                    fireTableCellUpdated(rowIndex, columnIndex);
                }
            }
        }
    }
}
