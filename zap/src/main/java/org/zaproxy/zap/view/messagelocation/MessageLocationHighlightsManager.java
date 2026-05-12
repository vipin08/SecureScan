package org.zaproxy.zap.view.messagelocation;

import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.model.MessageLocation;

public interface MessageLocationHighlightsManager {

    void init(Message message);

    MessageLocationHighlight getHighlight(MessageLocation messageLocation);
}
