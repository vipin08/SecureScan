package org.zaproxy.zap.view.messagelocation;

import org.zaproxy.zap.model.MessageLocation;
import org.zaproxy.zap.model.MessageLocationConsumer;

public interface MessageLocationHighlighter extends MessageLocationConsumer {

    MessageLocationHighlight highlight(MessageLocation location);

    MessageLocationHighlight highlight(
            MessageLocation location, MessageLocationHighlight highlight);

    void removeHighlight(MessageLocation location, MessageLocationHighlight highlightReference);
}
