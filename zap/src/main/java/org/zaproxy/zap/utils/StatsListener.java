package org.zaproxy.zap.utils;

public interface StatsListener {

    public void counterInc(String key);

    public void counterInc(String site, String key);

    public void counterInc(String key, long inc);

    public void counterInc(String site, String key, long inc);

    public void counterDec(String key);

    public void counterDec(String site, String key);

    public void counterDec(String key, long dec);

    public void counterDec(String site, String key, long dec);

    public void highwaterMarkSet(String key, long value);

    public void highwaterMarkSet(String site, String key, long value);

    public void lowwaterMarkSet(String key, long value);

    public void lowwaterMarkSet(String site, String key, long value);

    public void allCleared();

    public void allCleared(String site);

    public void cleared(String keyPrefix);

    public void cleared(String site, String keyPrefix);
}
