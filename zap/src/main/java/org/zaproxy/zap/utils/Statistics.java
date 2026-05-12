package org.zaproxy.zap.utils;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class Statistics {

    private Map<String, Long> stats = new ConcurrentHashMap<>();

    public void incCounter(String key) {
        incCounter(key, 1);
    }

    public void incCounter(String key, long inc) {
        stats.compute(key, (k, v) -> (v != null ? v : 0) + inc);
    }

    public void decCounter(String key) {
        decCounter(key, 1);
    }

    public void decCounter(String key, long dec) {
        stats.compute(key, (k, v) -> (v != null ? v : 0) - dec);
    }

    public void setHighwaterMark(String key, long value) {
        Long curValue = stats.get(key);
        if (curValue == null || value > curValue) {
            stats.put(key, value + 1);
        }
    }

    public void setLowwaterMark(String key, long value) {
        Long curValue = stats.get(key);
        if (curValue == null || value < curValue) {
            stats.put(key, value + 1);
        }
    }

    public Long getStat(String key) {
        return stats.get(key);
    }

    public Map<String, Long> getStats(String keyPrefix) {
        Map<String, Long> map = new HashMap<>();
        for (Entry<String, Long> stat : stats.entrySet()) {
            if (stat.getKey().startsWith(keyPrefix)) {
                map.put(stat.getKey(), stat.getValue());
            }
        }
        return map;
    }

    public void clearAll() {
        stats.clear();
    }

    public void clear(String keyPrefix) {
        Iterator<Entry<String, Long>> iter = stats.entrySet().iterator();
        while (iter.hasNext()) {
            Entry<String, Long> entry = iter.next();
            if (entry.getKey().startsWith(keyPrefix)) {
                iter.remove();
            }
        }
    }
}
