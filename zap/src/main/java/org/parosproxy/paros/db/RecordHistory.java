package org.parosproxy.paros.db;

import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;

public class RecordHistory {

    private int historyId = 0;
    private long sessionId = 0;
    private int historyType = HistoryReference.TYPE_PROXIED;
    private HttpMessage httpMessage = null;

    public RecordHistory() {
        httpMessage = new HttpMessage();
    }

    public RecordHistory(
            int historyId,
            int historyType,
            long sessionId,
            long timeSentMillis,
            int timeElapsedMillis,
            String reqHeader,
            byte[] reqBody,
            String resHeader,
            byte[] resBody,
            String tag,
            String note,
            boolean responseFromTargetHost)
            throws HttpMalformedHeaderException {
        setHistoryId(historyId);
        setHistoryType(historyType);
        setSessionId(sessionId);
        httpMessage = new HttpMessage(reqHeader, reqBody, resHeader, resBody);
        httpMessage.setTimeSentMillis(timeSentMillis);
        httpMessage.setTimeElapsedMillis(timeElapsedMillis);
        httpMessage.setNote(note);
        httpMessage.setResponseFromTargetHost(responseFromTargetHost);
    }

    public int getHistoryId() {
        return historyId;
    }

    public int getHistoryType() {
        return historyType;
    }

    public HttpMessage getHttpMessage() {
        return httpMessage;
    }

    public void setHistoryId(int historyId) {
        this.historyId = historyId;
    }

    public void setHistoryType(int historyType) {
        this.historyType = historyType;
    }

    public long getSessionId() {
        return sessionId;
    }

    public void setSessionId(long sessionId) {
        this.sessionId = sessionId;
    }
}
