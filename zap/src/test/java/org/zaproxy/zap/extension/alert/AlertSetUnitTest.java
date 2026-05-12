package org.zaproxy.zap.extension.alert;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.core.scanner.Alert;

public class AlertSetUnitTest {

    private AlertSet alertSet;

    @BeforeEach
    void setUp() throws Exception {
        alertSet = new AlertSet();
    }

    @Test
    void shouldAddUniqueAlerts() {

        Alert a1 = getAlert(0, "Test Alert", "https:
        Alert a2 = getAlert(1, "Test Alert", "https:
        Alert a3 = getAlert(2, "Test Alert", "https:
        Alert a4 = getAlert(3, "Test Alert", "https:
        Alert a5 = getAlert(4, "Test Alert", "https:
        List<Alert> alerts = List.of(a3, a4, a5);

        boolean add1 = alertSet.add(a1);
        boolean add2 = alertSet.add(a2);
        boolean add3 = alertSet.addAll(alerts);

        assertTrue(add1);
        assertTrue(add2);
        assertTrue(add3);
        assertEquals(5, alertSet.size());
        assertTrue(alertSet.hasAlert(a1.getAlertId()));
        assertTrue(alertSet.hasAlert(a2.getAlertId()));
        assertTrue(alertSet.hasAlert(a3.getAlertId()));
        assertTrue(alertSet.hasAlert(a4.getAlertId()));
        assertTrue(alertSet.hasAlert(a5.getAlertId()));
    }

    @Test
    void shouldReplaceExistingAlerts() {

        Alert a1 = getAlert(0, "Test Alert", "https:
        Alert a2 = getAlert(1, "Test Alert", "https:
        Alert a3 = getAlert(2, "Test Alert", "https:
        Alert a4 = getAlert(3, "Test Alert", "https:
        Alert a5 = getAlert(4, "Test Alert", "https:
        List<Alert> alerts = List.of(a3, a4, a5);
        alertSet.addAll(List.of(a1, a2, a3, a4, a5));

        boolean add1 = alertSet.add(a1);
        boolean add2 = alertSet.add(a2);
        boolean add3 = alertSet.addAll(alerts);

        assertFalse(add1);
        assertFalse(add2);
        assertFalse(add3);
        assertEquals(5, alertSet.size());
        assertTrue(alertSet.hasAlert(a1.getAlertId()));
        assertTrue(alertSet.hasAlert(a2.getAlertId()));
        assertTrue(alertSet.hasAlert(a3.getAlertId()));
        assertTrue(alertSet.hasAlert(a4.getAlertId()));
        assertTrue(alertSet.hasAlert(a5.getAlertId()));
    }

    @Test
    void shouldRemoveAlerts() {

        Alert a1 = getAlert(0, "Test Alert", "https:
        Alert a2 = getAlert(1, "Test Alert", "https:
        Alert a3 = getAlert(2, "Test Alert", "https:
        Alert a4 = getAlert(3, "Test Alert", "https:
        Alert a5 = getAlert(4, "Test Alert", "https:
        List<Alert> alerts = List.of(a4, a5);
        alertSet.addAll(List.of(a1, a2, a3, a4, a5));

        boolean rem1 = alertSet.remove(a1);
        boolean rem2 = alertSet.removeAll(alerts);
        boolean rem3 = alertSet.remove(a1);
        boolean rem4 = alertSet.removeAll(alerts);

        assertTrue(rem1);
        assertTrue(rem2);
        assertFalse(rem3);
        assertFalse(rem4);
        assertEquals(2, alertSet.size());
        assertTrue(alertSet.hasAlert(a2.getAlertId()));
        assertTrue(alertSet.hasAlert(a3.getAlertId()));
    }

    @Test
    void shouldGetAlerts() {

        Alert a1 = getAlert(0, "Test Alert", "https:
        Alert a2 = getAlert(1, "Test Alert", "https:

        Alert get1 = alertSet.get();
        List<Alert> getl1 = alertSet.getAll();
        alertSet.add(a1);
        Alert get2 = alertSet.get();
        List<Alert> getl2 = alertSet.getAll();
        alertSet.add(a2);
        Alert get3 = alertSet.get();
        List<Alert> getl3 = alertSet.getAll();

        assertNull(get1);
        assertEquals(0, getl1.size());
        assertEquals(a1, get2);
        assertEquals(1, getl2.size());
        assertEquals(a1, getl2.get(0));
        assertEquals(a1, get2);
        assertNotNull(get3);
        assertEquals(2, getl3.size());
        assertTrue(getl3.contains(a1));
        assertTrue(getl3.contains(a2));
    }

    @Test
    void shouldFindSimilarAlert() {

        Alert a1 =
                getAlert(
                        0,
                        "Test Alert",
                        "https:
                        "https:
        Alert a2 =
                getAlert(
                        1,
                        "Test Alert",
                        "https:
                        "https:
        Alert a3 =
                getAlert(
                        2,
                        "Test Alert",
                        "https:
                        "https:

        alertSet.add(a1);

        assertTrue(alertSet.hasSimilar(a2));
        assertFalse(alertSet.hasSimilar(a3));
    }

    @Test
    void shouldClearAlerts() {

        Alert a1 = getAlert(0, "Test Alert", "https:
        Alert a2 = getAlert(1, "Test Alert", "https:
        Alert a3 = getAlert(2, "Test Alert", "https:
        Alert a4 = getAlert(3, "Test Alert", "https:
        Alert a5 = getAlert(4, "Test Alert", "https:
        alertSet.addAll(List.of(a1, a2, a3, a4, a5));

        boolean empty1 = alertSet.isEmpty();
        alertSet.clear();
        boolean empty2 = alertSet.isEmpty();

        assertFalse(empty1);
        assertTrue(empty2);
        assertEquals(0, alertSet.size());
    }

    @Test
    void shouldGetHighestRiskAlert() {

        Alert a1 =
                getAlert(
                        0,
                        "Test Alert",
                        "https:
                        Alert.RISK_HIGH,
                        Alert.CONFIDENCE_FALSE_POSITIVE);
        Alert a2 =
                getAlert(
                        1,
                        "Test Alert",
                        "https:
                        Alert.RISK_INFO,
                        Alert.CONFIDENCE_HIGH);
        Alert a3 =
                getAlert(
                        2,
                        "Test Alert",
                        "https:
                        Alert.RISK_LOW,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a4 =
                getAlert(
                        3,
                        "Test Alert",
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_HIGH);
        Alert a5 =
                getAlert(
                        4,
                        "Test Alert",
                        "https:
                        Alert.RISK_HIGH,
                        Alert.CONFIDENCE_USER_CONFIRMED);

        Alert high0 = alertSet.getHighestRisk();
        alertSet.add(a1);
        Alert high1 = alertSet.getHighestRisk();
        alertSet.add(a2);
        Alert high2 = alertSet.getHighestRisk();
        alertSet.add(a3);
        Alert high3 = alertSet.getHighestRisk();
        alertSet.add(a4);
        Alert high4 = alertSet.getHighestRisk();
        alertSet.add(a5);
        Alert high5 = alertSet.getHighestRisk();

        assertNull(high0);
        assertNull(high1);
        assertEquals(a2, high2);
        assertEquals(a3, high3);
        assertEquals(a4, high4);
        assertEquals(a5, high5);
    }

    private Alert getAlert(int alertId, String name, String nodeName, String uri) {
        Alert a1 = new Alert(0, Alert.RISK_INFO, Alert.CONFIDENCE_MEDIUM, name);
        a1.setUri(uri);
        a1.setNodeName(nodeName);
        a1.setAlertId(alertId);
        return a1;
    }

    private Alert getAlert(int alertId, String name, String uri, int risk, int confidence) {
        Alert a = this.getAlert(alertId, name, uri, uri);
        a.setRisk(risk);
        a.setConfidence(confidence);
        return a;
    }

    private Alert getAlert(int alertId, String name, String uri) {
        return this.getAlert(alertId, name, uri, uri);
    }
}
