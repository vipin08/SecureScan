package org.zaproxy.zap.extension.search;

import java.util.List;
import java.util.regex.Pattern;

public interface HttpSearcher {

    String getName();

    List<SearchResult> search(Pattern pattern, boolean inverse);

    List<SearchResult> search(Pattern pattern, boolean inverse, int maximumMatches);
}
