package org.zaproxy.zap.view.messagelocation;

import java.awt.Color;
import javax.swing.text.DefaultHighlighter;

public class TextMessageLocationHighlight extends DefaultHighlighter.DefaultHighlightPainter
        implements MessageLocationHighlight {

    private Object highlightReference;

    public TextMessageLocationHighlight(Color color) {
        super(color);
    }

    public void setHighlightReference(Object highlightReference) {
        this.highlightReference = highlightReference;
    }

    public Object getHighlightReference() {
        return highlightReference;
    }
}
