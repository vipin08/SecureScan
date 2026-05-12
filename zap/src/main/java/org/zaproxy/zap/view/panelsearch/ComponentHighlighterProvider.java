package org.zaproxy.zap.view.panelsearch;

import java.util.List;
import org.zaproxy.zap.view.panelsearch.items.ComponentHighlighter;

public interface ComponentHighlighterProvider {
    List<ComponentHighlighter> getComponentHighlighter();
}
