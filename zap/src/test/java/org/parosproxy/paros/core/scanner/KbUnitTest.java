package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.Vector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class KbUnitTest {

    private static final String TEST_KEY = "key";
    private static final String ANOTHER_KEY = "otherKey";
    private static final Object TEST_OBJECT_1 = new Object();
    private static final Object TEST_OBJECT_2 = new Object();
    private static final Boolean TEST_BOOLEAN = Boolean.TRUE;
    private static final String TEST_STRING = "Test";

    Kb knowledgeBase;

    @BeforeEach
    void setUp() throws Exception {
        knowledgeBase = new Kb();
    }

    @Test
    void shouldStoreValueForGivenKey() {

        knowledgeBase.add(TEST_KEY, TEST_OBJECT_1);

        assertThat(knowledgeBase.get(TEST_KEY), is(equalTo(TEST_OBJECT_1)));
    }

    @Test
    @Disabled
    void shouldStoreValueForGivenUriAndKey() {
        fail("Not yet implemented");
    }

    @Test
    void shouldRetrieveStoredObjectsForGivenKey() {

        knowledgeBase.add(TEST_KEY, TEST_OBJECT_1);
        knowledgeBase.add(TEST_KEY, TEST_OBJECT_2);

        Vector<Object> result = knowledgeBase.getList(TEST_KEY);
        assertThat(result, hasSize(2));
        assertThat(result, contains(TEST_OBJECT_1, TEST_OBJECT_2));
    }

    @Test
    @Disabled
    void shouldRetrieveStoredObjectsForGivenUriAndKey() {
        fail("Not yet implemented");
    }

    @Test
    void shouldRetrieveStoredBooleanForGivenKey() {

        knowledgeBase.add(TEST_KEY, TEST_BOOLEAN);

        assertThat(knowledgeBase.getBoolean(TEST_KEY), is(equalTo(TEST_BOOLEAN)));
    }

    @Test
    @Disabled
    void shouldRetrieveStoredBooleanForGivenUriAndKey() {
        fail("Not yet implemented");
    }

    @Test
    void shouldRetrieveStoredStringForGivenKey() {

        knowledgeBase.add(TEST_KEY, TEST_STRING);

        assertThat(knowledgeBase.getString(TEST_KEY), is(equalTo(TEST_STRING)));
    }

    @Test
    @Disabled
    void shouldRetrieveStoredStringForGivenUriAndKey() {
        fail("Not yet implemented");
    }

    @Test
    void shouldReturnNullWhenGivenKeyHasNoStoredValue() {

        knowledgeBase.add(TEST_KEY, TEST_OBJECT_1);

        assertThat(knowledgeBase.get(ANOTHER_KEY), is(nullValue()));
    }

    @Test
    void shouldReturnFalseWhenRetrievingNonBooleanValueAsBoolean() {

        knowledgeBase.add(TEST_KEY, TEST_OBJECT_1);

        assertThat(knowledgeBase.getBoolean(TEST_KEY), is(false));
    }

    @Test
    void shouldReturnNullWhenRetrievingNonStringValueAsString() {

        knowledgeBase.add(TEST_KEY, TEST_OBJECT_1);

        assertThat(knowledgeBase.getString(TEST_KEY), is(nullValue()));
    }
}
