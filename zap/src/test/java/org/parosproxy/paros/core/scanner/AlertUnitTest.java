package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.parosproxy.paros.core.scanner.Alert.Builder;
import org.parosproxy.paros.db.RecordAlert;
import org.parosproxy.paros.model.HistoryReference;

class AlertUnitTest {

    @Test
    void shouldHaveNoHistoryIdByDefault() {

        Alert alert = new Alert(1);

        assertThat(alert.getHistoryId(), is(equalTo(0)));
    }

    @Test
    void shouldHaveHistoryIdFromRecordAlert() {

        RecordAlert recordAlert = mock(RecordAlert.class);
        int historyId = 42;
        given(recordAlert.getHistoryId()).willReturn(historyId);

        Alert alert = new Alert(recordAlert);

        assertThat(alert.getHistoryId(), is(equalTo(historyId)));
    }

    @Test
    void shouldHaveHistoryIdFromRecordAlertAndHistoryReference() {

        RecordAlert recordAlert = mock(RecordAlert.class);
        HistoryReference historyReference = mock(HistoryReference.class);
        int historyId = 42;
        given(recordAlert.getHistoryId()).willReturn(historyId);

        Alert alert = new Alert(recordAlert, historyReference);

        assertThat(alert.getHistoryId(), is(equalTo(historyId)));
    }

    @Test
    void shouldHaveNoSourceHistoryIdByDefault() {

        Alert alert = new Alert(1);

        assertThat(alert.getSourceHistoryId(), is(equalTo(0)));
    }

    @Test
    void shouldHaveSourceHistoryIdFromRecordAlert() {

        RecordAlert recordAlert = mock(RecordAlert.class);
        int sourceHistoryId = 42;
        given(recordAlert.getSourceHistoryId()).willReturn(sourceHistoryId);

        Alert alert = new Alert(recordAlert);

        assertThat(alert.getSourceHistoryId(), is(equalTo(sourceHistoryId)));
    }

    @Test
    void shouldDefaultAlertRefToPluginId() {

        Alert alert = new Alert(1);

        assertThat(alert.getAlertRef(), is(equalTo(Integer.toString(alert.getPluginId()))));
    }

    @Test
    void shouldSetValidAlertRef() {

        Alert alert = new Alert(1);
        String alertRef = "1-1";

        alert.setAlertRef(alertRef);

        assertThat(alert.getAlertRef(), is(equalTo(alertRef)));
    }

    @Test
    void shouldHaveEmptyAlertRefForManualAlerts() {

        Alert alert = new Alert(-1);

        assertThat(alert.getAlertRef(), is(equalTo("")));
    }

    @Test
    void shouldThrowExceptionOnInvalidAlertRef() {

        Alert alert = new Alert(1);

        assertThrows(IllegalArgumentException.class, () -> alert.setAlertRef("2"));
    }

    @Test
    void shouldThrowExceptionOnTooLongAlertRef() {

        Alert alert = new Alert(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> alert.setAlertRef(new String(new char[256]).replace("\0", "1")));
    }

    @Test
    void shouldNotEqualIfAlertRefDifferent() {

        Alert alertA = new Alert(1);
        Alert alertB = new Alert(1);

        alertA.setAlertId(0);
        alertB.setAlertId(1);
        alertA.setAlertRef("1-1");
        alertB.setAlertRef("1-2");
        boolean equals = alertA.equals(alertB);

        assertThat(equals, is(equalTo(false)));
    }

    @Test
    void shouldNotEqualIfAlertUriDifferentCapitalization() {

        Alert alertA = new Alert(1);
        Alert alertB = new Alert(1);

        alertA.setAlertId(0);
        alertB.setAlertId(1);
        alertA.setUri("https:
        alertB.setUri("https:
        boolean equals = alertA.equals(alertB);

        assertThat(equals, is(equalTo(false)));
    }

    @Test
    void shouldNotEqualIfAlertNodeNameDifferentCapitalization() {

        Alert alertA = new Alert(1);
        Alert alertB = new Alert(1);

        alertA.setAlertId(0);
        alertB.setAlertId(1);
        alertA.setNodeName("https:
        alertB.setNodeName("https:
        boolean equals = alertA.equals(alertB);

        assertThat(equals, is(equalTo(false)));
    }

    @Test
    void shouldNotCompareIfAlertRefDifferent() {

        Alert alertA = new Alert(1);
        Alert alertB = new Alert(1);

        alertA.setAlertId(0);
        alertB.setAlertId(1);
        alertA.setAlertRef("1-1");
        alertB.setAlertRef("1-2");
        int cmp = alertA.compareTo(alertB);

        assertThat(cmp, is(equalTo(-1)));
    }

    @Test
    void shouldCompareDissimilarIfAlertNodeNameDifferentByCapitalization() {

        Alert alertA = new Alert(1);
        Alert alertB = new Alert(1);

        alertA.setAlertId(0);
        alertB.setAlertId(1);
        alertA.setNodeName("https:
        alertB.setNodeName("https:
        int cmp = alertA.compareTo(alertB);

        assertThat(cmp, is(lessThan(0)));
    }

    @Test
    void shouldCompareDissimilarIfAlertUriDifferentByCapitalization() {

        Alert alertA = new Alert(1);
        Alert alertB = new Alert(1);

        alertA.setAlertId(0);
        alertB.setAlertId(1);
        alertA.setUri("https:
        alertB.setUri("https:
        int cmp = alertA.compareTo(alertB);

        assertThat(cmp, is(lessThan(0)));
    }

    @Test
    void shouldBuildAlertWithOneTag() {

        Builder builder = new Alert.Builder();

        builder.addTag("Test");
        Alert alert = builder.build();
        int tagCount = alert.getTags().size();

        assertThat(tagCount, is(equalTo(1)));
    }

    @Test
    void shouldBuildAlertWithTwoTagsWhenOneSetAndOneAdded() {

        Builder builder = new Alert.Builder();

        Map<String, String> tags = new HashMap<>();
        tags.put("Test1", "Test");
        builder.setTags(tags);
        builder.addTag("Test2");
        Alert alert = builder.build();
        int tagCount = alert.getTags().size();

        assertThat(tagCount, is(equalTo(2)));
    }

    @Test
    void shouldBuildAlertWithOneTagWhenOneSetAndOneAddedOneRemoved() {

        Builder builder = new Alert.Builder();

        Map<String, String> tags = new HashMap<>();
        tags.put("Test1", "Test");
        builder.setTags(tags);
        builder.addTag("Test2");
        builder.removeTag("Test1");
        Alert alert = builder.build();
        int tagCount = alert.getTags().size();

        assertThat(tagCount, is(equalTo(1)));
        assertThat(alert.getTags().get("Test2"), is(equalTo("")));
    }

    @Test
    void shouldBuildAlertWithNoTagsWhenOneRemoved() {

        Builder builder = new Alert.Builder();

        builder.removeTag("Test");
        Alert alert = builder.build();
        int tagCount = alert.getTags().size();

        assertThat(tagCount, is(equalTo(0)));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void shouldNotAddCweTagIfNotValidValue(int cweId) {

        Builder builder = new Alert.Builder();
        builder.setCweId(cweId);
        Alert alert = builder.build();

        int tagCount = alert.getTags().size();

        assertThat(tagCount, is(equalTo(0)));
    }

    @Test
    void shouldAddCweTagWhenPlausibleValue() {

        int cwe = 618;
        String cweUrl = "https:
        String cweKey = "CWE-" + cwe;
        Builder builder = new Alert.Builder();

        builder.setCweId(cwe);
        Alert alert = builder.build();
        int tagCount = alert.getTags().size();

        Map<String, String> tags = alert.getTags();
        assertThat(tagCount, is(equalTo(1)));
        assertThat(tags.containsKey(cweKey), is(equalTo(true)));
        assertThat(tags.get(cweKey), is(equalTo(cweUrl)));
    }

    @Test
    void shouldAddOneCweTagEvenIfCweIdSetTwice() {

        int cwe = 618;
        int cwe2 = 619;
        String cweUrl = "https:
        String cweKey = "CWE-" + cwe2;
        Builder builder = new Alert.Builder();

        builder.setCweId(cwe);
        builder.setCweId(cwe2); 
        Alert alert = builder.build();
        int tagCount = alert.getTags().size();

        Map<String, String> tags = alert.getTags();
        assertThat(tagCount, is(equalTo(1)));
        assertThat(tags.containsKey(cweKey), is(equalTo(true)));
        assertThat(tags.get(cweKey), is(equalTo(cweUrl)));
    }

    @Test
    void shouldAddLastCweTagEvenIfCweIdSetTwiceAndBuildTwice() {

        int cwe = 618;
        int cwe2 = 619;
        String cwe2Url = "https:
        String cwe2Key = "CWE-" + cwe2;
        Builder builder = new Alert.Builder();

        builder.setCweId(cwe);
        Alert alert = builder.build();
        builder.setCweId(cwe2); 
        alert = builder.build();
        int tagCount = alert.getTags().size();

        Map<String, String> tags = alert.getTags();
        assertThat(tagCount, is(equalTo(1)));
        assertThat(tags.containsKey(cwe2Key), is(equalTo(true)));
        assertThat(tags.get(cwe2Key), is(equalTo(cwe2Url)));
    }

    @Test
    void shouldHaveSameHistoryIdAsOldInstance() {

        int historyId = 123;
        Alert alert = new Alert(1);
        alert.setHistoryId(historyId);

        Alert newAlert = alert.newInstance();

        assertThat(newAlert.getHistoryId(), is(equalTo(historyId)));
    }
}
