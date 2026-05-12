package org.zaproxy.zap.extension.search;

import java.util.List;
import java.util.regex.Pattern;

public interface SearchableHttpPanelView {

    void search(Pattern p, List<SearchMatch> matches);

    void highlight(SearchMatch sm);
}
