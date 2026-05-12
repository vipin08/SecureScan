package org.parosproxy.paros.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import org.apache.commons.httpclient.URI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.RecordAlert;
import org.parosproxy.paros.db.RecordHistory;
import org.parosproxy.paros.db.RecordTag;
import org.parosproxy.paros.db.TableAlert;
import org.parosproxy.paros.db.TableHistory;
import org.parosproxy.paros.db.TableTag;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.ZAP;
import org.zaproxy.zap.eventBus.Event;
import org.zaproxy.zap.model.Target;
import org.zaproxy.zap.utils.ErrorUtils;

public class HistoryReference {

    public static final int TYPE_TEMPORARY = 0;

    @Deprecated public static final int TYPE_MANUAL = 1;

    public static final int TYPE_PROXIED = 1;

    public static final int TYPE_ZAP_USER = 15;

    public static final int TYPE_SPIDER = 2;
    public static final int TYPE_SCANNER = 3;
    public static final int TYPE_HIDDEN = 6;

    public static final int TYPE_BRUTE_FORCE = 7;

    public static final int TYPE_FUZZER = 8;

    public static final int TYPE_SPIDER_TASK = 9;

    public static final int TYPE_SPIDER_AJAX = 10;

    public static final int TYPE_AUTHENTICATION = 11;

    public static final int TYPE_ACCESS_CONTROL = 13;

    public static final int TYPE_ZEST_SCRIPT = 12;

    public static final int TYPE_SCANNER_TEMPORARY = 14;

    private static final Set<Integer> TEMPORARY_HISTORY_TYPES = new HashSet<>();

    public static final Set<Integer> DEFAULT_TEMPORARY_HISTORY_TYPES;

    public static final int TYPE_PROXY_CONNECT = 16;

    public static final int TYPE_SEQUENCE_TEMPORARY = 17;

    public static final int TYPE_SPIDER_AJAX_TEMPORARY = 18;

    public static final int TYPE_SPIDER_TEMPORARY = 19;

    public static final int TYPE_FUZZER_TEMPORARY = 20;

    public static final int TYPE_CALLBACK = 21;

    public static final int TYPE_OAST = 22;

    public static final int TYPE_PARAM_DIGGER = 23;

    public static final int TYPE_CLIENT_SPIDER = 24;

    public static final int TYPE_CLIENT_SPIDER_TEMPORARY = 25;

    private static java.text.DecimalFormat decimalFormat = new java.text.DecimalFormat("##0.###");
    private static TableHistory staticTableHistory = null;

    private static TableTag staticTableTag = null;

    private static TableAlert staticTableAlert = null;

    static {
        Set<Integer> defaultHistoryTypes = new HashSet<>();
        defaultHistoryTypes.add(HistoryReference.TYPE_TEMPORARY);
        defaultHistoryTypes.add(HistoryReference.TYPE_SCANNER_TEMPORARY);
        defaultHistoryTypes.add(HistoryReference.TYPE_AUTHENTICATION);
        defaultHistoryTypes.add(HistoryReference.TYPE_SPIDER_TASK);
        defaultHistoryTypes.add(HistoryReference.TYPE_SEQUENCE_TEMPORARY);
        defaultHistoryTypes.add(HistoryReference.TYPE_SPIDER_AJAX_TEMPORARY);
        defaultHistoryTypes.add(HistoryReference.TYPE_SPIDER_TEMPORARY);
        defaultHistoryTypes.add(HistoryReference.TYPE_FUZZER_TEMPORARY);
        defaultHistoryTypes.add(HistoryReference.TYPE_CLIENT_SPIDER_TEMPORARY);
        DEFAULT_TEMPORARY_HISTORY_TYPES = Collections.unmodifiableSet(defaultHistoryTypes);

        TEMPORARY_HISTORY_TYPES.addAll(DEFAULT_TEMPORARY_HISTORY_TYPES);
    }

    private int historyId = 0;
    private int historyType = TYPE_PROXIED;
    private SiteNode siteNode = null;
    private String display = null;
    private long sessionId = 0;

    private ArrayList<String> icons = null;
    private ArrayList<Boolean> clearIfManual = null;

    private Set<Alert> alerts;

    private List<String> tags = new ArrayList<>();
    private boolean webSocketUpgrade;

    private static final Logger LOGGER = LogManager.getLogger(HistoryReference.class);

    private HttpMessage httpMessage;
    private HttpMessageCachedData httpMessageCachedData;

    public long getSessionId() {
        return sessionId;
    }

    public HistoryReference(int historyId) throws HttpMalformedHeaderException, DatabaseException {
        this(historyId, false);
    }

    public HistoryReference(int historyId, boolean keepMessage)
            throws HttpMalformedHeaderException, DatabaseException {
        RecordHistory history = null;
        this.icons = new ArrayList<>();
        this.clearIfManual = new ArrayList<>();
        history = staticTableHistory.read(historyId);
        if (history == null) {
            throw new HttpMalformedHeaderException();
        }
        HttpMessage msg = history.getHttpMessage();

        this.tags = getTags(historyId);

        build(history.getSessionId(), history.getHistoryId(), history.getHistoryType(), msg);

        if (keepMessage) {
            httpMessage = msg;
        }
    }

    public HistoryReference(Session session, int historyType, HttpMessage msg)
            throws HttpMalformedHeaderException, DatabaseException {

        RecordHistory history = null;
        this.icons = new ArrayList<>();
        this.clearIfManual = new ArrayList<>();
        history = staticTableHistory.write(session.getSessionId(), historyType, msg);
        build(session.getSessionId(), history.getHistoryId(), history.getHistoryType(), msg);

        msg.setHistoryRef(this);
        this.tags = getTags(historyId);

        List<RecordAlert> alerts = staticTableAlert.getAlertsBySourceHistoryId(historyId);
        for (RecordAlert alert : alerts) {
            this.addAlert(new Alert(alert, this));
        }
    }

    public ArrayList<Boolean> getClearIfManual() {
        return this.clearIfManual;
    }

    public ArrayList<String> getCustomIcons() {
        return this.icons;
    }

    public void setCustomIcon(String i, boolean c) {
        this.icons.add(i);
        this.clearIfManual.add(c);
    }

    private void build(long sessionId, int historyId, int historyType, HttpMessage msg) {
        this.sessionId = sessionId;
        this.historyId = historyId;
        this.historyType = historyType;
        this.webSocketUpgrade = msg.isWebSocketUpgrade();
        if (historyType == TYPE_PROXIED || historyType == TYPE_ZAP_USER) {
            this.display = getDisplay(msg);
        }

        msg.setHistoryRef(this);

        httpMessageCachedData = new HttpMessageCachedData(msg);
    }

    public static void setTableHistory(TableHistory tableHistory) {
        staticTableHistory = tableHistory;
    }

    public static void setTableTag(TableTag tableTag) {
        staticTableTag = tableTag;
    }

    public static void setTableAlert(TableAlert tableAlert) {
        staticTableAlert = tableAlert;
    }

    public int getHistoryId() {
        return historyId;
    }

    public HttpMessage getHttpMessage() throws HttpMalformedHeaderException, DatabaseException {
        if (httpMessage != null) {
            return httpMessage;
        }

        RecordHistory history = staticTableHistory.read(historyId);
        if (history == null) {
            throw new HttpMalformedHeaderException(
                    "No history reference for id " + historyId + " type=" + historyType);
        }

        history.getHttpMessage().setHistoryRef(this);
        return history.getHttpMessage();
    }

    public void clearHttpMessage() {
        httpMessage = null;
    }

    public URI getURI() {
        return httpMessageCachedData.getUri();
    }

    @Override
    public String toString() {

        if (display != null) {
            return display;
        }

        HttpMessage msg = null;
        try {
            msg = getHttpMessage();
            display = getDisplay(msg);
        } catch (HttpMalformedHeaderException | DatabaseException e1) {
            display = "";
        }
        return display;
    }

    public int getHistoryType() {
        return historyType;
    }

    public void delete() {
        if (historyId > 0) {
            try {

                staticTableTag.deleteTagsForHistoryID(historyId);
                staticTableHistory.delete(historyId);
                notifyEvent(HistoryReferenceEventPublisher.EVENT_REMOVED);
            } catch (DatabaseException e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    public SiteNode getSiteNode() {
        return siteNode;
    }

    public void setSiteNode(SiteNode siteNode) {
        this.siteNode = siteNode;
    }

    private String getDisplay(HttpMessage msg) {
        StringBuilder sb = new StringBuilder(Integer.toString(historyId));
        sb.append(' ');
        sb.append(msg.getRequestHeader().getPrimeHeader());
        if (!msg.getResponseHeader().isEmpty()) {
            sb.append(" \t=> ").append(msg.getResponseHeader().getPrimeHeader());
            sb.append("\t [")
                    .append(decimalFormat.format(msg.getTimeElapsedMillis() / 1000.0))
                    .append(" s]");
        }

        return sb.toString();
    }

    public void addTag(String tag) {
        if (insertTagDb(tag)) {
            this.tags.add(tag);
            notifyEvent(HistoryReferenceEventPublisher.EVENT_TAG_ADDED);
        }
    }

    private boolean insertTagDb(String tag) {
        try {
            staticTableTag.insert(historyId, tag);
            return true;
        } catch (DatabaseException e) {
            if (!ErrorUtils.handleDiskSpaceException(e)) {
                LOGGER.error("Failed to persist tag: {}", e.getMessage(), e);
            }
        }
        return false;
    }

    private void notifyEvent(String event) {
        Map<String, String> map = new HashMap<>();
        map.put(
                HistoryReferenceEventPublisher.FIELD_HISTORY_REFERENCE_ID,
                Integer.toString(historyId));
        ZAP.getEventBus()
                .publishSyncEvent(
                        HistoryReferenceEventPublisher.getPublisher(),
                        new Event(
                                HistoryReferenceEventPublisher.getPublisher(),
                                event,
                                new Target(getSiteNode()),
                                map));
    }

    public void deleteTag(String tag) {
        if (deleteTagDb(tag)) {
            this.tags.remove(tag);
            notifyEvent(HistoryReferenceEventPublisher.EVENT_TAG_REMOVED);
        }
    }

    private boolean deleteTagDb(String tag) {
        try {
            staticTableTag.delete(historyId, tag);
            return true;
        } catch (DatabaseException e) {
            LOGGER.error("Failed to delete tag: {}", e.getMessage(), e);
        }
        return false;
    }

    public List<String> getTags() {
        return this.tags;
    }

    public void setNote(String note) {
        try {
            staticTableHistory.updateNote(historyId, note);
            httpMessageCachedData.setNote(note != null && note.length() > 0);
            notifyEvent(HistoryReferenceEventPublisher.EVENT_NOTE_SET);
        } catch (DatabaseException e) {
            if (!ErrorUtils.handleDiskSpaceException(e)) {
                LOGGER.error("Failed to persist tag: {}", e.getMessage(), e);
            }
        }
    }

    public void loadAlerts() {

        List<RecordAlert> alerts;
        try {
            alerts = staticTableAlert.getAlertsBySourceHistoryId(historyId);
            for (RecordAlert alert : alerts) {
                this.addAlert(new Alert(alert, this));
            }
        } catch (DatabaseException e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public synchronized boolean addAlert(Alert alert) {

        if (alerts == null) {
            alerts = new HashSet<>();
        }

        boolean added = false;
        if (alerts.add(alert)) {
            alert.setHistoryRef(this);
            added = true;
        }

        if (this.siteNode != null) {
            siteNode.addAlert(alert);
        }
        return added;
    }

    private Alert getAlert(int alertId) {
        if (alerts == null) {
            return null;
        }
        return alerts.stream().filter(a -> a.getAlertId() == alertId).findFirst().orElse(null);
    }

    public synchronized void updateAlert(Alert alert) {
        Alert a = getAlert(alert.getAlertId());
        if (a != null) {
            this.alerts.remove(a);
            this.alerts.add(alert);
            if (this.siteNode != null) {
                siteNode.updateAlert(alert);
            }
        }
    }

    public synchronized void deleteAlert(Alert alert) {
        Alert a = getAlert(alert.getAlertId());
        if (a != null) {
            alerts.remove(a);
            if (siteNode != null) {
                siteNode.deleteAlert(a);
            }
        }
    }

    public synchronized void deleteAllAlerts() {
        if (alerts != null) {
            alerts.clear();
        }
    }

    public synchronized boolean hasAlert(Alert alert) {
        return this.getAlert(alert.getAlertId()) != null;
    }

    public synchronized boolean hasAlerts() {
        if (alerts == null) {
            return false;
        }
        return !alerts.isEmpty();
    }

    public int getHighestAlert() {
        int i = -1;

        if (alerts == null) return i;
        for (Alert a : alerts) {
            if (a.getConfidence() != Alert.CONFIDENCE_FALSE_POSITIVE && a.getRisk() > i) {
                i = a.getRisk();
            }
        }

        return i;
    }

    public synchronized List<Alert> getAlerts() {
        if (alerts == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(this.alerts);
    }

    public String getMethod() {
        return httpMessageCachedData.getMethod();
    }

    public int getStatusCode() {
        return httpMessageCachedData.getStatusCode();
    }

    public String getReason() {
        return httpMessageCachedData.getReason();
    }

    public int getRtt() {
        return httpMessageCachedData.getRtt();
    }

    public void setTags(List<String> tags) {
        if (tags == null) {
            throw new IllegalArgumentException("Parameter tags must not be null.");
        }

        for (String tag : tags) {
            if (!this.tags.contains(tag)) {
                insertTagDb(tag);
            }
        }

        for (String tag : this.tags) {
            if (!tags.contains(tag)) {
                deleteTagDb(tag);
            }
        }

        this.tags = new ArrayList<>(tags);
        notifyEvent(HistoryReferenceEventPublisher.EVENT_TAGS_SET);
    }

    @Deprecated
    public void setTags(Vector<String> tags) {
        setTags((List<String>) tags);
    }

    public boolean hasNote() {
        return httpMessageCachedData.hasNote();
    }

    public long getTimeSentMillis() {
        return httpMessageCachedData.getTimeSentMillis();
    }

    public long getTimeReceivedMillis() {
        return httpMessageCachedData.getTimeReceivedMillis();
    }

    public boolean isWebSocketUpgrade() {
        return webSocketUpgrade;
    }

    public int getRequestHeaderLength() {
        return httpMessageCachedData.getRequestHeaderLength();
    }

    public int getRequestBodyLength() {
        return httpMessageCachedData.getRequestBodyLength();
    }

    public int getResponseHeaderLength() {
        return httpMessageCachedData.getResponseHeaderLength();
    }

    public int getResponseBodyLength() {
        return httpMessageCachedData.getResponseBodyLength();
    }

    public String getRequestBody() {
        String requestBody = httpMessageCachedData.getRequestBody();
        if (requestBody == null) {
            try {
                requestBody = getHttpMessage().getRequestBody().toString();
                httpMessageCachedData.setRequestBody(requestBody);
            } catch (HttpMalformedHeaderException | DatabaseException e) {
                LOGGER.error(
                        "Failed to reload request body from database with history ID: {}",
                        historyId,
                        e);
                requestBody = "";
            }
        }
        return requestBody;
    }

    public static void addTemporaryType(int type) {
        synchronized (TEMPORARY_HISTORY_TYPES) {
            TEMPORARY_HISTORY_TYPES.add(type);
        }
    }

    public static void removeTemporaryType(int type) {
        Integer typeInteger = type;
        if (DEFAULT_TEMPORARY_HISTORY_TYPES.contains(typeInteger)) {
            return;
        }
        synchronized (TEMPORARY_HISTORY_TYPES) {
            TEMPORARY_HISTORY_TYPES.remove(typeInteger);
        }
    }

    public static Set<Integer> getTemporaryTypes() {
        synchronized (TEMPORARY_HISTORY_TYPES) {
            return new HashSet<>(TEMPORARY_HISTORY_TYPES);
        }
    }

    public static List<String> getTags(int historyId) throws DatabaseException {
        if (staticTableTag == null) {
            return new ArrayList<>();
        }

        List<String> tags = new ArrayList<>();
        List<RecordTag> rtags = staticTableTag.getTagsForHistoryID(historyId);
        for (RecordTag rtag : rtags) {
            tags.add(rtag.getTag());
        }
        return tags;
    }
}
