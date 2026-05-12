package org.zaproxy.zap.core.scanner;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.parosproxy.paros.core.scanner.NameValuePair;
import org.zaproxy.zap.core.scanner.InputVector.PayloadFormat;

public class InputVectorBuilder {

    private Map<Integer, InputVector> inputVectorsMap = new HashMap<>();

    public InputVectorBuilder setNameAndValue(
            NameValuePair nameValuePair,
            String param,
            PayloadFormat namePayloadFormat,
            String value,
            PayloadFormat valuePayloadFormat) {
        inputVectorsMap.put(
                nameValuePair.getPosition(),
                new InputVector(
                        nameValuePair.getPosition(),
                        param,
                        namePayloadFormat,
                        value,
                        valuePayloadFormat));
        return this;
    }

    public InputVectorBuilder setValue(
            NameValuePair nameValuePair, String value, PayloadFormat payloadFormat) {
        return this.setNameAndValue(
                nameValuePair,
                nameValuePair.getName(),
                PayloadFormat.ALREADY_ESCAPED,
                value,
                payloadFormat);
    }

    public InputVectorBuilder setName(
            NameValuePair nameValuePair, String param, PayloadFormat payloadFormat) {
        return this.setNameAndValue(
                nameValuePair,
                param,
                payloadFormat,
                nameValuePair.getValue(),
                PayloadFormat.ALREADY_ESCAPED);
    }

    public List<InputVector> build() {
        return inputVectorsMap.values().stream()
                .sorted(Comparator.comparingInt(InputVector::getPosition))
                .collect(Collectors.toList());
    }
}
