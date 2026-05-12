package org.zaproxy.zap.extension.users;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.users.Role;
import org.zaproxy.zap.users.User;

public class ContextUserAuthManager {

    private int contextId;

    private List<User> users;

    public ContextUserAuthManager(int contextId) {
        this.contextId = contextId;
        this.users = new ArrayList<>();
    }

    public UsersTableModel getUsersModel() {
        return new UsersTableModel(this.users);
    }

    public int getContextId() {
        return contextId;
    }

    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }

    public void setUsers(List<User> users) {
        users.forEach(u -> validateNonNull(u));
        this.users = new ArrayList<>(users);
    }

    public void addUser(User user) {
        validateNonNull(user);
        users.add(user);
    }

    private static void validateNonNull(User user) {
        if (user == null) {
            throw new IllegalArgumentException("The parameter user must not be null.");
        }
    }

    public void removeUser(User user) {
        validateNonNull(user);
        users.remove(user);
    }

    public User getUserById(int id) {
        for (User u : users) if (u.getId() == id) return u;
        return null;
    }

    public boolean removeUserById(int id) {
        Iterator<User> it = users.iterator();
        while (it.hasNext())
            if (it.next().getId() == id) {
                it.remove();
                return true;
            }
        return false;
    }

    public void removeAllUsers() {
        this.users.clear();
    }
}
