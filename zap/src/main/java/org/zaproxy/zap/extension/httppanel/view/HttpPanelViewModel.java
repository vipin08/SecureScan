package org.zaproxy.zap.extension.httppanel.view;

import org.zaproxy.zap.extension.httppanel.Message;

public interface HttpPanelViewModel {

    void setMessage(Message aMessage);

    Message getMessage();

    void clear();

    void addHttpPanelViewModelListener(HttpPanelViewModelListener l);

    void removeHttpPanelViewModelListener(HttpPanelViewModelListener l);
}
