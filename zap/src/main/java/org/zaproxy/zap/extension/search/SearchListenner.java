package org.zaproxy.zap.extension.search;

public interface SearchListenner {

    void addSearchResult(SearchResult str);

    default void searchStarted() {}

    void searchComplete();
}
