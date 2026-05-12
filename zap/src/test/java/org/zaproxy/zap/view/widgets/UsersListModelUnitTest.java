package org.zaproxy.zap.view.widgets;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.arrayContaining;
import static org.hamcrest.Matchers.emptyArray;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

import java.util.ArrayList;
import java.util.List;
import javax.swing.event.ListDataListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.extension.users.UsersTableModel;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.utils.I18N;
import org.zaproxy.zap.view.ListModelTestUtils;

@ExtendWith(MockitoExtension.class)
class UsersListModelUnitTest extends ListModelTestUtils {

    @BeforeEach
    void setUp() throws Exception {
        I18N i18n = mock(I18N.class, withSettings().strictness(Strictness.LENIENT));
        given(i18n.getString(anyString())).willReturn("");
        given(i18n.getString(anyString(), any())).willReturn("");
        Constant.messages = i18n;
    }

    @Test
    void shouldFailToCreateInstanceWithUndefinedUsersTableModel() {

        UsersTableModel undefinedTableModel = null;

        assertThrows(NullPointerException.class, () -> new UsersListModel(undefinedTableModel));
    }

    @Test
    void shouldAddListDataListeners() {

        ListDataListener listener = createTestListDataListener();
        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));

        usersListModel.addListDataListener(listener);

        assertThat(usersListModel.getListDataListeners(), is(arrayContaining(listener)));
    }

    @Test
    void shouldRemoveListDataListeners() {

        TestListDataListener listener = createTestListDataListener();
        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        usersListModel.addListDataListener(listener);

        usersListModel.removeListDataListener(listener);

        assertThat(usersListModel.getListDataListeners(), is(emptyArray()));
    }

    @Test
    void shouldGetNullElementIfNoTableUsersNorCustomUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));

        User user = usersListModel.getElementAt(0);

        assertThat(user, is(nullValue()));
    }

    @Test
    void shouldFailToGetCustomUserIfIndexIsMoreThanAvailableCustomUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        usersListModel.setCustomUsers(new User[] {createUser(), createUser()});

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> usersListModel.getElementAt(2));
    }

    @Test
    void shouldGetTableUsers() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);

        User user = usersListModel.getElementAt(0);

        assertThat(user, is(equalTo(tableModel.getUsers().get(0))));
    }

    @Test
    void shouldSetCustomUsersEvenWithoutExistingTableUsers() {

        TestListDataListener listener = createTestListDataListener();
        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        usersListModel.addListDataListener(listener);
        User customUser1 = createUser();
        User customUser2 = createUser();
        User[] customUsers = new User[] {customUser1, customUser2};

        usersListModel.setCustomUsers(customUsers);

        assertThat(usersListModel.getElementAt(0), is(equalTo(customUser1)));
        assertThat(usersListModel.getElementAt(1), is(equalTo(customUser2)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemAdded(0), is(equalTo(true)));
        assertThat(listener.isListItemAdded(1), is(equalTo(true)));
        assertThat(listener.isListItemAdded(2), is(equalTo(false)));
    }

    @Test
    void shouldSetCustomUsersEvenWithExistingTableUsers() {

        TestListDataListener listener = createTestListDataListener();
        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(2));
        usersListModel.addListDataListener(listener);
        User customUser1 = createUser();
        User customUser2 = createUser();
        User[] customUsers = new User[] {customUser1, customUser2};

        usersListModel.setCustomUsers(customUsers);

        assertThat(usersListModel.getElementAt(2), is(equalTo(customUser1)));
        assertThat(usersListModel.getElementAt(3), is(equalTo(customUser2)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemAdded(1), is(equalTo(false)));
        assertThat(listener.isListItemAdded(2), is(equalTo(true)));
        assertThat(listener.isListItemAdded(3), is(equalTo(true)));
        assertThat(listener.isListItemAdded(4), is(equalTo(false)));
    }

    @Test
    void shouldReplaceCustomUsersEvenWithoutExistingTableUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        usersListModel.setCustomUsers(new User[] {createUser(), createUser(), createUser()});
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);
        User customUser1 = createUser();
        User customUser2 = createUser();
        User[] customUsers = new User[] {customUser1, customUser2};

        usersListModel.setCustomUsers(customUsers);

        assertThat(usersListModel.getElementAt(0), is(equalTo(customUser1)));
        assertThat(usersListModel.getElementAt(1), is(equalTo(customUser2)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(0), is(equalTo(true)));
        assertThat(listener.isListItemChanged(1), is(equalTo(true)));
        assertThat(listener.isListItemChanged(2), is(equalTo(true)));
    }

    @Test
    void shouldReplaceCustomUsersEvenWithExistingTableUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(2));
        usersListModel.setCustomUsers(new User[] {createUser(), createUser(), createUser()});
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);
        User customUser1 = createUser();
        User customUser2 = createUser();
        User[] customUsers = new User[] {customUser1, customUser2};

        usersListModel.setCustomUsers(customUsers);

        assertThat(usersListModel.getElementAt(2), is(equalTo(customUser1)));
        assertThat(usersListModel.getElementAt(3), is(equalTo(customUser2)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(1), is(equalTo(false)));
        assertThat(listener.isListItemChanged(2), is(equalTo(true)));
        assertThat(listener.isListItemChanged(3), is(equalTo(true)));
        assertThat(listener.isListItemChanged(4), is(equalTo(true)));
    }

    @Test
    void shouldHaveNoEffectToSetNoCustomUsersIfNoneExist() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setCustomUsers(null);

        assertThat(listener.getNumberOfEvents(), is(equalTo(0)));
    }

    @Test
    void shouldHaveNoEffectToSetNoCustomUsersIfNoneWerePreviouslySet() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        usersListModel.setCustomUsers(new User[] {});
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setCustomUsers(null);

        assertThat(listener.getNumberOfEvents(), is(equalTo(0)));
    }

    @Test
    void shouldRemoveCustomUsersEvenWithoutExistingTableUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        usersListModel.setCustomUsers(new User[] {createUser(), createUser()});
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setCustomUsers(null);

        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemRemoved(0), is(equalTo(true)));
        assertThat(listener.isListItemRemoved(1), is(equalTo(true)));
        assertThat(listener.isListItemRemoved(2), is(equalTo(false)));
    }

    @Test
    void shouldRemoveCustomUsersEvenWithExistingTableUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(2));
        usersListModel.setCustomUsers(new User[] {createUser(), createUser()});
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setCustomUsers(null);

        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemRemoved(1), is(equalTo(false)));
        assertThat(listener.isListItemRemoved(2), is(equalTo(true)));
        assertThat(listener.isListItemRemoved(3), is(equalTo(true)));
        assertThat(listener.isListItemRemoved(4), is(equalTo(false)));
    }

    @Test
    void shouldRemoveCustomUsersWithEmptyArrayEvenWithExistingTableUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(2));
        usersListModel.setCustomUsers(new User[] {createUser(), createUser()});
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setCustomUsers(new User[] {});

        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemRemoved(1), is(equalTo(false)));
        assertThat(listener.isListItemRemoved(2), is(equalTo(true)));
        assertThat(listener.isListItemRemoved(3), is(equalTo(true)));
        assertThat(listener.isListItemRemoved(4), is(equalTo(false)));
    }

    @Test
    void shouldGetSizeAsNumberOfTableUsersIfNoCustomUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(3));

        int size = usersListModel.getSize();

        assertThat(size, is(equalTo(3)));
    }

    @Test
    void shouldGetSizeAsNumberOfTableUsersAndCustomUsersSet() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(3));
        usersListModel.setCustomUsers(new User[] {createUser(), createUser()});

        int size = usersListModel.getSize();

        assertThat(size, is(equalTo(5)));
    }

    @Test
    void shouldGetSizeAsNumberOfCustomUsersIfNoTableUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        usersListModel.setCustomUsers(new User[] {createUser(), createUser()});

        int size = usersListModel.getSize();

        assertThat(size, is(equalTo(2)));
    }

    @Test
    void shouldGetInvalidIndexIfUserNotFound() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));

        int index = usersListModel.getIndexOf(createUser());

        assertThat(index, is(equalTo(-1)));
    }

    @Test
    void shouldGetIndexOfTableUsers() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);

        int index = usersListModel.getIndexOf(tableModel.getUsers().get(1));

        assertThat(index, is(equalTo(1)));
    }

    @Test
    void shouldGetIndexOfCustomUsersWithoutTableUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        User customUser = createUser();
        usersListModel.setCustomUsers(new User[] {customUser, createUser()});

        int index = usersListModel.getIndexOf(customUser);

        assertThat(index, is(equalTo(0)));
    }

    @Test
    void shouldGetIndexOfCustomUsersWithTableUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(2));
        User customUser = createUser();
        usersListModel.setCustomUsers(new User[] {customUser, createUser()});

        int index = usersListModel.getIndexOf(customUser);

        assertThat(index, is(equalTo(2)));
    }

    @Test
    void shouldNotHaveSelectedUserByDefault() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(1));

        Object user = usersListModel.getSelectedItem();

        assertThat(user, is(nullValue()));
    }

    @Test
    void shouldNotSetSelectedItemIfNotFound() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedItem(createUser());

        assertThat(usersListModel.getSelectedItem(), is(nullValue()));
        assertThat(listener.getNumberOfEvents(), is(equalTo(0)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(false)));
    }

    @Test
    void shouldNotSetSelectedItemIfNotAUser() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedItem(new Object());

        assertThat(usersListModel.getSelectedItem(), is(nullValue()));
        assertThat(listener.getNumberOfEvents(), is(equalTo(0)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(false)));
    }

    @Test
    void shouldSetSelectedItemUser() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedItem(tableModel.getUsers().get(1));

        assertThat(
                usersListModel.getSelectedItem(),
                is(equalTo((Object) tableModel.getUsers().get(1))));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldHaveNoEffectReselectSameUser() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        usersListModel.setSelectedItem(tableModel.getUsers().get(1));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedItem(tableModel.getUsers().get(1));

        assertThat(
                usersListModel.getSelectedItem(),
                is(equalTo((Object) tableModel.getUsers().get(1))));
        assertThat(listener.getNumberOfEvents(), is(equalTo(0)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(false)));
    }

    @Test
    void shouldSetSelectedItemUserEvenIfOneWasPreviouslySelected() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        usersListModel.setSelectedItem(tableModel.getUsers().get(1));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedItem(tableModel.getUsers().get(0));

        assertThat(
                usersListModel.getSelectedItem(),
                is(equalTo((Object) tableModel.getUsers().get(0))));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldRemoveSelectionWithSelectedItem() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        usersListModel.setSelectedItem(tableModel.getUsers().get(1));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedItem(null);

        assertThat(usersListModel.getSelectedItem(), is(nullValue()));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldHaveNoEffectRemoveSelectionIfNoSelectedUser() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedItem(null);

        assertThat(usersListModel.getSelectedItem(), is(nullValue()));
        assertThat(listener.getNumberOfEvents(), is(equalTo(0)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(false)));
    }

    @Test
    void shouldRemoveSelectionIfNoUsersAndSetSelectedInternalUserIsNotFound() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedInternalItem(createUser());

        assertThat(usersListModel.getSelectedItem(), is(nullValue()));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldFallbackToFirstExistingUserIfSetSelectedInternalUserIsNotFound() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedInternalItem(createUser());

        assertThat(
                usersListModel.getSelectedItem(),
                is(equalTo((Object) tableModel.getUsers().get(0))));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldSetSelectedInternalTableUsers() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedInternalItem(copyUser(tableModel.getUsers().get(1)));

        assertThat(
                usersListModel.getSelectedItem(),
                is(equalTo((Object) tableModel.getUsers().get(1))));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldSetSelectedInternalCustomUsersWithoutTableUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(0));
        User customUser = createUser();
        usersListModel.setCustomUsers(new User[] {customUser, createUser()});
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedInternalItem(copyUser(customUser));

        assertThat(usersListModel.getSelectedItem(), is(equalTo((Object) customUser)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldSetSelectedInternalCustomUsersWithTableUsers() {

        UsersListModel usersListModel = new UsersListModel(createUsersTableModel(2));
        User customUser = createUser();
        usersListModel.setCustomUsers(new User[] {customUser, createUser()});
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        usersListModel.setSelectedInternalItem(copyUser(customUser));

        assertThat(usersListModel.getSelectedItem(), is(equalTo((Object) customUser)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldReflectAddedTableUserAndSelectFirstTableUserIfNoneSelected() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);
        User user = createUser();

        tableModel.addElement(user);

        assertThat(usersListModel.getSize(), is(equalTo(3)));
        assertThat(usersListModel.getElementAt(2), is(equalTo((Object) user)));
        assertThat(
                usersListModel.getSelectedItem(),
                is(equalTo((Object) tableModel.getUsers().get(0))));
        assertThat(listener.getNumberOfEvents(), is(equalTo(2)));
        assertThat(listener.isListItemAdded(2), is(equalTo(true)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldReflectAddedTableUserAndNotSelectFirstTableUserIfOneAlreadySelected() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        usersListModel.setSelectedItem(tableModel.getUsers().get(0));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);
        User user = createUser();

        tableModel.addElement(user);

        assertThat(usersListModel.getSize(), is(equalTo(3)));
        assertThat(usersListModel.getElementAt(2), is(equalTo((Object) user)));
        assertThat(
                usersListModel.getSelectedItem(),
                is(equalTo((Object) tableModel.getUsers().get(0))));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemAdded(2), is(equalTo(true)));
    }

    @Test
    void shouldReflectChangesToTableUsersAndSelectFirstTableUserIfNoneSelected() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);
        User user = createUser();

        tableModel.modifyElement(1, user);

        assertThat(usersListModel.getElementAt(1), is(equalTo((Object) user)));
        assertThat(
                usersListModel.getSelectedItem(),
                is(equalTo((Object) tableModel.getUsers().get(0))));
        assertThat(listener.getNumberOfEvents(), is(equalTo(2)));
        assertThat(listener.isListItemChanged(1), is(equalTo(true)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldReflectChangesToTableUsersAndNotSelectFirstTableUserIfOneAlreadySelected() {

        UsersTableModel tableModel = createUsersTableModel(3);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        usersListModel.setSelectedItem(tableModel.getUsers().get(2));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);
        User user = createUser();

        tableModel.modifyElement(1, user);

        assertThat(usersListModel.getElementAt(1), is(equalTo((Object) user)));
        assertThat(
                usersListModel.getSelectedItem(),
                is(equalTo((Object) tableModel.getUsers().get(2))));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(1), is(equalTo(true)));
    }

    @Test
    void shouldReflectChangesToSelectedTableUser() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        usersListModel.setSelectedItem(tableModel.getUsers().get(1));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);
        User user = copyUser(tableModel.getUsers().get(1));

        tableModel.modifyElement(1, user);

        assertThat(usersListModel.getElementAt(1), is(equalTo((Object) user)));
        assertThat(usersListModel.getSelectedItem(), is(equalTo((Object) user)));
        assertThat(usersListModel.getSelectedItem(), is(sameInstance((Object) user)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(2)));
        assertThat(listener.isListItemChanged(1), is(equalTo(true)));
    }

    @Test
    void shouldReflectClearedTableUsersAndRemoveSelectionOfClearedUser() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        usersListModel.setSelectedItem(tableModel.getUsers().get(1));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        tableModel.clear();

        assertThat(usersListModel.getSize(), is(equalTo(0)));
        assertThat(usersListModel.getSelectedItem(), is(nullValue()));
        assertThat(listener.getNumberOfEvents(), is(equalTo(2)));
        assertThat(listener.isListItemChanged(0), is(equalTo(true)));
        assertThat(listener.isListItemChanged(1), is(equalTo(true)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldReflectClearedTableUsersAndSelectFirstCustomUser() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        usersListModel.setSelectedItem(tableModel.getUsers().get(1));
        User customUser = createUser();
        usersListModel.setCustomUsers(new User[] {customUser, createUser()});
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        tableModel.clear();

        assertThat(usersListModel.getSize(), is(equalTo(2)));
        assertThat(usersListModel.getSelectedItem(), is(equalTo((Object) customUser)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(2)));
        assertThat(listener.isListItemChanged(0), is(equalTo(true)));
        assertThat(listener.isListItemChanged(1), is(equalTo(true)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldReflectClearedTableUsersAndNotChangeSelectionIfNoUserSelectedNorAvailable() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        tableModel.clear();

        assertThat(usersListModel.getSize(), is(equalTo(0)));
        assertThat(usersListModel.getSelectedItem(), is(nullValue()));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemChanged(0), is(equalTo(true)));
        assertThat(listener.isListItemChanged(1), is(equalTo(true)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(false)));
    }

    @Test
    void shouldReflectRemovedTableUserAndRemoveSelectionOfClearedUserToAvailableUser() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        usersListModel.setSelectedItem(tableModel.getUsers().get(1));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        tableModel.removeElement(1);

        assertThat(usersListModel.getSize(), is(equalTo(1)));
        assertThat(
                usersListModel.getSelectedItem(),
                is(equalTo((Object) tableModel.getUsers().get(0))));
        assertThat(listener.getNumberOfEvents(), is(equalTo(2)));
        assertThat(listener.isListItemRemoved(1), is(equalTo(true)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldReflectRemovedTableUserAndSelectFirstCustomUser() {

        UsersTableModel tableModel = createUsersTableModel(1);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        usersListModel.setSelectedItem(tableModel.getUsers().get(0));
        User customUser = createUser();
        usersListModel.setCustomUsers(new User[] {customUser, createUser()});
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        tableModel.removeElement(0);

        assertThat(usersListModel.getSize(), is(equalTo(2)));
        assertThat(usersListModel.getSelectedItem(), is(equalTo((Object) customUser)));
        assertThat(listener.getNumberOfEvents(), is(equalTo(2)));
        assertThat(listener.isListItemRemoved(0), is(equalTo(true)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(true)));
    }

    @Test
    void shouldReflectRemovedTableUserAndNotChangeSelectionIfNotTheSelectedUser() {

        UsersTableModel tableModel = createUsersTableModel(2);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        usersListModel.setSelectedItem(tableModel.getUsers().get(1));
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        tableModel.removeElement(0);

        assertThat(usersListModel.getSize(), is(equalTo(1)));
        assertThat(
                usersListModel.getSelectedItem(),
                is(equalTo((Object) tableModel.getUsers().get(0))));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemRemoved(0), is(equalTo(true)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(false)));
    }

    @Test
    void shouldReflectRemovedTableUserAndNotChangeSelectionIfNoUserSelectedNorAvailable() {

        UsersTableModel tableModel = createUsersTableModel(1);
        UsersListModel usersListModel = new UsersListModel(tableModel);
        TestListDataListener listener = createTestListDataListener();
        usersListModel.addListDataListener(listener);

        tableModel.removeElement(0);

        assertThat(usersListModel.getSize(), is(equalTo(0)));
        assertThat(usersListModel.getSelectedItem(), is(nullValue()));
        assertThat(listener.getNumberOfEvents(), is(equalTo(1)));
        assertThat(listener.isListItemRemoved(0), is(equalTo(true)));
        assertThat(listener.isListItemChanged(-1), is(equalTo(false)));
    }

    private static UsersTableModel createUsersTableModel(int numberOfUsers) {
        List<User> users = new ArrayList<>();
        for (int i = 0; i < numberOfUsers; i++) {
            users.add(createUser("User " + i));
        }
        return new UsersTableModel(users);
    }

    private static User copyUser(User user) {
        return new User(user.getContextId(), user.getName(), user.getId());
    }

    private static User createUser() {
        return createUser("User");
    }

    private static User createUser(String name) {
        return new User(1, name);
    }
}
