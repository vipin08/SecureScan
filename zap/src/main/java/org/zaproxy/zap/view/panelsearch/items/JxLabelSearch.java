package org.zaproxy.zap.view.panelsearch.items;

import org.jdesktop.swingx.JXLabel;
import org.jdesktop.swingx.painter.RectanglePainter;
import org.zaproxy.zap.view.panelsearch.HighlightedComponent;
import org.zaproxy.zap.view.panelsearch.HighlighterUtils;
import org.zaproxy.zap.view.panelsearch.SearchQuery;

public class JxLabelSearch extends AbstractComponentSearch<JXLabel> {

    private static final String BACKGROUND_PAINTER = "BackgroundPainter";

    @Override
    protected boolean isSearchMatchingInternal(JXLabel component, SearchQuery query) {
        return query.match(component.getText());
    }

    @Override
    protected Object[] getComponentsInternal(JXLabel component) {
        return new Object[] {};
    }

    @Override
    protected HighlightedComponent highlightInternal(JXLabel component) {
        HighlightedComponent highlightedComponent = new HighlightedComponent(component);
        highlightedComponent.put(BACKGROUND_PAINTER, component.getBackgroundPainter());
        component.setBackgroundPainter(
                new RectanglePainter(
                        HighlighterUtils.getHighlightColor(),
                        HighlighterUtils.getHighlightColor()));
        return highlightedComponent;
    }

    @Override
    protected void undoHighlightInternal(
            HighlightedComponent highlightedComponent, JXLabel component) {
        component.setBackgroundPainter(highlightedComponent.get(BACKGROUND_PAINTER));
    }
}
