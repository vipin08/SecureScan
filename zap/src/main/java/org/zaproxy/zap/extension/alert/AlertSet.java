package org.zaproxy.zap.extension.alert;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import org.parosproxy.paros.core.scanner.Alert;

public class AlertSet {

    private Map<Integer, Alert> map = new ConcurrentHashMap<>();
    private Alert highestRisk;

    public AlertSet() {}

    public synchronized boolean add(Alert alert) {
        boolean added = map.put(alert.getAlertId(), alert) == null;
        highestRisk = getHighestRisk(highestRisk, alert);
        return added;
    }

    public boolean addAll(List<Alert> alerts) {
        AtomicBoolean changed = new AtomicBoolean(false);
        alerts.forEach(
                a -> {
                    if (add(a)) {
                        changed.set(true);
                    }
                });
        return changed.get();
    }

    public synchronized boolean remove(Alert alert) {
        Alert a = map.remove(alert.getAlertId());
        if (a != null) {
            if (highestRisk != null && a.getAlertId() == highestRisk.getAlertId()) {
                calculateHighestRisk();
            }
            return true;
        }
        return false;
    }

    public boolean removeAll(List<Alert> alerts) {
        AtomicBoolean changed = new AtomicBoolean(false);
        alerts.forEach(
                a -> {
                    if (remove(a)) {
                        changed.set(true);
                    }
                });
        return changed.get();
    }

    public boolean hasAlert(int alertId) {
        return map.containsKey(alertId);
    }

    public boolean hasSimilar(Alert alert) {
        return map.values().stream().anyMatch(a -> a.compareTo(alert) == 0);
    }

    public Alert get() {
        return map.values().stream().findAny().orElse(null);
    }

    public List<Alert> getAll() {
        return map.values().stream().toList();
    }

    public List<Alert> getAllUnique() {
        return new ArrayList<>(new TreeSet<>(map.values()));
    }

    public void clear() {
        map.clear();
    }

    public boolean isEmpty() {
        return map.isEmpty();
    }

    public Alert getHighestRisk() {
        return highestRisk;
    }

    private void calculateHighestRisk() {
        highestRisk = null;
        for (Alert a : map.values()) {
            highestRisk = getHighestRisk(highestRisk, a);
        }
    }

    public int size() {
        return map.size();
    }

    private static Alert getHighestRisk(Alert a1, Alert a2) {
        if (a2.getConfidence() == Alert.CONFIDENCE_FALSE_POSITIVE) {
            if (a1 != null && a1.getConfidence() == Alert.CONFIDENCE_FALSE_POSITIVE) {
                return null;
            }
            return a1;
        }
        if (a1 == null) {
            return a2;
        }
        return a2.getRisk() > a1.getRisk() ? a2 : a1;
    }

    @Override
    public String toString() {
        return "AlertSet["
                + map.values().stream()
                        .map(Alert::getAlertId)
                        .map(Object::toString)
                        .collect(Collectors.joining(","))
                + "]";
    }
}
