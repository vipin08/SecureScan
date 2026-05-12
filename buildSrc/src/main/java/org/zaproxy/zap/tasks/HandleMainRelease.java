package org.zaproxy.zap.tasks;

import java.util.HashMap;
import java.util.Map;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;

public abstract class HandleMainRelease extends SendRepositoryDispatch {

    private Map<String, String> payloadData;

    public HandleMainRelease() {
        getClientPayload()
                .set(
                        getProject()
                                .provider(
                                        () -> {
                                            if (payloadData == null) {
                                                createPayloadData();
                                            }
                                            return payloadData;
                                        }));
    }

    @Input
    public abstract Property<String> getVersion();

    private void createPayloadData() {
        payloadData = new HashMap<>();
        payloadData.put("version", getVersion().get());
    }
}
