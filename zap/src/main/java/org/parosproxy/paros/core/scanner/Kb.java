package org.parosproxy.paros.core.scanner;

import java.util.TreeMap;
import java.util.Vector;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Kb {

    private static final Logger LOGGER = LogManager.getLogger(Kb.class);

    private TreeMap<String, Object> mapKb = new TreeMap<>();

    private TreeMap<String, TreeMap<String, Object>> mapURI = new TreeMap<>();

    public synchronized Vector<Object> getList(String key) {
        return getList(mapKb, key);
    }

    public synchronized void add(String key, Object value) {
        add(mapKb, key, value);
    }

    public synchronized Object get(String key) {

        Vector<Object> v = getList(key);
        if (v == null || v.isEmpty()) {
            return null;
        }

        return v.get(0);
    }

    public String getString(String key) {
        Object obj = get(key);
        if (obj != null && obj instanceof String) {
            return (String) obj;
        }
        return null;
    }

    public boolean getBoolean(String key) {
        Object obj = get(key);
        if (obj != null && obj instanceof Boolean) {
            return (Boolean) obj;
        }
        return false;
    }

    public synchronized void add(URI uri, String key, Object value) {

        try {
            uri = (URI) uri.clone();
        } catch (CloneNotSupportedException e1) {
            return;
        }

        try {
            uri.setQuery(null);
        } catch (URIException e) {

            LOGGER.error(e.getMessage(), e);
            return;
        }

        String uriKey = uri.toString();

        TreeMap<String, Object> map = mapURI.get(uriKey);
        if (map == null) {

            map = new TreeMap<>();
            mapURI.put(uriKey, map);
        } 

        add(map, key, value);
    }

    public synchronized Vector<Object> getList(URI uri, String key) {

        try {
            uri = (URI) uri.clone();
        } catch (CloneNotSupportedException e1) {
            return null;
        }

        try {
            uri.setQuery(null);
        } catch (URIException e) {

            LOGGER.error(e.getMessage(), e);
            return null;
        }

        String uriKey = uri.toString();

        TreeMap<String, Object> map = mapURI.get(uriKey);
        if (map == null) {
            return null;
        } 

        return getList(map, key);
    }

    public synchronized Object get(URI uri, String key) {

        Vector<Object> v = getList(uri, key);
        if (v == null || v.isEmpty()) {
            return null;
        }

        return v.get(0);
    }

    public String getString(URI uri, String key) {
        Object obj = get(uri, key);
        if (obj != null && obj instanceof String) {
            return (String) obj;
        }
        return null;
    }

    public boolean getBoolean(URI uri, String key) {
        Object obj = get(uri, key);
        if (obj != null && obj instanceof Boolean) {
            return (Boolean) obj;
        }
        return false;
    }

    private void add(TreeMap<String, Object> map, String key, Object value) {

        Vector<Object> v = getList(map, key);
        if (v == null) {

            v = new Vector<>();
            synchronized (map) {
                map.put(key, v);
            }
        }
        if (!v.contains(value)) {
            v.add(value);
        }
    }

    @SuppressWarnings("unchecked")
    private Vector<Object> getList(TreeMap<String, Object> map, String key) {
        Object obj = null;
        synchronized (map) {
            obj = map.get(key);
        }

        if (obj != null && obj instanceof Vector) {

            return (Vector<Object>) obj;
        }
        return null;
    }
}
