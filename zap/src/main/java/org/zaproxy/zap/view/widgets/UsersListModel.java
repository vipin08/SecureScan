package org.zaproxy.zap.view.widgets;

import javax.swing.AbstractListModel;
import javax.swing.ComboBoxModel;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import org.apache.commons.lang3.ArrayUtils;
import org.zaproxy.zap.extension.users.UsersTableModel;
import org.zaproxy.zap.users.User;

@SuppressWarnings("serial")
class UsersListModel extends AbstractListModel<User> implements ComboBoxModel<User> {

    private static final long serialVersionUID = 5648260449088479312L;
    private final TableModelListenerImpl tableModelListenerImpl;
    private User selectedItem;
    private UsersTableModel tableModel;
    private User[] customUsers;

    UsersListModel(UsersTableModel tableModel) {
        super();
        this.tableModel = tableModel;
        this.tableModelListenerImpl = new TableModelListenerImpl();
        this.tableModel.addTableModelListener(tableModelListenerImpl);
    }

    public void unload() {
        this.tableModel.removeTableModelListener(tableModelListenerImpl);
    }

    @Override
    public User getElementAt(int index) {
        if (index < tableModel.getRowCount()) return tableModel.getElement(index);
        else if (customUsers != null) return customUsers[index - tableModel.getRowCount()];
        return null;
    }

    @Override
    public int getSize() {
        return tableModel.getUsers().size() + (customUsers == null ? 0 : customUsers.length);
    }

    @Override
    public Object getSelectedItem() {
        return selectedItem;
    }

    @Override
    public void setSelectedItem(Object anItem) {
        if (anItem == null) {
            if (selectedItem == null) {

                return;
            }

            setSelectedItemImpl(null);
            return;
        }

        if (!(anItem instanceof User)) return;

        if (selectedItem != null && selectedItem.equals(anItem)) return;

        if (getIndexOf(anItem) == -1) return;

        setSelectedItemImpl((User) anItem);
    }

    private void setSelectedItemImpl(User user) {
        selectedItem = user;
        fireContentsChanged(this, -1, -1);
    }

    public void setSelectedInternalItem(User user) {
        User internalUser = null;
        int index = getIndexOf(user);
        if (index != -1) {
            internalUser = getElementAt(index);
        } else if (getSize() > 0) {
            internalUser = getElementAt(0);
        }

        setSelectedItemImpl(internalUser);
    }

    public int getIndexOf(Object object) {
        int index = tableModel.getUsers().indexOf(object);
        if (index < 0 && customUsers != null)
            return tableModel.getUsers().size() + ArrayUtils.indexOf(customUsers, object);
        return index;
    }

    public void setCustomUsers(User[] users) {
        User[] oldCustomUsers = customUsers;
        int tableUsersSize = tableModel.getUsers().size();
        customUsers = users;
        if (oldCustomUsers == null || oldCustomUsers.length == 0) {
            if (users != null && users.length != 0) {
                fireIntervalAdded(this, tableUsersSize, tableUsersSize + customUsers.length - 1);
            }
        } else {
            if (users == null || users.length == 0) {
                fireIntervalRemoved(
                        this, tableUsersSize, tableUsersSize + oldCustomUsers.length - 1);
            } else {
                fireContentsChanged(
                        this,
                        tableUsersSize,
                        tableUsersSize + Math.max(customUsers.length, oldCustomUsers.length) - 1);
            }
        }
    }

    private class TableModelListenerImpl implements TableModelListener {

        @Override
        public void tableChanged(TableModelEvent e) {
            switch (e.getType()) {
                case TableModelEvent.INSERT:
                    if (selectedItem == null) {
                        selectFirstUser();
                    }
                    fireIntervalAdded(this, e.getFirstRow(), e.getLastRow());
                    break;
                case TableModelEvent.UPDATE:
                    if (selectedItem != null) {
                        int idx = getIndexOf(selectedItem);
                        if (idx == -1) {
                            selectionFallback();
                        } else {
                            User user = getElementAt(idx);
                            if (user != selectedItem) {

                                setSelectedItemImpl(user);
                            }
                        }
                    } else {
                        selectionFallback();
                    }

                    fireContentsChanged(this, e.getFirstRow(), e.getLastRow());
                    break;
                case TableModelEvent.DELETE:
                    if (selectedItem != null && getIndexOf(selectedItem) == -1) {
                        selectionFallback();
                    }
                    fireIntervalRemoved(this, e.getFirstRow(), e.getLastRow());
                    break;
                default:

            }
        }

        private void selectFirstUser() {
            setSelectedItemImpl(getElementAt(0));
        }

        private void selectionFallback() {
            if (getSize() != 0) {
                selectFirstUser();
            } else if (selectedItem != null) {
                setSelectedItemImpl(null);
            }
        }
    }
}
