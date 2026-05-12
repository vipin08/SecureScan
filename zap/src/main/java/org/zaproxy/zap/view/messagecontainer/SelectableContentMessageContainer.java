package org.zaproxy.zap.view.messagecontainer;

import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.view.messagelocation.MessageLocationHighlighter;
import org.zaproxy.zap.view.messagelocation.MessageLocationProducer;

public interface SelectableContentMessageContainer<T extends Message>
        extends SingleMessageContainer<T>, MessageLocationProducer, MessageLocationHighlighter {}
