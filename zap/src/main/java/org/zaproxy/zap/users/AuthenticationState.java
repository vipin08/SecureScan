package org.zaproxy.zap.users;

public class AuthenticationState {

    private long lastSuccessfulAuthTime;

    private long lastPollTime;

    private Boolean lastPollResult;

    private int requestsSincePoll = 0;

    private int lastAuthRequestHistoryId;

    public String lastAuthFailure;

    public long getLastSuccessfulAuthTime() {
        return lastSuccessfulAuthTime;
    }

    public void setLastSuccessfulAuthTime(long lastSuccessfulAuthTime) {
        this.lastSuccessfulAuthTime = lastSuccessfulAuthTime;
    }

    public long getLastPollTime() {
        return lastPollTime;
    }

    public void setLastPollTime(long lastPollTime) {
        this.lastPollTime = lastPollTime;
    }

    public Boolean getLastPollResult() {
        return lastPollResult;
    }

    public void setLastPollResult(Boolean lastPollResult) {
        this.lastPollResult = lastPollResult;
    }

    public int getRequestsSincePoll() {
        return requestsSincePoll;
    }

    public void setRequestsSincePoll(int requestsSincePoll) {
        this.requestsSincePoll = requestsSincePoll;
    }

    public void incRequestsSincePoll() {
        this.requestsSincePoll += 1;
    }

    public int getLastAuthRequestHistoryId() {
        return lastAuthRequestHistoryId;
    }

    public void setLastAuthRequestHistoryId(int lastAuthRequestHistoryId) {
        this.lastAuthRequestHistoryId = lastAuthRequestHistoryId;
    }

    public String getLastAuthFailure() {
        return lastAuthFailure;
    }

    public void setLastAuthFailure(String lastAuthFailure) {
        this.lastAuthFailure = lastAuthFailure;
    }
}
