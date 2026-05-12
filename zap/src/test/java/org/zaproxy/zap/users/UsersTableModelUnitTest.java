package org.zaproxy.zap.users;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.arrayContaining;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.emptyArray;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

import java.util.ArrayList;
import java.util.List;
import javax.swing.event.TableModelListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.extension.users.UsersTableModel;
import org.zaproxy.zap.utils.I18N;
import org.zaproxy.zap.view.TableModelTestUtils;

@ExtendWith(MockitoExtension.class)
class UsersTableModelUnitTest extends TableModelTestUtils {

    @BeforeEach
    void setUp() throws Exception {
        I18N i18n = mock(I18N.class, withSettings().strictness(Strictness.LENIENT));
        given(i18n.getString(anyString())).willReturn("");
        given(i18n.getString(anyString(), any())).willReturn("");
        Constant.messages = i18n;
    }

    @Test
    void shouldFailToCreateInstanceWithUndefinedUsersList() {

        List<User> undefinedUsersList = null;

        assertThrows(NullPointerException.class, () -> new UsersTableModel(undefinedUsersList));
    }

    @Test
    void shouldAddTableModelListeners() {

        TableModelListener listener = createTestTableModelListener();
        UsersTableModel usersTableModel = new UsersTableModel();

        usersTableModel.addTableModelListener(listener);

        assertThat(usersTableModel.getTableModelListeners(), is(arrayContaining(listener)));
    }

    @Test
    void shouldRemoveTableModelListeners() {

        TableModelListener listener = createTestTableModelListener();
        UsersTableModel usersTableModel = new UsersTableModel();
        usersTableModel.addTableModelListener(listener);

        usersTableModel.removeTableModelListener(listener);

        assertThat(usersTableModel.getTableModelListeners(), is(emptyArray()));
    }

    @Test
    void shouldHaveJustThreeColumns() {

        UsersTableModel usersTableModel = new UsersTableModel();

        assertThat(usersTableModel.getColumnCount(), is(equalTo(3)));
        assertThat(usersTableModel.getColumnName(0), is(notNullValue()));
        assertThat(usersTableModel.getColumnName(1), is(notNullValue()));
        assertThat(usersTableModel.getColumnName(2), is(notNullValue()));
    }

    @Test
    void shouldBeEditableJustTheFirstColumnEvenIfHasNoUsers() {

        UsersTableModel usersTableModel = new UsersTableModel();

        assertThat(usersTableModel.isCellEditable(0, 0), is(equalTo(true)));
        assertThat(usersTableModel.isCellEditable(0, 1), is(equalTo(false)));
    }

    @Test
    void shouldNotHaveUsersByDefault() {

        UsersTableModel usersTableModel = new UsersTableModel();

        assertThat(usersTableModel.getRowCount(), is(equalTo(0)));
        assertThat(usersTableModel.getUsers(), is(empty()));
        assertThat(usersTableModel.getElements(), is(empty()));
    }

    @Test
    void shouldFailToGetValueOfNonExistingRow() {

        UsersTableModel usersTableModel = new UsersTableModel();

        assertThrows(IndexOutOfBoundsException.class, () -> usersTableModel.getValueAt(0, 0));
    }

    @Test
    void shouldCreateInstanceWithUsersList() {

        List<User> usersList = new ArrayList<>();
        usersList.add(createUser());
        usersList.add(createUser());
        usersList.add(createUser());

        UsersTableModel usersTableModel = new UsersTableModel(usersList);

        assertThat(usersTableModel.getRowCount(), is(equalTo(usersList.size())));
        assertThat(usersTableModel.getUsers(), is(equalTo(usersList)));
        assertThat(usersTableModel.getElements(), is(equalTo(usersList)));
    }

    @Test
    void shouldReturnUserEnabledStateFromFirstColumn() {

        List<User> usersList = new ArrayList<>();
        usersList.add(createUser());
        usersList.add(createEnabledUser());

        UsersTableModel usersTableModel = new UsersTableModel(usersList);

        assertTrue(usersTableModel.getColumnClass(0) == Boolean.class);
        assertThat(usersTableModel.getValueAt(0, 0), is(equalTo((Object) false)));
        assertThat(usersTableModel.getValueAt(1, 0), is(equalTo((Object) true)));
    }

    @Test
    void shouldReturnUserIdFromSecondColumn() {

        List<User> usersList = new ArrayList<>();
        User user1 = createUser();
        int user1Id = user1.getId();
        usersList.add(user1);
        User user2 = createUser();
        int user2Id = user2.getId();
        usersList.add(user2);

        UsersTableModel usersTableModel = new UsersTableModel(usersList);

        assertTrue(usersTableModel.getColumnClass(1) == Integer.class);
        assertThat(usersTableModel.getValueAt(0, 1), is(equalTo((Object) user1Id)));
        assertThat(usersTableModel.getValueAt(1, 1), is(equalTo((Object) user2Id)));
    }

    @Test
    void shouldReturnUserNameFromThirdColumn() {

        List<User> usersList = new ArrayList<>();
        usersList.add(createUser("User 1"));
        usersList.add(createUser("User 2"));

        UsersTableModel usersTableModel = new UsersTableModel(usersList);

        assertTrue(usersTableModel.getColumnClass(2) == String.class);
        assertThat(usersTableModel.getValueAt(0, 2), is(equalTo((Object) "User 1")));
        assertThat(usersTableModel.getValueAt(1, 2), is(equalTo((Object) "User 2")));
    }

    @Test
    void shouldReturnNullValueAndColumnClassForNonExistingColumns() {

        List<User> usersList = new ArrayList<>();
        usersList.add(createUser());

        UsersTableModel usersTableModel = new UsersTableModel(usersList);

        assertThat(usersTableModel.getColumnClass(3), is(equalTo(null)));
        assertThat(usersTableModel.getValueAt(0, 3), is(equalTo(null)));
    }

    @Test
    void shouldChangeUsersEnabledState() {

        TestTableModelListener listener = createTestTableModelListener();
        List<User> usersList = new ArrayList<>();
        usersList.add(createUser());
        usersList.add(createEnabledUser());
        UsersTableModel usersTableModel = new UsersTableModel(usersList);
        usersTableModel.addTableModelListener(listener);

        usersTableModel.setValueAt(true, 0, 0);
        usersTableModel.setValueAt(false, 1, 0);

        assertThat(usersTableModel.getValueAt(0, 0), is(equalTo((Object) true)));
        assertThat(usersTableModel.getValueAt(1, 0), is(equalTo((Object) false)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(2)));
        assertThat(listener.isCellChanged(0, 0), is(equalTo(true)));
        assertThat(listener.isCellChanged(1, 0), is(equalTo(true)));
    }

    @Test
    void shouldNotChangeUsersEnabledStateIfNonBooleanOrFirstColumn() {

        TestTableModelListener listener = createTestTableModelListener();
        List<User> usersList = new ArrayList<>();
        usersList.add(createUser());
        usersList.add(createEnabledUser());
        UsersTableModel usersTableModel = new UsersTableModel(usersList);
        usersTableModel.addTableModelListener(listener);

        usersTableModel.setValueAt(15, 0, 0);
        usersTableModel.setValueAt("Some Value", 1, 0);
        usersTableModel.setValueAt(true, 1, 1);

        assertThat(listener.getNumberOfEvents(), is(equalTo(0)));
        assertThat(usersTableModel.getValueAt(0, 0), is(equalTo((Object) false)));
        assertThat(usersTableModel.getValueAt(1, 0), is(equalTo((Object) true)));
    }

    @Test
    void shouldEnableAllUsers() {

        TestTableModelListener listener = createTestTableModelListener();
        List<User> usersList = new ArrayList<>();
        usersList.add(createUser());
        usersList.add(createEnabledUser());
        UsersTableModel usersTableModel = new UsersTableModel(usersList);
        usersTableModel.addTableModelListener(listener);

        usersTableModel.setAllEnabled(true);

        assertThat(usersTableModel.getValueAt(0, 0), is(equalTo((Object) true)));
        assertThat(usersTableModel.getValueAt(1, 0), is(equalTo((Object) true)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isCellChanged(0, 0), is(equalTo(true)));
        assertThat(listener.isCellChanged(1, 0), is(equalTo(true)));
    }

    @Test
    void shouldDisableAllUsers() {

        TestTableModelListener listener = createTestTableModelListener();
        List<User> usersList = new ArrayList<>();
        usersList.add(createUser());
        usersList.add(createEnabledUser());
        UsersTableModel usersTableModel = new UsersTableModel(usersList);
        usersTableModel.addTableModelListener(listener);

        usersTableModel.setAllEnabled(false);

        assertThat(usersTableModel.getValueAt(0, 0), is(equalTo((Object) false)));
        assertThat(usersTableModel.getValueAt(1, 0), is(equalTo((Object) false)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isCellChanged(0, 0), is(equalTo(true)));
        assertThat(listener.isCellChanged(1, 0), is(equalTo(true)));
    }

    @Test
    void shouldNotNotifyOfEnabledStateChangesIfItHasNoUsers() {

        TestTableModelListener listener = createTestTableModelListener();
        UsersTableModel usersTableModel = new UsersTableModel();
        usersTableModel.addTableModelListener(listener);

        usersTableModel.setAllEnabled(true);

        assertThat(listener.getNumberOfEvents(), is(equalTo(0)));
    }

    @Test
    void shouldFailToGetNonExistingElement() {

        UsersTableModel usersTableModel = new UsersTableModel();

        assertThrows(IndexOutOfBoundsException.class, () -> usersTableModel.getElement(1));
    }

    @Test
    void shouldAddElement() {

        TestTableModelListener listener = createTestTableModelListener();
        UsersTableModel usersTableModel = new UsersTableModel();
        usersTableModel.addTableModelListener(listener);
        User user = createUser();

        usersTableModel.addElement(user);

        assertThat(usersTableModel.getRowCount(), is(equalTo(1)));
        assertThat(usersTableModel.getElements().size(), is(equalTo(1)));
        assertThat(usersTableModel.getElements().get(0), is(equalTo(user)));
        assertThat(usersTableModel.getElement(0), is(equalTo(user)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isRowInserted(0), is(equalTo(true)));
    }

    @Test
    void shouldAddUser() {

        TestTableModelListener listener = createTestTableModelListener();
        UsersTableModel usersTableModel = new UsersTableModel();
        usersTableModel.addTableModelListener(listener);
        User user = createUser();

        usersTableModel.addUser(user);

        assertThat(usersTableModel.getRowCount(), is(equalTo(1)));
        assertThat(usersTableModel.getUsers().size(), is(equalTo(1)));
        assertThat(usersTableModel.getUsers().get(0), is(equalTo(user)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isRowInserted(0), is(equalTo(true)));
    }

    @Test
    void shouldFailToModifyNonExistingElement() {

        List<User> usersList = new ArrayList<>();
        usersList.add(createEnabledUser());
        UsersTableModel usersTableModel = new UsersTableModel(usersList);

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> usersTableModel.modifyElement(1, createUser()));
    }

    @Test
    void shouldModifyElement() {

        TestTableModelListener listener = createTestTableModelListener();
        List<User> usersList = new ArrayList<>();
        usersList.add(createEnabledUser());
        UsersTableModel usersTableModel = new UsersTableModel(usersList);
        usersTableModel.addTableModelListener(listener);
        User user2 = createUser("User 2");

        usersTableModel.modifyElement(0, user2);

        assertThat(usersTableModel.getElements().size(), is(equalTo(1)));
        assertThat(usersTableModel.getElements().get(0), is(equalTo(user2)));
        assertThat(usersTableModel.getElement(0), is(equalTo(user2)));
        assertThat(usersTableModel.getUsers().size(), is(equalTo(1)));
        assertThat(usersTableModel.getUsers().get(0), is(equalTo(user2)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isRowUpdated(0), is(equalTo(true)));
    }

    @Test
    void shouldFailToRemoveNonExistingElement() {

        UsersTableModel usersTableModel = new UsersTableModel();

        assertThrows(IndexOutOfBoundsException.class, () -> usersTableModel.removeElement(1));
    }

    @Test
    void shouldRemoveElement() {

        TestTableModelListener listener = createTestTableModelListener();
        List<User> usersList = new ArrayList<>();
        User user = createUser();
        usersList.add(user);
        usersList.add(createEnabledUser());
        UsersTableModel usersTableModel = new UsersTableModel(usersList);
        usersTableModel.addTableModelListener(listener);

        usersTableModel.removeElement(1);

        assertThat(usersTableModel.getRowCount(), is(equalTo(1)));
        assertThat(usersTableModel.getElements().size(), is(equalTo(1)));
        assertThat(usersTableModel.getElements().get(0), is(equalTo(user)));
        assertThat(usersTableModel.getElement(0), is(equalTo(user)));
        assertThat(usersTableModel.getUsers().size(), is(equalTo(1)));
        assertThat(usersTableModel.getUsers().get(0), is(equalTo(user)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isRowRemoved(1), is(equalTo(true)));
    }

    @Test
    void shouldClearElements() {

        TestTableModelListener listener = createTestTableModelListener();
        List<User> usersList = new ArrayList<>();
        usersList.add(createUser());
        usersList.add(createEnabledUser());
        UsersTableModel usersTableModel = new UsersTableModel(usersList);
        usersTableModel.addTableModelListener(listener);

        usersTableModel.clear();

        assertThat(usersTableModel.getRowCount(), is(equalTo(0)));
        assertThat(usersTableModel.getElements(), is(empty()));
        assertThat(usersTableModel.getUsers(), is(empty()));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isDataChanged(), is(equalTo(true)));
    }

    @Test
    void shouldRemoveAllUsers() {

        TestTableModelListener listener = createTestTableModelListener();
        List<User> usersList = new ArrayList<>();
        usersList.add(createUser());
        usersList.add(createEnabledUser());
        UsersTableModel usersTableModel = new UsersTableModel(usersList);
        usersTableModel.addTableModelListener(listener);

        usersTableModel.removeAllUsers();

        assertThat(usersTableModel.getRowCount(), is(equalTo(0)));
        assertThat(usersTableModel.getElements(), is(empty()));
        assertThat(usersTableModel.getUsers(), is(empty()));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isDataChanged(), is(equalTo(true)));
    }

    @Test
    void shouldSetUsers() {

        TestTableModelListener listener = createTestTableModelListener();
        UsersTableModel usersTableModel = new UsersTableModel();
        usersTableModel.addTableModelListener(listener);
        List<User> usersList = new ArrayList<>();
        User user = createUser();
        usersList.add(user);

        usersTableModel.setUsers(usersList);

        assertThat(usersTableModel.getRowCount(), is(equalTo(1)));
        assertThat(usersTableModel.getElements().size(), is(equalTo(1)));
        assertThat(usersTableModel.getElements().get(0), is(equalTo(user)));
        assertThat(usersTableModel.getElement(0), is(equalTo(user)));
        assertThat(usersTableModel.getUsers().size(), is(equalTo(1)));
        assertThat(usersTableModel.getUsers().get(0), is(equalTo(user)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isDataChanged(), is(equalTo(true)));
    }

    private static User createUser() {
        return createUser("User");
    }

    private static User createUser(String name) {
        return new User(1, name);
    }

    private static User createEnabledUser() {
        User user = createUser();
        user.setEnabled(true);
        return user;
    }
}
