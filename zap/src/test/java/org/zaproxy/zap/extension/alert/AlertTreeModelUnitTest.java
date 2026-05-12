package org.zaproxy.zap.extension.alert;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import org.apache.commons.httpclient.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.extension.history.ExtensionHistory;
import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.WithConfigsTest;

public class AlertTreeModelUnitTest extends WithConfigsTest {

    private AlertTreeModel atModel;
    private ExtensionAlert extAlert;

    @BeforeEach
    void setUp() throws Exception {
        WithConfigsTest.setUpConstantMessages();
        extAlert = mock(ExtensionAlert.class);
        atModel = new AlertTreeModel(extAlert);
    }

    @Test
    void shouldAddUniqueAlerts() {

        Alert a1 =
                newAlert(
                        1,
                        0,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_HIGH,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a2 =
                newAlert(
                        1,
                        2,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a3 =
                newAlert(
                        1,
                        1,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a4 =
                newAlert(
                        1,
                        "1-2",
                        3,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);

        atModel.addPath(a1);
        atModel.addPath(a3);
        atModel.addPath(a2);
        atModel.addPath(a4);

        assertEquals(
                """
                - Alerts
                  - High: Alert A
                    - GET:https:
                  - Medium: Alert A
                    - GET:https:
                    - GET:https:
                  - Medium: Alert A
                    - GET:https:
                """,
                TextAlertTree.toString(atModel));

        assertEquals(a1, atModel.getRoot().getChildAt(0).getChildAt(0).getAlert());
        assertEquals(a3, atModel.getRoot().getChildAt(1).getChildAt(0).getAlert());
        assertEquals(a2, atModel.getRoot().getChildAt(1).getChildAt(1).getAlert());
        assertEquals(a4, atModel.getRoot().getChildAt(2).getChildAt(0).getAlert());
    }

    @Test
    void shouldAddDuplicateAlerts() {

        Alert a1 =
                newAlert(
                        1,
                        0,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a2 =
                newAlert(
                        1,
                        1,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a3 =
                newAlert(
                        1,
                        2,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);

        atModel.addPath(a1);
        atModel.addPath(a2);
        atModel.addPath(a3);

        assertEquals(1, atModel.getRoot().getChildCount());

        assertEquals("Alert A", atModel.getRoot().getChildAt(0).getNodeName());
        assertEquals(Alert.RISK_MEDIUM, atModel.getRoot().getChildAt(0).getRisk());
        assertEquals(1, atModel.getRoot().getChildAt(0).getChildCount());

        assertEquals(
                "GET:https:
                atModel.getRoot().getChildAt(0).getChildAt(0).getNodeName());
        assertEquals(Alert.RISK_MEDIUM, atModel.getRoot().getChildAt(0).getChildAt(0).getRisk());
    }

    @Test
    void shouldFindDuplicateAlerts() {

        Alert a1 =
                newAlert(
                        1,
                        0,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a2 =
                newAlert(
                        1,
                        1,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a3 =
                newAlert(
                        1,
                        2,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a4 =
                newAlert(
                        1,
                        "1-2",
                        3,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);

        atModel.addPath(a1);
        atModel.addPath(a2);
        atModel.addPath(a3);
        atModel.addPath(a4);

        AlertNode an1 = atModel.getAlertNode(a1);
        AlertNode an2 = atModel.getAlertNode(a2);
        AlertNode an3 = atModel.getAlertNode(a3);

        assertEquals("GET:https:
        assertEquals("GET:https:
        assertEquals("GET:https:
        assertEquals("GET:https:
    }

    @Test
    void shouldChangeDuplicateAlerts() {
        ExtensionHistory extHistory = mock(ExtensionHistory.class);
        given(extensionLoader.getExtension(ExtensionHistory.class)).willReturn(extHistory);

        Alert a1 =
                newAlert(
                        1,
                        0,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a2 =
                newAlert(
                        1,
                        1,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a3 =
                newAlert(
                        1,
                        2,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a4 =
                newAlert(
                        1,
                        "1-2",
                        3,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);

        atModel.addPath(a1);
        atModel.addPath(a2);
        atModel.addPath(a3);
        atModel.addPath(a4);
        a1.setRisk(Alert.RISK_HIGH);
        atModel.updatePath(a1);

        assertEquals(2, atModel.getRoot().getChildCount());

        assertEquals("Alert A", atModel.getRoot().getChildAt(0).getNodeName());
        assertEquals(Alert.RISK_HIGH, atModel.getRoot().getChildAt(0).getRisk());
        assertEquals(1, atModel.getRoot().getChildAt(0).getChildCount());

        assertEquals(
                "GET:https:
                atModel.getRoot().getChildAt(0).getChildAt(0).getNodeName());
        assertEquals(Alert.RISK_HIGH, atModel.getRoot().getChildAt(0).getChildAt(0).getRisk());

        assertEquals(
                "GET:https:
                atModel.getRoot().getChildAt(1).getChildAt(0).getNodeName());
        assertEquals(Alert.RISK_MEDIUM, atModel.getRoot().getChildAt(1).getChildAt(0).getRisk());
    }

    @Test
    void shouldDeleteUniqueAlert() {

        ExtensionHistory extHistory = mock(ExtensionHistory.class);
        given(extensionLoader.getExtension(ExtensionHistory.class)).willReturn(extHistory);

        Alert a1 =
                newAlert(
                        1,
                        0,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a2 =
                newAlert(
                        1,
                        1,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a3 =
                newAlert(
                        1,
                        2,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a4 =
                newAlert(
                        1,
                        "1-2",
                        3,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);

        atModel.addPath(a1);
        atModel.addPath(a2);
        atModel.addPath(a3);
        atModel.addPath(a4);

        atModel.deletePath(a1);

        assertEquals(2, atModel.getRoot().getChildCount());

        assertEquals(
                """
                - Alerts
                  - Medium: Alert A
                    - GET:https:
                    - GET:https:
                  - Medium: Alert A
                    - GET:https:
                """,
                TextAlertTree.toString(atModel));

        assertEquals(a2, atModel.getRoot().getChildAt(0).getChildAt(0).getAlert());
        assertEquals(a3, atModel.getRoot().getChildAt(0).getChildAt(1).getAlert());
        assertEquals(a4, atModel.getRoot().getChildAt(1).getChildAt(0).getAlert());
    }

    @Test
    void shouldChangeUniqueAlert() {

        ExtensionHistory extHistory = mock(ExtensionHistory.class);
        given(extensionLoader.getExtension(ExtensionHistory.class)).willReturn(extHistory);

        Alert a1 =
                newAlert(
                        1,
                        0,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a2 =
                newAlert(
                        1,
                        2,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a3 =
                newAlert(
                        1,
                        1,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a4 =
                newAlert(
                        1,
                        "1-2",
                        3,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);

        atModel.addPath(a1);
        atModel.addPath(a2);
        atModel.addPath(a3);
        atModel.addPath(a4);

        a1.setRisk(Alert.RISK_HIGH);
        atModel.updatePath(a1);

        assertEquals(
                """
                - Alerts
                  - High: Alert A
                    - GET:https:
                  - Medium: Alert A
                    - GET:https:
                    - GET:https:
                  - Medium: Alert A
                    - GET:https:
                """,
                TextAlertTree.toString(atModel));

        assertEquals(a1, atModel.getRoot().getChildAt(0).getChildAt(0).getAlert());
        assertEquals(a3, atModel.getRoot().getChildAt(1).getChildAt(0).getAlert());
        assertEquals(a2, atModel.getRoot().getChildAt(1).getChildAt(1).getAlert());
        assertEquals(a4, atModel.getRoot().getChildAt(2).getChildAt(0).getAlert());
    }

    @Test
    void shouldDeleteNodeWhenNoAlertsLeft() {

        Alert a1 =
                newAlert(
                        1,
                        0,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a2 =
                newAlert(
                        1,
                        1,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a3 =
                newAlert(
                        1,
                        2,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);
        Alert a4 =
                newAlert(
                        1,
                        "1-2",
                        3,
                        "Alert A",
                        "https:
                        "https:
                        Alert.RISK_MEDIUM,
                        Alert.CONFIDENCE_MEDIUM);

        atModel.addPath(a1);
        atModel.addPath(a2);
        atModel.addPath(a3);
        atModel.addPath(a4);

        atModel.deletePath(a1);
        atModel.deletePath(a3);
        atModel.deletePath(a2);

        assertEquals(1, atModel.getRoot().getChildCount());
        assertEquals(a4, atModel.getRoot().getChildAt(0).getChildAt(0).getAlert());
    }

    private static Alert newAlert(
            int pluginId,
            int id,
            String name,
            String nodeName,
            String uri,
            int risk,
            int confidence) {
        return newAlert(pluginId, null, id, name, nodeName, uri, risk, confidence);
    }

    private static Alert newAlert(
            int pluginId,
            String alertRef,
            int id,
            String name,
            String nodeName,
            String uri,
            int risk,
            int confidence) {
        Alert alert = new Alert(pluginId, risk, confidence, name);
        if (alertRef != null) {
            alert.setAlertRef(alertRef);
        }
        alert.setUri(uri);
        alert.setAlertId(id);
        alert.setNodeName(nodeName);

        HistoryReference href = mock(HistoryReference.class);
        given(href.getMethod()).willReturn("GET");
        try {
            given(href.getURI()).willReturn(new URI(uri, true));
        } catch (Exception e) {

        }
        alert.setHistoryRef(href);

        return alert;
    }
}
