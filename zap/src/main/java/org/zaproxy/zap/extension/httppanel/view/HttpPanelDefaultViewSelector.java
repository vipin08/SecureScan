package org.zaproxy.zap.extension.httppanel.view;

import org.zaproxy.zap.extension.httppanel.Message;

public interface HttpPanelDefaultViewSelector {

    String getName();

    boolean matchToDefaultView(Message aMessage);

    String getViewName();

    int getOrder();
}
