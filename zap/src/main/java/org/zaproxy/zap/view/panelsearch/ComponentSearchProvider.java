package org.zaproxy.zap.view.panelsearch;

import java.util.List;
import org.zaproxy.zap.view.panelsearch.items.ComponentSearch;

public interface ComponentSearchProvider {
    List<ComponentSearch> getComponentSearch();
}
