package org.zaproxy.zap.extension.httppanel.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.zaproxy.zap.extension.httppanel.Message;

public class DefaultHttpPanelViewModel implements HttpPanelViewModel {

    protected Message message;

    protected List<HttpPanelViewModelListener> listeners;

    public DefaultHttpPanelViewModel() {
        listeners = new ArrayList<>(2);
        message = null;
    }

    @Override
    public void setMessage(Message aMessage) {
        this.message = aMessage;

        fireDataChanged();
    }

    @Override
    public Message getMessage() {
        return message;
    }

    @Override
    public void clear() {
        message = null;

        fireDataChanged();
    }

    @Override
    public void addHttpPanelViewModelListener(HttpPanelViewModelListener l) {
        listeners.add(l);
    }

    @Override
    public void removeHttpPanelViewModelListener(HttpPanelViewModelListener l) {
        listeners.remove(l);
    }

    protected void fireDataChanged() {
        notifyAllListeners(new HttpPanelViewModelEvent(this));
    }

    private void notifyAllListeners(HttpPanelViewModelEvent e) {
        Iterator<HttpPanelViewModelListener> it = listeners.iterator();
        while (it.hasNext()) {
            it.next().dataChanged(e);
        }
    }
}
