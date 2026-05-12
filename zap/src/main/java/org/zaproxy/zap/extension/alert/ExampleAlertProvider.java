package org.zaproxy.zap.extension.alert;

import java.util.List;
import org.parosproxy.paros.core.scanner.Alert;

public interface ExampleAlertProvider {

    List<Alert> getExampleAlerts();
}
